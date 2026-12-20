package com.vikas.detail

import app.cash.turbine.test
import com.vikas.detail.contract.DetailUiEffect
import com.vikas.detail.contract.DetailUiIntent
import com.vikas.detail.contract.DetailUiState
import com.vikas.domain.model.Article
import com.vikas.domain.usecase.GetArticleDetailUseCase
import com.vikas.domain.usecase.ToggleSaveArticleUseCase
import com.vikas.testing.FakeAppLogger
import com.vikas.testing.FakeArticleRepository
import com.vikas.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {

    @get:Rule
    @JvmField
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRepository: FakeArticleRepository
    private lateinit var logger: FakeAppLogger
    private lateinit var viewModel: DetailViewModel

    @Before
    fun setUp() {
        fakeRepository = FakeArticleRepository()
        logger = FakeAppLogger()
        val getArticleDetailUseCase = GetArticleDetailUseCase(fakeRepository)
        val toggleSaveArticleUseCase = ToggleSaveArticleUseCase(fakeRepository)

        viewModel = DetailViewModel(
            getArticleDetailUseCase = getArticleDetailUseCase,
            toggleSaveArticleUseCase = toggleSaveArticleUseCase,
            logger = logger
        )
    }

    @Test
    fun loadArticle_success_populatesArticleState() = runTest(mainDispatcherRule.testDispatcher) {
        val article = Article("101", "Artemis III Target", "https://url", "https://img", "NASA", "Summary", "2026-01-01", "2026-01-01")
        fakeRepository.setArticles(listOf(article))

        viewModel.uiState.test {
            assertEquals(DetailUiState(), awaitItem())

            viewModel.onIntent(DetailUiIntent.LoadArticle("101"))

            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)
            assertEquals("101", loadingState.articleId)

            testScheduler.advanceUntilIdle()

            val successState = awaitItem()
            assertFalse(successState.isLoading)
            assertNotNull(successState.article)
            assertEquals("Artemis III Target", successState.article?.title)
        }
    }

    @Test
    fun loadArticle_failure_setsErrorState() = runTest(mainDispatcherRule.testDispatcher) {
        fakeRepository.shouldFailGetById = true

        viewModel.uiState.test {
            assertEquals(DetailUiState(), awaitItem())

            viewModel.onIntent(DetailUiIntent.LoadArticle("999"))

            val loadingState = awaitItem()
            assertTrue(loadingState.isLoading)
            assertEquals("999", loadingState.articleId)

            testScheduler.advanceUntilIdle()

            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertEquals("Article not found: 999", errorState.error)
        }
    }

    @Test
    fun backClicked_emitsNavigateBackEffect() = runTest(mainDispatcherRule.testDispatcher) {
        viewModel.uiEffect.test {
            viewModel.onIntent(DetailUiIntent.BackClicked)
            val effect = awaitItem()
            assertTrue(effect is DetailUiEffect.NavigateBack)
        }
    }

    @Test
    fun toggleSaveClicked_togglesBookmarkInRepositoryAndEmitsSnackBarEffect() = runTest(mainDispatcherRule.testDispatcher) {
        val article = Article("101", "Artemis III Target", "https://url", "https://img", "NASA", "Summary", "2026-01-01", "2026-01-01", isSaved = false)
        fakeRepository.setArticles(listOf(article))

        viewModel.onIntent(DetailUiIntent.LoadArticle("101"))
        testScheduler.advanceUntilIdle()

        viewModel.uiEffect.test {
            viewModel.onIntent(DetailUiIntent.ToggleSaveClicked)
            testScheduler.advanceUntilIdle()

            val effect = awaitItem()
            assertTrue(effect is DetailUiEffect.ShowSnackBar)
            assertEquals("Article bookmarked", (effect as DetailUiEffect.ShowSnackBar).message)
            assertTrue(viewModel.uiState.value.isSaved)
        }
    }

    @Test
    fun openInBrowserClicked_withUrl_emitsOpenCustomTabEffect() = runTest(mainDispatcherRule.testDispatcher) {
        val article = Article("101", "Artemis III Target", "https://spaceflightnews.com/article", "https://img", "NASA", "Summary", "2026-01-01", "2026-01-01")
        fakeRepository.setArticles(listOf(article))

        viewModel.uiState.test {
            assertEquals(DetailUiState(), awaitItem())

            viewModel.onIntent(DetailUiIntent.LoadArticle("101"))
            awaitItem() // loading state

            testScheduler.advanceUntilIdle()
            awaitItem() // success state

            viewModel.uiEffect.test {
                viewModel.onIntent(DetailUiIntent.OpenInBrowserClicked)
                val effect = awaitItem()
                assertTrue(effect is DetailUiEffect.OpenCustomTab)
                assertEquals("https://spaceflightnews.com/article", (effect as DetailUiEffect.OpenCustomTab).url)
            }
        }
    }
}
