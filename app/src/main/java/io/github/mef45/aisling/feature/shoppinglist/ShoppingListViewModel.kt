package io.github.mef45.aisling.feature.shoppinglist

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.ProductRepository
import io.github.mef45.aisling.data.repository.SettingsRepository
import io.github.mef45.aisling.model.ListMode
import io.github.mef45.aisling.model.ProductTree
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
)

@HiltViewModel
class ShoppingListViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    val productName = TextFieldState()

    val uiState: StateFlow<ShoppingListUiState> =
        combine(
            productRepository.getProductsStream(),
            settingsRepository.collapsedStoreIds,
            settingsRepository.collapsedAisleIds,
            settingsRepository.listMode,
        ) { products, collapsedStoreIds, collapsedAisleIds, listMode ->
            ShoppingListUiState(
                isLoading = false,
                mode = listMode,
                tree = ProductTree(products, emptyList()),
                collapsedStoreIds = collapsedStoreIds,
                collapsedAisleIds = collapsedAisleIds,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            ShoppingListUiState(),
        )

    fun createProduct(onAdded: (productId: String) -> Unit) {
        val name = productName.text.toString().trim()

        if (name.isEmpty()) return

        viewModelScope.launch {
            val id = productRepository.createProduct(name)
            productName.clearText()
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
