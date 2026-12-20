package io.github.mef45.aisling.feature.shoppinglist.editor

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.AisleRepository
import io.github.mef45.aisling.data.repository.ProductRepository
import io.github.mef45.aisling.data.repository.StoreRepository
import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.Product
import io.github.mef45.aisling.model.ProductStatus
import io.github.mef45.aisling.model.Store
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductDraft(private val product: Product) {
    val name = TextFieldState(product.name)
    val qty = TextFieldState(product.qty)

    val id = product.id

    var storeId by mutableStateOf(product.storeId)
        private set

    var aisleId by mutableStateOf(product.aisleId)
        private set

    fun selectStore(id: String?) {
        if (id == storeId) return

        storeId = id
        aisleId = null
    }

    fun selectAisle(id: String?) {
        if (id == aisleId) return

        aisleId = id
    }

    fun toProduct() = product.copy(
        storeId = storeId,
        aisleId = aisleId,
        name = name.text.toString().trim(),
        qty = qty.text.toString().trim(),
    )
}

data class ProductEditorUiState(
    val product: ProductDraft,
    val stores: List<Store>,
    val aisles: List<Aisle>,
)

@HiltViewModel
class ProductEditorViewModel @Inject constructor(
    storeRepository: StoreRepository,
    aisleRepository: AisleRepository,
    private val productRepository: ProductRepository,
) : ViewModel() {
    private val draft = MutableStateFlow<ProductDraft?>(null)

    private val stores = storeRepository.getStoresStream()
    private val aisles = aisleRepository.getAislesStream()

    val uiState: StateFlow<ProductEditorUiState?> = combine(
        draft,
        stores,
        aisles,
    ) { draft, stores, aisles ->
        draft?.let {
            ProductEditorUiState(
                product = it,
                stores = stores,
                aisles = aisles,
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        null,
    )

    fun open(product: Product) {
        draft.value = ProductDraft(product)
    }

    fun close() {
        draft.value = null
    }

    fun save() {
        val product = draft.value?.toProduct() ?: return

        viewModelScope.launch {
            productRepository.updateProduct(product)
            close()
        }
    }

    fun restore(id: String) {
        viewModelScope.launch {
            productRepository.restore(setOf(id))
        }
    }

    fun archive(id: String) {
        viewModelScope.launch {
            productRepository.updateStatus(setOf(id), ProductStatus.ARCHIVED)
            close()
        }
    }

    fun unarchive(id: String) {
        viewModelScope.launch {
            productRepository.updateStatus(setOf(id), ProductStatus.ACTIVE)
            close()
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            productRepository.delete(setOf(id))
            close()
        }
    }

    fun purge(id: String) {
        viewModelScope.launch {
            productRepository.purge(setOf(id))
        }
    }
}
