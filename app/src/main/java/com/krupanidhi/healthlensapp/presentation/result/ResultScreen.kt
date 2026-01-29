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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.krupanidhi.healthlensapp.data.models.Product
import com.krupanidhi.healthlensapp.presentation.result.components.*

data class ProductAlternative(val name: String, val imageUrl: String?)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(navController: NavController) {
    val viewModel: ResultViewModel = viewModel()
    val scanOutput = remember { viewModel.getScanOutput() }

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
            when (scanOutput) {
                is ScanOutput.ProductFound -> {
                    ResultContent(scanOutput.product)
                }
                is ScanOutput.OcrResult -> {
                    // TODO: Implement the UI for displaying OCR results and analysis
                    Text("OCR Result: ${scanOutput.text}")
                }
                null -> {
                    Text("Error: No data received.")
                }
            }
        }
    }
}

@Composable
private fun ResultContent(product: Product) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            ProductHeader(
                productName = product.name,
                category = product.brand,
                imageUrl = product.imageUrl
            )
        }
        item {
            val facts = product.nutritionFacts.map { it.name to it.getFormattedValue() }
            NutritionCard(facts = facts)
        }
        item {
            IngredientsCard(ingredients = product.ingredients)
        }
    }
}
