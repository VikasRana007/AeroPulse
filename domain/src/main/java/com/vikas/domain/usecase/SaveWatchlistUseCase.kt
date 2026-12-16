package com.vikas.domain.usecase

import com.vikas.domain.model.Watchlist
import com.vikas.domain.repository.WatchlistRepository
import com.vikas.domain.validator.ValidationResult
import com.vikas.domain.validator.WatchlistFormValidator
import javax.inject.Inject

class SaveWatchlistUseCase @Inject constructor(
    private val watchlistRepository: WatchlistRepository
) {
    suspend operator fun invoke(watchlist: Watchlist): Result<Unit> {
        val titleValidation = WatchlistFormValidator.validateTitle(watchlist.title)
        if (titleValidation is ValidationResult.Error) {
            return Result.failure(IllegalArgumentException(titleValidation.message))
        }

        val dateValidation = WatchlistFormValidator.validateTargetDate(watchlist.targetDateEpochMs)
        if (dateValidation is ValidationResult.Error) {
            return Result.failure(IllegalArgumentException(dateValidation.message))
        }

        val notesValidation = WatchlistFormValidator.validateNotes(watchlist.notes)
        if (notesValidation is ValidationResult.Error) {
            return Result.failure(IllegalArgumentException(notesValidation.message))
        }

        return watchlistRepository.insertWatchlist(watchlist)
    }
}
