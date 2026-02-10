package com.krupanidhi.healthlensapp.presentation.result

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.krupanidhi.healthlensapp.data.remote.dto.backend.v2.BackendResponseV2
import com.krupanidhi.healthlensapp.presentation.result.components.AlertsCard
import com.krupanidhi.healthlensapp.presentation.result.components.VerdictCard

data class ProductAlternative(val name: String, val imageUrl: String?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(navController: NavController) {
    val viewModel: ResultViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val analysis = uiState.analysis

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
            if (analysis != null) {
                ResultContent(analysis)
            } else {
                Text("Error: Analysis data is not available.")
            }
        }
    }
}

@Composable
private fun ResultContent(analysis: BackendResponseV2) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Overall Verdict from the new 'summary' object
        item {
            VerdictCard(verdict = analysis.summary.overallVerdict)
        }

        // 2. Ingredient Alerts from the new 'ingredientAnalysis' object
        if (analysis.ingredientAnalysis.available && analysis.ingredientAnalysis.alerts.isNotEmpty()) {
            item {
                AlertsCard(
                    title = "Ingredient Alerts",
                    alerts = analysis.ingredientAnalysis.alerts.map { it.message }, // Extracting the message string
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            }
        }

        // 3. Nutrition Alerts from the new 'nutritionAnalysis' object
        if (analysis.nutritionAnalysis.available && analysis.nutritionAnalysis.alerts.isNotEmpty()) {
            item {
                AlertsCard(
                    title = "Nutrition Alerts",
                    alerts = analysis.nutritionAnalysis.alerts.map { it.message }, // Extracting the message string
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            }
        }
        
        // 4. Recommendations
        if (analysis.recommendations.isNotEmpty()) {
            item {
                AlertsCard(
                    title = "Recommendations",
                    alerts = analysis.recommendations,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            }
        }

        // 5. Disclaimer
        item {
            Text(
                text = analysis.disclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
