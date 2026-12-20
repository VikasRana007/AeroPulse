package com.vikas.uicomponents.navigation

sealed interface NavKey {
    data object Feed : NavKey
    data class ArticleDetail(val articleId: String) : NavKey
    data object CreateWatchlist : NavKey
    data object Bookmarks : NavKey
}