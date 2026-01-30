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
import com.krupanidhi.healthlensapp.domain.repository.FoodRepository
import com.krupanidhi.healthlensapp.presentation.result.ResultDataHolder
import com.krupanidhi.healthlensapp.presentation.result.ScanOutput
import com.krupanidhi.healthlensapp.presentation.scanner_entry.ScanMode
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
    object ProcessingBarcode : ScannerUiState()
    object ProcessingOcr : ScannerUiState()
    data class Error(val message: String) : ScannerUiState()
}

sealed class NavigationEvent {
    object NavigateToResult : NavigationEvent()
}

class ScannerViewModel(private val foodRepository: FoodRepository) : ViewModel() {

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

    fun onPhotoConfirmed(scanMode: String) {
        val currentState = _uiState.value
        if (currentState !is ScannerUiState.Preview) return

        viewModelScope.launch {
            val inputImage = InputImage.fromBitmap(currentState.bitmap, 0)

            if (scanMode == ScanMode.Ingredient.route) {
                _uiState.value = ScannerUiState.ProcessingOcr
                processOcr(inputImage)
            } else {
                _uiState.value = ScannerUiState.ProcessingBarcode
                val barcode = detectBarcode(inputImage)
                if (barcode != null) {
                    processBarcode(barcode)
                } else {
                    _uiState.value = ScannerUiState.ProcessingOcr
                    processOcr(inputImage)
                }
            }
        }
    }

    private suspend fun processOcr(inputImage: InputImage) {
        val ocrText = recognizeText(inputImage)
        if (!ocrText.isNullOrBlank()) {
            ResultDataHolder.output = ScanOutput.OcrResult(ocrText)
            _navigationEvent.send(NavigationEvent.NavigateToResult)
        } else {
            _uiState.value = ScannerUiState.Error("Could not read any text from the image.")
        }
    }

    fun onManualBarcodeSubmit(barcode: String) {
        processBarcode(barcode)
    }

    private fun processBarcode(barcode: String) {
        viewModelScope.launch {
            _uiState.value = ScannerUiState.ProcessingBarcode
            val sanitizedBarcode = barcode.trim().filter { it.isDigit() }

            if (sanitizedBarcode.isEmpty()) {
                _uiState.value = ScannerUiState.Error("Invalid barcode provided.")
                return@launch
            }

            val product = foodRepository.getProductByBarcode(sanitizedBarcode)
            if (product != null) {
                ResultDataHolder.output = ScanOutput.ProductFound(product)
                _navigationEvent.send(NavigationEvent.NavigateToResult)
            } else {
                _uiState.value = ScannerUiState.Error("Product not found for this barcode.")
            }
        }
    }

    fun onRetake() {
        _uiState.value = ScannerUiState.Idle
    }

    private suspend fun detectBarcode(image: InputImage): String? {
        val scanner = BarcodeScanning.getClient(BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).build())
        return try {
            scanner.process(image).await().firstOrNull()?.rawValue
        } catch (e: Exception) { null }
    }

    private suspend fun recognizeText(image: InputImage): String? {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            recognizer.process(image).await().text
        } catch (e: Exception) { null }
    }

    private suspend fun <T> Task<T>.await(): T {
        return suspendCancellableCoroutine { cont ->
            addOnSuccessListener { cont.resume(it) }
            addOnFailureListener { cont.resumeWithException(it) }
            addOnCanceledListener { cont.cancel() }
        }
    }

    private fun Bitmap.rotate(degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
    }
}