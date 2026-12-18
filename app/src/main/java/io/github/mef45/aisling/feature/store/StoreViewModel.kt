package io.github.mef45.aisling.feature.store

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.AisleRepository
import io.github.mef45.aisling.data.repository.StoreRepository
import io.github.mef45.aisling.model.Aisle
import io.github.mef45.aisling.model.Store
import io.github.mef45.aisling.model.StoreColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface StoreUiState {
    data object Loading : StoreUiState

    data object NotFound : StoreUiState

    data object Deleted : StoreUiState

    data class Success(
        val store: Store,
        val aisles: List<Aisle>,
        val title: String,
        val productCount: Int,
        val isValid: Boolean,
    ) : StoreUiState
}

@HiltViewModel(assistedFactory = StoreViewModel.Factory::class)
class StoreViewModel @AssistedInject constructor(
    @Assisted val storeId: String,
    private val storeRepository: StoreRepository,
    private val aisleRepository: AisleRepository,
) : ViewModel() {
    @AssistedFactory
    interface Factory {
        fun create(storeId: String): StoreViewModel
    }

    private val storeStream = storeRepository.getStoreSummaryStream(id = storeId)
    private val aislesStream = aisleRepository.getAislesStream(storeId = storeId)

    private val draftStore = MutableStateFlow<Store?>(null)
    private val draftAisles = MutableStateFlow<List<Aisle>?>(null)

    val aisleNameState = TextFieldState()

    init {
        viewModelScope.launch {
            draftStore.value = storeStream.first()?.store
            draftAisles.value = aislesStream.first()
        }
    }

    val uiState: StateFlow<StoreUiState> = combine(
        storeStream,
        draftStore,
        aislesStream,
        draftAisles,
    ) { savedStore, editedStore, savedAisles, editedAisles ->
        when {
            editedStore == null || editedAisles == null -> StoreUiState.Loading

            savedStore == null -> StoreUiState.NotFound

            savedStore.store.deletedAt != null -> StoreUiState.Deleted

            else -> {
                val isDirty = editedStore != savedStore.store || editedAisles != savedAisles
                val isValid = editedStore.name.isNotBlank() && editedAisles.all { it.name.isNotBlank() }

                StoreUiState.Success(
                    store = editedStore,
                    aisles = editedAisles,
                    title = savedStore.store.name,
                    productCount = savedStore.productCount,
                    isValid = isDirty && isValid,
                )
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StoreUiState.Loading,
    )

    fun onStoreNameChange(name: String) {
        draftStore.update { it?.copy(name = name) }
    }

    fun onStoreColorChange(color: StoreColor) {
        draftStore.update { it?.copy(color = color) }
    }

    fun onAisleNameChange(
        aisleId: String,
        name: String,
    ) {
        draftAisles.update { list ->
            list?.map {
                if (it.id == aisleId) {
                    it.copy(name = name)
                } else {
                    it
                }
            }
        }
    }

    fun addAisle() {
        val name = aisleNameState.text.toString().trim()

        if (name.isEmpty()) return

        aisleNameState.clearText()

        viewModelScope.launch {
            val id = aisleRepository.createAisle(name, storeId)

            val aisle = aislesStream.mapNotNull { list -> list.find { it.id == id } }.first()

            draftAisles.update { list ->
                list?.let { aisles ->
                    if (aisles.any { it.id == id }) {
                        aisles
                    } else {
                        aisles + aisle.copy(pos = aisles.size + 1)
                    }
                }
            }
        }
    }

    fun deleteAisle(aisleId: String) {
        draftAisles.update { list ->
            list?.filterNot { it.id == aisleId }
                ?.mapIndexed { index, aisle -> aisle.copy(pos = index + 1) }
        }
    }

    fun save() {
        val store = draftStore.value ?: return
        val aisles = draftAisles.value ?: return

        viewModelScope.launch {
            val savedStore = storeStream.first()
            val savedAisles = aislesStream.first()

            if (store != savedStore) {
                storeRepository.updateStore(store)
            }

            val keptAisleIds = aisles.map { it.id }.toSet()

            savedAisles.filter { it.id !in keptAisleIds }
                .forEach { aisleRepository.deleteAisle(it) }

            aisles.filter { it !in savedAisles }
                .forEach { aisle -> aisleRepository.updateAisle(aisle) }
        }
    }

    fun delete(id: String): String {
        viewModelScope.launch {
            storeRepository.delete(setOf(id))
        }

        return id
    }
}
