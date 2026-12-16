package com.vikas.feed

import com.vikas.feed.contract.FeedReducer
import com.vikas.feed.contract.FeedUiEffect
import com.vikas.feed.contract.FeedUiIntent
import com.vikas.feed.contract.FeedUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedReducerTest {

    private val reducer = FeedReducer()

    @Test
    fun reduce_queryChanged_updatesState() {
        val initialState = FeedUiState()
        val result = reducer.reduce(initialState, FeedUiIntent.QueryChanged("SpaceX"))

        assertEquals("SpaceX", result.state.query)
        assertTrue(result.state.isSearchActive)
        assertNull(result.effect)
    }

    @Test
    fun reduce_newsSiteSelected_togglesFilterChip() {
        val initialState = FeedUiState(selectedNewsSite = null)
        val result1 = reducer.reduce(initialState, FeedUiIntent.NewsSiteSelected("SpaceNews"))

        assertEquals("SpaceNews", result1.state.selectedNewsSite)

        val result2 = reducer.reduce(result1.state, FeedUiIntent.NewsSiteSelected("SpaceNews"))
        assertNull(result2.state.selectedNewsSite)
    }

    @Test
    fun reduce_articleClicked_emitsNavigateToDetailEffect() {
        val initialState = FeedUiState()
        val result = reducer.reduce(initialState, FeedUiIntent.ArticleClicked("101"))

        assertEquals(initialState, result.state)
        assertTrue(result.effect is FeedUiEffect.NavigateToDetail)
        assertEquals("101", (result.effect as FeedUiEffect.NavigateToDetail).articleId)
    }

    @Test
    fun reduce_createWatchlistClicked_emitsNavigateToCreateWatchlistEffect() {
        val initialState = FeedUiState()
        val result = reducer.reduce(initialState, FeedUiIntent.CreateWatchlistClicked)

        assertEquals(initialState, result.state)
        assertTrue(result.effect is FeedUiEffect.NavigateToCreateWatchlist)
    }
}
