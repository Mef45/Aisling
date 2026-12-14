package io.github.mef45.aisling.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.ProductRepository
import io.github.mef45.aisling.model.ProductTree
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HistoryUiState(
    val isLoading: Boolean = true,
    val tree: ProductTree = ProductTree(emptyList(), emptyList()),
) {
    val isEmpty: Boolean get() = !isLoading && tree.isEmpty
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val productRepository: ProductRepository,
) : ViewModel() {
    val uiState: StateFlow<HistoryUiState> =
        combine(productRepository.getProductsStream()) { products ->
            HistoryUiState(
                isLoading = false,
                tree = ProductTree(emptyList(), emptyList())
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            HistoryUiState(),
        )
}
