package io.github.mef45.aisling.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.AisleRepository
import io.github.mef45.aisling.data.repository.ProductRepository
import io.github.mef45.aisling.data.repository.StoreRepository
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.ProductTree
import io.github.mef45.aisling.model.buildProductTree
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = true,
    val tree: ProductTree = ProductTree(emptyList(), emptyList()),
    val selected: Set<String> = emptySet(),
    val productIds: Set<String> = emptySet(),
) {
    val isEmpty: Boolean get() = !isLoading && tree.isEmpty
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    storeRepository: StoreRepository,
    aisleRepository: AisleRepository,
    private val productRepository: ProductRepository,
) : ViewModel() {
    private val products = productRepository.getArchivedProductsStream()

    private val selected = MutableStateFlow(emptySet<String>())

    val uiState: StateFlow<HistoryUiState> = combine(
        storeRepository.getStoresStream(),
        aisleRepository.getAislesStream(),
        products,
        selected,
    ) { stores, aisles, products, selected ->
        val productIds = products.mapTo(HashSet()) { it.id }
        HistoryUiState(
            isLoading = false,
            tree = buildProductTree(stores, aisles, products),
            selected = selected intersect productIds,
            productIds = productIds,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        HistoryUiState(),
    )

    fun onCheckedChange(id: String) {
        selected.update { if (id in it) it - id else it + id }
    }

    fun selectAll() {
        selected.value = uiState.value.productIds
    }

    fun restoreSelected() {
        val ids = uiState.value.selected

        if (ids.isEmpty()) return

        selected.value = emptySet()

        viewModelScope.launch {
            productRepository.updateStatus(ids, ProductStatus.ACTIVE)
        }
    }

    fun deleteSelected(): Set<String>? {
        val ids = uiState.value.selected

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
