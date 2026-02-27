package com.krupanidhi.healthlensapp.presentation.result

import androidx.lifecycle.ViewModel
import com.krupanidhi.healthlensapp.data.remote.dto.AnalyzeBarcodeResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// A dedicated state class for the Result Screen's UI
data class ResultScreenState(
    val analysis: AnalyzeBarcodeResponse? = null
)

class ResultViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ResultScreenState())
    val uiState = _uiState.asStateFlow()

    init {
        val finalAnalysis = ResultDataHolder.analysis
        _uiState.value = ResultScreenState(analysis = finalAnalysis)
        ResultDataHolder.analysis = null
    }
}
