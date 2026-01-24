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
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.krupanidhi.healthlensapp.navigation.Screen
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

    val viewModel: ScannerViewModel = viewModel() // Simpler viewModel instantiation
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Listen for navigation events from the ViewModel
    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect {
            when (it) {
                is NavigationEvent.NavigateToResult -> {
                    navController.navigate(Screen.Result.route)
                }
            }
        }
    }

    val cameraController = remember { LifecycleCameraController(context) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        cameraController.bindToLifecycle(lifecycleOwner)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            when (val state = uiState) {
                is ScannerUiState.Idle -> {
                    CameraPreview(cameraController)
                    CaptureButton(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        onClick = {
                            val executor = ContextCompat.getMainExecutor(context)
                            captureImage(cameraController, executor, viewModel)
                        }
                    )
                }
                is ScannerUiState.Preview -> {
                    ImagePreview(
                        bitmap = state.bitmap,
                        onRetake = { viewModel.onRetake() },
                        onConfirm = { viewModel.onPhotoConfirmed() }
                    )
                }
                is ScannerUiState.Processing -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is ScannerUiState.Error -> {
                    Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                    viewModel.onRetake() // Reset to Idle
                }
            }
        } else {
            Text("Camera permission is required.", modifier = Modifier.align(Alignment.Center))
        }
    }
}

// --- UI Components ---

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

// --- Helper Functions ---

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
                // Handle capture error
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
