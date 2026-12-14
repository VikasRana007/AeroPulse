package com.vikas.domain.usecase

import com.vikas.domain.model.Watchlist
import com.vikas.domain.repository.WatchlistRepository
import kotlinx.coroutines.flow.Flow

class GetWatchlistUseCase(
    private val watchlistRepository: WatchlistRepository
) {
    operator fun invoke(): Flow<List<Watchlist>> {
        return watchlistRepository.getWatchlistsStream()
    }
}
