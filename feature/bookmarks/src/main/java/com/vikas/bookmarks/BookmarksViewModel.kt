package com.vikas.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikas.bookmarks.contract.BookmarksReducer
import com.vikas.bookmarks.contract.BookmarksUiEffect
import com.vikas.bookmarks.contract.BookmarksUiIntent
import com.vikas.bookmarks.contract.BookmarksUiState
import com.vikas.domain.usecase.GetSavedArticlesUseCase
import com.vikas.domain.usecase.ToggleSaveArticleUseCase
import com.vikas.logger.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookmarksViewModel @Inject constructor(
    private val getSavedArticlesUseCase: GetSavedArticlesUseCase,
    private val toggleSaveArticleUseCase: ToggleSaveArticleUseCase,
    private val logger: AppLogger,
    private val reducer: BookmarksReducer = BookmarksReducer()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookmarksUiState())
    val uiState: StateFlow<BookmarksUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<BookmarksUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    init {
        observeSavedArticles()
    }

    private fun observeSavedArticles() {
        getSavedArticlesUseCase()
            .onEach { articles ->
                _uiState.value = _uiState.value.copy(
                    articles = articles,
                    isLoading = false
                )
            }
            .launchIn(viewModelScope)
    }

    fun onIntent(intent: BookmarksUiIntent) {
        val result = reducer.reduce(_uiState.value, intent)
        _uiState.value = result.state

        if (intent is BookmarksUiIntent.ToggleBookmarkClicked) {
            toggleBookmark(intent.articleId)
        }

        result.effect?.let { effect ->
            viewModelScope.launch {
                _uiEffect.send(effect)
            }
        }
    }

    private fun toggleBookmark(articleId: String) {
        viewModelScope.launch {
            toggleSaveArticleUseCase(articleId)
                .onSuccess { isSaved ->
                    val message = if (isSaved) "Article bookmarked" else "Bookmark removed"
                    _uiEffect.send(BookmarksUiEffect.ShowSnackBar(message))
                }
                .onFailure { error ->
                    logger.e("BookmarksViewModel", "Failed to toggle save for article $articleId", error)
                    _uiEffect.send(BookmarksUiEffect.ShowSnackBar(error.localizedMessage ?: "Failed to update bookmark"))
                }
        }
    }
}
