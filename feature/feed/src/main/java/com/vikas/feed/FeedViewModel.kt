package com.vikas.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikas.domain.usecase.GetArticlesUseCase
import com.vikas.domain.usecase.RefreshArticlesUseCase
import com.vikas.domain.usecase.SearchArticlesUseCase
import com.vikas.feed.contract.FeedReducer
import com.vikas.feed.contract.FeedUiEffect
import com.vikas.feed.contract.FeedUiIntent
import com.vikas.feed.contract.FeedUiState
import com.vikas.logger.AppLogger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getArticlesUseCase: GetArticlesUseCase,
    private val searchArticlesUseCase: SearchArticlesUseCase,
    private val refreshArticlesUseCase: RefreshArticlesUseCase,
    private val logger: AppLogger,
    private val reducer: FeedReducer = FeedReducer()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private val _uiEffect = Channel<FeedUiEffect>(Channel.BUFFERED)
    val uiEffect = _uiEffect.receiveAsFlow()

    private val searchQueryFlow = MutableStateFlow("")

    init {
        _uiState.value = _uiState.value.copy(
            articlesStream = getArticlesUseCase()
        )
        refreshArticles()

        searchQueryFlow
            .debounce(350L.milliseconds)
            .distinctUntilChanged()
            .onEach { query ->
                val newStream = if (query.isNotBlank()) {
                    logger.d("FeedViewModel", "Debounced search query: $query")
                    searchArticlesUseCase(query)
                } else {
                    getArticlesUseCase(_uiState.value.selectedNewsSite)
                }
                _uiState.value = _uiState.value.copy(articlesStream = newStream)
            }
            .launchIn(viewModelScope)
    }

    fun onIntent(intent: FeedUiIntent) {
        val result = reducer.reduce(_uiState.value, intent)
        _uiState.value = result.state

        if (intent is FeedUiIntent.QueryChanged) {
            searchQueryFlow.value = intent.query
        }

        if (intent is FeedUiIntent.NewsSiteSelected) {
            _uiState.value = _uiState.value.copy(
                articlesStream = getArticlesUseCase(result.state.selectedNewsSite)
            )
        }

        if (intent is FeedUiIntent.RefreshTriggered) {
            refreshArticles()
        }

        result.effect?.let { effect ->
            viewModelScope.launch {
                _uiEffect.send(effect)
            }
        }
    }

    private fun refreshArticles() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            refreshArticlesUseCase()
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isRefreshing = false)
                }
                .onFailure { error ->
                    logger.e("FeedViewModel", "Failed to refresh articles", error)
                    _uiState.value = _uiState.value.copy(isRefreshing = false)
                    _uiEffect.send(FeedUiEffect.ShowSnackBar(error.localizedMessage ?: "Refresh failed"))
                }
        }
    }
}
