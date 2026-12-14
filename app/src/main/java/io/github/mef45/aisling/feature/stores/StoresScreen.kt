package io.github.mef45.aisling.feature.stores

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mef45.aisling.R
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.StoreSummary
import io.github.mef45.aisling.ui.components.AppListItem
import io.github.mef45.aisling.ui.components.AppTextField
import io.github.mef45.aisling.ui.components.AppTopBar
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.toColor

@Composable
fun StoresRoute(
    onOpenStore: (storeId: String) -> Unit,
    onBack: () -> Unit,
    viewModel: StoresViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    StoresScreen(
        state = state,
        storeNameState = viewModel.storeNameState,
        onAddStore = { viewModel.createStore(onAdded = onOpenStore) },
        onOpenStore = onOpenStore,
        onBack = onBack,
    )
}

@Composable
fun StoresScreen(
    state: StoresUiState,
    storeNameState: TextFieldState,
    onOpenStore: (storeId: String) -> Unit,
    onAddStore: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.stores), onBack = onBack) },
        bottomBar = { BottomBar(storeNameState = storeNameState, onAddStore = onAddStore) },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        StoresContent(
            state = state,
            contentPadding = padding,
            onOpenStore = onOpenStore,
        )
    }
}

@Composable
private fun BottomBar(
    storeNameState: TextFieldState,
    onAddStore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BottomActionBar(modifier = modifier) {
        AppTextField(
            placeholder = stringResource(R.string.new_store),
            state = storeNameState,
            modifier = Modifier.weight(1f),
        )

        FilledIconButton(
            enabled = storeNameState.text.isNotEmpty(),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.size(dimensionResource(R.dimen.control_size)),
            onClick = onAddStore,
        ) {
            Icon(
                painter = painterResource(R.drawable.add),
                contentDescription = stringResource(R.string.add_item),
            )
        }

    }
}

@Composable
private fun StoresContent(
    state: StoresUiState,
    onOpenStore: (storeId: String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    if (state.isLoading) return

    if (state.isEmpty) {
        EmptyState(
            iconRes = R.drawable.store,
            messageRes = R.string.no_stores_yet,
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
        items(key = { it.store.id }, items = state.stores) { storeSummary ->
            AppListItem(
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.drag_indicator),
                        contentDescription = stringResource(R.string.drag_to_reorder),
                    )
                },
                content = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_small))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(
                                    color = storeSummary.store.color.toColor(),
                                    shape = RoundedCornerShape(2.dp),
                                ),
                        )

                        Column {
                            Text(
                                text = storeSummary.store.name,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyLarge,
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = pluralStringResource(
                                        R.plurals.aisles_count,
                                        storeSummary.aisleCount,
                                        storeSummary.aisleCount,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )

                                Text(
                                    text = "•",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )

                                Text(
                                    text = pluralStringResource(
                                        R.plurals.items_count,
                                        storeSummary.productCount,
                                        storeSummary.productCount,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                },
                trailingContent = {
                    Icon(
                        painter = painterResource(R.drawable.chevron_right),
                        contentDescription = null,
                    )
                },
                onClick = { onOpenStore(storeSummary.store.id) }
            )

            HorizontalDivider()
        }
    }
}

private class StoresScreenParameterProvider : PreviewParameterProvider<StoresUiState> {
    override val values: Sequence<StoresUiState> = sequenceOf(
        StoresUiState(isLoading = true),
        StoresUiState(isLoading = false, stores = emptyList()),
        StoresUiState(
            isLoading = false,
            stores = listOf(
                StoreSummary(
                    Store(id = "1", name = "Store 1", color = StoreColor.GREEN, pos = 0),
                    aisleCount = 12,
                    productCount = 48,
                ),
                StoreSummary(
                    Store(id = "2", name = "Store 2", color = StoreColor.ORANGE, pos = 1),
                    aisleCount = 0,
                    productCount = 24,
                ),
                StoreSummary(
                    Store(id = "3", name = "Store 3", color = StoreColor.BLUE, pos = 2),
                    aisleCount = 1,
                    productCount = 0,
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
fun StoresScreenPreview(
    @PreviewParameter(StoresScreenParameterProvider::class) state: StoresUiState,
) {
    AislingTheme {
        StoresScreen(
            state = state,
            storeNameState = TextFieldState(),
            onAddStore = {},
            onOpenStore = {},
            onBack = {}
        )
    }
}
