package com.vikas.domain.repository

import com.vikas.domain.model.Article
import kotlinx.coroutines.flow.Flow

interface ArticleRepository {
    fun getArticlesStream(query: String? = null, newsSite: String? = null): Flow<List<Article>>
    fun getSavedArticlesStream(): Flow<List<Article>>
    suspend fun getArticleById(id: String): Result<Article>
    suspend fun toggleSaveArticle(articleId: String): Result<Boolean>
    suspend fun refreshArticles(): Result<Unit>
}
