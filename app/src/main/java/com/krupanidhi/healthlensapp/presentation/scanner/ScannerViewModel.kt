package com.krupanidhi.healthlensapp.presentation.scanner

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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
import com.krupanidhi.healthlensapp.presentation.result.ScanResult
import com.krupanidhi.healthlensapp.presentation.scanner_entry.ScanMode
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

data class ScannerScreenState(
    val capturedImage: Bitmap? = null,
    val isLoading: Boolean = false,
    val loadingMessage: String = "",
    val errorMessage: String? = null
)

sealed class NavigationEvent {
    object NavigateToAnalysis : NavigationEvent()
}

class ScannerViewModel(private val foodRepository: FoodRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerScreenState())
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = Channel<NavigationEvent>()
    val navigationEvent = _navigationEvent.receiveAsFlow()

    @ExperimentalGetImage
    fun onImageCaptured(imageProxy: ImageProxy) {
        val bitmap = imageProxy.toBitmap().rotate(imageProxy.imageInfo.rotationDegrees.toFloat())
        imageProxy.close()
        _uiState.update { it.copy(capturedImage = bitmap) }
    }

    fun onPhotoConfirmed(scanMode: String) {
        val image = _uiState.value.capturedImage ?: return

        viewModelScope.launch {
            val inputImage = InputImage.fromBitmap(image, 0)
            
            if (scanMode == ScanMode.Barcode.route) {
                 _uiState.update { it.copy(isLoading = true, loadingMessage = "Finding Product...") }
                val barcode = detectBarcode(inputImage)
                if (barcode != null) {
                    ResultDataHolder.scanResult = ScanResult.Barcode(barcode)
                    _navigationEvent.send(NavigationEvent.NavigateToAnalysis)
                } else {
                     _uiState.update { it.copy(isLoading = false, errorMessage = "No barcode found. Try scanning ingredients.") }
                }
            } else { // Ingredient Scan
                _uiState.update { it.copy(isLoading = true, loadingMessage = "Analyzing Ingredients...") }
                val ocrText = recognizeText(inputImage)
                if (!ocrText.isNullOrBlank()) {
                    ResultDataHolder.scanResult = ScanResult.Ocr(ocrText)
                     _navigationEvent.send(NavigationEvent.NavigateToAnalysis)
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Could not read any text from the image.") }
                }
            }
        }
    }

    fun onManualBarcodeSubmit(barcode: String) {
         viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadingMessage = "Finding Product...") }
            ResultDataHolder.scanResult = ScanResult.Barcode(barcode)
            _navigationEvent.send(NavigationEvent.NavigateToAnalysis)
        }
    }

    fun onRetake() {
        _uiState.value = ScannerScreenState()
    }
    
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private suspend fun detectBarcode(image: InputImage): String? {
        val scanner = BarcodeScanning.getClient(BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS).build())
        return try { scanner.process(image).await().firstOrNull()?.rawValue } catch (e: Exception) { null }
    }

    private suspend fun recognizeText(image: InputImage): String? {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try { recognizer.process(image).await().text } catch (e: Exception) { null }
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