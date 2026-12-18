package io.github.mef45.aisling.feature.stores

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.StoreRepository
import io.github.mef45.aisling.model.StoreColor
import io.github.mef45.aisling.model.StoreSummary
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StoresUiState(
    val isLoading: Boolean = true,
    val stores: List<StoreSummary> = emptyList(),
) {
    val isEmpty: Boolean get() = !isLoading && stores.isEmpty()
}

@HiltViewModel
class StoresViewModel @Inject constructor(private val storeRepository: StoreRepository) : ViewModel() {
    val storeNameState = TextFieldState()

    val uiState: StateFlow<StoresUiState> = storeRepository.getStoreSummariesStream()
        .map { StoresUiState(isLoading = false, stores = it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            StoresUiState(),
        )

    fun createStore(onAdded: (storeId: String) -> Unit) {
        val name = storeNameState.text.toString().trim()

        if (name.isEmpty()) return

        storeNameState.clearText()

        viewModelScope.launch {
            val id = storeRepository.createStore(name, StoreColor.entries.random())
            onAdded(id)
        }
    }

    fun restoreStore(id: String) {
        viewModelScope.launch {
            storeRepository.restore(setOf(id))
        }
    }

    fun purgeStore(id: String) {
        viewModelScope.launch {
            storeRepository.purge(setOf(id))
        }
    }
}
