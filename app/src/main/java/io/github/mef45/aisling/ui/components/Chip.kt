package io.github.mef45.aisling.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.mef45.aisling.R
import io.github.mef45.aisling.ui.preview.PreviewContainer

@Composable
fun Chip(
    selected: Boolean,
    leadingIcon: @Composable (() -> Unit)? = null,
    label: String,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        FilterChip(
            selected = selected,
            leadingIcon = leadingIcon,
            label = {
                Text(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.widthIn(0.dp, 128.dp),
                )
            },
            trailingIcon = trailingIcon,
            colors = FilterChipDefaults.filterChipColors(
                iconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimary,
            ),
            onClick = onClick,
        )
    }
}

@Preview
@Composable
fun ChipPreview() {
    PreviewContainer {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xsmall)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xsmall)),
            modifier = Modifier.padding(dimensionResource(R.dimen.spacing_small)),
        ) {
            Chip(selected = false, label = "Chip 1", onClick = {})

            Chip(selected = true, label = "Chip 2", onClick = {})

            Chip(
                selected = false,
                leadingIcon = { Icon(painter = painterResource(R.drawable.store), contentDescription = null) },
                label = "Chip 3",
                onClick = {},
            )

            Chip(
                selected = true,
                leadingIcon = { Icon(painter = painterResource(R.drawable.store), contentDescription = null) },
                label = "Chip 4",
                onClick = {},
            )

            Chip(
                selected = false,
                label = "Chip 5",
                trailingIcon = { Icon(painter = painterResource(R.drawable.store), contentDescription = null) },
                onClick = {},
            )

            Chip(
                selected = true,
                label = "Chip 6",
                trailingIcon = { Icon(painter = painterResource(R.drawable.store), contentDescription = null) },
                onClick = {},
            )
        }
    }
}
