package com.vikas.bookmarks

import com.vikas.bookmarks.contract.BookmarksReducer
import com.vikas.bookmarks.contract.BookmarksUiEffect
import com.vikas.bookmarks.contract.BookmarksUiIntent
import com.vikas.bookmarks.contract.BookmarksUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BookmarksReducerTest {

    private val reducer = BookmarksReducer()

    @Test
    fun reduce_articleClicked_emitsNavigateToDetailEffect() {
        val initialState = BookmarksUiState()
        val result = reducer.reduce(initialState, BookmarksUiIntent.ArticleClicked("101"))

        assertEquals(initialState, result.state)
        assertTrue(result.effect is BookmarksUiEffect.NavigateToDetail)
        assertEquals("101", (result.effect as BookmarksUiEffect.NavigateToDetail).articleId)
    }

    @Test
    fun reduce_backClicked_emitsNavigateBackEffect() {
        val initialState = BookmarksUiState()
        val result = reducer.reduce(initialState, BookmarksUiIntent.BackClicked)

        assertEquals(initialState, result.state)
        assertTrue(result.effect is BookmarksUiEffect.NavigateBack)
    }
}
