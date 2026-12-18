package io.github.mef45.aisling.feature.stores

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.result.ResultEffect
import io.github.mef45.aisling.R
import io.github.mef45.aisling.model.DeletedStoreMeta
import io.github.mef45.aisling.model.StoreSummary
import io.github.mef45.aisling.ui.components.AppListItem
import io.github.mef45.aisling.ui.components.AppTextField
import io.github.mef45.aisling.ui.components.AppTopBar
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.components.ColorSwatch
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.preview.PreviewData
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.tabular
import io.github.mef45.aisling.ui.theme.toColor
import kotlinx.coroutines.launch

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
        onBack = onBack,
        onAddStore = { viewModel.createStore(onAdded = onOpenStore) },
        onOpenStore = onOpenStore,
        onRestoreStore = viewModel::restoreStore,
        onPurgeStore = viewModel::purgeStore,
    )
}

@Composable
fun StoresScreen(
    state: StoresUiState,
    storeNameState: TextFieldState,
    onBack: () -> Unit,
    onAddStore: () -> Unit,
    onOpenStore: (storeId: String) -> Unit,
    onRestoreStore: (id: String) -> Unit,
    onPurgeStore: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackBarHostState = remember { SnackbarHostState() }

    val resources = LocalResources.current

    val scope = rememberCoroutineScope()

    state.stores.forEach {
        Log.d("LocalEventBus", it.store.id)
    }

    ResultEffect<DeletedStoreMeta>(resultKey = "deleted_store_meta") { meta ->
        scope.launch {
            val result = snackBarHostState.showSnackbar(
                message = resources.getString(
                    R.string.item_deleted_message,
                    meta.name,
                ),
                actionLabel = resources.getString(R.string.undo),
                duration = SnackbarDuration.Short,
            )

            when (result) {
                SnackbarResult.Dismissed -> onPurgeStore(meta.id)
                SnackbarResult.ActionPerformed -> onRestoreStore(meta.id)
            }
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.stores), onBack = onBack) },
        bottomBar = { BottomBar(storeNameState = storeNameState, onAddStore = onAddStore) },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        modifier = modifier.fillMaxSize(),
    ) { padding ->
        when {
            state.isLoading -> Box(modifier = Modifier.padding(padding))

            state.isEmpty -> EmptyState(
                iconRes = R.drawable.store,
                messageRes = R.string.empty_stores,
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding),
            )

            else -> StoresContent(
                storeSummaries = state.stores,
                contentPadding = padding,
                onOpenStore = onOpenStore,
            )
        }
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
    storeSummaries: List<StoreSummary>,
    onOpenStore: (storeId: String) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    LazyColumn(
        contentPadding = contentPadding,
        modifier = modifier.fillMaxSize(),
    ) {
        items(key = { it.store.id }, items = storeSummaries) { storeSummary ->
            AppListItem(
                leadingContent = {
                    Icon(
                        painter = painterResource(R.drawable.drag_indicator),
                        contentDescription = stringResource(R.string.store_drag_to_reorder, storeSummary.store.name),
                    )
                },
                content = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium)),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_small)),
                    ) {
                        ColorSwatch(color = storeSummary.store.color.toColor())

                        Column {
                            Text(
                                text = storeSummary.store.name,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyLarge,
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = pluralStringResource(
                                        R.plurals.aisles_count,
                                        storeSummary.aisleCount,
                                        storeSummary.aisleCount,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                )

                                Text(
                                    text = "•",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                )

                                Text(
                                    text = pluralStringResource(
                                        R.plurals.items_count,
                                        storeSummary.productCount,
                                        storeSummary.productCount,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall.tabular(),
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
                onClick = { onOpenStore(storeSummary.store.id) },
            )

            HorizontalDivider()
        }
    }
}

private class StoresScreenParameterProvider : PreviewParameterProvider<StoresUiState> {
    private val stores = PreviewData.stores

    override val values: Sequence<StoresUiState> = sequenceOf(
        StoresUiState(isLoading = true),
        StoresUiState(isLoading = false, stores = emptyList()),
        StoresUiState(
            isLoading = false,
            stores = listOf(
                StoreSummary(
                    store = stores[0],
                    aisleCount = 12,
                    productCount = 48,
                ),
                StoreSummary(
                    store = stores[1],
                    aisleCount = 0,
                    productCount = 24,
                ),
                StoreSummary(
                    store = stores[2],
                    aisleCount = 1,
                    productCount = 0,
                ),
            ),
        ),
    )

    override fun getDisplayName(index: Int): String? = listOf("Loading", "Empty", "Content").getOrNull(index)?.let {
        "${index + 1}: $it"
    }
}

@Preview
@Composable
fun StoresScreenPreview(@PreviewParameter(StoresScreenParameterProvider::class) state: StoresUiState) {
    AislingTheme {
        StoresScreen(
            state = state,
            storeNameState = TextFieldState(),
            onBack = {},
            onOpenStore = {},
            onAddStore = {},
            onRestoreStore = {},
            onPurgeStore = {},
        )
    }
}
