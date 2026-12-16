package com.vikas.detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vikas.detail.contract.DetailUiEffect
import com.vikas.detail.contract.DetailUiIntent
import com.vikas.detail.contract.DetailUiState
import com.vikas.uicomponents.R
import com.vikas.uicomponents.component.AeroPulseBodyText
import com.vikas.uicomponents.component.AeroPulseImage
import com.vikas.uicomponents.component.AeroPulseLabelText
import com.vikas.uicomponents.component.AeroPulseTitleText
import com.vikas.uicomponents.component.ErrorStateContent
import com.vikas.uicomponents.util.CustomTabHelper
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    articleId: String,
    viewModel: DetailViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(articleId) {
        viewModel.onIntent(DetailUiIntent.LoadArticle(articleId))
    }

    LaunchedEffect(Unit) {
        viewModel.uiEffect.collectLatest { effect ->
            when (effect) {
                is DetailUiEffect.NavigateBack -> onNavigateBack()
                is DetailUiEffect.OpenCustomTab -> {
                    CustomTabHelper.launchUrl(context, effect.url)
                }
                is DetailUiEffect.ShowSnackBar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { AeroPulseTitleText(stringResource(R.string.article_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.onIntent(DetailUiIntent.BackClicked) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.onIntent(DetailUiIntent.ToggleSaveClicked) }) {
                        Icon(
                            imageVector = if (state.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = stringResource(R.string.bookmark_icon_desc),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        DetailContent(
            state = state,
            onIntent = viewModel::onIntent,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun DetailContent(
    state: DetailUiState,
    onIntent: (DetailUiIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.isLoading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            state.error != null -> {
                ErrorStateContent(
                    message = state.error,
                    onRetry = { state.articleId.let { onIntent(DetailUiIntent.LoadArticle(it)) } },
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            state.article != null -> {
                val article = state.article
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    AeroPulseImage(
                        imageUrl = article.imageUrl,
                        contentDescription = article.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    AeroPulseLabelText(text = article.newsSite)
                    Spacer(modifier = Modifier.height(8.dp))

                    AeroPulseTitleText(text = article.title)
                    Spacer(modifier = Modifier.height(12.dp))

                    AeroPulseBodyText(text = article.summary)
                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = { onIntent(DetailUiIntent.OpenInBrowserClicked) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null)
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text(stringResource(R.string.read_full_article, article.newsSite))
                    }
                }
            }
        }
    }
}
