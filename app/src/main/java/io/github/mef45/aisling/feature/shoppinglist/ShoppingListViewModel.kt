package io.github.mef45.aisling.feature.shoppinglist

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.AisleRepository
import io.github.mef45.aisling.data.repository.ProductRepository
import io.github.mef45.aisling.data.repository.SettingsRepository
import io.github.mef45.aisling.data.repository.StoreRepository
import io.github.mef45.aisling.model.ListItem
import io.github.mef45.aisling.model.ListMode
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.buildProductTree
import io.github.mef45.aisling.model.toListItems
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingListUiState(
    val mode: ListMode = ListMode.EDIT,
    val content: Content = Content.Loading,
) {
    sealed interface Content {
        data object Loading : Content

        data object Empty : Content

        data class Success(val items: List<ListItem>) : Content
    }
}

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    storeRepository: StoreRepository,
    aisleRepository: AisleRepository,
    private val productRepository: ProductRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    val productNameState = TextFieldState()

    private val tree = combine(
        storeRepository.getStoresStream(),
        aisleRepository.getAislesStream(),
        productRepository.getProductsStream(),
    ) { stores, aisles, products -> buildProductTree(stores, aisles, products) }

    val uiState: StateFlow<ShoppingListUiState> = combine(
        tree,
        settingsRepository.listMode,
        settingsRepository.collapsedIds,
    ) { tree, mode, collapsedIds ->
        ShoppingListUiState(
            mode = mode,
            content = when {
                tree.isEmpty -> ShoppingListUiState.Content.Empty

                else -> ShoppingListUiState.Content.Success(
                    items = tree.toListItems(
                        collapsedIds,
                        mode == ListMode.SHOPPING,
                    ),
                )
            },
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        ShoppingListUiState(),
    )

    fun createProduct() {
        val name = productNameState.text.toString().trim()

        if (name.isEmpty()) return

        productNameState.clearText()

        viewModelScope.launch {
            productRepository.createProduct(name)
        }
    }

    fun toggleSection(
        id: String,
        collapsed: Boolean,
    ) {
        viewModelScope.launch {
            settingsRepository.setCollapsed(id, collapsed)
        }
    }

    fun setListMode(mode: ListMode) {
        viewModelScope.launch {
            settingsRepository.setListMode(mode)
        }
    }

    fun productToggle(product: Product) {
        val status = if (product.status == ProductStatus.ACTIVE) ProductStatus.IN_CART else ProductStatus.ACTIVE
        viewModelScope.launch {
            productRepository.updateStatus(setOf(product.id), status)
        }
    }

    fun finishShopping() {
        viewModelScope.launch { productRepository.replaceStatus(ProductStatus.IN_CART, ProductStatus.ARCHIVED) }
    }
}
