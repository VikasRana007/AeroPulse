package com.vikas.create.contract

import com.vikas.domain.model.Priority

data class CreateWatchlistUiState(
    val title: String = "",
    val titleError: String? = null,
    val selectedAgency: String = "NASA",
    val targetDateEpochMs: Long? = null,
    val dateError: String? = null,
    val priority: Priority = Priority.MEDIUM,
    val notes: String = "",
    val notesError: String? = null,
    val isFormValid: Boolean = false,
    val isSaving: Boolean = false
)

sealed interface CreateWatchlistUiIntent {
    data class TitleChanged(val title: String) : CreateWatchlistUiIntent
    data class AgencySelected(val agency: String) : CreateWatchlistUiIntent
    data class DateSelected(val epochMs: Long) : CreateWatchlistUiIntent
    data class PrioritySelected(val priority: Priority) : CreateWatchlistUiIntent
    data class NotesChanged(val notes: String) : CreateWatchlistUiIntent
    data object SaveClicked : CreateWatchlistUiIntent
    data object BackClicked : CreateWatchlistUiIntent
}

sealed interface CreateWatchlistUiEffect {
    data object WatchlistSaved : CreateWatchlistUiEffect
    data object NavigateBack : CreateWatchlistUiEffect
    data class ShowSnackBar(val message: String) : CreateWatchlistUiEffect
}