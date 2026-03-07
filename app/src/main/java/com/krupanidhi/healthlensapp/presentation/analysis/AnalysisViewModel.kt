package com.krupanidhi.healthlensapp.presentation.analysis

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krupanidhi.healthlensapp.data.remote.RetrofitClient
import com.krupanidhi.healthlensapp.data.remote.dto.AnalyzeBarcodeRequest
import com.krupanidhi.healthlensapp.data.remote.dto.AnalyzeBarcodeResponse
import com.krupanidhi.healthlensapp.presentation.result.ResultDataHolder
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
    object Loading : AnalysisUiState()
    data class Success(val response: AnalyzeBarcodeResponse) : AnalysisUiState() // Added missing Success state
    data class Error(val message: String) : AnalysisUiState()
}

sealed class AnalysisNavigationEvent {
    object NavigateToResult : AnalysisNavigationEvent()
}

class AnalysisViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _navigationEvent = Channel<AnalysisNavigationEvent>()
    val navigationEvent = _navigationEvent.receiveAsFlow()

    fun onAnalyzeClicked(barcode: String) {
        _uiState.update { AnalysisUiState.Loading }
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    val request = AnalyzeBarcodeRequest(barcode = barcode)
                    val response = RetrofitClient.apiService.analyzeBarcode(request)

                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()!!
                        ResultDataHolder.analysis = body
                        _uiState.update { AnalysisUiState.Success(body) }
                        _navigationEvent.send(AnalysisNavigationEvent.NavigateToResult)
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Unknown server error"
                        Log.e("AnalysisViewModel", "API Error ${response.code()}: $errorBody")
                        _uiState.update { AnalysisUiState.Error("Analysis failed: ${response.code()}") }
                    }
                } catch (e: Exception) {
                    Log.e("AnalysisViewModel", "Network Exception", e)
                    _uiState.update { AnalysisUiState.Error("Connection error. Please try again.") }
                }
            }
        }
    }
    
    fun resetState() {
        _uiState.update { AnalysisUiState.Idle }
    }
}
