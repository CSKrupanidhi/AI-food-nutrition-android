package com.krupanidhi.healthlensapp.presentation.result

/**
 * A simple sealed class to represent the raw result from the scanner.
 */
sealed class ScanResult {
    data class Barcode(val value: String) : ScanResult()
    data class Ocr(val text: String) : ScanResult()
}

/**
 * A singleton object to hold the scan result during navigation.
 * This is a clean way to pass data between ViewModels without using navigation arguments.
 */
object ResultDataHolder {
    var scanResult: ScanResult? = null
}
