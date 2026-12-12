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
import androidx.compose.material3.Surface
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
import io.github.mef45.aisling.model.StoreNode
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
        productName = viewModel.productName,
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
    productName: TextFieldState,
    onModeChange: (mode: ListMode) -> Unit,
    onMoreClick: () -> Unit,
    onOpenHistory: () -> Unit,
    onAddProduct: () -> Unit,
    onStoreCollapsedChange: (storeId: String, collapsed: Boolean) -> Unit,
    onAisleCollapsedChange: (aisleId: String, collapsed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isLoading) return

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
                state = productName,
                onProductAdd = onAddProduct,
                onHistoryClick = onOpenHistory
            )
        },
        modifier = modifier
    ) { padding ->
        ShoppingListContent(
            tree = state.tree,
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
    tree: ProductTree,
    collapsedStoreIds: Set<String>,
    collapsedAisleIds: Set<String>,
    onStoreCollapsedChange: (storeId: String, collapsed: Boolean) -> Unit,
    onAisleCollapsedChange: (aisleId: String, collapsed: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    if (tree.isEmpty) {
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
            val unassignedId = "unassigned"
            val storeExpanded = isStoreExpanded(unassignedId)

            item(key = "store-header-unassigned", contentType = "store-header") {
                StoreHeader(
                    store = Store(
                        id = "unassigned",
                        name = stringResource(R.string.no_store),
                        color = StoreColor.YELLOW,
                        pos = -1,
                    ),
                    total = tree.unassigned.size,
                    expanded = storeExpanded,
                    onClick = { onStoreCollapsedChange(unassignedId, storeExpanded) }
                )
            }

            if (storeExpanded) {
                items(key = { it.id }, items = tree.unassigned) { product ->
                    ProductRow(product)
                }
            }
        }
    }
}

@Composable
fun StoreHeader(
    store: Store,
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
                verticalAlignment = Alignment.CenterVertically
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
                    text = "3",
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
                    style = MaterialTheme.typography.bodyLarge,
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

@Preview
@Composable
private fun ShoppingListPreview() {
    AislingTheme {
        Surface {
            ShoppingListContent(
                tree = ProductTree(
                    unassigned = listOf(
                        Product(
                            id = "product-1",
                            storeId = null,
                            aisleId = null,
                            name = "Product 1",
                            status = ProductStatus.ACTIVE,
                            qty = "3 kg",
                        )
                    ),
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
                ),
                collapsedStoreIds = emptySet(),
                collapsedAisleIds = emptySet(),
                onStoreCollapsedChange = { _, _ -> },
                onAisleCollapsedChange = { _, _ -> },
            )
        }
    }
}

@Preview
@Composable
private fun ShoppingListEmptyPreview() {
    AislingTheme {
        Surface {
            ShoppingListContent(
                tree = ProductTree(listOf(), listOf()),
                collapsedStoreIds = emptySet(),
                collapsedAisleIds = emptySet(),
                onStoreCollapsedChange = { _, _ -> },
                onAisleCollapsedChange = { _, _ -> },
            )
        }
    }
}

@Preview
@Composable
private fun StoreHeaderPreview() {
    AislingTheme {
        Surface {
            StoreHeader(
                store = Store(
                    id = "store",
                    name = "Store",
                    color = StoreColor.GREEN,
                    pos = 0,
                ),
                total = 1,
                expanded = true,
                onClick = {},
            )
        }
    }
}

@Preview
@Composable
private fun AisleHeaderPreview() {
    AislingTheme {
        Surface {
            AisleHeader(
                aisle = Aisle(
                    id = "test-aisle",
                    name = "Aisle",
                    pos = 1,
                    storeId = "test-store"
                ),
                expanded = true,
                onClick = {}
            )
        }
    }
}

@Preview
@Composable
private fun ProductRowPreview() {
    AislingTheme {
        Surface {
            ProductRow(
                product = Product(
                    id = "preview",
                    storeId = null,
                    aisleId = null,
                    name = "Product",
                    status = ProductStatus.ACTIVE,
                    qty = "3 kg",
                )
            )
        }
    }
}
