package io.github.mef45.aisling.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.mef45.aisling.ui.theme.tabular

@Composable
fun MutedLabel(
    text: String,
    modifier: Modifier = Modifier,
    tabular: Boolean = false,
) {
    val style = MaterialTheme.typography.labelMedium
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = tabular.let { if (it) style.tabular() else style },
        modifier = modifier,
    )
}
