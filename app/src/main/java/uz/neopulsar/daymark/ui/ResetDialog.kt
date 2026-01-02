package uz.neopulsar.daymark.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ResetDialog(
        whyStartedDraft: String,
        onWhyChanged: (String) -> Unit,
        onConfirm: () -> Unit,
        onDismiss: () -> Unit
) {
    AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(text = "Reset streak?") },
            text = {
                Column {
                    Text(
                            text =
                                    "This will reset your current streak to zero. This action cannot be undone.",
                            style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                            value = whyStartedDraft,
                            onValueChange = onWhyChanged,
                            label = { Text("Why did you start? (optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("To get better at...") },
                            singleLine = true
                    )
                }
            },
            confirmButton = { TextButton(onClick = onConfirm) { Text("Reset") } },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
    )
}
