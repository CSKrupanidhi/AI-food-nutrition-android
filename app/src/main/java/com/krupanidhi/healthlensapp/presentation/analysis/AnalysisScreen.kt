package com.krupanidhi.healthlensapp.presentation.analysis

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.krupanidhi.healthlensapp.data.repository.FoodRepositoryImpl
import com.krupanidhi.healthlensapp.data.remote.RetrofitClient
import com.krupanidhi.healthlensapp.navigation.Screen
import com.krupanidhi.healthlensapp.presentation.result.ResultDataHolder
import com.krupanidhi.healthlensapp.presentation.result.ScanResult

@Composable
fun AnalysisScreen(navController: NavController) {
    val foodRepository = remember { FoodRepositoryImpl(RetrofitClient.foodFactsApi) } // Use DI in a real app
    val viewModel: AnalysisViewModel = viewModel(factory = AnalysisViewModelFactory(foodRepository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val scanResult = remember { ResultDataHolder.scanResult }

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect {
            when (it) {
                is AnalysisNavigationEvent.NavigateToResult -> navController.navigate(Screen.Result.route) {
                    popUpTo(Screen.Home.route) // Go back to home after result
                }
            }
        }
    }

    Scaffold {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (val state = uiState) {
                is AnalysisUiState.Idle -> {
                    when(scanResult) {
                        is ScanResult.Barcode -> {
                            Text("Barcode Found", style = MaterialTheme.typography.titleLarge)
                            Text(scanResult.value, style = MaterialTheme.typography.bodyMedium)
                        }
                        is ScanResult.Ocr -> {
                            Text("Ingredients Found", style = MaterialTheme.typography.titleLarge)
                            Text(scanResult.text, style = MaterialTheme.typography.bodyMedium, maxLines = 5, textAlign = TextAlign.Center)
                        }
                        null -> {
                             Text("No data found.", style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { viewModel.onAnalyzeClicked() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Analyze Now")
                    }
                }
                is AnalysisUiState.Loading -> {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(state.message) // Display the dynamic loading message
                }
                is AnalysisUiState.Error -> {
                    Text("Error: ${state.message}", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.onAnalyzeClicked() }) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}
