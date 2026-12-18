package io.github.mef45.aisling.ui.components

import android.graphics.pdf.models.ListItem
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.mef45.aisling.R
import io.github.mef45.aisling.ui.preview.PreviewContainer

@Composable
fun AppListItem(
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    ListItem(leadingContent = leadingContent, content = content, trailingContent = trailingContent, modifier = modifier)
}

@Composable
fun AppListItem(
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    ListItem(
        leadingContent = leadingContent,
        content = content,
        trailingContent = trailingContent,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        shapes = ListItemDefaults.shapes(
            shape = RectangleShape,
            pressedShape = RectangleShape,
            focusedShape = RectangleShape,
            hoveredShape = RectangleShape,
            draggedShape = RectangleShape,
            selectedShape = RectangleShape,
        ),
        modifier = modifier,
        onClick = onClick,
    )
}

@Preview
@Composable
private fun AppListItemPreview() {
    PreviewContainer {
        Column {
            AppListItem(
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.drag_indicator),
                        contentDescription = null,
                    )
                },
                content = { Text(text = "List Item") },
            )

            AppListItem(content = { Text(text = "List Item") }, onClick = {})

            AppListItem(
                content = { Text(text = "List Item") },
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.close),
                        contentDescription = null,
                    )
                },
                onClick = {},
            )
        }
    }
}
