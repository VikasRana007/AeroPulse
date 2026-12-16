package com.vikas.detail.contract

import com.vikas.domain.model.Article

data class DetailUiState(
    val articleId: String = "",
    val article: Article? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

sealed interface DetailUiIntent {
    data class LoadArticle(val articleId: String) : DetailUiIntent
    data object ToggleSaveClicked : DetailUiIntent
    data object OpenInBrowserClicked : DetailUiIntent
    data object BackClicked : DetailUiIntent
}

sealed interface DetailUiEffect {
    data class OpenCustomTab(val url: String) : DetailUiEffect
    data object NavigateBack : DetailUiEffect
    data class ShowSnackBar(val message: String) : DetailUiEffect
}