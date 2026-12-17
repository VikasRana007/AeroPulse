package com.vikas.domain.usecase

import com.vikas.testing.FakeArticleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RefreshArticlesUseCaseTest {

    private lateinit var fakeRepository: FakeArticleRepository
    private lateinit var refreshArticlesUseCase: RefreshArticlesUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeArticleRepository()
        refreshArticlesUseCase = RefreshArticlesUseCase(fakeRepository)
    }

    @Test
    fun invoke_success_returnsSuccessResult() = runTest {
        fakeRepository.shouldFailRefresh = false

        val result = refreshArticlesUseCase()

        assertTrue(result.isSuccess)
        assertEquals(1, fakeRepository.refreshCallCount)
    }

    @Test
    fun invoke_failure_returnsFailureResult() = runTest {
        fakeRepository.shouldFailRefresh = true

        val result = refreshArticlesUseCase()

        assertTrue(result.isFailure)
        assertEquals("Network error refreshing articles", result.exceptionOrNull()?.message)
    }
}
