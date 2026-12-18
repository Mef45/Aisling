package io.github.mef45.aisling.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.mef45.aisling.data.repository.StoreRepository
import io.github.mef45.aisling.model.Totals
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface SettingsUiState {
    data object Loading : SettingsUiState

    data class Success(val totals: Totals) : SettingsUiState
}

@HiltViewModel
class SettingsViewModel @Inject constructor(storeRepository: StoreRepository) : ViewModel() {
    val uiState: StateFlow<SettingsUiState> = storeRepository.getTotals()
        .map { totals->
            when(totals) {
                null -> SettingsUiState.Loading
                else -> SettingsUiState.Success(totals)
            }
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            SettingsUiState.Loading,
        )
}
