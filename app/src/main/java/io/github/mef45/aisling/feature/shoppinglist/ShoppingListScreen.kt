package io.github.mef45.aisling.feature.shoppinglist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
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
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListMoreSheet
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListTopBar
import io.github.mef45.aisling.feature.shoppinglist.editor.ProductEditorSheet
import io.github.mef45.aisling.feature.shoppinglist.editor.ProductEditorViewModel
import io.github.mef45.aisling.model.ListMode
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.ProductTree
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.buildProductTree
import io.github.mef45.aisling.ui.components.AppListItem
import io.github.mef45.aisling.ui.components.AppTextField
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.components.ColorSwatch
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.components.ExpandChevron
import io.github.mef45.aisling.ui.components.InlineRow
import io.github.mef45.aisling.ui.preview.PreviewData
import io.github.mef45.aisling.ui.theme.AislingTheme
import io.github.mef45.aisling.ui.theme.strikethrough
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
        onProductToggle = viewModel::productToggle,
        onSectionToggleChange = viewModel::toggleSection,
        onFinishShoppingClick = viewModel::finishShopping,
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
            onArchive = { id ->
                editorViewModel.archive(id)

                scope.launch {
                    val result = snackBarHostState.showSnackbar(
                        message = resources.getString(
                            R.string.item_removed_message,
                            state.product.name.text.toString(),
                        ),
                        actionLabel = resources.getString(R.string.undo),
                        duration = SnackbarDuration.Short,
                    )

                    if (result == SnackbarResult.ActionPerformed) {
                        editorViewModel.unarchive(id)
                    }
                }
            },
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
    onProductToggle: (product: Product) -> Unit,
    onSectionToggleChange: (storeId: String, collapsed: Boolean) -> Unit,
    onFinishShoppingClick: () -> Unit,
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
            BottomActionBar {
                when (state.mode) {
                    ListMode.EDIT -> InlineRow {
                        OutlinedIconButton(
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = MaterialTheme.shapes.small,
                            onClick = onShowHistory,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.history),
                                contentDescription = stringResource(R.string.history),
                            )
                        }

                        AppTextField(
                            placeholder = stringResource(R.string.add_item_placeholder),
                            state = productNameState,
                            modifier = Modifier.weight(1f),
                        )

                        FilledIconButton(
                            enabled = productNameState.text.isNotEmpty(),
                            shape = MaterialTheme.shapes.small,
                            onClick = onAddProduct,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.add),
                                contentDescription = stringResource(R.string.add_item),
                            )
                        }
                    }

                    ListMode.SHOPPING -> Button(
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onFinishShoppingClick(); onModeChange(ListMode.EDIT) },
                    ) {
                        Text(text = "Finish shopping")
                    }
                }
            }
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
                mode = state.mode,
                tree = state.tree,
                collapsedSectionIds = state.collapsedIds,
                onSectionToggleChange = onSectionToggleChange,
                onProductClick = onProductClick,
                onProductToggle = onProductToggle,
                contentPadding = padding,
            )
        }
    }
}

