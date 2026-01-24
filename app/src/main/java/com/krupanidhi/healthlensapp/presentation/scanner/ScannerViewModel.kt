package com.krupanidhi.healthlensapp.presentation.scanner

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.krupanidhi.healthlensapp.presentation.result.ResultDataHolder
import com.krupanidhi.healthlensapp.presentation.result.ScanResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

sealed class ScannerUiState {
    object Idle : ScannerUiState()
    data class Preview(val bitmap: Bitmap) : ScannerUiState()
    object Processing : ScannerUiState()
    data class Error(val message: String) : ScannerUiState()
}

sealed class NavigationEvent {
    object NavigateToResult : NavigationEvent()
}

class ScannerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = Channel<NavigationEvent>()
    val navigationEvent = _navigationEvent.receiveAsFlow()

    @ExperimentalGetImage
    fun onImageCaptured(imageProxy: ImageProxy) {
        val bitmap = imageProxy.toBitmap().rotate(imageProxy.imageInfo.rotationDegrees.toFloat())
        imageProxy.close()
        _uiState.value = ScannerUiState.Preview(bitmap)
    }

    fun onPhotoConfirmed() {
        val currentState = _uiState.value
        if (currentState !is ScannerUiState.Preview) return

        _uiState.value = ScannerUiState.Processing
        viewModelScope.launch {
            val inputImage = InputImage.fromBitmap(currentState.bitmap, 0)
            val barcode = detectBarcode(inputImage)

            if (barcode != null) {
                ResultDataHolder.scanResult = ScanResult.Barcode(barcode)
                _navigationEvent.send(NavigationEvent.NavigateToResult)
            } else {
                val ocrText = recognizeText(inputImage)
                if (ocrText != null) {
                    ResultDataHolder.scanResult = ScanResult.Ocr(ocrText)
                    _navigationEvent.send(NavigationEvent.NavigateToResult)
                } else {
                    _uiState.value = ScannerUiState.Error("No barcode or text found.")
                }
            }
        }
    }

    fun onRetake() {
        _uiState.value = ScannerUiState.Idle
    }

    private suspend fun detectBarcode(image: InputImage): String? {
        val options = BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).build()
        val scanner = BarcodeScanning.getClient(options)
        return try {
            scanner.process(image).await().firstOrNull()?.rawValue
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun recognizeText(image: InputImage): String? {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            recognizer.process(image).await().text
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun <T> Task<T>.await(): T {
        return suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { result -> continuation.resume(result) }
            addOnFailureListener { exception -> continuation.resumeWithException(exception) }
            addOnCanceledListener { continuation.cancel() }
        }
    }

    private fun Bitmap.rotate(degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
    }
}
