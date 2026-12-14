package io.github.mef45.aisling.feature.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mef45.aisling.R
import io.github.mef45.aisling.model.ProductTree
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.StoreNode
import io.github.mef45.aisling.ui.components.AppTopBar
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
        topBar = { AppTopBar(title = stringResource(R.string.from_history), onBack = onBack) },
        bottomBar = { BottomBar() },
        modifier = modifier,
    ) { padding ->
        HistoryContent(
            state = state,
            contentPadding = padding,
        )
    }
}

@Composable
private fun BottomBar(modifier: Modifier = Modifier) {
    BottomActionBar(modifier = modifier) {
        OutlinedButton(
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.heightIn(dimensionResource(R.dimen.control_size)),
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
            modifier = Modifier.size(dimensionResource(R.dimen.control_size)),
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
                .heightIn(dimensionResource(R.dimen.control_size)),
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
    if (state.isLoading) return

    if (state.isEmpty) {
        EmptyState(
            iconRes = R.drawable.history,
            messageRes = R.string.empty_history,
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding),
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

private class HistoryParameterProvider : PreviewParameterProvider<HistoryUiState> {
    override val values: Sequence<HistoryUiState> = sequenceOf(
        HistoryUiState(isLoading = true),
        HistoryUiState(isLoading = false, tree = ProductTree(emptyList(), emptyList())),
        HistoryUiState(
            isLoading = false,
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
                    ),
                ),
            ),
        ),
    )

    override fun getDisplayName(index: Int): String? {
        return listOf("Loading", "Empty", "Content").getOrNull(index)?.let { "${index + 1}: $it" }
    }
}

@Preview
@Composable
private fun HistoryScreenPreview(
    @PreviewParameter(HistoryParameterProvider::class) state: HistoryUiState,
) {
    AislingTheme {
        HistoryScreen(
            state = state,
            onBack = {},
        )
    }
}
