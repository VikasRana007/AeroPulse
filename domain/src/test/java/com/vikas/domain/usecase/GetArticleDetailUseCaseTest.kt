package com.vikas.domain.usecase

import com.vikas.domain.model.Article
import com.vikas.testing.FakeArticleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GetArticleDetailUseCaseTest {

    private lateinit var fakeRepository: FakeArticleRepository
    private lateinit var getArticleDetailUseCase: GetArticleDetailUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeArticleRepository()
        getArticleDetailUseCase = GetArticleDetailUseCase(fakeRepository)
    }

    @Test
    fun invoke_existingId_returnsSuccessWithArticle() = runTest {
        val article = Article("101", "James Webb Deep Field", "https://url", "https://img", "NASA", "Deep space image", "2026-01-01", "2026-01-01")
        fakeRepository.setArticles(listOf(article))

        val result = getArticleDetailUseCase("101")

        assertTrue(result.isSuccess)
        assertEquals("James Webb Deep Field", result.getOrNull()?.title)
    }

    @Test
    fun invoke_nonExistingId_returnsFailure() = runTest {
        val result = getArticleDetailUseCase("999")

        assertTrue(result.isFailure)
    }
}
