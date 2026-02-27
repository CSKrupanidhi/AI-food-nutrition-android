package com.krupanidhi.healthlensapp.presentation.analysis

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.krupanidhi.healthlensapp.data.remote.dto.AnalyzeBarcodeResponse

@Composable
fun AnalysisScreen() {
    val viewModel: AnalysisViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
                    AnalysisInputView { barcode ->
                        viewModel.onAnalyzeClicked(barcode)
                    }
                }
                is AnalysisUiState.Loading -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Analyzing...")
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
            Text("Analysis for ${result.productName ?: "N/A"}", style = MaterialTheme.typography.titleLarge)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) // Corrected from Divider
            result.analysis?.let {
                Text("Score: ${it.score ?: "N/A"}")
                Text("Rating: ${it.rating ?: "N/A"}")
                if(it.warnings?.isNotEmpty() == true) {
                    Text("Warnings:", style = MaterialTheme.typography.titleSmall)
                    it.warnings.forEach { warning ->
                        Text("• $warning")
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
        color = MaterialTheme.colorScheme.error,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(24.dp))
    Button(onClick = onRetry) {
        Text("Try Again")
    }
}
