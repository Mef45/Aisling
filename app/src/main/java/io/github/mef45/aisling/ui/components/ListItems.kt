package io.github.mef45.aisling.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.mef45.aisling.R
import io.github.mef45.aisling.ui.theme.tabular

@Composable
fun StoreHeader(
    color: Color,
    name: String,
    progress: String,
    modifier: Modifier = Modifier,
) {
    SectionHeader(
        progress = progress,
        leadingContent = { ColorSwatch(color = color) },
        content = {
            Text(
                text = name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        modifier = modifier,
    )
}

@Composable
fun StoreHeader(
    color: Color,
    name: String,
    progress: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionHeader(
        progress = progress,
        expanded = expanded,
        leadingContent = { ColorSwatch(color = color) },
        content = {
            Text(
                text = name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium,
            )
        },
        modifier = modifier,
        onClick = onClick,
    )
}

@Composable
fun AisleHeader(
    position: String,
    name: String,
    progress: String,
    modifier: Modifier = Modifier,
) {
    SectionHeader(
        progress = progress,
        leadingContent = { MutedLabel(text = position, tabular = true) },
        content = { MutedLabel(text = name) },
        modifier = modifier,
    )
}

@Composable
fun AisleHeader(
    position: String,
    name: String,
    progress: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionHeader(
        progress = progress,
        expanded = expanded,
        leadingContent = { MutedLabel(text = position, tabular = true) },
        content = { MutedLabel(text = name) },
        modifier = modifier,
        onClick = onClick,
    )
}

@Composable
fun CartHeader(
    name: String,
    progress: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SectionHeader(
        progress = progress,
        expanded = expanded,
        leadingContent = {
            Icon(
                painter = painterResource(R.drawable.shopping_cart),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        },
        content = { MutedLabel(text = name) },
        modifier = modifier,
        onClick = onClick,
    )
}

@Composable
fun ProductRow(
    name: String,
    qty: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCheckbox: Boolean = false,
    checked: Boolean = false,
    strikethrough: Boolean = false,
) {
    val checkbox = @Composable { Checkbox(checked = checked, onCheckedChange = null) }

    AppListItem(
        leadingContent = checkbox.takeIf { showCheckbox },
        content = {
            Text(
                text = name,
                overflow = TextOverflow.Ellipsis,
                textDecoration = TextDecoration.LineThrough.takeIf { strikethrough },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
            )
        },
        trailingContent = {
            Text(
                text = qty,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium.tabular(),
            )
        },
        modifier = modifier,
        onClick = onClick,
    )
}

@Composable
private fun SectionHeader(
    progress: String,
    modifier: Modifier = Modifier,
    leadingContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    AppListItem(
        leadingContent = leadingContent,
        content = content,
        trailingContent = { MutedLabel(text = progress, tabular = true) },
        modifier = modifier,
    )
}

@Composable
private fun SectionHeader(
    progress: String,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    AppListItem(
        leadingContent = leadingContent,
        content = content,
        trailingContent = {
            InlineRow {
                MutedLabel(text = progress, tabular = true)
                ExpandChevron(expanded = expanded)
            }
        },
        modifier = modifier,
        onClick = onClick,
    )
}
