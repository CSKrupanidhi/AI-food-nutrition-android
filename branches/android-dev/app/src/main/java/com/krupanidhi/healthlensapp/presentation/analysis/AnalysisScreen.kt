package com.krupanidhi.healthlensapp.presentation.analysis

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.krupanidhi.healthlensapp.navigation.Screen
import com.krupanidhi.healthlensapp.presentation.result.ResultDataHolder
import com.krupanidhi.healthlensapp.presentation.result.ScanResult

@Composable
fun AnalysisScreen(navController: NavController) {
    val viewModel: AnalysisViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scanResult = remember { ResultDataHolder.scanResult }

    // Collect navigation events to move to the Result screen
    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is AnalysisNavigationEvent.NavigateToResult -> {
                    navController.navigate(Screen.Result.route) {
                        // Pop AnalysisScreen so we don't go back to it
                        popUpTo(Screen.Analysis.route) { inclusive = true }
                    }
                }
            }
        }
    }

    LaunchedEffect(scanResult) {
        if (scanResult is ScanResult.Barcode && uiState is AnalysisUiState.Idle) {
            viewModel.onAnalyzeClicked(scanResult.value)
            ResultDataHolder.scanResult = null
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (val state = uiState) {
                is AnalysisUiState.Idle -> {
                    // This could be a fallback if no scan result is present
                    Text("Ready to analyze...")
                }
                is AnalysisUiState.Loading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Analyzing product...")
                    }
                }
                is AnalysisUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.resetState() }) {
                            Text("Try Again")
                        }
                    }
                }
                is AnalysisUiState.Success -> {
                    // REQUIREMENT: Handled by navigation event, but UI branch must be present
                    Text("Analysis Successful! Navigating...")
                }
            }
        }
    }
}
