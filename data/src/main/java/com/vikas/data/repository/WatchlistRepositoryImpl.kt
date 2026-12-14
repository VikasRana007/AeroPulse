package com.vikas.data.repository

import com.vikas.data.mapper.toDomain
import com.vikas.data.mapper.toEntity
import com.vikas.database.dao.WatchlistDao
import com.vikas.domain.model.Watchlist
import com.vikas.domain.repository.WatchlistRepository
import com.vikas.logger.AppLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WatchlistRepositoryImpl @Inject constructor(
    private val watchlistDao: WatchlistDao,
    private val logger: AppLogger
) : WatchlistRepository {

    override fun getWatchlistsStream(): Flow<List<Watchlist>> {
        return watchlistDao.getAllWatchlists().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertWatchlist(watchlist: Watchlist): Result<Unit> = runCatching {
        watchlistDao.insertWatchlist(watchlist.toEntity())
    }.onFailure { e ->
        logger.e("WatchlistRepositoryImpl", "Failed to insert watchlist item", e)
    }

    override suspend fun deleteWatchlist(watchlistId: String): Result<Unit> = runCatching {
        watchlistDao.deleteWatchlistById(watchlistId)
    }.onFailure { e ->
        logger.e("WatchlistRepositoryImpl", "Failed to delete watchlist $watchlistId", e)
    }
}
