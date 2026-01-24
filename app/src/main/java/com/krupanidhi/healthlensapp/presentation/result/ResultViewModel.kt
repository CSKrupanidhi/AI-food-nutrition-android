package com.krupanidhi.healthlensapp.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.krupanidhi.healthlensapp.domain.repository.FoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ResultUiState {
    object Loading : ResultUiState()
    data class Success(val analysisResult: AnalysisResult) : ResultUiState()
    data class Error(val message: String) : ResultUiState()
}

class ResultViewModel(private val foodRepository: FoodRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ResultUiState>(ResultUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        processScanResult()
    }

    private fun processScanResult() {
        viewModelScope.launch {
            when (val result = ResultDataHolder.scanResult) {
                is ScanResult.Barcode -> {
                    val product = foodRepository.getProductByBarcode(result.value)
                    if (product != null) {
                        // TODO: In a real app, you would map this to your final AnalysisResult
                        val analysis = AnalysisResult(
                            productName = product.name,
                            imageUrl = product.imageUrl,
                            category = "Food Product",
                            healthScore = 78, // Placeholder
                            nutritionFacts = listOf("Calories" to "250kcal", "Sugar" to "15g"),
                            warnings = listOf("High in Sugar"),
                            alternatives = emptyList()
                        )
                        _uiState.value = ResultUiState.Success(analysis)
                    } else {
                        _uiState.value = ResultUiState.Error("Could not find product information.")
                    }
                }
                is ScanResult.Ocr -> {
                    // TODO: Call your backend API with the OCR text
                    val analysis = AnalysisResult(
                        productName = "Scanned Ingredients",
                        imageUrl = null,
                        category = "Processed Food",
                        healthScore = 32, // Placeholder from backend
                        nutritionFacts = emptyList(),
                        warnings = listOf("Contains artificial sweeteners"),
                        alternatives = emptyList()
                    )
                    _uiState.value = ResultUiState.Success(analysis)
                }
                null -> {
                    _uiState.value = ResultUiState.Error("No data received from scanner.")
                }
            }
        }
    }
}

class ResultViewModelFactory(private val foodRepository: FoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ResultViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ResultViewModel(foodRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
