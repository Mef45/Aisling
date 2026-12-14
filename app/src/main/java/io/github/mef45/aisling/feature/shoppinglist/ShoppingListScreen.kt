package io.github.mef45.aisling.feature.shoppinglist

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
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
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListBottomBar
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListMoreSheet
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListTopBar
import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.ListMode
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.ProductTree
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.buildProductTree
import io.github.mef45.aisling.ui.components.AppListItem
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.toColor

@Composable
fun ShoppingListRoute(
    onOpenHistory: () -> Unit,
    onOpenStores: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: ShoppingListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var moreSheetOpen by rememberSaveable { mutableStateOf(false) }

    ShoppingListScreen(
        state = state,
        productNameState = viewModel.productNameState,
        onModeChange = viewModel::setListMode,
        onMoreClick = { moreSheetOpen = true },
        onOpenHistory = onOpenHistory,
        onAddProduct = { viewModel.createProduct(onAdded = {}) },
        onStoreCollapsedChange = viewModel::setStoreCollapsed,
        onAisleCollapsedChange = viewModel::setAisleCollapsed
    )

    ShoppingListMoreSheet(
        moreSheetOpen,
        onOpenStores = { moreSheetOpen = false; onOpenStores() },
        onOpenHistory = { moreSheetOpen = false; onOpenHistory() },
        onOpenSettings = { moreSheetOpen = false; onOpenSettings() },
        onDismissRequest = { moreSheetOpen = false }
    )
}

@Composable
fun ShoppingListScreen(
    state: ShoppingListUiState,
    productNameState: TextFieldState,
    onModeChange: (mode: ListMode) -> Unit,
    onMoreClick: () -> Unit,
    onOpenHistory: () -> Unit,
    onAddProduct: () -> Unit,
    onStoreCollapsedChange: (storeId: String, collapsed: Boolean) -> Unit,
    onAisleCollapsedChange: (aisleId: String, collapsed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            ShoppingListTopBar(
                mode = state.mode,
                modeSwitchEnabled = !state.tree.isEmpty,
                onModeChange = { onModeChange(it) },
                onMenuClick = onMoreClick,
            )
        },
        bottomBar = {
            ShoppingListBottomBar(
                productNameState = productNameState,
                onProductAdd = onAddProduct,
                onHistoryClick = onOpenHistory
            )
        },
        modifier = modifier,
    ) { padding ->
        ShoppingListContent(
            state = state,
            collapsedStoreIds = state.collapsedStoreIds,
            collapsedAisleIds = state.collapsedAisleIds,
            onStoreCollapsedChange = onStoreCollapsedChange,
            onAisleCollapsedChange = onAisleCollapsedChange,
            contentPadding = padding,
        )
    }
}

@Composable
private fun ShoppingListContent(
    state: ShoppingListUiState,
    collapsedStoreIds: Set<String>,
    collapsedAisleIds: Set<String>,
    onStoreCollapsedChange: (storeId: String, collapsed: Boolean) -> Unit,
    onAisleCollapsedChange: (aisleId: String, collapsed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    if (state.isLoading) return

    val tree = state.tree

    if (state.isEmpty) {
        EmptyState(
            iconRes = R.drawable.list,
            messageRes = R.string.empty_list,
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding)
        )

        return
    }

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
                        name = stringResource(R.string.no_store),
                        color = StoreColor.YELLOW,
                        pos = -1,
                    ),
                    left = tree.unassigned.count { it.status == ProductStatus.ACTIVE },
                    total = tree.unassigned.size,
                    expanded = storeExpanded,
                    onClick = { onStoreCollapsedChange(storeId, storeExpanded) }
                )
            }

            if (storeExpanded) {
                items(
                    key = { it.id },
                    contentType = { "product" },
                    items = tree.unassigned
                ) { product ->
                    ProductRow(product)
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
                        items = products
                    ) { product ->
                        ProductRow(product = product)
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
                            name = "Unassigned",
                            pos = -1
                        ),
                        left = unassigned.count { it.status == ProductStatus.ACTIVE },
                        total = unassigned.size,
                        expanded = true,
                        onClick = { onAisleCollapsedChange(aisleId, aisleExpanded) },
                    )
                }

                if (aisleExpanded) {
                    items(
                        key = { it.id },
                        items = unassigned,
                        contentType = { "product" }) { product ->
                        ProductRow(product = product)
                    }
                }
            }
        }
    }
}

@Composable
fun StoreHeader(
    store: Store,
    left: Int,
    total: Int,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        label = "chevron"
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .background(
                            color = store.color.toColor(),
                            shape = RoundedCornerShape(2.dp),
                        ),
                )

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
                style = MaterialTheme.typography.labelMedium,
            )
        },
        modifier = modifier,
        onClick = onClick,
    )
}

@Composable
fun AisleHeader(
    aisle: Aisle,
    left: Int,
    total: Int,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 0f else -90f,
        label = "chevron"
    )

    AppListItem(
        content = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_small)),
            ) {
                Text(
                    text = if (aisle.pos == -1) "··" else aisle.pos.toString(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = total.toString(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )

                Icon(
                    painter = painterResource(R.drawable.chevron_down),
                    contentDescription = null,
                    modifier = Modifier.rotate(rotation)
                )
            }
        },
        modifier = modifier,
        onClick = onClick,
    )
}

