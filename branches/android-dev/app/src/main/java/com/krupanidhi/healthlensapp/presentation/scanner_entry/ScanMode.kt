package com.krupanidhi.healthlensapp.presentation.scanner_entry

sealed class ScanMode(val route: String) {
    object Barcode : ScanMode("barcode")
    object Ingredient : ScanMode("ingredient")
}