@Composable
private fun ShoppingListContent(
    mode: ListMode,
    tree: ProductTree,
    collapsedSectionIds: Set<String>,
    onSectionToggleChange: (id: String, collapsed: Boolean) -> Unit,
    onProductClick: (product: Product) -> Unit,
    onProductToggle: (product: Product) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    fun isSectionExpanded(id: String) = id !in collapsedSectionIds

    LazyColumn(
        contentPadding = contentPadding,
        modifier = modifier.fillMaxSize(),
    ) {
        when (mode) {
            ListMode.EDIT -> {
                for (storeNode in tree.stores) {
                    val (store, aisles) = storeNode

                    val storeId = store?.id ?: "store:unassigned"

                    val storeExpanded = isSectionExpanded(storeId)

                    item(key = storeId, contentType = "store-header") {
                        AppListItem(
                            leadingContent = {
                                ColorSwatch(color = (store?.color ?: StoreColor.YELLOW).toColor())
                            },
                            content = {
                                Text(
                                    text = store?.name ?: stringResource(R.string.no_store_header),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            },
                            trailingContent = {
                                InlineRow {
                                    Text(
                                        text = storeNode.total.toString(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                    )

                                    ExpandChevron(expanded = storeExpanded)
                                }
                            },
                            modifier = Modifier.animateItem(),
                            onClick = { onSectionToggleChange(storeId, storeExpanded) },
                        )
                    }

                    if (!storeExpanded) continue

                    for (aisleNode in aisles) {
                        val (aisle, products) = aisleNode
                        val aisleId = aisle?.id ?: "$storeId:aisle:unassigned"

                        val aisleExpanded = isSectionExpanded(aisleId)

                        if (store != null) {
                            item(key = aisleId, contentType = "aisle-header") {
                                AppListItem(
                                    leadingContent = {
                                        Text(
                                            text = (aisle?.pos ?: "--").toString().padStart(2, '0'),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelMedium.tabular(),
                                        )
                                    },
                                    content = {
                                        Text(
                                            text = (
                                                aisle?.name ?: stringResource(R.string.no_aisle_header)
                                                ).uppercase(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    trailingContent = {
                                        InlineRow {
                                            Text(
                                                text = aisleNode.total.toString(),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                style = MaterialTheme.typography.labelMedium.tabular(),
                                            )

                                            ExpandChevron(expanded = aisleExpanded)
                                        }
                                    },
                                    modifier = Modifier.animateItem(),
                                    onClick = { onSectionToggleChange(aisleId, aisleExpanded) },
                                )
                            }
                        }

                        if (!aisleExpanded) continue

                        items(
                            key = { it.id },
                            contentType = { "product" },
                            items = products,
                        ) { product ->
                            AppListItem(
                                content = {
                                    Text(
                                        text = product.name,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                    )
                                },
                                trailingContent = {
                                    Text(
                                        text = product.qty,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium.tabular(),
                                    )
                                },
                                modifier = Modifier.animateItem(),
                                onClick = { onProductClick(product) },
                            )
                        }
                    }
                }
            }

            ListMode.SHOPPING -> {
                for (storeNode in tree.stores) {
                    val (store, aisles) = storeNode

                    val storeId = store?.id ?: "store:unassigned"

                    val storeExpanded = isSectionExpanded(storeId)

                    item(key = storeId, contentType = "store-header") {
                        AppListItem(
                            leadingContent = {
                                ColorSwatch(color = (store?.color ?: StoreColor.YELLOW).toColor())
                            },
                            content = {
                                Text(
                                    text = store?.name ?: stringResource(R.string.no_store_header),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            },
                            trailingContent = {
                                InlineRow {
                                    Text(
                                        text = "${storeNode.done}/${storeNode.total}",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                    )

                                    ExpandChevron(expanded = storeExpanded)
                                }
                            },
                            modifier = Modifier.animateItem(),
                            onClick = { onSectionToggleChange(storeId, storeExpanded) },
                        )
                    }

                    if (!storeExpanded) continue

                    for (aisleNode in aisles) {
                        if (aisleNode.left == 0) continue

                        val aisle = aisleNode.aisle
                        val aisleId = aisle?.id ?: "$storeId:aisle:unassigned"

                        val aisleExpanded = isSectionExpanded(aisleId)

                        if (store != null) {
                            item(key = aisleId, contentType = "aisle-header") {
                                AppListItem(
                                    leadingContent = {
                                        Text(
                                            text = (aisle?.pos ?: "--").toString().padStart(2, '0'),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelMedium.tabular(),
                                        )
                                    },
                                    content = {
                                        Text(
                                            text = (
                                                aisle?.name ?: stringResource(R.string.no_aisle_header)
                                                ).uppercase(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    trailingContent = {
                                        InlineRow {
                                            Text(
                                                text = "${aisleNode.done}/${aisleNode.total}",
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                style = MaterialTheme.typography.labelMedium.tabular(),
                                            )

                                            ExpandChevron(expanded = aisleExpanded)
                                        }
                                    },
                                    modifier = Modifier.animateItem(),
                                    onClick = { onSectionToggleChange(aisleId, aisleExpanded) },
                                )
                            }
                        }

                        if (!aisleExpanded) continue

                        items(
                            key = { it.id },
                            contentType = { "product" },
                            items = aisleNode.active,
                        ) { product ->
                            AppListItem(
                                leadingContent = {
                                    Checkbox(checked = false, onCheckedChange = null)
                                },
                                content = {
                                    Text(
                                        text = product.name,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                    )
                                },
                                trailingContent = {
                                    Text(
                                        text = product.qty,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium.tabular(),
                                    )
                                },
                                modifier = Modifier.animateItem(),
                                onClick = { onProductToggle(product) },
                            )
                        }
                    }

                    if (storeNode.done == 0) continue

                    val cartId = "$storeId:cart"

                    val cartExpanded = isSectionExpanded(cartId)

                    item(key = cartId, contentType = "cart-header") {
                        AppListItem(
                            leadingContent = {
                                Icon(
                                    painter = painterResource(R.drawable.shopping_cart),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            content = {
                                Text(
                                    text = stringResource(R.string.cart_header).uppercase(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            trailingContent = {
                                InlineRow {
                                    Text(
                                        text = storeNode.done.toString(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                    )

                                    ExpandChevron(expanded = cartExpanded)
                                }
                            },
                            modifier = Modifier.animateItem(),
                            onClick = { onSectionToggleChange(cartId, cartExpanded) },
                        )
                    }

                    if (!cartExpanded) continue

                    items(key = { it.id }, contentType = { "product" }, items = storeNode.cart) { product ->
                        AppListItem(
                            leadingContent = {
                                Checkbox(checked = true, onCheckedChange = null)
                            },
                            content = {
                                Text(
                                    text = product.name,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyLarge.strikethrough(),
                                    maxLines = 1,
                                )
                            },
                            trailingContent = {
                                Text(
                                    text = product.qty,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium.tabular(),
                                )
                            },
                            modifier = Modifier.animateItem(),
                            onClick = { onProductToggle(product) },
                        )
                    }
                }
            }
        }
    }
}

private class ShoppingListParameterProvider : PreviewParameterProvider<ShoppingListUiState> {
    val tree = buildProductTree(
        stores = PreviewData.stores,
        aisles = PreviewData.aisles,
        products = PreviewData.products.filter { it.status !== ProductStatus.ARCHIVED },
    )

    override val values: Sequence<ShoppingListUiState> = sequenceOf(
        ShoppingListUiState(isLoading = true, mode = ListMode.EDIT),
        ShoppingListUiState(isLoading = false, mode = ListMode.EDIT, tree = ProductTree(emptyList())),
        ShoppingListUiState(isLoading = false, mode = ListMode.EDIT, tree = tree),
        ShoppingListUiState(isLoading = false, mode = ListMode.SHOPPING, tree = tree),
    )

    override fun getDisplayName(index: Int): String? = listOf("Loading", "Empty", "Editing", "Shopping")
        .getOrNull(index)
        ?.let { "${index + 1}: $it" }
}

@Composable
@Preview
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
            onProductToggle = {},
            onSectionToggleChange = { _, _ -> },
            onFinishShoppingClick = {},
        )
    }
}
