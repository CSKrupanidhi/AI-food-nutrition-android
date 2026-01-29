package com.krupanidhi.healthlensapp.presentation.result

import androidx.lifecycle.ViewModel
import com.krupanidhi.healthlensapp.data.models.Product

// This ViewModel is now extremely simple. Its only job is to provide the data.
class ResultViewModel : ViewModel() {

    fun getScanOutput(): ScanOutput? {
        // Get the data from our temporary holder and clear it
        val output = ResultDataHolder.output
        ResultDataHolder.output = null
        return output
    }
}
