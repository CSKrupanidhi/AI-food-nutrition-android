package com.krupanidhi.healthlensapp.presentation.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.krupanidhi.healthlensapp.data.remote.RetrofitClient
import com.krupanidhi.healthlensapp.data.repository.FoodRepositoryImpl
import com.krupanidhi.healthlensapp.navigation.Screen
import com.krupanidhi.healthlensapp.presentation.scanner.components.ManualEntryDialog
import com.krupanidhi.healthlensapp.presentation.scanner_entry.ScanMode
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

    LaunchedEffect(key1 = true) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val foodRepository = remember { FoodRepositoryImpl(RetrofitClient.instance) }
    val viewModel: ScannerViewModel = viewModel(factory = ScannerViewModelFactory(foodRepository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showManualEntryDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect {
            when (it) {
                is NavigationEvent.NavigateToResult -> navController.navigate(Screen.Result.route)
            }
        }
    }

    val cameraController = remember { LifecycleCameraController(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        cameraController.bindToLifecycle(lifecycleOwner)
    }

    if (showManualEntryDialog) {
        ManualEntryDialog(
            onDismissRequest = { showManualEntryDialog = false },
            onSubmit = {
                viewModel.onManualBarcodeSubmit(it)
                showManualEntryDialog = false
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            when (val state = uiState) {
                is ScannerUiState.Idle -> {
                    CameraPreview(cameraController)
                    // Instructional Text Overlay
                    Box(modifier = Modifier.fillMaxSize().padding(top = 80.dp), contentAlignment = Alignment.TopCenter) {
                        Text(
                            text = if (scanType == ScanMode.Ingredient.route) {
                                "Capture ingredients or nutrition label clearly"
                            } else {
                                "Center barcode in the frame"
                            },
                            color = Color.White,
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp)).padding(8.dp)
                        )
                    }
                    CaptureButton(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        onClick = {
                            val executor = ContextCompat.getMainExecutor(context)
                            captureImage(cameraController, executor, viewModel)
                        }
                    )
                    // Fallback manual entry button for barcode mode
                    if (scanType == ScanMode.Barcode.route) {
                        TextButton(
                            onClick = { showManualEntryDialog = true },
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 120.dp)
                        ) {
                            Text("Enter Barcode Manually")
                        }
                    }
                }
                is ScannerUiState.Preview -> {
                    ImagePreview(
                        bitmap = state.bitmap,
                        onRetake = { viewModel.onRetake() },
                        onConfirm = { viewModel.onPhotoConfirmed(scanType) } // Pass the scanType
                    )
                }
                is ScannerUiState.ProcessingBarcode, is ScannerUiState.ProcessingOcr -> {
                    val previewState = remember(viewModel.uiState.value) { viewModel.uiState.value as? ScannerUiState.Preview }
                    previewState?.let { Image(bitmap = it.bitmap.asImageBitmap(), contentDescription = "Processing") }
                    ProcessingOverlay(if (state is ScannerUiState.ProcessingBarcode) "Analyzing Barcode..." else "Analyzing Ingredients...")
                }
                is ScannerUiState.Error -> {
                    Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                    viewModel.onRetake()
                }
            }
        } else {
            Text("Camera permission is required.", modifier = Modifier.align(Alignment.Center))
        }
    }
}

@Composable
private fun ProcessingOverlay(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text, color = Color.White)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CaptureButton(modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    IconButton(
        onClick = onClick,
        modifier = modifier.padding(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.PhotoCamera,
            contentDescription = "Capture Photo",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
    }
}

@Composable
private fun ImagePreview(
    bitmap: Bitmap,
    onRetake: () -> Unit,
    onConfirm: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Captured Photo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Button(onClick = onRetake) {
                Text("Retake")
            }
            Button(onClick = onConfirm) {
                Text("Use Photo")
            }
        }
    }
}

private fun captureImage(
    cameraController: LifecycleCameraController,
    executor: Executor,
    viewModel: ScannerViewModel
) {
    cameraController.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            @ExperimentalGetImage
            override fun onCaptureSuccess(image: ImageProxy) {
                viewModel.onImageCaptured(image)
            }

            override fun onError(exception: ImageCaptureException) {
                // Handle error
            }
        }
    )
}

@Composable
private fun CameraPreview(cameraController: LifecycleCameraController) {
    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply { this.controller = cameraController }
        },
        modifier = Modifier.fillMaxSize()
    )
}
