package com.vikas.feed

import app.cash.turbine.test
import com.vikas.domain.model.Article
import com.vikas.domain.usecase.GetArticlesUseCase
import com.vikas.domain.usecase.RefreshArticlesUseCase
import com.vikas.domain.usecase.SearchArticlesUseCase
import com.vikas.feed.contract.FeedUiEffect
import com.vikas.feed.contract.FeedUiIntent
import com.vikas.testing.FakeAppLogger
import com.vikas.testing.FakeArticleRepository
import com.vikas.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {

    @get:Rule
    @JvmField
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepository: FakeArticleRepository
    private lateinit var logger: FakeAppLogger
    private lateinit var viewModel: FeedViewModel

    @Before
    fun setUp() {
        fakeRepository = FakeArticleRepository()
        logger = FakeAppLogger()

        val getArticlesUseCase = GetArticlesUseCase(fakeRepository)
        val searchArticlesUseCase = SearchArticlesUseCase(fakeRepository)
        val refreshArticlesUseCase = RefreshArticlesUseCase(fakeRepository)

        viewModel = FeedViewModel(
            getArticlesUseCase = getArticlesUseCase,
            searchArticlesUseCase = searchArticlesUseCase,
            refreshArticlesUseCase = refreshArticlesUseCase,
            logger = logger
        )
    }

    @Test
    fun init_refreshesArticlesAndLoadsStream() = runTest(mainDispatcherRule.testDispatcher) {
        val testArticles = listOf(
            Article("1", "Starship Flight 7", "https://url1", "https://img1", "SpaceNews", "Summary 1", "2026-01-01", "2026-01-01")
        )
        fakeRepository.setArticles(testArticles)
        advanceUntilIdle()

        viewModel.uiState.value.articlesStream.test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals("Starship Flight 7", list[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun queryChanged_debouncesAndUpdatesArticlesStream() = runTest(mainDispatcherRule.testDispatcher) {
        val testArticles = listOf(
            Article("1", "Starship Launch", "https://url1", "https://img1", "SpaceNews", "Summary 1", "2026-01-01", "2026-01-01"),
            Article("2", "Artemis Mission", "https://url2", "https://img2", "NASA", "Summary 2", "2026-01-02", "2026-01-02")
        )
        fakeRepository.setArticles(testArticles)

        viewModel.uiState.test {
            awaitItem()

            viewModel.onIntent(FeedUiIntent.QueryChanged("Starship"))
            val queryState = awaitItem()
            assertEquals("Starship", queryState.query)

            advanceTimeBy(400L)
            advanceUntilIdle()

            val debouncedState = awaitItem()
            debouncedState.articlesStream.test {
                val list = awaitItem()
                assertEquals(1, list.size)
                assertEquals("Starship Launch", list[0].title)
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    @Test
    fun newsSiteSelected_filtersStreamByNewsSite() = runTest(mainDispatcherRule.testDispatcher) {
        val testArticles = listOf(
            Article("1", "Starship Launch", "https://url1", "https://img1", "SpaceNews", "Summary 1", "2026-01-01", "2026-01-01"),
            Article("2", "Artemis Mission", "https://url2", "https://img2", "NASA", "Summary 2", "2026-01-02", "2026-01-02")
        )
        fakeRepository.setArticles(testArticles)

        viewModel.onIntent(FeedUiIntent.NewsSiteSelected("NASA"))
        advanceUntilIdle()

        viewModel.uiState.value.articlesStream.test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals("Artemis Mission", list[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun articleClicked_emitsNavigateToDetailEffect() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.uiEffect.test {
            viewModel.onIntent(FeedUiIntent.ArticleClicked("101"))
            val effect = awaitItem()
            assertTrue(effect is FeedUiEffect.NavigateToDetail)
            assertEquals("101", (effect as FeedUiEffect.NavigateToDetail).articleId)
        }
    }

    @Test
    fun createWatchlistClicked_emitsNavigateToCreateWatchlistEffect() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.uiEffect.test {
            viewModel.onIntent(FeedUiIntent.CreateWatchlistClicked)
            val effect = awaitItem()
            assertTrue(effect is FeedUiEffect.NavigateToCreateWatchlist)
        }
    }

    @Test
    fun refreshTriggered_failure_emitsShowSnackBarEffect() = runTest(mainDispatcherRule.testDispatcher) {
        fakeRepository.shouldFailRefresh = true

        viewModel.uiEffect.test {
            viewModel.onIntent(FeedUiIntent.RefreshTriggered)
            advanceUntilIdle()
            val effect = awaitItem()
            assertTrue(effect is FeedUiEffect.ShowSnackBar)
        }
    }
}
