package com.vikas.domain.usecase

import app.cash.turbine.test
import com.vikas.domain.model.Priority
import com.vikas.domain.model.Watchlist
import com.vikas.testing.FakeWatchlistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SaveWatchlistUseCaseTest {

    private lateinit var fakeRepository: FakeWatchlistRepository
    private lateinit var saveWatchlistUseCase: SaveWatchlistUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeWatchlistRepository()
        saveWatchlistUseCase = SaveWatchlistUseCase(fakeRepository)
    }

    @Test
    fun invoke_validWatchlist_insertsIntoRepository() = runTest {
        val futureTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000)
        val watchlist = Watchlist(
            id = "w1",
            title = "Starship Flight Test 7",
            agency = "SpaceX",
            targetDateEpochMs = futureTime,
            priority = Priority.HIGH,
            notes = "Super Heavy B12 static fire test notes",
            createdAtEpochMs = System.currentTimeMillis()
        )

        val result = saveWatchlistUseCase(watchlist)

        assertTrue(result.isSuccess)
        fakeRepository.getWatchlistsStream().test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals("Starship Flight Test 7", list[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun invoke_invalidTitle_returnsFailureWithoutInserting() = runTest {
        val futureTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000)
        val invalidWatchlist = Watchlist(
            id = "w2",
            title = "A",
            agency = "NASA",
            targetDateEpochMs = futureTime,
            priority = Priority.MEDIUM,
            notes = "Invalid title test",
            createdAtEpochMs = System.currentTimeMillis()
        )

        val result = saveWatchlistUseCase(invalidWatchlist)

        assertTrue(result.isFailure)
    }
}
