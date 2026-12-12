package io.github.mef45.aisling.feature.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mef45.aisling.R
import io.github.mef45.aisling.model.ProductTree
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.StoreNode
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.theme.AislingTheme

@Composable
fun HistoryRoute(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryScreen(state = state, onBack = onBack)
}

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { TopBar(onBack) },
        bottomBar = { BottomBar() },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        HistoryContent(
            state = state,
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun TopBar(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        TopAppBar(
            title = { Text("From history", style = MaterialTheme.typography.titleLarge) },
            navigationIcon = {
                IconButton(shape = MaterialTheme.shapes.small, onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.arrow_back),
                        contentDescription = "Back"
                    )
                }
            })

        HorizontalDivider()
    }
}

@Composable
private fun BottomBar(modifier: Modifier = Modifier) {
    BottomActionBar(modifier = modifier) {
        OutlinedButton(
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.heightIn(dimensionResource(R.dimen.control_height)),
            onClick = {},
        ) {
            Text(
                text = stringResource(R.string.history_all),
                style = MaterialTheme.typography.labelLarge,
            )
        }

        OutlinedIconButton(
            enabled = false,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(dimensionResource(R.dimen.control_height)),
            onClick = {},
        ) {
            Icon(
                painter = painterResource(R.drawable.delete),
                contentDescription = stringResource(R.string.remove_selected_from_history),
            )
        }

        Button(
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .weight(1f)
                .heightIn(dimensionResource(R.dimen.control_height)),
            onClick = {},
        ) {
            Text(
                text = stringResource(R.string.history_pick_items),
                style = MaterialTheme.typography.labelLarge,
            )
        }

    }
}

@Composable
private fun HistoryContent(
    state: HistoryUiState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    if (state.tree.stores.isEmpty() && state.tree.unassigned.isEmpty()) {
        EmptyState(
            iconRes = R.drawable.history,
            messageRes = R.string.empty_history,
            modifier = modifier.fillMaxSize(),
        )

        return
    }

    LazyColumn(
        contentPadding = contentPadding,
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Text(text = "history")
        }
    }
}

@Preview
@Composable
private fun HistoryPreview() {
    AislingTheme {
        Surface {
            HistoryContent(
                state = HistoryUiState(
                    tree = ProductTree(
                        unassigned = emptyList(),
                        stores = listOf(
                            StoreNode(
                                Store(
                                    id = "123",
                                    name = "Test",
                                    color = StoreColor.RED,
                                    pos = 0
                                ),
                                aisles = emptyList(),
                                unassigned = emptyList(),
                            )
                        ),
                    )
                )
            )
        }
    }
}

@Preview
@Composable
private fun HistoryEmptyPreview() {
    AislingTheme {
        Surface {
            HistoryContent(
                state = HistoryUiState(
                    tree = ProductTree(
                        stores = emptyList(),
                        unassigned = emptyList(),
                    ),
                )
            )
        }
    }
}

@Preview
@Composable
private fun TopBarPreview() {
    AislingTheme {
        Surface {
            TopBar(onBack = {})
        }
    }
}

@Preview
@Composable
private fun BottomBarPreview() {
    AislingTheme {
        Surface {
            BottomBar()
        }
    }
}
