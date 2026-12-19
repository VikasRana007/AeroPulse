package com.vikas.bookmarks.contract

import com.vikas.domain.model.Article

data class BookmarksUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

sealed interface BookmarksUiIntent {
    data class ArticleClicked(val articleId: String) : BookmarksUiIntent
    data class ToggleBookmarkClicked(val articleId: String) : BookmarksUiIntent
    data object BackClicked : BookmarksUiIntent
}

sealed interface BookmarksUiEffect {
    data class NavigateToDetail(val articleId: String) : BookmarksUiEffect
    data object NavigateBack : BookmarksUiEffect
    data class ShowSnackBar(val message: String) : BookmarksUiEffect
}
