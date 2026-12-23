package io.github.mef45.aisling.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.dp
import io.github.mef45.aisling.R

@Composable
fun LabeledSection(
    title: String,
    modifier: Modifier = Modifier,
    headerPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
    ) {
        MutedLabel(
            text = title.uppercase(),
            tabular = true,
            modifier = Modifier.padding(headerPadding),
        )

        content()
    }
}
