package com.vikas.uicomponents.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepLinkHandlerTest {

    @Test
    fun parseUriString_nullOrEmpty_returnsNull() {
        assertNull(DeepLinkHandler.parseUriString(null))
        assertNull(DeepLinkHandler.parseUriString("   "))
    }

    @Test
    fun parseUriString_customSchemeBookmarks_returnsBookmarksNavKey() {
        val result = DeepLinkHandler.parseUriString("aeropulse://bookmarks")
        assertEquals(NavKey.Bookmarks, result)
    }

    @Test
    fun parseUriString_customSchemeCreate_returnsCreateWatchlistNavKey() {
        val result = DeepLinkHandler.parseUriString("aeropulse://create")
        assertEquals(NavKey.CreateWatchlist, result)
    }

    @Test
    fun parseUriString_customSchemeArticleDetail_returnsArticleDetailNavKey() {
        val result = DeepLinkHandler.parseUriString("aeropulse://article/101")
        assertTrue(result is NavKey.ArticleDetail)
        assertEquals("101", (result as NavKey.ArticleDetail).articleId)
    }

    @Test
    fun parseUriString_httpsBookmarks_returnsBookmarksNavKey() {
        val result = DeepLinkHandler.parseUriString("https://aeropulse.app/bookmarks")
        assertEquals(NavKey.Bookmarks, result)
    }

    @Test
    fun parseUriString_httpsArticleDetail_returnsArticleDetailNavKey() {
        val result = DeepLinkHandler.parseUriString("https://aeropulse.app/article/202")
        assertTrue(result is NavKey.ArticleDetail)
        assertEquals("202", (result as NavKey.ArticleDetail).articleId)
    }
}
