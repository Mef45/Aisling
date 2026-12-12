package io.github.mef45.aisling.feature.shoppinglist.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.AisleRepository
import io.github.mef45.aisling.data.repository.ProductRepository
import io.github.mef45.aisling.data.repository.StoreRepository
import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.Store
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductDraft(
    val id: String,
    val storeId: String?,
    val aisleId: String?,
    val name: String,
    val status: ProductStatus,
    val qty: String,
)

data class ProductEditorUiState(
    val product: ProductDraft,
    val stores: List<Store>,
    val aisles: List<Aisle>,
)

@HiltViewModel
class ProductEditorViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val storeRepository: StoreRepository,
    private val aisleRepository: AisleRepository,
) : ViewModel() {
    private val draft = MutableStateFlow<ProductDraft?>(null)

    val uiState: StateFlow<ProductEditorUiState?> =
        combine(
            draft,
            storeRepository.getStoresStream(),
            aisleRepository.getAislesStream(),
        ) { draft, stores, aisles ->
            draft?.let {
                ProductEditorUiState(
                    product = it,
                    stores = stores,
                    aisles = aisles.filter { aisle -> aisle.storeId == it.storeId },
                )
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            null,
        )

    fun open(productId: String) {
        viewModelScope.launch {
            draft.value = productRepository.findById(productId)?.let {
                ProductDraft(
                    id = it.id,
                    storeId = it.storeId,
                    aisleId = it.aisleId,
                    name = it.name,
                    status = it.status,
                    qty = it.qty,
                )
            }
        }
    }

    fun close() {
        draft.value = null
    }
}
