package com.vikas.aeropulse

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.vikas.aeropulse.ui.theme.AeroPulseTheme
import com.vikas.bookmarks.BookmarksScreen
import com.vikas.bookmarks.BookmarksViewModel
import com.vikas.create.CreateWatchlistScreen
import com.vikas.create.CreateWatchlistViewModel
import com.vikas.detail.DetailScreen
import com.vikas.detail.DetailViewModel
import com.vikas.feed.FeedScreen
import com.vikas.feed.FeedViewModel
import com.vikas.uicomponents.navigation.DeepLinkHandler
import com.vikas.uicomponents.navigation.NavKey
import com.vikas.uicomponents.navigation.Navigator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var navigator: Navigator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialDestination = DeepLinkHandler.parseUri(intent?.data) ?: NavKey.Feed

        setContent {
            AeroPulseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val nav = remember {
                        Navigator(startDestination = NavKey.Feed).also {
                            if (initialDestination != NavKey.Feed) {
                                it.goTo(initialDestination)
                            }
                        }
                    }
                    navigator = nav
                    AeroPulseNavHost(navigator = nav)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val destination = DeepLinkHandler.parseUri(intent.data)
        if (destination != null) {
            navigator?.goTo(destination)
        }
    }
}

@Composable
fun AeroPulseNavHost(
    navigator: Navigator,
    modifier: Modifier = Modifier
) {
    val currentDestination = navigator.getCurrentDestination()

    BackHandler(enabled = navigator.backstack.size > 1) {
        navigator.goBack()
    }

    when (currentDestination) {
        is NavKey.Feed -> {
            val feedViewModel: FeedViewModel = hiltViewModel()
            FeedScreen(
                viewModel = feedViewModel,
                onNavigateToDetail = { articleId ->
                    navigator.goTo(NavKey.ArticleDetail(articleId))
                },
                onNavigateToCreateWatchlist = {
                    navigator.goTo(NavKey.CreateWatchlist)
                },
                onNavigateToBookmarks = {
                    navigator.goTo(NavKey.Bookmarks)
                },
                modifier = modifier
            )
        }
        is NavKey.ArticleDetail -> {
            val detailViewModel: DetailViewModel = hiltViewModel()
            DetailScreen(
                articleId = currentDestination.articleId,
                viewModel = detailViewModel,
                onNavigateBack = {
                    navigator.goBack()
                },
                modifier = modifier
            )
        }
        is NavKey.CreateWatchlist -> {
            val createViewModel: CreateWatchlistViewModel = hiltViewModel()
            CreateWatchlistScreen(
                viewModel = createViewModel,
                onNavigateBack = {
                    navigator.goBack()
                },
                modifier = modifier
            )
        }
        is NavKey.Bookmarks -> {
            val bookmarksViewModel: BookmarksViewModel = hiltViewModel()
            BookmarksScreen(
                viewModel = bookmarksViewModel,
                onNavigateToDetail = { articleId ->
                    navigator.goTo(NavKey.ArticleDetail(articleId))
                },
                onNavigateBack = {
                    navigator.goBack()
                },
                modifier = modifier
            )
        }
        null -> {
            // Fallback
        }
    }
}
