package com.vikas.domain.usecase

import com.vikas.domain.model.Watchlist
import com.vikas.domain.repository.WatchlistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWatchlistUseCase @Inject constructor(
    private val watchlistRepository: WatchlistRepository
) {
    operator fun invoke(): Flow<List<Watchlist>> {
        return watchlistRepository.getWatchlistsStream()
    }
}
