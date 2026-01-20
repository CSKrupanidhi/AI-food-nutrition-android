package com.krupanidhi.healthlensapp.presentation.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krupanidhi.healthlensapp.domain.repository.FoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ScannerViewModel(private val foodRepository: FoodRepository) : ViewModel() {

    private val _state = MutableStateFlow<ScannerState>(ScannerState.Idle)
    val state: StateFlow<ScannerState> = _state.asStateFlow()

    fun onBarcodeScanned(barcode: String) {
        viewModelScope.launch {
            _state.value = ScannerState.Loading

            val product = foodRepository.getProductByBarcode(barcode)

            if (product != null) {
                _state.value = ScannerState.Success(product)
            } else {
                _state.value = ScannerState.NotFound(barcode)
            }
        }
    }
}
