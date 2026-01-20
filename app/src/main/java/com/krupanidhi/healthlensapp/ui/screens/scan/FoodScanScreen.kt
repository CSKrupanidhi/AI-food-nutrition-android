package com.krupanidhi.healthlensapp.ui.screens.scan

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.krupanidhi.healthlensapp.ui.components.PlaceholderScreen

@Composable
fun FoodScanScreen() {
    PlaceholderScreen(
        icon = Icons.Outlined.Fastfood,
        text = "Food Scanner coming soon"
    )
}

@Preview(showBackground = true)
@Composable
private fun FoodScanScreenPreview() {
    FoodScanScreen()
}