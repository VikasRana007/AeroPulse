package com.vikas.network.api

import com.vikas.network.model.ArticleDto
import com.vikas.network.model.PaginatedResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SpaceflightNewsApi {

    @GET("articles/")
    suspend fun getArticles(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("search") search: String? = null,
        @Query("news_site") newsSite: String? = null,
        @Query("ordering") ordering: String = "-published_at"
    ): PaginatedResponseDto<ArticleDto>

    @GET("articles/{id}/")
    suspend fun getArticleById(
        @Path("id") id: Int
    ): ArticleDto
}
