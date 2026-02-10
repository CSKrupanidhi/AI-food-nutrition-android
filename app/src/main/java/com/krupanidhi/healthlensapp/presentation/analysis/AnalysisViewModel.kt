package com.krupanidhi.healthlensapp.presentation.analysis

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.krupanidhi.healthlensapp.data.models.Product
import com.krupanidhi.healthlensapp.data.remote.RetrofitClient
import com.krupanidhi.healthlensapp.data.remote.dto.backend.BackendRequest
import com.krupanidhi.healthlensapp.data.remote.dto.backend.NutritionPayload
import com.krupanidhi.healthlensapp.data.remote.dto.backend.ProductPayload
import com.krupanidhi.healthlensapp.data.remote.dto.backend.UserProfilePayload
import com.krupanidhi.healthlensapp.domain.repository.FoodRepository
import com.krupanidhi.healthlensapp.presentation.result.ResultDataHolder
import com.krupanidhi.healthlensapp.presentation.result.ScanResult
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class AnalysisUiState {
    object Idle : AnalysisUiState()
    data class Loading(val message: String) : AnalysisUiState()
    data class Error(val message: String) : AnalysisUiState()
}

sealed class AnalysisNavigationEvent {
    object NavigateToResult : AnalysisNavigationEvent()
}

class AnalysisViewModel(private val foodRepository: FoodRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = Channel<AnalysisNavigationEvent>()
    val navigationEvent = _navigationEvent.receiveAsFlow()

    fun onAnalyzeClicked() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    _uiState.update { AnalysisUiState.Loading("Fetching product details...") }
                    val scanResult = ResultDataHolder.scanResult

                    val request = when (scanResult) {
                        is ScanResult.Barcode -> {
                            val product = foodRepository.getProductByBarcode(scanResult.value)
                            buildRequestFromProduct(product)
                        }
                        is ScanResult.Ocr -> {
                            buildRequestFromOcr(scanResult.text)
                        }
                        null -> null
                    }

                    if (request == null) {
                        _uiState.update { AnalysisUiState.Error("Could not retrieve data to analyze.") }
                        return@withContext
                    }

                    _uiState.update { AnalysisUiState.Loading("Performing health analysis...") }
                    analyzeWithBackend(request)

                } catch (e: Exception) {
                    Log.e("AnalysisViewModel", "An unexpected error occurred", e)
                    _uiState.update { AnalysisUiState.Error("An unexpected error occurred: ${e.message}") }
                }
            }
        }
    }

    private fun buildRequestFromProduct(product: Product?): BackendRequest? {
        if (product == null) return null
        val nutritionPayload = NutritionPayload(
            sugar = product.nutritionFacts.find { it.name == "Sugar" }?.value?.toDoubleOrNull() ?: 0.0,
            fat = product.nutritionFacts.find { it.name == "Fat" }?.value?.toDoubleOrNull() ?: 0.0,
            salt = product.nutritionFacts.find { it.name == "Salt" }?.value?.toDoubleOrNull() ?: 0.0,
            calories = product.nutritionFacts.find { it.name == "Energy" }?.value?.toDoubleOrNull() ?: 0.0
        )
        val ingredients = if (product.ingredients.isNotBlank()) product.ingredients.split(",").map { it.trim() } else null

        return BackendRequest(
            product = ProductPayload(nutrition = nutritionPayload, ingredients = ingredients),
            userProfile = getUserProfile()
        )
    }

    private fun buildRequestFromOcr(ocrText: String): BackendRequest {
        return BackendRequest(
            product = ProductPayload(
                nutrition = null, // Explicitly null for OCR-only scans
                ingredients = ocrText.split("\n", ",").map { it.trim() }.filter { it.isNotEmpty() }
            ),
            userProfile = getUserProfile()
        )
    }

    private suspend fun analyzeWithBackend(request: BackendRequest) {
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(BackendRequest::class.java)
        Log.d("AnalysisViewModel", "Sending request to backend: ${adapter.toJson(request)}")

        try {
            val response = RetrofitClient.backendApi.analyzeProduct(request)
            if (response.isSuccessful && response.body() != null) {
                ResultDataHolder.analysis = response.body()!!
                _navigationEvent.send(AnalysisNavigationEvent.NavigateToResult)
            } else {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                Log.e("AnalysisViewModel", "API Error ${response.code()}: $errorBody")
                _uiState.update { AnalysisUiState.Error("Analysis failed: ${response.code()}. Please try again.") }
            }
        } catch (e: Exception) {
            Log.e("AnalysisViewModel", "Network Exception", e)
            _uiState.update { AnalysisUiState.Error("A network error occurred: ${e.message}. Please check your connection and try again.") }
        }
    }

    private fun getUserProfile(): UserProfilePayload {
        // In a real app, this would be fetched from a user repository
        return UserProfilePayload(age = 30, conditions = listOf("high_cholesterol"), goals = listOf("weight_loss"))
    }
}

class AnalysisViewModelFactory(private val foodRepository: FoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AnalysisViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AnalysisViewModel(foodRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
