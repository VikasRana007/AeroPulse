package com.vikas.bookmarks

import app.cash.turbine.test
import com.vikas.bookmarks.contract.BookmarksUiEffect
import com.vikas.bookmarks.contract.BookmarksUiIntent
import com.vikas.domain.model.Article
import com.vikas.domain.usecase.GetSavedArticlesUseCase
import com.vikas.domain.usecase.ToggleSaveArticleUseCase
import com.vikas.testing.FakeAppLogger
import com.vikas.testing.FakeArticleRepository
import com.vikas.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class BookmarksViewModelTest {

    @get:Rule
    @JvmField
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepository: FakeArticleRepository
    private lateinit var logger: FakeAppLogger
    private lateinit var getSavedArticlesUseCase: GetSavedArticlesUseCase
    private lateinit var toggleSaveArticleUseCase: ToggleSaveArticleUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeArticleRepository()
        logger = FakeAppLogger()
        getSavedArticlesUseCase = GetSavedArticlesUseCase(fakeRepository)
        toggleSaveArticleUseCase = ToggleSaveArticleUseCase(fakeRepository)
    }

    private fun createViewModel(): BookmarksViewModel {
        return BookmarksViewModel(
            getSavedArticlesUseCase = getSavedArticlesUseCase,
            toggleSaveArticleUseCase = toggleSaveArticleUseCase,
            logger = logger
        )
    }

    @Test
    fun observeSavedArticles_updatesUiStateWithBookmarkedArticles() = runTest(mainDispatcherRule.testDispatcher) {
        val article1 = Article("1", "Saved Starship", "https://url1", "https://img1", "SpaceNews", "Summary 1", "2026-01-01", "2026-01-01", isSaved = true)
        val article2 = Article("2", "Unsaved Falcon", "https://url2", "https://img2", "NASA", "Summary 2", "2026-01-02", "2026-01-02", isSaved = false)
        fakeRepository.setArticles(listOf(article1, article2))

        val viewModel = createViewModel()
        testScheduler.advanceUntilIdle()

        viewModel.uiState.test {
            val loadedState = awaitItem()
            assertFalse(loadedState.isLoading)
            assertEquals(1, loadedState.articles.size)
            assertEquals("Saved Starship", loadedState.articles[0].title)
        }
    }

    @Test
    fun articleClicked_emitsNavigateToDetailEffect() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.uiEffect.test {
            viewModel.onIntent(BookmarksUiIntent.ArticleClicked("101"))
            val effect = awaitItem()
            assertTrue(effect is BookmarksUiEffect.NavigateToDetail)
            assertEquals("101", (effect as BookmarksUiEffect.NavigateToDetail).articleId)
        }
    }

    @Test
    fun backClicked_emitsNavigateBackEffect() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = createViewModel()
        viewModel.uiEffect.test {
            viewModel.onIntent(BookmarksUiIntent.BackClicked)
            val effect = awaitItem()
            assertTrue(effect is BookmarksUiEffect.NavigateBack)
        }
    }

    @Test
    fun toggleBookmarkClicked_togglesStateAndEmitsShowSnackBarEffect() = runTest(mainDispatcherRule.testDispatcher) {
        val article = Article("101", "Bookmarked Launch", "https://url", "https://img", "NASA", "Summary", "2026", "2026", isSaved = true)
        fakeRepository.setArticles(listOf(article))

        val viewModel = createViewModel()
        testScheduler.advanceUntilIdle()

        viewModel.uiEffect.test {
            viewModel.onIntent(BookmarksUiIntent.ToggleBookmarkClicked("101"))
            testScheduler.advanceUntilIdle()

            val effect = awaitItem()
            assertTrue(effect is BookmarksUiEffect.ShowSnackBar)
            assertEquals("Bookmark removed", (effect as BookmarksUiEffect.ShowSnackBar).message)
        }
    }
}
