package com.krupanidhi.healthlensapp.presentation.result

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.krupanidhi.healthlensapp.data.remote.RetrofitClient
import com.krupanidhi.healthlensapp.data.repository.FoodRepositoryImpl
import com.krupanidhi.healthlensapp.presentation.result.components.*

// A sample data class for demonstration purposes
data class AnalysisResult(
    val productName: String,
    val imageUrl: String?,
    val category: String,
    val healthScore: Int,
    val nutritionFacts: List<Pair<String, String>>,
    val warnings: List<String>,
    val alternatives: List<ProductAlternative>
)
data class ProductAlternative(val name: String, val imageUrl: String?)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    navController: NavController
) {
    val foodRepository = remember { FoodRepositoryImpl(RetrofitClient.instance) } // In a real app, use DI
    val viewModel: ResultViewModel = viewModel(factory = ResultViewModelFactory(foodRepository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
            when (val state = uiState) {
                is ResultUiState.Loading -> {
                    CircularProgressIndicator()
                }
                is ResultUiState.Success -> {
                    ResultContent(state.analysisResult)
                }
                is ResultUiState.Error -> {
                    Text(state.message)
                }
            }
        }
    }
}

@Composable
private fun ResultContent(result: AnalysisResult) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            AnimatedVisibility(visible = isVisible, enter = fadeIn(tween(500)) + slideInVertically(tween(500))) {
                ProductHeader(productName = result.productName, category = result.category, imageUrl = result.imageUrl)
            }
        }
        item {
            AnimatedVisibility(visible = isVisible, enter = fadeIn(tween(500, 200)) + slideInVertically(tween(500, 200))) {
                HealthScoreIndicator(score = result.healthScore)
            }
        }
        if (result.warnings.isNotEmpty()) {
            item {
                AnimatedVisibility(visible = isVisible, enter = fadeIn(tween(500, 400)) + slideInVertically(tween(500, 400))) {
                    WarningCard(warnings = result.warnings)
                }
            }
        }
        item {
            AnimatedVisibility(visible = isVisible, enter = fadeIn(tween(500, 500)) + slideInVertically(tween(500, 500))) {
                NutritionCard(facts = result.nutritionFacts)
            }
        }
        if (result.alternatives.isNotEmpty()) {
            item {
                AnimatedVisibility(visible = isVisible, enter = fadeIn(tween(500, 600)) + slideInVertically(tween(500, 600))) {
                    AlternativesSection(alternatives = result.alternatives)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ResultScreenPreview() {
    val sampleResult = AnalysisResult(
        productName = "Nutty Choco Cereal",
        imageUrl = null,
        category = "Breakfast Cereal",
        healthScore = 45,
        nutritionFacts = listOf("Calories" to "450kcal", "Sugar" to "22g", "Sodium" to "180mg"),
        warnings = listOf("High Sugar Content", "Contains Peanuts"),
        alternatives = listOf(
            ProductAlternative("Oatmeal", null),
            ProductAlternative("Muesli", null),
            ProductAlternative("Fruit & Yogurt", null)
        )
    )
    ResultContent(result = sampleResult)
}
