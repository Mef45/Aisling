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
import io.github.mef45.aisling.model.ListMode
import io.github.mef45.aisling.model.ProductTree
import io.github.mef45.aisling.model.buildProductTree
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ShoppingListUiState(
    val isLoading: Boolean = true,
    val mode: ListMode = ListMode.EDIT,
    val tree: ProductTree = ProductTree(emptyList(), emptyList()),
    val collapsedStoreIds: Set<String> = emptySet(),
    val collapsedAisleIds: Set<String> = emptySet(),
) {
    val isEmpty: Boolean get() = !isLoading && tree.isEmpty
}

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    storeRepository: StoreRepository,
    aisleRepository: AisleRepository,
    private val productRepository: ProductRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    val productNameState = TextFieldState()

    val uiState: StateFlow<ShoppingListUiState> =
        combine(
            storeRepository.getStoresStream(),
            aisleRepository.getAislesStream(),
            productRepository.getProductsStream(),
            settingsRepository.settings,
        ) { stores, aisles, products, settings ->
            ShoppingListUiState(
                isLoading = false,
                mode = settings.listMode,
                tree = buildProductTree(stores, aisles, products),
                collapsedStoreIds = settings.collapsedStoreIds,
                collapsedAisleIds = settings.collapsedAisleIds,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            ShoppingListUiState(),
        )

    fun createProduct(onAdded: (productId: String) -> Unit) {
        val name = productNameState.text.toString().trim()

        if (name.isEmpty()) return

        productNameState.clearText()

        viewModelScope.launch {
            val id = productRepository.createProduct(name)
            onAdded(id)
        }
    }

    fun setStoreCollapsed(storeId: String, collapsed: Boolean) {
        viewModelScope.launch {
            settingsRepository.setStoreCollapsed(storeId, collapsed)
        }
    }

    fun setAisleCollapsed(aisleId: String, collapsed: Boolean) {
        viewModelScope.launch {
            settingsRepository.setAisleCollapsed(aisleId, collapsed)
        }
    }

    fun setListMode(mode: ListMode) {
        viewModelScope.launch {
            settingsRepository.setListMode(mode)
        }
    }
}
