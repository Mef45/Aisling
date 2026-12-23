package io.github.mef45.aisling.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.mef45.aisling.R
import io.github.mef45.aisling.ui.preview.PreviewContainer

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = text,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        confirmButton = {
            TextButton(
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                ),
                shape = MaterialTheme.shapes.small,
                onClick = onConfirm,
            ) {
                Text(text = stringResource(R.string.delete))
            }
        },
        dismissButton = {
            TextButton(shape = MaterialTheme.shapes.small, onClick = onDismissRequest) {
                Text(text = stringResource(R.string.cancel))
            }
        },
        shape = MaterialTheme.shapes.small,
        modifier = modifier,
        onDismissRequest = onDismissRequest,
    )
}

@Preview(showSystemUi = true)
@Composable
private fun ConfirmDialogPreview() {
    PreviewContainer {
        ConfirmDialog(
            title = "Product Name",
            text = "It disappears from the list, and history.",
            onConfirm = {},
            onDismissRequest = {},
        )
    }
}
