package com.vikas.uicomponents.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigatorTest {

    @Test
    fun navigator_initializesWithStartDestination() {
        val navigator = Navigator(startDestination = NavKey.Feed)
        assertEquals(NavKey.Feed, navigator.getCurrentDestination())
        assertEquals(1, navigator.backstack.size)
    }

    @Test
    fun goTo_pushesNewDestination() {
        val navigator = Navigator(startDestination = NavKey.Feed)
        navigator.goTo(NavKey.ArticleDetail("101"))

        assertEquals(NavKey.ArticleDetail("101"), navigator.getCurrentDestination())
        assertEquals(2, navigator.backstack.size)
    }

    @Test
    fun goBack_popsDestination_whenBackstackHasMultipleItems() {
        val navigator = Navigator(startDestination = NavKey.Feed)
        navigator.goTo(NavKey.ArticleDetail("101"))

        val popped = navigator.goBack()

        assertTrue(popped)
        assertEquals(NavKey.Feed, navigator.getCurrentDestination())
        assertEquals(1, navigator.backstack.size)
    }

    @Test
    fun goBack_returnsFalse_whenAtRootDestination() {
        val navigator = Navigator(startDestination = NavKey.Feed)

        val popped = navigator.goBack()

        assertFalse(popped)
        assertEquals(NavKey.Feed, navigator.getCurrentDestination())
        assertEquals(1, navigator.backstack.size)
    }

    @Test
    fun goAndReplace_replacesCurrentTop() {
        val navigator = Navigator(startDestination = NavKey.Feed)
        navigator.goTo(NavKey.ArticleDetail("101"))
        navigator.goAndReplace(NavKey.CreateWatchlist)

        assertEquals(NavKey.CreateWatchlist, navigator.getCurrentDestination())
        assertEquals(2, navigator.backstack.size)
    }

    @Test
    fun goAndReplaceAll_clearsBackstackAndSetsNewRoot() {
        val navigator = Navigator(startDestination = NavKey.Feed)
        navigator.goTo(NavKey.ArticleDetail("101"))
        navigator.goTo(NavKey.CreateWatchlist)

        navigator.goAndReplaceAll(NavKey.Feed)

        assertEquals(NavKey.Feed, navigator.getCurrentDestination())
        assertEquals(1, navigator.backstack.size)
    }

    @Test
    fun goBackTo_popsUntilTargetDestination() {
        val navigator = Navigator(startDestination = NavKey.Feed)
        navigator.goTo(NavKey.ArticleDetail("101"))
        navigator.goTo(NavKey.CreateWatchlist)

        navigator.goBackTo(NavKey.Feed)

        assertEquals(NavKey.Feed, navigator.getCurrentDestination())
        assertEquals(1, navigator.backstack.size)
    }
}
