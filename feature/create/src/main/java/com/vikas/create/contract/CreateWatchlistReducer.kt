package com.vikas.create.contract

import com.vikas.domain.validator.ValidationResult
import com.vikas.domain.validator.WatchlistFormValidator
import com.vikas.ui_components.mvi.ReduceResult
import javax.inject.Inject

class CreateWatchlistReducer @Inject constructor() {

    fun reduce(currentState: CreateWatchlistUiState, intent: CreateWatchlistUiIntent): ReduceResult<CreateWatchlistUiState, CreateWatchlistUiEffect> {
        return when (intent) {
            is CreateWatchlistUiIntent.TitleChanged -> {
                val titleValidation = WatchlistFormValidator.validateTitle(intent.title)
                val titleError = if (titleValidation is ValidationResult.Error) titleValidation.message else null
                val updatedState = currentState.copy(
                    title = intent.title,
                    titleError = titleError
                )
                ReduceResult(state = validateForm(updatedState))
            }
            is CreateWatchlistUiIntent.AgencySelected -> {
                ReduceResult(state = currentState.copy(selectedAgency = intent.agency))
            }
            is CreateWatchlistUiIntent.DateSelected -> {
                val dateValidation = WatchlistFormValidator.validateTargetDate(intent.epochMs)
                val dateError = if (dateValidation is ValidationResult.Error) dateValidation.message else null
                val updatedState = currentState.copy(
                    targetDateEpochMs = intent.epochMs,
                    dateError = dateError
                )
                ReduceResult(state = validateForm(updatedState))
            }
            is CreateWatchlistUiIntent.PrioritySelected -> {
                ReduceResult(state = currentState.copy(priority = intent.priority))
            }
            is CreateWatchlistUiIntent.NotesChanged -> {
                val notesValidation = WatchlistFormValidator.validateNotes(intent.notes)
                val notesError = if (notesValidation is ValidationResult.Error) notesValidation.message else null
                val updatedState = currentState.copy(
                    notes = intent.notes,
                    notesError = notesError
                )
                ReduceResult(state = validateForm(updatedState))
            }
            is CreateWatchlistUiIntent.SaveClicked -> {
                if (currentState.isFormValid) {
                    ReduceResult(
                        state = currentState.copy(isSaving = true)
                    )
                } else {
                    ReduceResult(
                        state = currentState,
                        effect = CreateWatchlistUiEffect.ShowSnackBar("Please resolve form errors before saving")
                    )
                }
            }
            is CreateWatchlistUiIntent.BackClicked -> {
                ReduceResult(
                    state = currentState,
                    effect = CreateWatchlistUiEffect.NavigateBack
                )
            }
        }
    }

    private fun validateForm(state: CreateWatchlistUiState): CreateWatchlistUiState {
        val isValid = state.title.isNotBlank() &&
                state.titleError == null &&
                state.targetDateEpochMs != null &&
                state.dateError == null &&
                state.notesError == null
        return state.copy(isFormValid = isValid)
    }
}
