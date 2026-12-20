package io.github.mef45.aisling.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mef45.aisling.R
import io.github.mef45.aisling.model.Totals
import io.github.mef45.aisling.ui.components.AppListItem
import io.github.mef45.aisling.ui.components.AppTopBar
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.tabular

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(state = state, onBack = onBack)
}

@Composable
private fun SettingsScreen(
    state: SettingsUiState,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = { AppTopBar(title = "Settings", onBack = onBack) },
        bottomBar = {},
    ) { padding ->
        when (state) {
            SettingsUiState.Loading -> Box(modifier = Modifier.padding(padding))

            is SettingsUiState.Success -> {
                LazyColumn(contentPadding = padding) {
                    item {
                        SettingsContent(state = state)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsContent(state: SettingsUiState.Success) {
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_small)),
    ) {
        Section(
            header = "Backup and data",
            subheader = pluralStringResource(
                R.plurals.items_count,
                state.totals.productCount,
                state.totals.productCount,
            ) + " · " + pluralStringResource(
                R.plurals.stores_count,
                state.totals.storeCount,
                state.totals.storeCount,
            ),
        ) {
            AppListItem(
                content = {
                    Text(text = "Import backup")
                },
                onClick = {},
            )
            AppListItem(
                content = {
                    Text(text = "Export backup")
                },
                onClick = {},
            )
        }

        Section(header = "Auto backups") {
            AppListItem(
                content = {
                    Column {
                        Text(text = "Backup folder")
                        Text(
                            text = "path/to/folder",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                },
                onClick = {},
            )

            AppListItem(
                content = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(text = "Periodic backups")
                            Text(
                                text = "Last backup: Wed 16 Dec, 14:32",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }

                        Switch(checked = false, onCheckedChange = {})
                    }
                },
                onClick = {},
            )

            AppListItem(
                content = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = "Backup every", modifier = Modifier.weight(1f))
                        Text(
                            text = "7 days",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                        )
                    }
                },
                onClick = {},
            )

            AppListItem(
                content = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = "Backups to keep", modifier = Modifier.weight(1f))
                        Text(
                            text = "5",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium.tabular(),
                        )
                    }
                },
                onClick = {},
            )
        }

        Section(header = "About") {
            AppListItem(
                content = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = "Source code", modifier = Modifier.weight(1f))
                        Icon(painterResource(R.drawable.chevron_right), contentDescription = null)
                    }
                },
                onClick = {},
            )
        }
    }
}

@Composable
private fun Section(
    header: String,
    modifier: Modifier = Modifier,
    subheader: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_medium)),
        ) {
            Text(
                text = header,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium,
            )

            if (subheader != null) {
                Text(
                    text = subheader,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                )
            }
        }

        content()
    }
}

@Preview
@Composable
private fun SettingsScreenPreview() {
    AislingTheme {
        SettingsScreen(
            state = SettingsUiState.Success(totals = Totals(storeCount = 10, productCount = 72)),
            onBack = {},
        )
    }
}
