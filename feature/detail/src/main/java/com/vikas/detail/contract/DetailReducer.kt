package com.vikas.detail.contract

import com.vikas.ui_components.mvi.ReduceResult
import javax.inject.Inject

class DetailReducer @Inject constructor() {

    fun reduce(currentState: DetailUiState, intent: DetailUiIntent): ReduceResult<DetailUiState, DetailUiEffect> {
        return when (intent) {
            is DetailUiIntent.LoadArticle -> {
                ReduceResult(
                    state = currentState.copy(
                        articleId = intent.articleId,
                        isLoading = true,
                        error = null
                    )
                )
            }
            is DetailUiIntent.ToggleSaveClicked -> {
                val newSaveState = !currentState.isSaved
                ReduceResult(
                    state = currentState.copy(
                        isSaved = newSaveState,
                        article = currentState.article?.copy(isSaved = newSaveState)
                    ),
                    effect = DetailUiEffect.ShowSnackBar(
                        if (newSaveState) "Article bookmarked" else "Bookmark removed"
                    )
                )
            }
            is DetailUiIntent.OpenInBrowserClicked -> {
                val url = currentState.article?.url
                if (!url.isNullOrBlank()) {
                    ReduceResult(
                        state = currentState,
                        effect = DetailUiEffect.OpenCustomTab(url = url)
                    )
                } else {
                    ReduceResult(
                        state = currentState,
                        effect = DetailUiEffect.ShowSnackBar("Article URL is not available")
                    )
                }
            }
            is DetailUiIntent.BackClicked -> {
                ReduceResult(
                    state = currentState,
                    effect = DetailUiEffect.NavigateBack
                )
            }
        }
    }
}
