package com.vikas.data.repository

import app.cash.turbine.test
import com.vikas.database.dao.WatchlistDao
import com.vikas.database.entity.WatchlistEntity
import com.vikas.domain.model.Priority
import com.vikas.domain.model.Watchlist
import com.vikas.testing.FakeAppLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WatchlistRepositoryImplTest {

    private lateinit var fakeDao: FakeWatchlistDao
    private lateinit var logger: FakeAppLogger
    private lateinit var repository: WatchlistRepositoryImpl

    @Before
    fun setUp() {
        fakeDao = FakeWatchlistDao()
        logger = FakeAppLogger()
        repository = WatchlistRepositoryImpl(fakeDao, logger)
    }

    @Test
    fun insertWatchlist_persistsToDao() = runTest {
        val watchlist = Watchlist(
            id = "w1",
            title = "Falcon Heavy Launch",
            agency = "SpaceX",
            targetDateEpochMs = 1750000000000L,
            priority = Priority.HIGH,
            notes = "Launch notes",
            createdAtEpochMs = 1700000000000L
        )

        val result = repository.insertWatchlist(watchlist)

        assertTrue(result.isSuccess)
        repository.getWatchlistsStream().test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals("Falcon Heavy Launch", list[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

private class FakeWatchlistDao : WatchlistDao {
    private val flow = MutableStateFlow<List<WatchlistEntity>>(emptyList())

    override suspend fun insertWatchlist(watchlist: WatchlistEntity) {
        val current = flow.value.toMutableList()
        current.add(watchlist)
        flow.value = current
    }

    override fun getAllWatchlists(): Flow<List<WatchlistEntity>> {
        return flow
    }

    override suspend fun deleteWatchlistById(id: String) {
        flow.value = flow.value.filterNot { it.id == id }
    }
}
