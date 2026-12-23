package io.github.mef45.aisling.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.AisleRepository
import io.github.mef45.aisling.data.repository.ProductRepository
import io.github.mef45.aisling.data.repository.StoreRepository
import io.github.mef45.aisling.model.ListItem
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.buildProductTree
import io.github.mef45.aisling.model.toListItems
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface HistoryUiState {
    data object Loading : HistoryUiState

    data object Empty : HistoryUiState

    data class Success(
        val items: List<ListItem> = emptyList(),
        val selected: Set<String> = emptySet(),
    ) : HistoryUiState
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    storeRepository: StoreRepository,
    aisleRepository: AisleRepository,
    private val productRepository: ProductRepository,
) : ViewModel() {
    private val products = productRepository.getArchivedProductsStream()
    private val tree = combine(
        storeRepository.getStoresStream(),
        aisleRepository.getAislesStream(),
        products,
    ) { stores, aisles, products -> buildProductTree(stores, aisles, products) }

    private val selected = MutableStateFlow(emptySet<String>())

    val uiState: StateFlow<HistoryUiState> = combine(
        tree,
        selected,
    ) { tree, selected ->
        when {
            tree.isEmpty -> HistoryUiState.Empty

            else -> {
                HistoryUiState.Success(
                    items = tree.toListItems(emptySet(), false) { it.id in selected },
                    selected = selected,
                )
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        HistoryUiState.Loading,
    )

    fun selectProduct(id: String) {
        selected.update { if (id in it) it - id else it + id }
    }

    fun toggleSelectAll() {
        viewModelScope.launch {
            val ids = products.first().mapTo(HashSet()) { it.id }
            selected.update { if (it.containsAll(ids)) emptySet() else ids }
        }
    }

    fun restoreSelected() {
        val ids = selected.value

        if (ids.isEmpty()) return

        selected.value = emptySet()

        viewModelScope.launch {
            productRepository.updateStatus(ids, ProductStatus.ACTIVE)
        }
    }

    fun deleteSelected(): Set<String>? {
        val ids = selected.value

        if (ids.isEmpty()) return null

        selected.value = emptySet()

        viewModelScope.launch {
            productRepository.delete(ids)
        }

        return ids
    }

    fun restoreDeleted(ids: Set<String>) {
        if (ids.isEmpty()) return

        viewModelScope.launch {
            productRepository.restore(ids)
        }
    }

    fun purgeDeleted(ids: Set<String>) {
        if (ids.isEmpty()) return

        selected.value = emptySet()

        viewModelScope.launch {
            productRepository.purge(ids)
        }
    }
}
