package com.krupanidhi.healthlensapp.presentation.result

import androidx.lifecycle.ViewModel
import com.krupanidhi.healthlensapp.data.remote.dto.backend.v2.BackendResponseV2
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// A dedicated state class for the Result Screen's UI
data class ResultScreenState(
    val analysis: BackendResponseV2? = null
)

/**
 * This ViewModel now correctly follows the MVVM pattern for Compose.
 * It exposes its data via a StateFlow, which the UI observes.
 */
class ResultViewModel : ViewModel() {

    // Private mutable state that can be changed only within the ViewModel
    private val _uiState = MutableStateFlow(ResultScreenState())
    // Public, immutable state that the UI can safely collect
    val uiState = _uiState.asStateFlow()

    init {
        // Immediately retrieve the result when the ViewModel is created.
        val finalAnalysis = ResultDataHolder.analysis
        _uiState.value = ResultScreenState(analysis = finalAnalysis)

        // Clear the holder to prevent showing stale data if the user navigates back and forth.
        ResultDataHolder.analysis = null
    }
}
