package com.vikas.create

import app.cash.turbine.test
import com.vikas.create.contract.CreateWatchlistUiEffect
import com.vikas.create.contract.CreateWatchlistUiIntent
import com.vikas.domain.model.Priority
import com.vikas.domain.usecase.SaveWatchlistUseCase
import com.vikas.testing.FakeAppLogger
import com.vikas.testing.FakeWatchlistRepository
import com.vikas.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreateWatchlistViewModelTest {

    @get:Rule
    @JvmField
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepository: FakeWatchlistRepository
    private lateinit var logger: FakeAppLogger
    private lateinit var viewModel: CreateWatchlistViewModel

    @Before
    fun setUp() {
        fakeRepository = FakeWatchlistRepository()
        logger = FakeAppLogger()
        val saveWatchlistUseCase = SaveWatchlistUseCase(fakeRepository)

        viewModel = CreateWatchlistViewModel(
            saveWatchlistUseCase = saveWatchlistUseCase,
            logger = logger
        )
    }

    @Test
    fun formInputIntents_updateUiStateAndFormValidity() = runTest {
        val futureTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000)

        viewModel.onIntent(CreateWatchlistUiIntent.TitleChanged("Artemis III Moon Watch"))
        viewModel.onIntent(CreateWatchlistUiIntent.AgencySelected("NASA"))
        viewModel.onIntent(CreateWatchlistUiIntent.PrioritySelected(Priority.HIGH))
        viewModel.onIntent(CreateWatchlistUiIntent.DateSelected(futureTime))

        val state = viewModel.uiState.value
        assertEquals("Artemis III Moon Watch", state.title)
        assertEquals("NASA", state.selectedAgency)
        assertEquals(Priority.HIGH, state.priority)
        assertTrue(state.isFormValid)
    }

    @Test
    fun saveClicked_whenValid_emitsWatchlistSavedAndNavigateBackEffects() = runTest {
        val futureTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000)

        viewModel.onIntent(CreateWatchlistUiIntent.TitleChanged("Starship IFT-7"))
        viewModel.onIntent(CreateWatchlistUiIntent.AgencySelected("SpaceX"))
        viewModel.onIntent(CreateWatchlistUiIntent.PrioritySelected(Priority.HIGH))
        viewModel.onIntent(CreateWatchlistUiIntent.DateSelected(futureTime))

        viewModel.uiEffect.test {
            viewModel.onIntent(CreateWatchlistUiIntent.SaveClicked)

            val effect1 = awaitItem()
            assertTrue(effect1 is CreateWatchlistUiEffect.WatchlistSaved)

            val effect2 = awaitItem()
            assertTrue(effect2 is CreateWatchlistUiEffect.NavigateBack)
        }
    }

    @Test
    fun saveClicked_onFailure_emitsShowSnackBarEffect() = runTest {
        fakeRepository.shouldFailInsert = true

        val futureTime = System.currentTimeMillis() + (24 * 60 * 60 * 1000)
        viewModel.onIntent(CreateWatchlistUiIntent.TitleChanged("Starship IFT-7"))
        viewModel.onIntent(CreateWatchlistUiIntent.AgencySelected("SpaceX"))
        viewModel.onIntent(CreateWatchlistUiIntent.DateSelected(futureTime))

        viewModel.uiEffect.test {
            viewModel.onIntent(CreateWatchlistUiIntent.SaveClicked)

            val effect = awaitItem()
            assertTrue(effect is CreateWatchlistUiEffect.ShowSnackBar)
        }
    }
}
