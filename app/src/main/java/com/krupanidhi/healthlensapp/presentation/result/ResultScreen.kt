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
import com.krupanidhi.healthlensapp.data.remote.dto.backend.AnalysisPayload
import com.krupanidhi.healthlensapp.presentation.result.components.AlertsCard
import com.krupanidhi.healthlensapp.presentation.result.components.VerdictCard

// This is the data class definition that was missing
data class ProductAlternative(val name: String, val imageUrl: String?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(navController: NavController) {
    val viewModel: ResultViewModel = viewModel()
    // This is the corrected state collection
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
private fun ResultContent(analysis: AnalysisPayload) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Overall Verdict
        item {
            VerdictCard(verdict = analysis.ageNote ?: "General consumption advice not available.")
        }

        // 2. Ingredient Alerts
        if (analysis.ingredientAlerts.isNotEmpty()) {
            item {
                AlertsCard(title = "Ingredient Alerts", alerts = analysis.ingredientAlerts, containerColor = MaterialTheme.colorScheme.errorContainer)
            }
        }

        // 3. Nutrition Alerts
        if (analysis.nutritionAlerts.isNotEmpty()) {
            item {
                AlertsCard(title = "Nutrition Alerts", alerts = analysis.nutritionAlerts, containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            }
        }
        
        // 4. Goal-based Messages
        if (analysis.goalMessages.isNotEmpty()) {
            item {
                AlertsCard(title = "For Your Goals", alerts = analysis.goalMessages, containerColor = MaterialTheme.colorScheme.secondaryContainer)
            }
        }

        // 5. Disclaimer
        item {
            Text(
                text = analysis.disclaimer ?: "This information is for awareness only and not medical advice.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
