package com.example.spendwise.core.designsystem.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ConfirmationDialog(
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = { Text(text = message) },
        confirmButton = {
            SpendWiseTextButton(
                text = confirmLabel,
                onClick = onConfirm,
            )
        },
        dismissButton = {
            SpendWiseTextButton(
                text = dismissLabel,
                onClick = onDismiss,
            )
        },
    )
}
