package io.github.mef45.aisling.feature.shoppinglist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.mef45.aisling.R
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListMoreSheet
import io.github.mef45.aisling.feature.shoppinglist.components.ShoppingListTopBar
import io.github.mef45.aisling.feature.shoppinglist.editor.ProductEditorSheet
import io.github.mef45.aisling.feature.shoppinglist.editor.ProductEditorViewModel
import io.github.mef45.aisling.model.ListItem
import io.github.mef45.aisling.model.ListMode
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.buildProductTree
import io.github.mef45.aisling.model.toListItems
import io.github.mef45.aisling.ui.components.AisleHeader
import io.github.mef45.aisling.ui.components.AppTextField
import io.github.mef45.aisling.ui.components.BottomActionBar
import io.github.mef45.aisling.ui.components.CartHeader
import io.github.mef45.aisling.ui.components.EmptyState
import io.github.mef45.aisling.ui.components.InlineRow
import io.github.mef45.aisling.ui.components.ProductRow
import io.github.mef45.aisling.ui.components.StoreHeader
import io.github.mef45.aisling.ui.preview.NamedPreviewParameterProvider
import io.github.mef45.aisling.ui.preview.PreviewData
import io.github.mef45.aisling.ui.theme.AislingTheme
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
                modeSwitchEnabled = state.content is ShoppingListUiState.Content.Success,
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
        when (state.content) {
            is ShoppingListUiState.Content.Loading -> Box(modifier = Modifier.padding(padding))

            is ShoppingListUiState.Content.Empty -> EmptyState(
                iconRes = R.drawable.list,
                messageRes = R.string.empty_list,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )

            is ShoppingListUiState.Content.Success -> ShoppingListContent(
                mode = state.mode,
                items = state.content.items,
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
    items: List<ListItem>,
    onSectionToggleChange: (id: String, collapsed: Boolean) -> Unit,
    onProductClick: (product: Product) -> Unit,
    onProductToggle: (product: Product) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val isShoppingMode = mode == ListMode.SHOPPING

    LazyColumn(
        contentPadding = contentPadding,
        modifier = modifier.fillMaxSize(),
    ) {
        items(key = { it.id }, contentType = { it::class }, items = items) { item ->
            when (item) {
                is ListItem.StoreHeader -> {
                    val (id, color, name, done, total, expanded) = item

                    StoreHeader(
                        color = (color ?: StoreColor.YELLOW).toColor(),
                        name = name ?: stringResource(R.string.no_store_header),
                        progress = if (isShoppingMode) "${done}/${total}" else "$total",
                        expanded = expanded,
                        modifier = Modifier.animateItem(),
                        onClick = { onSectionToggleChange(id, expanded) },
                    )
                }

                is ListItem.AisleHeader -> {
                    val (id, pos, name, done, total, expanded) = item

                    AisleHeader(
                        position = (pos ?: "--").toString().padStart(2, '0'),
                        name = (name ?: stringResource(R.string.no_aisle_header)).uppercase(),
                        progress = if (isShoppingMode) "${done}/${total}" else "$total",
                        expanded = expanded,
                        modifier = Modifier.animateItem(),
                        onClick = { onSectionToggleChange(id, expanded) },
                    )
                }

                is ListItem.CartHeader -> {
                    val (id, done, expanded) = item

                    CartHeader(
                        name = stringResource(R.string.cart_header).uppercase(),
                        progress = done.toString(),
                        expanded = expanded,
                        modifier = Modifier.animateItem(),
                        onClick = { onSectionToggleChange(id, expanded) },
                    )
                }

                is ListItem.ProductRow -> {
                    (val product, val checked) = item

                    val onClick = when (mode) {
                        ListMode.EDIT -> onProductClick
                        ListMode.SHOPPING -> onProductToggle
                    }

                    ProductRow(
                        name = product.name,
                        qty = product.qty,
                        showCheckbox = isShoppingMode,
                        checked = isShoppingMode && checked,
                        strikethrough = isShoppingMode && checked,
                        modifier = Modifier.animateItem(),
                        onClick = { onClick(product) },
                    )
                }
            }
        }
    }
}

private class ShoppingListParameterProvider :
    NamedPreviewParameterProvider<ShoppingListUiState>(names = listOf("Loading", "Empty", "Editing", "Shopping")) {
    val tree = buildProductTree(
        stores = PreviewData.stores,
        aisles = PreviewData.aisles,
        products = PreviewData.products.filter { it.status !== ProductStatus.ARCHIVED },
    )

    override val values: Sequence<ShoppingListUiState> = sequenceOf(
        ShoppingListUiState(content = ShoppingListUiState.Content.Loading),
        ShoppingListUiState(content = ShoppingListUiState.Content.Empty),
        ShoppingListUiState(
            content = ShoppingListUiState.Content.Success(
                items = tree.toListItems(emptySet(), false),
            ),
        ),
        ShoppingListUiState(
            mode = ListMode.SHOPPING,
            content = ShoppingListUiState.Content.Success(
                items = tree.toListItems(emptySet(), true),
            ),
        ),
    )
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
