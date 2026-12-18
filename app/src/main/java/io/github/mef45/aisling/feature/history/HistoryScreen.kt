package io.github.mef45.aisling.feature.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mef45.aisling.R
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.ProductTree
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.buildProductTree
import io.github.mef45.aisling.ui.components.AppListItem
import io.github.mef45.aisling.ui.components.AppTopBar
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.components.ColorSwatch
import io.github.mef45.aisling.ui.components.ConfirmDialog
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.preview.PreviewData
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.tabular
import io.github.mef45.aisling.ui.theme.toColor
import kotlinx.coroutines.launch

@Composable
fun HistoryRoute(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryScreen(
        state = state,
        onCheckedChange = viewModel::onCheckedChange,
        onBack = onBack,
        onSelectAll = viewModel::selectAll,
        onDeleteSelected = viewModel::deleteSelected,
        onRestoreSelected = viewModel::restoreSelected,
        onPurgeDeleted = viewModel::purgeDeleted,
        onRestoreDeleted = viewModel::restoreDeleted,
    )
}

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onCheckedChange: (id: String) -> Unit,
    onBack: () -> Unit,
    onSelectAll: () -> Unit,
    onDeleteSelected: () -> Set<String>?,
    onRestoreSelected: () -> Unit,
    onPurgeDeleted: (ids: Set<String>) -> Unit,
    onRestoreDeleted: (ids: Set<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val resources = LocalResources.current

    val scope = rememberCoroutineScope()

    val snackBarHostState = remember { SnackbarHostState() }

    var showConfirmDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = { AppTopBar(title = stringResource(R.string.from_history), onBack = onBack) },
        bottomBar = {
            BottomBar(
                enabled = state.selected.isNotEmpty(),
                onSelectAll = onSelectAll,
                onDeleteSelected = { showConfirmDialog = true },
                onRestoreSelected = onRestoreSelected,
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) },
        modifier = modifier,
    ) { padding ->
        when {
            state.isLoading -> Box(modifier = Modifier.padding(padding))

            state.isEmpty -> EmptyState(
                iconRes = R.drawable.history,
                messageRes = R.string.empty_history,
                modifier = modifier
                    .fillMaxSize()
                    .padding(padding),
            )

            else -> HistoryContent(
                tree = state.tree,
                selected = state.selected,
                contentPadding = padding,
                onCheckedChange = onCheckedChange,
            )
        }
    }

    if (showConfirmDialog) {
        ConfirmDialog(
            title = stringResource(R.string.history_item_delete_confirmation_title),
            text = stringResource(R.string.history_item_delete_confirmation_desc),
            onConfirm = {
                showConfirmDialog = false

                onDeleteSelected()?.let { ids ->
                    scope.launch {
                        val result = snackBarHostState.showSnackbar(
                            message = resources.getString(R.string.history_item_deleted_message),
                            actionLabel = resources.getString(R.string.undo),
                            duration = SnackbarDuration.Short,
                        )

                        when (result) {
                            SnackbarResult.Dismissed -> onPurgeDeleted(ids)
                            SnackbarResult.ActionPerformed -> onRestoreDeleted(ids)
                        }
                    }
                }
            },
            onDismissRequest = { showConfirmDialog = false },
        )
    }
}

