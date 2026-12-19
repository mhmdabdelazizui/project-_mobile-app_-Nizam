package com.example.nizam

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

private val DangerRed = Color(0xFFB42318)

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NizamColors.Surface,
        title = { Text(title, color = NizamColors.Ink, fontWeight = FontWeight.Bold) },
        text = { Text(message, color = NizamColors.Muted) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = DangerRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = NizamColors.Muted)
            }
        }
    )
}

@Composable
fun ItemActionsDialog(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirming by remember { mutableStateOf(false) }
    if (!confirming) {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = NizamColors.Surface,
            title = { Text(title, color = NizamColors.Ink, fontWeight = FontWeight.Bold) },
            text = { Text(subtitle, color = NizamColors.Muted) },
            confirmButton = {
                TextButton(onClick = onEdit) {
                    Text("Edit", color = NizamColors.Teal, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirming = true }) {
                    Text("Delete", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            }
        )
    } else {
        ConfirmDialog(
            title = "Delete this item?",
            message = "This can't be undone.",
            confirmText = "Delete",
            onConfirm = onDelete,
            onDismiss = { confirming = false }
        )
    }
}