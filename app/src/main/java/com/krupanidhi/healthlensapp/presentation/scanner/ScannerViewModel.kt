package com.krupanidhi.healthlensapp.presentation.scanner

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

// Represents the different UI states of our scanner screen
sealed class ScannerUiState {
    object Idle : ScannerUiState() // Waiting for user to capture
    object Processing : ScannerUiState() // Analyzing the captured image
    data class BarcodeFound(val value: String) : ScannerUiState()
    data class OcrResult(val text: String) : ScannerUiState()
    object NoDataFound : ScannerUiState() // Barcode found, but no API data
    data class Error(val message: String) : ScannerUiState()
}

class ScannerViewModel(private val foodRepository: FoodRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val uiState = _uiState.asStateFlow()

    // Main entry point after an image is captured
    fun onImageCaptured(imageProxy: ImageProxy) {
        _uiState.value = ScannerUiState.Processing
        viewModelScope.launch {
            try {
                val inputImage = InputImage.fromMediaImage(imageProxy.image!!, imageProxy.imageInfo.rotationDegrees)
                // First, try to find a barcode
                val barcode = detectBarcode(inputImage)

                if (barcode != null) {
                    // Barcode found, let's get the product
                    _uiState.value = ScannerUiState.BarcodeFound(barcode)
                    fetchProductData(barcode)
                } else {
                    // No barcode, let's fall back to OCR
                    recognizeText(inputImage)
                }
            } catch (e: Exception) {
                _uiState.value = ScannerUiState.Error("Failed to process image: ${e.message}")
            } finally {
                imageProxy.close() // IMPORTANT: Always close the ImageProxy
            }
        }
    }

    private fun fetchProductData(barcode: String) = viewModelScope.launch {
        val product = foodRepository.getProductByBarcode(barcode)
        if (product != null) {
            // TODO: Navigate to ResultScreen with the product data
        } else {
            _uiState.value = ScannerUiState.NoDataFound
        }
    }

    // Uses ML Kit to find the first available barcode in an image
    private suspend fun detectBarcode(image: InputImage): String? {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        val scanner = BarcodeScanning.getClient(options)
        
        return try {
            val result = scanner.process(image).await()
            result.firstOrNull()?.rawValue
        } catch (e: Exception) {
            null // Return null if barcode scanning fails
        }
    }

    // Uses ML Kit to perform OCR on the image
    private suspend fun recognizeText(image: InputImage) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            val result = recognizer.process(image).await()
            if (result.text.isNotBlank()) {
                _uiState.value = ScannerUiState.OcrResult(result.text)
                // TODO: Send the extracted text to your backend API
            } else {
                _uiState.value = ScannerUiState.Error("No text or barcode found.")
            }
        } catch (e: Exception) {
            _uiState.value = ScannerUiState.Error("OCR failed: ${e.message}")
        }
    }

    // Allows the UI to reset the state, e.g., to take another picture
    fun resetState() {
        _uiState.value = ScannerUiState.Idle
    }
    
    // Helper function to convert a Task to a suspending function
    private suspend fun <T> Task<T>.await(): T {
        return suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { result ->
                continuation.resume(result)
            }
            addOnFailureListener { exception ->
                continuation.resumeWithException(exception)
            }
            addOnCanceledListener {
                continuation.cancel()
            }
        }
    }
}
