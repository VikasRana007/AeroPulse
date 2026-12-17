package com.vikas.testing

import com.vikas.domain.model.Watchlist
import com.vikas.domain.repository.WatchlistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeWatchlistRepository : WatchlistRepository {
    private val watchlistsFlow = MutableStateFlow<List<Watchlist>>(emptyList())
    var shouldFailInsert = false

    fun setWatchlists(watchlists: List<Watchlist>) {
        watchlistsFlow.value = watchlists
    }

    override fun getWatchlistsStream(): Flow<List<Watchlist>> {
        return watchlistsFlow
    }

    override suspend fun insertWatchlist(watchlist: Watchlist): Result<Unit> {
        if (shouldFailInsert) {
            return Result.failure(RuntimeException("Database insert error"))
        }
        val currentList = watchlistsFlow.value.toMutableList()
        currentList.add(watchlist)
        watchlistsFlow.value = currentList
        return Result.success(Unit)
    }

    override suspend fun deleteWatchlist(watchlistId: String): Result<Unit> {
        val currentList = watchlistsFlow.value.filterNot { it.id == watchlistId }
        watchlistsFlow.value = currentList
        return Result.success(Unit)
    }
}