@Composable
private fun BottomBar(
    enabled: Boolean,
    onSelectAll: () -> Unit,
    onDeleteSelected: () -> Unit,
    onRestoreSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BottomActionBar(modifier = modifier) {
        OutlinedButton(
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.small,
            onClick = onSelectAll,
        ) {
            Text(
                text = stringResource(R.string.history_select_all),
                style = MaterialTheme.typography.labelLarge,
            )
        }

        OutlinedIconButton(
            enabled = enabled,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = MaterialTheme.shapes.small,
            onClick = onDeleteSelected,
        ) {
            Icon(
                painter = painterResource(R.drawable.delete),
                contentDescription = stringResource(R.string.delete_selected_from_history),
            )
        }

        Button(
            enabled = enabled,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.weight(1f),
            onClick = onRestoreSelected,
        ) {
            Text(
                text = stringResource(R.string.history_restore_items),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun HistoryContent(
    tree: ProductTree,
    selected: Set<String>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
    onCheckedChange: (id: String) -> Unit,
) {
    LazyColumn(
        contentPadding = contentPadding,
        modifier = modifier.fillMaxSize(),
    ) {
        if (tree.unassigned.isNotEmpty()) {
            val storeId = "store:unassigned"

            item(key = storeId, contentType = "store-header") {
                AppListItem(
                    leadingContent = {
                        ColorSwatch(color = StoreColor.YELLOW.toColor())
                    },
                    content = {
                        Text(
                            text = stringResource(R.string.no_store_header),
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    },
                    trailingContent = {
                        Text(text = tree.unassigned.size.toString())
                    },
                )
            }

            items(key = { it.id }, items = tree.unassigned, contentType = { "product" }) { product ->
                AppListItem(
                    leadingContent = {
                        Checkbox(
                            checked = selected.contains(product.id),
                            onCheckedChange = null,
                        )
                    },
                    content = {
                        Text(
                            text = product.name,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                        )
                    },
                    onClick = { onCheckedChange(product.id) },
                )
            }
        }

        for (storeNode in tree.stores) {
            val (store, aisles, unassigned) = storeNode

            item {
                AppListItem(
                    leadingContent = {
                        ColorSwatch(color = store.color.toColor())
                    },
                    content = {
                        Text(
                            text = store.name,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    },
                    trailingContent = {
                        Text(
                            text = storeNode.total.toString(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelMedium.tabular(),
                        )
                    },
                )
            }

            for (aisleNode in aisles) {
                val (aisle, products) = aisleNode

                item {
                    AppListItem(
                        content = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_small)),
                            ) {
                                Text(
                                    text = if (aisle.pos == -1) "···" else aisle.pos.toString().padStart(2, '0'),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                )

                                Text(
                                    text = aisle.name.uppercase(),
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        },
                        trailingContent = {
                            Text(
                                text = aisleNode.total.toString(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium.tabular(),
                            )
                        },
                    )
                }

                items(
                    key = { it.id },
                    contentType = { "product" },
                    items = products,
                ) { product ->
                    AppListItem(
                        leadingContent = {
                            Checkbox(
                                checked = selected.contains(product.id),
                                onCheckedChange = null,
                            )
                        },
                        content = {
                            Text(
                                text = product.name,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                            )
                        },
                        onClick = { onCheckedChange(product.id) },
                    )
                }
            }

            if (unassigned.isNotEmpty()) {
                val aisleId = "${store.id}:aisle:unassigned"

                item(key = aisleId, contentType = "aisle-header") {
                    AppListItem(
                        content = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_small)),
                            ) {
                                Text(
                                    text = "···",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                )

                                Text(
                                    text = stringResource(R.string.no_aisle_header).uppercase(),
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        },
                        trailingContent = {
                            Text(
                                text = unassigned.size.toString(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium.tabular(),
                            )
                        },
                    )
                }

                items(
                    key = { it.id },
                    items = unassigned,
                    contentType = { "product" },
                ) { product ->
                    AppListItem(
                        leadingContent = {
                            Checkbox(
                                checked = selected.contains(product.id),
                                onCheckedChange = null,
                            )
                        },
                        content = {
                            Text(
                                text = product.name,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                            )
                        },
                        onClick = { onCheckedChange(product.id) },
                    )
                }
            }
        }
    }
}

private class HistoryParameterProvider : PreviewParameterProvider<HistoryUiState> {
    val tree = buildProductTree(
        stores = PreviewData.stores,
        aisles = PreviewData.aisles,
        products = PreviewData.products.map { it.copy(status = ProductStatus.ARCHIVED) },
    )

    override val values: Sequence<HistoryUiState> = sequenceOf(
        HistoryUiState(isLoading = true),
        HistoryUiState(isLoading = false, tree = ProductTree(emptyList(), emptyList())),
        HistoryUiState(isLoading = false, tree = tree),
    )

    override fun getDisplayName(index: Int): String? = listOf("Loading", "Empty", "Content")
        .getOrNull(index)
        ?.let { "${index + 1}: $it" }
}

@Preview
@Composable
private fun HistoryScreenPreview(@PreviewParameter(HistoryParameterProvider::class) state: HistoryUiState) {
    AislingTheme {
        HistoryScreen(
            state = state,
            onCheckedChange = {},
            onBack = {},
            onSelectAll = {},
            onDeleteSelected = { null },
            onRestoreSelected = {},
            onPurgeDeleted = {},
            onRestoreDeleted = {},
        )
    }
}
