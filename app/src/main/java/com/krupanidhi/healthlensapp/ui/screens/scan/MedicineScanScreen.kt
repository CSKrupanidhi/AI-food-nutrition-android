package com.krupanidhi.healthlensapp.ui.screens.scan

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.krupanidhi.healthlensapp.ui.components.PlaceholderScreen

@Composable
fun MedicineScanScreen() {
    PlaceholderScreen(
        icon = Icons.Outlined.MedicalServices,
        text = "Medicine Scanner coming soon"
    )
}

@Preview(showBackground = true)
@Composable
private fun MedicineScanScreenPreview() {
    MedicineScanScreen()
}
