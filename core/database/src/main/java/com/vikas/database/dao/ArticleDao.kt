package com.vikas.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vikas.database.entity.ArticleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<ArticleEntity>)

    @Query("SELECT * FROM articles WHERE (:newsSite IS NULL OR newsSite = :newsSite) ORDER BY publishedAt DESC")
    fun getArticlesPagingSource(newsSite: String? = null): PagingSource<Int, ArticleEntity>

    @Query("SELECT * FROM articles WHERE (:newsSite IS NULL OR newsSite = :newsSite) ORDER BY publishedAt DESC")
    fun getArticlesStream(newsSite: String? = null): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE title LIKE '%' || :query || '%' OR summary LIKE '%' || :query || '%' ORDER BY publishedAt DESC")
    fun searchArticlesStream(query: String): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE isSaved = 1 ORDER BY publishedAt DESC")
    fun getSavedArticlesStream(): Flow<List<ArticleEntity>>

    @Query("SELECT * FROM articles WHERE id = :id LIMIT 1")
    suspend fun getArticleById(id: String): ArticleEntity?

    @Query("UPDATE articles SET isSaved = NOT isSaved WHERE id = :id")
    suspend fun toggleSaveArticle(id: String)

    @Query("DELETE FROM articles")
    suspend fun clearAllArticles()
}