@Composable
fun ProductRow(product: Product, modifier: Modifier = Modifier) {
    AppListItem(
        content = {
            Row(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_large))) {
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = product.qty,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )

                if (product.storeId == null) {
                    Text(
                        text = "set place",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        },
        modifier = modifier,
        onClick = {},
    )
}

private class ShoppingListParameterProvider : PreviewParameterProvider<ShoppingListUiState> {
    val store = Store(
        id = "",
        name = "",
        color = StoreColor.entries.random(),
        pos = 0
    )

    val aisle = Aisle(
        id = "",
        storeId = "",
        name = "",
        pos = 0,
    )

    val product = Product(
        id = "",
        storeId = "",
        aisleId = "",
        name = "",
        status = ProductStatus.ACTIVE,
        qty = ""
    )

    val stores = listOf(
        store.copy(id = "s:1", name = "Full store", color = StoreColor.RED, pos = 3),
        store.copy(id = "s:2", name = "Only unassigned", color = StoreColor.BLUE, pos = 1),
        store.copy(id = "s:3", name = "Only aisles", color = StoreColor.MAGENTA, pos = 2),
        store.copy(id = "s:4", name = "Empty store", color = StoreColor.TEAL, pos = 4),
    )

    val aisles = listOf(
        aisle.copy(id = "s:1.a:1", storeId = "s:1", name = "Aisle 1", pos = 2),
        aisle.copy(id = "s:1.a:2", storeId = "s:1", name = "Aisle 2", pos = 1),
        aisle.copy(id = "s:1.a:3", storeId = "s:1", name = "Empty aisle", pos = 3),
        aisle.copy(id = "s:3.a:1", storeId = "s:3", name = "Aisle 1", pos = 1),
        aisle.copy(id = "s:3.a:2", storeId = "s:3", name = "Empty aisle", pos = 2),
    )

    val products = listOf(
        product.copy(
            id = "s:-.a:-.p:1",
            storeId = null,
            aisleId = null,
            name = "Banana",
            status = ProductStatus.ACTIVE,
            qty = ""
        ),
        product.copy(
            id = "s:-.a:-.p:2",
            storeId = null,
            aisleId = null,
            name = "Milk",
            status = ProductStatus.ACTIVE,
            qty = "5"
        ),
        product.copy(
            id = "s:-.a:-.p:3",
            storeId = null,
            aisleId = null,
            name = "Whole grain sourdough bread with sunflower seeds",
            status = ProductStatus.ACTIVE,
            qty = "500g"
        ),
        product.copy(
            id = "s:1.a:1.p:1",
            storeId = "s:1",
            aisleId = "s:1.a:1",
            name = "Apples",
            status = ProductStatus.ACTIVE,
            qty = "1.5 kg"
        ),
        product.copy(
            id = "s:1.a:1.p:2",
            storeId = "s:1",
            aisleId = "s:1.a:1",
            name = "Pears",
            status = ProductStatus.ACTIVE,
            qty = ""
        ),
        product.copy(
            id = "s:1.a:2.p:1",
            storeId = "s:1",
            aisleId = "s:1.a:2",
            name = "Cheese",
            status = ProductStatus.ACTIVE,
            qty = ""
        ),
        product.copy(
            id = "s:1.a:-.p:1",
            storeId = "s:1",
            aisleId = null,
            name = "Eggs",
            status = ProductStatus.ACTIVE,
            qty = "10"
        ),
        product.copy(
            id = "s:2.a:-.p:1",
            storeId = "s:2",
            aisleId = null,
            name = "Batteries",
            status = ProductStatus.ACTIVE,
            qty = ""
        ),
        product.copy(
            id = "s:2.a:-.p:2",
            storeId = "s:2",
            aisleId = null,
            name = "Light bulb",
            status = ProductStatus.ACTIVE,
            qty = ""
        ),
        product.copy(
            id = "s:3.a:1.p:1",
            storeId = "s:3",
            aisleId = "s:3.a:1",
            name = "Pasta",
            status = ProductStatus.ACTIVE,
            qty = ""
        ),
    )

    override val values: Sequence<ShoppingListUiState> = sequenceOf(
        ShoppingListUiState(isLoading = true),
        ShoppingListUiState(isLoading = false, tree = ProductTree(emptyList(), emptyList())),
        ShoppingListUiState(
            isLoading = false,
            mode= ListMode.EDIT,
            tree = buildProductTree(
                stores = stores,
                aisles = aisles,
                products = products,
            ),
        ),
        ShoppingListUiState(
            isLoading = false,
            mode = ListMode.SHOPPING,
            tree = buildProductTree(
                stores = stores,
                aisles = aisles,
                products = products,
            ),
        ),
    )

    override fun getDisplayName(index: Int): String? {
        return listOf("Loading", "Empty", "Edit", "Shopping").getOrNull(index)?.let { "${index + 1}: $it" }
    }
}

@Preview
@Composable
private fun ShoppingListScreenPreview(
    @PreviewParameter(ShoppingListParameterProvider::class) state: ShoppingListUiState,
) {
    AislingTheme {
        ShoppingListScreen(
            state = state,
            productNameState = TextFieldState(),
            onModeChange = {},
            onMoreClick = {},
            onOpenHistory = {},
            onAddProduct = {},
            onStoreCollapsedChange = { _, _ -> },
            onAisleCollapsedChange = { _, _ -> },
        )
    }
}
