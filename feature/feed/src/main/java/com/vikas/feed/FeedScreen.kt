package com.vikas.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vikas.feed.components.FeedSearchBar
import com.vikas.feed.components.NewsSiteFilterRow
import com.vikas.feed.contract.FeedUiEffect
import com.vikas.feed.contract.FeedUiIntent
import com.vikas.feed.contract.FeedUiState
import com.vikas.uicomponents.R
import com.vikas.uicomponents.component.AeroPulseTitleText
import com.vikas.uicomponents.component.ArticleCardItem
import com.vikas.uicomponents.component.EmptyStateContent
import com.vikas.uicomponents.util.animateScrollEntrance
import com.vikas.uicomponents.util.bounceEffect
import com.vikas.uicomponents.util.rememberBounceAnimationState
import com.vikas.uicomponents.util.rememberCollapsingHeaderState
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    viewModel: FeedViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToCreateWatchlist: () -> Unit,
    onNavigateToBookmarks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val snackBarHostState = remember { SnackbarHostState() }
    val bounceState = rememberBounceAnimationState(totalCycles = 5)

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collectLatest { effect ->
            when (effect) {
                is FeedUiEffect.NavigateToDetail -> onNavigateToDetail(effect.articleId)
                is FeedUiEffect.NavigateToCreateWatchlist -> onNavigateToCreateWatchlist()
                is FeedUiEffect.ShowSnackBar -> snackBarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { AeroPulseTitleText(stringResource(R.string.app_title)) },
                actions = {
                    IconButton(onClick = onNavigateToBookmarks) {
                        Icon(
                            imageVector = Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.bookmarks_icon_desc)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onIntent(FeedUiIntent.CreateWatchlistClicked) },
                containerColor = Color(0xFF6650A4),
                contentColor = Color.White,
                modifier = Modifier.bounceEffect(bounceState)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Create Watchlist")
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackBarHostState) }
    ) { paddingValues ->
        FeedContent(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedContent(
    state: FeedUiState,
    onIntent: (FeedUiIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val articles by state.articlesStream.collectAsState(initial = emptyList())
    val refreshState = rememberPullToRefreshState()
    val listState = rememberLazyListState()
    val isHeaderVisible = rememberCollapsingHeaderState(listState = listState)

    Column(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = isHeaderVisible,
            enter = expandVertically(animationSpec = tween(250)) + fadeIn(animationSpec = tween(250)),
            exit = shrinkVertically(animationSpec = tween(250)) + fadeOut(animationSpec = tween(250))
        ) {
            Column {
                FeedSearchBar(
                    query = state.query,
                    onQueryChange = { onIntent(FeedUiIntent.QueryChanged(it)) }
                )

                NewsSiteFilterRow(
                    selectedSite = state.selectedNewsSite,
                    onSiteSelected = { onIntent(FeedUiIntent.NewsSiteSelected(it)) }
                )
            }
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onIntent(FeedUiIntent.RefreshTriggered) },
            state = refreshState,
            modifier = Modifier.fillMaxSize()
        ) {
            if (articles.isEmpty()) {
                EmptyStateContent(
                    title = "No Articles Found",
                    subtitle = if (state.query.isNotBlank()) "No matching articles for '${state.query}'." else "Pull down to refresh space news."
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items = articles, key = { article -> article.id }) { article ->
                        ArticleCardItem(
                            article = article,
                            onClick = { onIntent(FeedUiIntent.ArticleClicked(article.id)) },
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
