package io.github.mef45.aisling.feature.shoppinglist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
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
import io.github.mef45.aisling.R
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListBottomBar
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListMoreSheet
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListTopBar
import io.github.mef45.aisling.feature.shoppinglist.editor.ProductEditorSheet
import io.github.mef45.aisling.feature.shoppinglist.editor.ProductEditorViewModel
import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.ListMode
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.ProductTree
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.buildProductTree
import io.github.mef45.aisling.ui.components.AppListItem
import io.github.mef45.aisling.ui.components.ColorSwatch
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.preview.PreviewData
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.tabular
import io.github.mef45.aisling.ui.theme.toColor
import kotlinx.coroutines.launch

@Composable
fun ShoppingListRoute(
    onOpenHistory: () -> Unit,
    onOpenStores: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: ShoppingListViewModel = hiltViewModel(),
    editorViewModel: ProductEditorViewModel = hiltViewModel(),
) {
    val resources = LocalResources.current

    val scope = rememberCoroutineScope()

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val editorState by editorViewModel.uiState.collectAsStateWithLifecycle()

    val snackBarHostState = remember { SnackbarHostState() }

    var moreSheetOpen by rememberSaveable { mutableStateOf(false) }

    ShoppingListScreen(
        state = state,
        snackBarHostState = snackBarHostState,
        productNameState = viewModel.productNameState,
        onModeChange = viewModel::setListMode,
        onShowMore = { moreSheetOpen = true },
        onShowHistory = onOpenHistory,
        onAddProduct = viewModel::createProduct,
        onProductClick = editorViewModel::open,
        onStoreCollapsedChange = viewModel::setStoreCollapsed,
        onAisleCollapsedChange = viewModel::setAisleCollapsed,
    )

    if (moreSheetOpen) {
        ShoppingListMoreSheet(
            onOpenStores = {
                moreSheetOpen = false
                onOpenStores()
            },
            onOpenHistory = {
                moreSheetOpen = false
                onOpenHistory()
            },
            onOpenSettings = {
                moreSheetOpen = false
                onOpenSettings()
            },
            onDismissRequest = { moreSheetOpen = false },
        )
    }

    editorState?.let { state ->
        ProductEditorSheet(
            state = state,
            onSave = editorViewModel::save,
            onDelete = { id ->
                editorViewModel.delete(id)

                scope.launch {
                    val result = snackBarHostState.showSnackbar(
                        message = resources.getString(
                            R.string.item_deleted_message,
                            state.product.name.text.toString(),
                        ),
                        actionLabel = resources.getString(R.string.undo),
                        duration = SnackbarDuration.Short,
                    )

                    when (result) {
                        SnackbarResult.Dismissed -> editorViewModel.purge(id)
                        SnackbarResult.ActionPerformed -> editorViewModel.restore(id)
                    }
                }
            },
            onArchive = { id -> editorViewModel.archive(id) },
            onDismissRequest = editorViewModel::close,
        )
    }
}

@Composable
private fun ShoppingListScreen(
    state: ShoppingListUiState,
    snackBarHostState: SnackbarHostState,
    productNameState: TextFieldState,
    onModeChange: (mode: ListMode) -> Unit,
    onShowMore: () -> Unit,
    onShowHistory: () -> Unit,
    onAddProduct: () -> Unit,
    onProductClick: (product: Product) -> Unit,
    onStoreCollapsedChange: (storeId: String, collapsed: Boolean) -> Unit,
    onAisleCollapsedChange: (aisleId: String, collapsed: Boolean) -> Unit,
) {
    Scaffold(
        topBar = {
            ShoppingListTopBar(
                mode = state.mode,
                modeSwitchEnabled = !state.tree.isEmpty,
                onModeChange = { onModeChange(it) },
                onShowMore = onShowMore,
            )
        },
        bottomBar = {
            ShoppingListBottomBar(
                productNameState = productNameState,
                onShowHistory = onShowHistory,
                onAddProduct = onAddProduct,
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState)
        },
    ) { padding ->
        when {
            state.isLoading -> Box(modifier = Modifier.padding(padding))

            state.isEmpty -> EmptyState(
                iconRes = R.drawable.list,
                messageRes = R.string.empty_list,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )

            else -> ShoppingListContent(
                tree = state.tree,
                collapsedStoreIds = state.collapsedStoreIds,
                collapsedAisleIds = state.collapsedAisleIds,
                onStoreCollapsedChange = onStoreCollapsedChange,
                onAisleCollapsedChange = onAisleCollapsedChange,
                onProductClick = onProductClick,
                contentPadding = padding,
            )
        }
    }
}

