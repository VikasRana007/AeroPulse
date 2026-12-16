package com.vikas.uicomponents.navigation
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList

class Navigator(startDestination: NavKey = NavKey.Feed) {

    val backstack: SnapshotStateList<NavKey> = mutableStateListOf(startDestination)

    fun getCurrentDestination(): NavKey? = backstack.lastOrNull()

    fun goTo(destination: NavKey) {
        backstack.add(destination)
    }

    fun goBack(): Boolean {
        return if (backstack.size > 1) {
            backstack.removeLastOrNull()
            true
        } else {
            false
        }
    }

    fun goAndReplace(destination: NavKey) {
        if (backstack.isNotEmpty()) {
            backstack.removeLastOrNull()
        }
        backstack.add(destination)
    }

    fun goAndReplaceAll(destination: NavKey) {
        backstack.clear()
        backstack.add(destination)
    }

    fun goBackTo(destination: NavKey) {
        val index = backstack.indexOf(destination)
        if (index != -1) {
            while (backstack.size > index + 1) {
                backstack.removeLastOrNull()
            }
        }
    }
}