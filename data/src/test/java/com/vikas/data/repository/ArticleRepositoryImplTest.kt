package com.vikas.data.repository

import androidx.paging.PagingSource
import app.cash.turbine.test
import com.vikas.database.dao.ArticleDao
import com.vikas.database.entity.ArticleEntity
import com.vikas.network.api.SpaceflightNewsApi
import com.vikas.network.model.ArticleDto
import com.vikas.network.model.PaginatedResponseDto
import com.vikas.testing.FakeAppLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ArticleRepositoryImplTest {

    private lateinit var fakeDao: FakeArticleDao
    private lateinit var fakeApi: FakeSpaceflightNewsApi
    private lateinit var logger: FakeAppLogger
    private lateinit var repository: ArticleRepositoryImpl

    @Before
    fun setUp() {
        fakeDao = FakeArticleDao()
        fakeApi = FakeSpaceflightNewsApi()
        logger = FakeAppLogger()
        repository = ArticleRepositoryImpl(fakeApi, fakeDao, logger)
    }

    @Test
    fun getArticlesStream_returnsMappedDomainModels() = runTest {
        val entity = ArticleEntity(
            id = "1",
            title = "Starship Flight 7",
            url = "https://url",
            imageUrl = "https://img",
            newsSite = "SpaceNews",
            summary = "Summary",
            publishedAt = "2026-01-01",
            updatedAt = "2026-01-01"
        )
        fakeDao.insertArticles(listOf(entity))

        repository.getArticlesStream().test {
            val list = awaitItem()
            assertEquals(1, list.size)
            assertEquals("Starship Flight 7", list[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun getArticleById_fromCache_returnsCachedArticle() = runTest {
        val entity = ArticleEntity("101", "Cached Title", "https://url", "https://img", "NASA", "Summary", "2026", "2026")
        fakeDao.insertArticles(listOf(entity))

        val result = repository.getArticleById("101")

        assertTrue(result.isSuccess)
        assertEquals("Cached Title", result.getOrNull()?.title)
    }

    @Test
    fun refreshArticles_fetchesFromApiAndInsertsToDao() = runTest {
        val dto = ArticleDto(
            id = 200,
            title = "Remote Article",
            url = "https://url",
            imageUrl = "https://img",
            newsSite = "NASA",
            summary = "Summary",
            publishedAt = "2026",
            updatedAt = "2026"
        )
        fakeApi.articlesToReturn = listOf(dto)

        val result = repository.refreshArticles()

        assertTrue(result.isSuccess)
        assertEquals(1, fakeDao.insertedCount)
    }
}

private class FakeArticleDao : ArticleDao {
    private val flow = MutableStateFlow<List<ArticleEntity>>(emptyList())
    var insertedCount = 0

    override suspend fun insertArticles(articles: List<ArticleEntity>) {
        insertedCount += articles.size
        flow.value = articles
    }

    override fun getArticlesPagingSource(newsSite: String?): PagingSource<Int, ArticleEntity> {
        throw UnsupportedOperationException()
    }

    override fun getArticlesStream(newsSite: String?): Flow<List<ArticleEntity>> {
        return flow.map { list ->
            if (newsSite == null) list else list.filter { it.newsSite == newsSite }
        }
    }

    override fun searchArticlesStream(query: String): Flow<List<ArticleEntity>> {
        return flow.map { list ->
            list.filter { it.title.contains(query, ignoreCase = true) || it.summary.contains(query, ignoreCase = true) }
        }
    }

    override fun getSavedArticlesStream(): Flow<List<ArticleEntity>> {
        return flow.map { list -> list.filter { it.isSaved } }
    }

    override suspend fun getArticleById(id: String): ArticleEntity? {
        return flow.value.find { it.id == id }
    }

    override suspend fun toggleSaveArticle(id: String) {
        val list = flow.value.toMutableList()
        val index = list.indexOfFirst { it.id == id }
        if (index != -1) {
            list[index] = list[index].copy(isSaved = !list[index].isSaved)
            flow.value = list
        }
    }

    override suspend fun clearAllArticles() {
        flow.value = emptyList()
    }
}

private class FakeSpaceflightNewsApi : SpaceflightNewsApi {
    var articlesToReturn = emptyList<ArticleDto>()

    override suspend fun getArticles(
        limit: Int,
        offset: Int,
        search: String?,
        newsSite: String?,
        ordering: String
    ): PaginatedResponseDto<ArticleDto> {
        return PaginatedResponseDto(
            count = articlesToReturn.size,
            next = null,
            previous = null,
            results = articlesToReturn
        )
    }

    override suspend fun getArticleById(id: Int): ArticleDto {
        return articlesToReturn.find { it.id == id }
            ?: throw IllegalStateException("Article not found: $id")
    }
}
