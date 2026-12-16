package com.vikas.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikas.create.contract.CreateWatchlistReducer
import com.vikas.create.contract.CreateWatchlistUiEffect
import com.vikas.create.contract.CreateWatchlistUiIntent
import com.vikas.create.contract.CreateWatchlistUiState
import com.vikas.domain.model.Watchlist
import com.vikas.domain.usecase.SaveWatchlistUseCase
import com.vikas.logger.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateWatchlistViewModel @Inject constructor(
    private val saveWatchlistUseCase: SaveWatchlistUseCase,
    private val logger: AppLogger,
    private val reducer: CreateWatchlistReducer = CreateWatchlistReducer()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateWatchlistUiState())
    val uiState: StateFlow<CreateWatchlistUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<CreateWatchlistUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    fun onIntent(intent: CreateWatchlistUiIntent) {
        val result = reducer.reduce(_uiState.value, intent)
        _uiState.value = result.state

        if (intent is CreateWatchlistUiIntent.SaveClicked && result.state.isFormValid) {
            saveWatchlist()
        }

        result.effect?.let { effect ->
            viewModelScope.launch {
                _uiEffect.send(effect)
            }
        }
    }

    private fun saveWatchlist() {
        val currentState = _uiState.value
        val watchlist = Watchlist(
            id = UUID.randomUUID().toString(),
            title = currentState.title.trim(),
            agency = currentState.selectedAgency,
            targetDateEpochMs = currentState.targetDateEpochMs ?: System.currentTimeMillis(),
            priority = currentState.priority,
            notes = currentState.notes.trim(),
            createdAtEpochMs = System.currentTimeMillis()
        )

        viewModelScope.launch {
            saveWatchlistUseCase(watchlist)
                .onSuccess {
                    logger.i("CreateWatchlistVM", "Watchlist saved successfully: ${watchlist.title}")
                    _uiState.value = _uiState.value.copy(isSaving = false)
                    _uiEffect.send(CreateWatchlistUiEffect.WatchlistSaved)
                    _uiEffect.send(CreateWatchlistUiEffect.NavigateBack)
                }
                .onFailure { error ->
                    logger.e("CreateWatchlistVM", "Failed to save watchlist", error)
                    _uiState.value = _uiState.value.copy(isSaving = false)
                    _uiEffect.send(CreateWatchlistUiEffect.ShowSnackBar(error.localizedMessage ?: "Save failed"))
                }
        }
    }
}
