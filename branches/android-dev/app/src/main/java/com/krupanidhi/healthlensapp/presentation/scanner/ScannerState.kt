package com.krupanidhi.healthlensapp.presentation.scanner

import com.krupanidhi.healthlensapp.data.models.Product

/**
 * Represents the different states the ScannerScreen can be in.
 */
sealed class ScannerState {
    object Idle : ScannerState() // The initial state, waiting for a scan
    object Loading : ScannerState() // Actively fetching data
    data class Success(val product: Product) : ScannerState() // Found product data
    data class NotFound(val barcode: String) : ScannerState() // Product not found in API
    data class Error(val message: String) : ScannerState() // An error occurred
}
