package com.vikas.domain.usecase

import app.cash.turbine.test
import com.vikas.domain.model.Article
import com.vikas.testing.FakeArticleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SearchArticlesUseCaseTest {

    private lateinit var fakeRepository: FakeArticleRepository
    private lateinit var searchArticlesUseCase: SearchArticlesUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeArticleRepository()
        searchArticlesUseCase = SearchArticlesUseCase(fakeRepository)
    }

    @Test
    fun invoke_filtersArticlesBySearchQuery() = runTest {
        val testArticles = listOf(
            Article("1", "Artemis III Update", "https://url1", "https://img1", "SpaceNews", "Moon mission", "2026-01-01", "2026-01-01"),
            Article("2", "Starlink Launch", "https://url2", "https://img2", "SpaceX", "Satellite internet", "2026-01-02", "2026-01-02")
        )
        fakeRepository.setArticles(testArticles)

        searchArticlesUseCase("Artemis").test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals("Artemis III Update", list[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
