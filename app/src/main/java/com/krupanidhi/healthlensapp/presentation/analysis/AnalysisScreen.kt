package com.krupanidhi.healthlensapp.presentation.analysis

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.krupanidhi.healthlensapp.data.remote.dto.AnalyzeBarcodeResponse
import com.krupanidhi.healthlensapp.presentation.result.ResultDataHolder
import com.krupanidhi.healthlensapp.presentation.result.ScanResult

@Composable
fun AnalysisScreen() {
    val viewModel: AnalysisViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Retrieve the scan result from the holder
    val scanResult = remember { ResultDataHolder.scanResult }

    // REQUIREMENT: Automatically send barcode to backend
    LaunchedEffect(scanResult) {
        if (scanResult is ScanResult.Barcode && uiState is AnalysisUiState.Idle) {
            viewModel.onAnalyzeClicked(scanResult.value)
            // Clear the result holder so it doesn't re-trigger on config changes
            ResultDataHolder.scanResult = null
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (val state = uiState) {
                is AnalysisUiState.Idle -> {
                    // Only show input if there was no scanned barcode
                    AnalysisInputView { barcode ->
                        viewModel.onAnalyzeClicked(barcode)
                    }
                }
                is AnalysisUiState.Loading -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Analyzing Product...")
                }
                is AnalysisUiState.Success -> {
                    AnalysisResultView(result = state.response) {
                        viewModel.resetState()
                    }
                }
                is AnalysisUiState.Error -> {
                    ErrorView(message = state.message) {
                        viewModel.resetState()
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalysisInputView(onAnalyzeClicked: (String) -> Unit) {
    var barcode by remember { mutableStateOf("") }
    Text("Analyze Product", style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = barcode,
        onValueChange = { barcode = it },
        label = { Text("Enter Barcode") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(24.dp))
    Button(
        onClick = { onAnalyzeClicked(barcode) },
        enabled = barcode.isNotBlank(),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Analyze Now")
    }
}

@Composable
private fun AnalysisResultView(result: AnalyzeBarcodeResponse, onDone: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Analysis for ${result.product?.name ?: "N/A"}", style = MaterialTheme.typography.titleLarge)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            result.analysis?.let {
                Text("Score: ${it.score ?: "N/A"}", style = MaterialTheme.typography.headlineSmall)
                Text("Rating: ${it.rating ?: "N/A"}", style = MaterialTheme.typography.titleMedium)
                if(it.warnings?.isNotEmpty() == true) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Warnings:", style = MaterialTheme.typography.titleSmall)
                    it.warnings.forEach { warning ->
                        Text("• $warning", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(24.dp))
    Button(onClick = onDone) {
        Text("Scan Another Product")
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error
    )
    Spacer(modifier = Modifier.height(24.dp))
    Button(onClick = onRetry) {
        Text("Try Again")
    }
}
