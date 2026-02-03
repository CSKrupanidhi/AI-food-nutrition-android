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
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// --- Redesigned State for better UX feedback ---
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
            // 1. Start by fetching the initial product data
            _uiState.update { AnalysisUiState.Loading("Fetching product details...") }
            val scanResult = ResultDataHolder.scanResult

            val product = when (scanResult) {
                is ScanResult.Barcode -> foodRepository.getProductByBarcode(scanResult.value)
                // For OCR, create a product object with only ingredients
                is ScanResult.Ocr -> Product(name = "Scanned Ingredients", brand = "", imageUrl = null, ingredients = scanResult.text, nutritionFacts = emptyList())
                null -> null
            }

            if (product == null) {
                _uiState.update { AnalysisUiState.Error("Could not find product data. Please try again.") }
                return@launch
            }

            // 2. Now that we have a product, call the backend for advanced analysis
            analyzeWithBackend(product)
        }
    }

    private suspend fun analyzeWithBackend(product: Product) {
        _uiState.update { AnalysisUiState.Loading("Performing health analysis...") }

        // --- This block is the FIX for the HTTP 422 Crash ---
        // It ensures that even if nutrition facts are missing, we send 0.0 instead of null.
        val nutritionPayload = NutritionPayload(
            sugar = product.nutritionFacts.find { it.name == "Sugar" }?.value?.toDoubleOrNull() ?: 0.0,
            fat = product.nutritionFacts.find { it.name == "Fat" }?.value?.toDoubleOrNull() ?: 0.0,
            salt = product.nutritionFacts.find { it.name == "Salt" }?.value?.toDoubleOrNull() ?: 0.0,
            calories = product.nutritionFacts.find { it.name == "Energy" }?.value?.toDoubleOrNull() ?: 0.0
        )
        
        // Dummy user profile for now
        val userProfile = UserProfilePayload(age = 30, conditions = listOf("high_cholesterol"), goals = listOf("weight_loss"))
        
        val request = BackendRequest(
            product = ProductPayload(
                nutrition = nutritionPayload,
                ingredients = product.ingredients.split(",").map { it.trim() }
            ),
            userProfile = userProfile
        )

        // Log the request JSON for debugging purposes
        val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
        val adapter = moshi.adapter(BackendRequest::class.java)
        Log.d("AnalysisViewModel", "Sending request to backend: ${adapter.toJson(request)}")

        try {
            val response = RetrofitClient.backendApi.analyzeProduct(request)
            if (response.isSuccessful && response.body() != null) {
                // On success, store the final analysis and navigate
                ResultDataHolder.analysis = response.body()!!.analysis
                _navigationEvent.send(AnalysisNavigationEvent.NavigateToResult)
            } else {
                // Handle backend errors (e.g., 500, 404)
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                Log.e("AnalysisViewModel", "Backend API Error ${response.code()}: $errorBody")
                _uiState.update { AnalysisUiState.Error("Analysis failed: ${response.code()}. Please try again.") }
            }
        } catch (e: Exception) {
            // Handle network timeouts, no internet, etc.
            Log.e("AnalysisViewModel", "Network Exception", e)
            _uiState.update { AnalysisUiState.Error("A network error occurred: ${e.message}. Please check your connection and try again.") }
        }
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