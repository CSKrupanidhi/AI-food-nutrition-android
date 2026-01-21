package com.krupanidhi.healthlensapp.presentation.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.krupanidhi.healthlensapp.data.remote.RetrofitClient
import com.krupanidhi.healthlensapp.data.repository.FoodRepositoryImpl
import java.util.concurrent.Executor

@Composable
fun ScannerScreen(
    navController: NavController,
    scanType: String
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    // Request permission on first launch
    LaunchedEffect(key1 = true) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // --- ViewModel Setup ---
    val foodRepository = remember { FoodRepositoryImpl(RetrofitClient.instance) }
    val viewModel: ScannerViewModel = viewModel(factory = ScannerViewModelFactory(foodRepository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // --- CameraX Controller Setup ---
    val cameraController = remember { LifecycleCameraController(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        cameraController.bindToLifecycle(lifecycleOwner)
    }

    // --- UI Layout ---
    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            CameraPreview(cameraController)

            // Show capture button only when idle
            if (uiState is ScannerUiState.Idle) {
                IconButton(
                    onClick = {
                        val executor = ContextCompat.getMainExecutor(context)
                        captureImage(cameraController, executor, viewModel)
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(32.dp)
                ) {
                    Icon(Icons.Default.Camera, contentDescription = "Capture", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxSize(0.15f))
                }
            }
        } else {
            // Show a message if permission is denied
            Text("Camera permission is required.", modifier = Modifier.align(Alignment.Center))
        }

        // --- UI State Handling ---
        // This part reacts to the results from the ViewModel
        when (val state = uiState) {
            is ScannerUiState.Processing -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            is ScannerUiState.Error -> {
                // You could show a dialog here instead of just a toast
                Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                viewModel.resetState() // Reset to allow another capture
            }
            is ScannerUiState.NoDataFound -> {
                // Handle the case where the barcode was found but the API had no data
                Toast.makeText(context, "Product data not found. Please scan the ingredients.", Toast.LENGTH_LONG).show()
                // Here, you could show a button to switch to OCR mode or just reset
                viewModel.resetState()
            }
            is ScannerUiState.OcrResult -> {
                // Handle the extracted text
                 Toast.makeText(context, "OCR Result: ${state.text.take(100)}...", Toast.LENGTH_LONG).show()
                 viewModel.resetState() // Reset for next capture
            }
            else -> {
                // Idle, BarcodeFound (handled by navigation), etc.
            }
        }
    }
}

// --- Helper Functions ---

private fun captureImage(
    cameraController: LifecycleCameraController,
    executor: Executor,
    viewModel: ScannerViewModel
) {
    // This is the core capture logic
    cameraController.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                viewModel.onImageCaptured(image)
            }

            override fun onError(exception: ImageCaptureException) {
                // Handle capture error, e.g., show a toast
            }
        }
    )
}

@Composable
private fun CameraPreview(cameraController: LifecycleCameraController) {
    // This composable wraps the CameraX PreviewView
    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                this.controller = cameraController
                // Optional: For tap-to-focus
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
