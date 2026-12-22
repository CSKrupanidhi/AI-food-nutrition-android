package com.krupanidhi.healthlensapp.presentation.scanner.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.KeyboardType

/**
 * A dialog that allows the user to manually enter a barcode number.
 *
 * @param onDismissRequest Called when the user wants to close the dialog.
 * @param onSubmit Called when the user submits a valid barcode.
 */
@Composable
fun ManualEntryDialog(
    onDismissRequest: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var barcodeText by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(text = "Enter Barcode Manually") },
        text = {
            Column {
                OutlinedTextField(
                    value = barcodeText,
                    onValueChange = {
                        // Only allow digits to be entered
                        if (it.all { char -> char.isDigit() }) {
                            barcodeText = it
                        }
                        isError = false // Reset error on change
                    },
                    label = { Text("Barcode Number") },
                    singleLine = true,
                    isError = isError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (isError) {
                    Text("Please enter a valid number.", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (barcodeText.isNotBlank()) {
                        onSubmit(barcodeText)
                    } else {
                        isError = true // Show error if input is blank
                    }
                }
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}
