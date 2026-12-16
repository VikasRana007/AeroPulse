package com.vikas.feed.contract

import com.vikas.domain.model.Article
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class FeedUiState(
    val query: String = "",
    val selectedNewsSite: String? = null,
    val isRefreshing: Boolean = false,
    val isSearchActive: Boolean = false,
    val articlesStream: Flow<List<Article>> = emptyFlow()
)

sealed interface FeedUiIntent {
    data class QueryChanged(val query: String) : FeedUiIntent
    data class NewsSiteSelected(val newsSite: String?) : FeedUiIntent
    data object RefreshTriggered : FeedUiIntent
    data class ArticleClicked(val articleId: String) : FeedUiIntent
    data object CreateWatchlistClicked : FeedUiIntent
}

sealed interface FeedUiEffect {
    data class NavigateToDetail(val articleId: String) : FeedUiEffect
    data object NavigateToCreateWatchlist : FeedUiEffect
    data class ShowSnackBar(val message: String) : FeedUiEffect
}