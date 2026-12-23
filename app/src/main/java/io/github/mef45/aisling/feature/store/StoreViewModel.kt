package io.github.mef45.aisling.feature.store

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshotFlow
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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AisleItem(
    val aisle: Aisle,
    val state: TextFieldState,
)

sealed interface StoreUiState {
    val title: String get() = ""

    data object Loading : StoreUiState

    data object NotFound : StoreUiState

    data object Deleted : StoreUiState

    data class Success(
        val store: Store,
        val aisles: List<AisleItem>,
        val productCount: Int,
    ) : StoreUiState {
        override val title: String = store.name
    }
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

    private val storeFlow = storeRepository.getStoreSummaryStream(id = storeId)
    private val aislesFlow = aisleRepository.getAislesStream(storeId = storeId)

    private val aisleNameStates = mutableStateMapOf<String, TextFieldState>()

    val storeNameState = TextFieldState()
    val newAisleNameState = TextFieldState()

    init {
        viewModelScope.launch {
            val summary = storeFlow.filterNotNull().first()

            storeNameState.setTextAndPlaceCursorAtEnd(summary.store.name)

            snapshotFlow { storeNameState.text.toString().trim() }
                .drop(1)
                .filter { it.isNotEmpty() }
                .collect { storeRepository.rename(id = storeId, name = it) }
        }
    }

    val uiState: StateFlow<StoreUiState> = combine(
        storeFlow,
        aislesFlow,
    ) { summary, aisles ->
        when {
            summary == null -> StoreUiState.NotFound

            summary.store.deletedAt != null -> StoreUiState.Deleted

            else -> StoreUiState.Success(
                store = summary.store,
                aisles = aisles.map { AisleItem(it, stateOf(it)) },
                productCount = summary.productCount,
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StoreUiState.Loading,
    )

    fun changeStoreColor(color: StoreColor) {
        viewModelScope.launch {
            storeRepository.setColor(id = storeId, color = color)
        }
    }

    fun deleteStore(id: String): String {
        viewModelScope.launch {
            storeRepository.delete(setOf(id))
        }

        return id
    }

    fun addAisle() {
        val name = newAisleNameState.text.toString().trim()

        if (name.isEmpty()) return

        newAisleNameState.clearText()

        viewModelScope.launch {
            aisleRepository.create(name, storeId)
        }
    }

    fun deleteAisle(id: String) {
        viewModelScope.launch {
            val remaining = aislesFlow.first().filter { it.id != id }
            aisleRepository.purge(setOf(id))

            remaining.forEachIndexed { index, aisle ->
                aisleRepository.setPosition(aisle.id, aisle.pos, index + 1)
            }
        }
    }

    private fun stateOf(aisle: Aisle) = aisleNameStates.getOrPut(aisle.id) {
        TextFieldState(aisle.name).apply {
            viewModelScope.launch {
                snapshotFlow { text.toString().trim() }
                    .drop(1)
                    .filter { it.isNotEmpty() }
                    .collect { aisleRepository.rename(aisle.id, it) }
            }
        }
    }
}
