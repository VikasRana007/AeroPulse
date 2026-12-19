package com.vikas.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikas.detail.contract.DetailReducer
import com.vikas.detail.contract.DetailUiEffect
import com.vikas.detail.contract.DetailUiIntent
import com.vikas.detail.contract.DetailUiState
import com.vikas.domain.usecase.GetArticleDetailUseCase
import com.vikas.domain.usecase.ToggleSaveArticleUseCase
import com.vikas.logger.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getArticleDetailUseCase: GetArticleDetailUseCase,
    private val toggleSaveArticleUseCase: ToggleSaveArticleUseCase,
    private val logger: AppLogger,
    private val reducer: DetailReducer = DetailReducer()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<DetailUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    fun onIntent(intent: DetailUiIntent) {
        val result = reducer.reduce(_uiState.value, intent)
        _uiState.value = result.state

        if (intent is DetailUiIntent.LoadArticle) {
            loadArticle(intent.articleId)
        }

        if (intent is DetailUiIntent.ToggleSaveClicked) {
            toggleBookmark()
        }

        result.effect?.let { effect ->
            viewModelScope.launch {
                _uiEffect.send(effect)
            }
        }
    }

    private fun loadArticle(articleId: String) {
        viewModelScope.launch {
            getArticleDetailUseCase(articleId)
                .onSuccess { article ->
                    _uiState.value = _uiState.value.copy(
                        articleId = article.id,
                        article = article,
                        isSaved = article.isSaved,
                        isLoading = false
                    )
                }
                .onFailure { error ->
                    logger.e("DetailViewModel", "Error loading article $articleId", error)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.localizedMessage ?: "Failed to load article detail"
                    )
                }
        }
    }

    private fun toggleBookmark() {
        val currentArticleId = _uiState.value.articleId.ifBlank { _uiState.value.article?.id ?: "" }
        if (currentArticleId.isBlank()) return

        viewModelScope.launch {
            toggleSaveArticleUseCase(currentArticleId)
                .onSuccess { isSaved ->
                    logger.i("DetailViewModel", "Toggled bookmark for $currentArticleId: isSaved=$isSaved")
                    _uiState.value = _uiState.value.copy(
                        isSaved = isSaved,
                        article = _uiState.value.article?.copy(isSaved = isSaved)
                    )
                }
                .onFailure { error ->
                    logger.e("DetailViewModel", "Failed to toggle bookmark for $currentArticleId", error)
                    _uiState.value = _uiState.value.copy(
                        isSaved = !(_uiState.value.isSaved),
                        article = _uiState.value.article?.copy(isSaved = !(_uiState.value.isSaved))
                    )
                    _uiEffect.send(DetailUiEffect.ShowSnackBar(error.localizedMessage ?: "Failed to update bookmark"))
                }
        }
    }
}
