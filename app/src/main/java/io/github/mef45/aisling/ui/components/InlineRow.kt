package io.github.mef45.aisling.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.Dp
import io.github.mef45.aisling.R

@Composable
fun InlineRow(
    modifier: Modifier = Modifier,
    gap: Dp = dimensionResource(R.dimen.spacing_small),
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        content = content,
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    )
}
