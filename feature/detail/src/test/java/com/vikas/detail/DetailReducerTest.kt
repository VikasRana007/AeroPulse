package com.vikas.detail

import com.vikas.detail.contract.DetailReducer
import com.vikas.detail.contract.DetailUiEffect
import com.vikas.detail.contract.DetailUiIntent
import com.vikas.detail.contract.DetailUiState
import com.vikas.domain.model.Article
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DetailReducerTest {

    private val reducer = DetailReducer()

    @Test
    fun reduce_loadArticle_updatesArticleIdAndLoadingState() {
        val initialState = DetailUiState()
        val result = reducer.reduce(initialState, DetailUiIntent.LoadArticle("101"))

        assertEquals("101", result.state.articleId)
        assertTrue(result.state.isLoading)
        assertNull(result.state.error)
        assertNull(result.effect)
    }

    @Test
    fun reduce_toggleSaveClicked_togglesBookmarkAndEmitsSnackbar() {
        val testArticle = Article(
            id = "101",
            title = "Title",
            url = "https://space.com",
            imageUrl = "",
            newsSite = "SpaceNews",
            summary = "Summary",
            publishedAt = "",
            updatedAt = "",
            isSaved = false
        )
        val initialState = DetailUiState(article = testArticle, isSaved = false)

        val result = reducer.reduce(initialState, DetailUiIntent.ToggleSaveClicked)

        assertTrue(result.state.isSaved)
        assertTrue(result.state.article?.isSaved == true)
        assertTrue(result.effect is DetailUiEffect.ShowSnackBar)
    }

    @Test
    fun reduce_openInBrowserClicked_withValidUrl_emitsOpenCustomTabEffect() {
        val testArticle = Article(
            id = "101",
            title = "Title",
            url = "https://spaceflightnow.com/test",
            imageUrl = "",
            newsSite = "Spaceflight Now",
            summary = "Summary",
            publishedAt = "",
            updatedAt = ""
        )
        val initialState = DetailUiState(article = testArticle)

        val result = reducer.reduce(initialState, DetailUiIntent.OpenInBrowserClicked)

        assertTrue(result.effect is DetailUiEffect.OpenCustomTab)
        assertEquals("https://spaceflightnow.com/test", (result.effect as DetailUiEffect.OpenCustomTab).url)
    }

    @Test
    fun reduce_backClicked_emitsNavigateBackEffect() {
        val initialState = DetailUiState()
        val result = reducer.reduce(initialState, DetailUiIntent.BackClicked)

        assertTrue(result.effect is DetailUiEffect.NavigateBack)
    }
}
