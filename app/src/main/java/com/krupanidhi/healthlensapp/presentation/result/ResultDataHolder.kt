package com.krupanidhi.healthlensapp.presentation.result

import com.krupanidhi.healthlensapp.data.remote.dto.backend.v2.BackendResponseV2

/**
 * A sealed class to represent the raw result from the scanner.
 */
sealed class ScanResult {
    data class Barcode(val value: String) : ScanResult()
    data class Ocr(val text: String) : ScanResult()
}

/**
 * A singleton object to hold data during navigation between screens.
 */
object ResultDataHolder {
    // Used to pass data from ScannerScreen -> AnalysisScreen
    var scanResult: ScanResult? = null

    // Used to pass the final data from AnalysisScreen -> ResultScreen
    var analysis: BackendResponseV2? = null
}
