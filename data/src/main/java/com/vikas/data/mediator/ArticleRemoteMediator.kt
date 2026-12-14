package com.vikas.data.mediator

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.vikas.data.mapper.toEntity
import com.vikas.database.AeroPulseDatabase
import com.vikas.database.entity.ArticleEntity
import com.vikas.database.entity.ArticleRemoteKeysEntity
import com.vikas.network.api.SpaceflightNewsApi
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalPagingApi::class)
class ArticleRemoteMediator(
    private val api: SpaceflightNewsApi,
    private val database: AeroPulseDatabase,
    private val newsSite: String? = null
) : RemoteMediator<Int, ArticleEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ArticleEntity>
    ): MediatorResult {
        return try {
            val offset = when (loadType) {
                LoadType.REFRESH -> {
                    val remoteKeys = getRemoteKeyClosestToPosition(state)
                    remoteKeys?.nextKey?.minus(state.config.pageSize) ?: 0
                }
                LoadType.PREPEND -> {
                    val remoteKeys = getRemoteKeyForFirstItem(state)
                    val prevKey = remoteKeys?.prevKey
                        ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                    prevKey
                }
                LoadType.APPEND -> {
                    val remoteKeys = getRemoteKeyForLastItem(state)
                    val nextKey = remoteKeys?.nextKey
                        ?: return MediatorResult.Success(endOfPaginationReached = remoteKeys != null)
                    nextKey
                }
            }

            val response = api.getArticles(
                limit = state.config.pageSize,
                offset = offset,
                newsSite = newsSite
            )

            val articles = response.results
            val endOfPaginationReached = articles.isEmpty() || response.next == null

            database.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    database.remoteKeysDao().clearRemoteKeys()
                    database.articleDao().clearAllArticles()
                }

                val prevKey = if (offset == 0) null else offset - state.config.pageSize
                val nextKey = if (endOfPaginationReached) null else offset + state.config.pageSize

                val keys = articles.map { article ->
                    ArticleRemoteKeysEntity(
                        articleId = article.id.toString(),
                        prevKey = prevKey,
                        nextKey = nextKey
                    )
                }

                database.remoteKeysDao().insertAll(keys)
                database.articleDao().insertArticles(articles.map { it.toEntity() })
            }

            MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (e: IOException) {
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            MediatorResult.Error(e)
        }
    }

    private suspend fun getRemoteKeyForLastItem(state: PagingState<Int, ArticleEntity>): ArticleRemoteKeysEntity? {
        return state.pages.lastOrNull { it.data.isNotEmpty() }?.data?.lastOrNull()?.let { article ->
            database.remoteKeysDao().getRemoteKeyByArticleId(article.id)
        }
    }

    private suspend fun getRemoteKeyForFirstItem(state: PagingState<Int, ArticleEntity>): ArticleRemoteKeysEntity? {
        return state.pages.firstOrNull { it.data.isNotEmpty() }?.data?.firstOrNull()?.let { article ->
            database.remoteKeysDao().getRemoteKeyByArticleId(article.id)
        }
    }

    private suspend fun getRemoteKeyClosestToPosition(state: PagingState<Int, ArticleEntity>): ArticleRemoteKeysEntity? {
        return state.anchorPosition?.let { position ->
            state.closestItemToPosition(position)?.id?.let { articleId ->
                database.remoteKeysDao().getRemoteKeyByArticleId(articleId)
            }
        }
    }
}
