package com.vikas.testing

import com.vikas.domain.model.Article
import com.vikas.domain.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeArticleRepository : ArticleRepository {
    private val articlesFlow = MutableStateFlow<List<Article>>(emptyList())
    var shouldFailRefresh = false
    var shouldFailGetById = false
    var refreshCallCount = 0

    fun setArticles(articles: List<Article>) {
        articlesFlow.value = articles
    }

    override fun getArticlesStream(query: String?, newsSite: String?): Flow<List<Article>> {
        return articlesFlow.map { list ->
            list.filter { article ->
                val matchesQuery = query.isNullOrEmpty() ||
                    article.title.contains(query, ignoreCase = true) ||
                    article.summary.contains(query, ignoreCase = true)
                val matchesNewsSite = newsSite.isNullOrEmpty() ||
                    article.newsSite.equals(newsSite, ignoreCase = true)
                matchesQuery && matchesNewsSite
            }
        }
    }

    override fun getSavedArticlesStream(): Flow<List<Article>> {
        return articlesFlow.map { list ->
            list.filter { it.isSaved }
        }
    }

    override suspend fun getArticleById(id: String): Result<Article> {
        if (shouldFailGetById) {
            return Result.failure(IllegalStateException("Article not found: $id"))
        }
        val article = articlesFlow.value.find { it.id == id }
            ?: return Result.failure(IllegalStateException("Article not found: $id"))
        return Result.success(article)
    }

    override suspend fun toggleSaveArticle(articleId: String): Result<Boolean> {
        val currentList = articlesFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == articleId }
        if (index == -1) return Result.failure(IllegalStateException("Article not found"))
        val updated = currentList[index].copy(isSaved = !currentList[index].isSaved)
        currentList[index] = updated
        articlesFlow.value = currentList
        return Result.success(updated.isSaved)
    }

    override suspend fun refreshArticles(): Result<Unit> {
        refreshCallCount++
        return if (shouldFailRefresh) {
            Result.failure(RuntimeException("Network error refreshing articles"))
        } else {
            Result.success(Unit)
        }
    }
}
