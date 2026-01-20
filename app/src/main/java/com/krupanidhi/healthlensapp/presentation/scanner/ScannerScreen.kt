package com.krupanidhi.healthlensapp.presentation.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.krupanidhi.healthlensapp.data.remote.RetrofitClient
import com.krupanidhi.healthlensapp.data.repository.FoodRepositoryImpl
import com.krupanidhi.healthlensapp.navigation.Screen

@Composable
fun ScannerScreen(
    navController: NavController,
    scanType: String // "food" or "medicine"
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    LaunchedEffect(key1 = true) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // In a production app, this would be provided by a DI framework like Hilt
    val foodRepository = remember { FoodRepositoryImpl(RetrofitClient.instance) }
    val viewModel: ScannerViewModel = viewModel(factory = ScannerViewModelFactory(foodRepository))
    val state by viewModel.state.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            CameraPreview(onBarcodeScanned = {
                if (state !is ScannerState.Loading) { // Prevent multiple scans
                    viewModel.onBarcodeScanned(it)
                }
            })
        }

        when (val currentState = state) {
            is ScannerState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is ScannerState.Success -> {
                // TODO: Pass the product data to the ResultScreen
                LaunchedEffect(currentState.product) {
                    Toast.makeText(context, "Found: ${currentState.product.name}", Toast.LENGTH_SHORT).show()
                    // navController.navigate(Screen.Result.route)
                }
            }
            is ScannerState.NotFound -> {
                // TODO: Show a dialog asking the user to scan the ingredient label
                LaunchedEffect(currentState.barcode) {
                    Toast.makeText(context, "Product not found. Please scan the ingredient label.", Toast.LENGTH_LONG).show()
                }
            }
            is ScannerState.Error -> {
                Toast.makeText(context, currentState.message, Toast.LENGTH_LONG).show()
            }
            is ScannerState.Idle -> {
                // Just show the camera preview with instructions
                Text(text = "Point camera at a barcode", modifier = Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

@Composable
private fun CameraPreview(onBarcodeScanned: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val executor = ContextCompat.getMainExecutor(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { it.setAnalyzer(executor, BarcodeAnalyzer(onBarcodeScanned)) }

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalysis)
            }, executor)

            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
}

private class BarcodeAnalyzer(private val onBarcodeScanned: (String) -> Unit) : ImageAnalysis.Analyzer {
    private var isScanning = true
    private val scanner = BarcodeScanning.getClient(BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).build())

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (!isScanning) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    barcodes.firstOrNull()?.rawValue?.let {
                        onBarcodeScanned(it)
                        isScanning = false // Stop scanning after finding one barcode
                    }
                }
                .addOnCompleteListener { imageProxy.close() }
                .addOnFailureListener { Log.e("BarcodeAnalyzer", "Something went wrong", it) }
        }
    }
}
