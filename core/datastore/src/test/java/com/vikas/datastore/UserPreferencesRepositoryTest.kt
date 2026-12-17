package com.vikas.datastore

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class UserPreferencesRepositoryTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)
    private lateinit var repository: UserPreferencesRepository

    @Before
    fun setUp() {
        val testFile = File.createTempFile("test_user_pref", ".preferences_pb").apply {
            deleteOnExit()
        }
        val dataStore = PreferenceDataStoreFactory.create(
            scope = testScope,
            produceFile = { testFile }
        )
        repository = UserPreferencesRepository(dataStore)
    }

    @Test
    fun recentSearchQuery_defaultIsEmpty_andSavesQuery() = runTest {
        repository.recentSearchQueryStream.test {
            assertEquals("", awaitItem())

            repository.saveRecentSearchQuery("Starship")
            assertEquals("Starship", awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun preferredNewsSite_defaultIsNull_andSavesPreferredNewsSite() = runTest {
        repository.preferredNewsSiteStream.test {
            assertNull(awaitItem())

            repository.savePreferredNewsSite("SpaceNews")
            assertEquals("SpaceNews", awaitItem())

            repository.savePreferredNewsSite(null)
            assertNull(awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }
}
