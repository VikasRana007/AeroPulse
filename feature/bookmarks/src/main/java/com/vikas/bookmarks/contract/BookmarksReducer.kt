package com.vikas.bookmarks.contract

import com.vikas.ui_components.mvi.ReduceResult
import javax.inject.Inject

class BookmarksReducer @Inject constructor() {

    fun reduce(currentState: BookmarksUiState, intent: BookmarksUiIntent): ReduceResult<BookmarksUiState, BookmarksUiEffect> {
        return when (intent) {
            is BookmarksUiIntent.ArticleClicked -> {
                ReduceResult(
                    state = currentState,
                    effect = BookmarksUiEffect.NavigateToDetail(articleId = intent.articleId)
                )
            }
            is BookmarksUiIntent.ToggleBookmarkClicked -> {
                ReduceResult(state = currentState)
            }
            is BookmarksUiIntent.BackClicked -> {
                ReduceResult(
                    state = currentState,
                    effect = BookmarksUiEffect.NavigateBack
                )
            }
        }
    }
}
