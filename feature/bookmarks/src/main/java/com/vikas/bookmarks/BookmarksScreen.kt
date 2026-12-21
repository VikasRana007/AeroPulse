package com.vikas.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vikas.bookmarks.contract.BookmarksUiEffect
import com.vikas.bookmarks.contract.BookmarksUiIntent
import com.vikas.bookmarks.contract.BookmarksUiState
import com.vikas.uicomponents.R
import com.vikas.uicomponents.component.AeroPulseTitleText
import com.vikas.uicomponents.component.ArticleCardItem
import com.vikas.uicomponents.component.EmptyStateContent
import com.vikas.uicomponents.component.ShimmerArticleCard
import com.vikas.uicomponents.util.animateScrollEntrance
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    viewModel: BookmarksViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collectLatest { effect ->
            when (effect) {
                is BookmarksUiEffect.NavigateToDetail -> onNavigateToDetail(effect.articleId)
                is BookmarksUiEffect.NavigateBack -> onNavigateBack()
                is BookmarksUiEffect.ShowSnackBar -> snackBarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { AeroPulseTitleText(stringResource(R.string.bookmarks_title)) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onIntent(BookmarksUiIntent.BackClicked) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValues ->
        BookmarksContent(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun BookmarksContent(
    state: BookmarksUiState,
    onIntent: (BookmarksUiIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.isLoading -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(3) {
                        ShimmerArticleCard()
                    }
                }
            }
            state.articles.isEmpty() -> {
                EmptyStateContent(
                    title = stringResource(R.string.no_bookmarks_title),
                    subtitle = stringResource(R.string.no_bookmarks_subtitle)
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = state.articles,
                        key = { it.id }
                    ) { article ->
                        ArticleCardItem(
                            article = article,
                            onClick = { onIntent(BookmarksUiIntent.ArticleClicked(article.id)) },
                            onBookmarkToggle = { onIntent(BookmarksUiIntent.ToggleBookmarkClicked(article.id)) },
                            modifier = Modifier
                                .animateItem()
                                .animateScrollEntrance()
                        )
                    }
                }
            }
        }
    }
}
