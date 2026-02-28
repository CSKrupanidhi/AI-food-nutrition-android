package com.krupanidhi.healthlensapp.presentation.result

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.krupanidhi.healthlensapp.data.remote.dto.AnalyzeBarcodeResponse

// Restoration of the missing class to fix AlternativesSection errors
data class ProductAlternative(val name: String, val imageUrl: String?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(navController: NavController) {
    val viewModel: ResultViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val analysisResponse = uiState.analysis

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analysis Result") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (analysisResponse != null) {
                ResultContent(analysisResponse)
            } else {
                Text("Error: Analysis data is not available.")
            }
        }
    }
}

@Composable
private fun ResultContent(response: AnalyzeBarcodeResponse) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Updated mapping to match nested structure
            Text(
                text = "Analysis for ${response.product?.name ?: "N/A"}", 
                style = MaterialTheme.typography.headlineSmall
            )
            response.product?.brand?.let {
                Text(text = "Brand: $it", style = MaterialTheme.typography.bodyMedium)
            }
        }

        response.analysis?.let { analysisResult ->
            analysisResult.score?.let {
                item {
                    Text("Score: $it", style = MaterialTheme.typography.titleLarge)
                }
            }
            analysisResult.rating?.let {
                item {
                    Text("Rating: $it", style = MaterialTheme.typography.titleMedium)
                }
            }
            if (analysisResult.warnings?.isNotEmpty() == true) {
                item {
                    Text("Warnings:", style = MaterialTheme.typography.titleSmall)
                    analysisResult.warnings.forEach { warning ->
                        Text("• $warning")
                    }
                }
            }
        }
    }
}
