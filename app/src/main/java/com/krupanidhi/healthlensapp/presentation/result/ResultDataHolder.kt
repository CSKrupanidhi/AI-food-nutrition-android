package com.krupanidhi.healthlensapp.presentation.result

import com.krupanidhi.healthlensapp.data.models.Product

/**
 * A simple sealed class to represent the final output from the scanner flow.
 */
sealed class ScanOutput {
    data class ProductFound(val product: Product) : ScanOutput()
    data class OcrResult(val text: String) : ScanOutput()
}

/**
 * A singleton object to hold the final scan output during navigation.
 * This is a clean way to pass complex data between ViewModels without using navigation arguments.
 */
object ResultDataHolder {
    var output: ScanOutput? = null
}
