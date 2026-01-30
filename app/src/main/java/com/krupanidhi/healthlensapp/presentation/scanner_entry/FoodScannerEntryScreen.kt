package com.krupanidhi.healthlensapp.presentation.scanner_entry

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.krupanidhi.healthlensapp.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScannerEntryScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Choose Scan Method") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScanChoiceCard(
                icon = Icons.Outlined.QrCodeScanner,
                title = "Scan Barcode",
                subtitle = "For packaged products with a barcode.",
                onClick = {
                    navController.navigate(Screen.Scanner.createRoute(ScanMode.Barcode.route))
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            ScanChoiceCard(
                icon = Icons.Outlined.DocumentScanner,
                title = "Scan Ingredients Label",
                subtitle = "For nutrition labels or custom items.",
                onClick = {
                    navController.navigate(Screen.Scanner.createRoute(ScanMode.Ingredient.route))
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScanChoiceCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = title, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}