@Composable
private fun ShoppingListContent(
    tree: ProductTree,
    collapsedStoreIds: Set<String>,
    collapsedAisleIds: Set<String>,
    onStoreCollapsedChange: (storeId: String, collapsed: Boolean) -> Unit,
    onAisleCollapsedChange: (aisleId: String, collapsed: Boolean) -> Unit,
    onProductClick: (product: Product) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    fun isStoreExpanded(id: String) = id !in collapsedStoreIds

    fun isAisleExpanded(id: String) = id !in collapsedAisleIds

    LazyColumn(
        contentPadding = contentPadding,
        modifier = modifier.fillMaxSize(),
    ) {
        if (tree.unassigned.isNotEmpty()) {
            val storeId = "store:unassigned"
            val storeExpanded = isStoreExpanded(storeId)

            item(key = storeId, contentType = "store-header") {
                StoreHeader(
                    store = Store(
                        id = storeId,
                        name = stringResource(R.string.no_store_header),
                        color = StoreColor.YELLOW,
                        pos = -1,
                        deletedAt = null,
                    ),
                    left = tree.unassigned.count { it.status == ProductStatus.ACTIVE },
                    total = tree.unassigned.size,
                    expanded = storeExpanded,
                    onClick = { onStoreCollapsedChange(storeId, storeExpanded) },
                )
            }

            if (storeExpanded) {
                items(
                    key = { it.id },
                    contentType = { "product" },
                    items = tree.unassigned,
                ) { product ->
                    ProductRow(product, onClick = onProductClick)
                }
            }
        }

        for (storeNode in tree.stores) {
            val (store, aisles, unassigned) = storeNode

            val storeExpanded = isStoreExpanded(store.id)

            item(key = store.id, contentType = "store-header") {
                StoreHeader(
                    store = store,
                    left = storeNode.left,
                    total = storeNode.total,
                    expanded = storeExpanded,
                    onClick = { onStoreCollapsedChange(store.id, storeExpanded) },
                )
            }

            if (!storeExpanded) continue

            for (aisleNode in aisles) {
                val (aisle, products) = aisleNode

                val aisleExpanded = isAisleExpanded(aisle.id)

                item(key = aisle.id, contentType = "aisle-header") {
                    AisleHeader(
                        aisle = aisleNode.aisle,
                        left = aisleNode.left,
                        total = aisleNode.total,
                        expanded = aisleExpanded,
                        onClick = { onAisleCollapsedChange(aisle.id, aisleExpanded) },
                    )
                }

                if (aisleExpanded) {
                    items(
                        key = { it.id },
                        contentType = { "product" },
                        items = products,
                    ) { product ->
                        ProductRow(product = product, onClick = onProductClick)
                    }
                }
            }

            if (unassigned.isNotEmpty()) {
                val aisleId = "${store.id}:aisle:unassigned"

                val aisleExpanded = isAisleExpanded(aisleId)

                item(key = aisleId, contentType = "aisle-header") {
                    AisleHeader(
                        aisle = Aisle(
                            id = aisleId,
                            storeId = store.id,
                            name = stringResource(R.string.no_aisle_header),
                            pos = -1,
                            deletedAt = null,
                        ),
                        left = unassigned.count { it.status == ProductStatus.ACTIVE },
                        total = unassigned.size,
                        expanded = aisleExpanded,
                        onClick = { onAisleCollapsedChange(aisleId, aisleExpanded) },
                    )
                }

                if (aisleExpanded) {
                    items(
                        key = { it.id },
                        items = unassigned,
                        contentType = { "product" },
                    ) { product ->
                        ProductRow(product = product, onClick = onProductClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun StoreHeader(
    store: Store,
    left: Int,
    total: Int,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        label = "chevron",
    )

    AppListItem(
        leadingContent = {
            Icon(
                painter = painterResource(R.drawable.chevron_down),
                contentDescription = null,
                modifier = Modifier.rotate(rotation),
            )
        },
        content = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ColorSwatch(color = store.color.toColor())

                Text(
                    text = store.name,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        },
        trailingContent = {
            Text(
                text = pluralStringResource(R.plurals.items_count, total, total),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium.tabular(),
            )
        },
        modifier = modifier,
        onClick = onClick,
    )
}

@Composable
private fun AisleHeader(
    aisle: Aisle,
    left: Int,
    total: Int,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        label = "chevron",
    )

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
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = total.toString(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium.tabular(),
                )

                Icon(
                    painter = painterResource(R.drawable.chevron_down),
                    contentDescription = null,
                    modifier = Modifier.rotate(rotation),
                )
            }
        },
        modifier = modifier,
        onClick = onClick,
    )
}

@Composable
private fun ProductRow(
    product: Product,
    onClick: (product: Product) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppListItem(
        content = {
            Row(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.spacing_large))) {
                Text(
                    text = product.name,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                )
            }
        },
        trailingContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = product.qty,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium.tabular(),
                )

                /*if (product.storeId == null) {
                    Text(
                        text = "set place",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium.tabular(),
                    )
                }*/
            }
        },
        modifier = modifier,
        onClick = { onClick(product) },
    )
}

private class ShoppingListParameterProvider : PreviewParameterProvider<ShoppingListUiState> {
    val tree = buildProductTree(
        stores = PreviewData.stores,
        aisles = PreviewData.aisles,
        products = PreviewData.products,
    )

    override val values: Sequence<ShoppingListUiState> = sequenceOf(
        ShoppingListUiState(isLoading = true),
        ShoppingListUiState(isLoading = false, tree = ProductTree(emptyList(), emptyList())),
        ShoppingListUiState(isLoading = false, mode = ListMode.EDIT, tree = tree),
        ShoppingListUiState(isLoading = false, mode = ListMode.SHOPPING, tree = tree),
    )

    override fun getDisplayName(index: Int): String? = listOf("Loading", "Empty", "Edit", "Shopping")
        .getOrNull(index)
        ?.let { "${index + 1}: $it" }
}

@Preview
@Composable
private fun ShoppingListScreenPreview(
    @PreviewParameter(ShoppingListParameterProvider::class) state: ShoppingListUiState,
) {
    AislingTheme {
        ShoppingListScreen(
            state = state,
            snackBarHostState = SnackbarHostState(),
            productNameState = TextFieldState(),
            onModeChange = {},
            onShowMore = {},
            onShowHistory = {},
            onAddProduct = {},
            onProductClick = {},
            onStoreCollapsedChange = { _, _ -> },
            onAisleCollapsedChange = { _, _ -> },
        )
    }
}
