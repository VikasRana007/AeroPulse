package com.vikas.domain.usecase

import app.cash.turbine.test
import com.vikas.domain.model.Article
import com.vikas.testing.FakeArticleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetArticlesUseCaseTest {

    private lateinit var fakeRepository: FakeArticleRepository
    private lateinit var getArticlesUseCase: GetArticlesUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeArticleRepository()
        getArticlesUseCase = GetArticlesUseCase(fakeRepository)
    }

    @Test
    fun invoke_returnsArticlesStreamFromRepository() = runTest {
        val testArticles = listOf(
            Article("1", "Starship News", "https://url1", "https://img1", "SpaceNews", "Summary 1", "2026-01-01", "2026-01-01"),
            Article("2", "Falcon Heavy", "https://url2", "https://img2", "NASA", "Summary 2", "2026-01-02", "2026-01-02")
        )
        fakeRepository.setArticles(testArticles)

        getArticlesUseCase().test {
            val list = awaitItem()
            assertEquals(2, list.size)
            assertEquals("Starship News", list[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun invoke_withNewsSiteFilter_returnsFilteredArticles() = runTest {
        val testArticles = listOf(
            Article("1", "Starship News", "https://url1", "https://img1", "SpaceNews", "Summary 1", "2026-01-01", "2026-01-01"),
            Article("2", "Falcon Heavy", "https://url2", "https://img2", "NASA", "Summary 2", "2026-01-02", "2026-01-02")
        )
        fakeRepository.setArticles(testArticles)

        getArticlesUseCase("NASA").test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals("Falcon Heavy", list[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
