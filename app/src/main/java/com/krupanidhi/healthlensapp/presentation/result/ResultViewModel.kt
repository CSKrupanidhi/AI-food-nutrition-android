package com.krupanidhi.healthlensapp.presentation.result

import androidx.lifecycle.ViewModel
import com.krupanidhi.healthlensapp.data.remote.dto.backend.AnalysisPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// A new, simpler UI state for this screen
data class ResultScreenState(
    val analysis: AnalysisPayload? = null
)

/**
 * This ViewModel is now extremely simple and has NO constructor parameters.
 * Its only job is to retrieve the pre-computed analysis from the data holder.
 */
class ResultViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ResultScreenState())
    val uiState = _uiState.asStateFlow()

    init {
        // Immediately retrieve the result when the ViewModel is created.
        val finalAnalysis = ResultDataHolder.analysis
        _uiState.value = ResultScreenState(analysis = finalAnalysis)

        // Clear the holder to prevent showing stale data if the user navigates back and forth.
        ResultDataHolder.analysis = null
    }
}
