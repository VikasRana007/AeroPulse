package com.vikas.feed.contract

import com.vikas.ui_components.mvi.ReduceResult
import javax.inject.Inject

class FeedReducer @Inject constructor() {

    fun reduce(currentState: FeedUiState, intent: FeedUiIntent): ReduceResult<FeedUiState, FeedUiEffect> {
        return when (intent) {
            is FeedUiIntent.QueryChanged -> {
                ReduceResult(
                    state = currentState.copy(
                        query = intent.query,
                        isSearchActive = intent.query.isNotBlank()
                    )
                )
            }
            is FeedUiIntent.NewsSiteSelected -> {
                val newSite = if (currentState.selectedNewsSite == intent.newsSite) null else intent.newsSite
                ReduceResult(
                    state = currentState.copy(selectedNewsSite = newSite)
                )
            }
            is FeedUiIntent.RefreshTriggered -> {
                ReduceResult(
                    state = currentState.copy(isRefreshing = true)
                )
            }
            is FeedUiIntent.ArticleClicked -> {
                ReduceResult(
                    state = currentState,
                    effect = FeedUiEffect.NavigateToDetail(articleId = intent.articleId)
                )
            }
            is FeedUiIntent.CreateWatchlistClicked -> {
                ReduceResult(
                    state = currentState,
                    effect = FeedUiEffect.NavigateToCreateWatchlist
                )
            }
        }
    }
}
