package com.vikas.data.repository

import com.vikas.data.mapper.toDomain
import com.vikas.data.mapper.toEntity
import com.vikas.database.dao.ArticleDao
import com.vikas.domain.model.Article
import com.vikas.domain.repository.ArticleRepository
import com.vikas.logger.AppLogger
import com.vikas.network.api.SpaceflightNewsApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArticleRepositoryImpl @Inject constructor(
    private val api: SpaceflightNewsApi,
    private val articleDao: ArticleDao,
    private val logger: AppLogger
) : ArticleRepository {

    override fun getArticlesStream(query: String?, newsSite: String?): Flow<List<Article>> {
        return if (!query.isNullOrBlank()) {
            articleDao.searchArticlesStream(query.trim()).map { entities ->
                entities.map { it.toDomain() }
            }
        } else {
            articleDao.getArticlesStream(newsSite).map { entities ->
                entities.map { it.toDomain() }
            }
        }
    }

    override fun getSavedArticlesStream(): Flow<List<Article>> {
        return articleDao.getSavedArticlesStream().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getArticleById(id: String): Result<Article> = runCatching {
        val cachedEntity = articleDao.getArticleById(id)
        if (cachedEntity != null) {
            cachedEntity.toDomain()
        } else {
            val remoteDto = api.getArticleById(id.toInt())
            val entity = remoteDto.toEntity()
            articleDao.insertArticles(listOf(entity))
            entity.toDomain()
        }
    }.onFailure { e ->
        logger.e("ArticleRepositoryImpl", "Failed to fetch article $id", e)
    }

    override suspend fun toggleSaveArticle(articleId: String): Result<Boolean> = runCatching {
        articleDao.toggleSaveArticle(articleId)
        val updated = articleDao.getArticleById(articleId)
        updated?.isSaved ?: false
    }.onFailure { e ->
        logger.e("ArticleRepositoryImpl", "Failed to toggle save for article $articleId", e)
    }

    override suspend fun refreshArticles(): Result<Unit> = runCatching {
        val response = api.getArticles(limit = 20, offset = 0)
        val entities = response.results.map { it.toEntity() }
        articleDao.insertArticles(entities)
    }.onFailure { e ->
        logger.e("ArticleRepositoryImpl", "Failed to refresh articles from network", e)
    }
}
