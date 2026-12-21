package com.vikas.uicomponents.util

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun rememberCollapsingHeaderState(listState: LazyListState): Boolean {
    var isHeaderVisible by remember { mutableStateOf(true) }
    var previousIndex by remember { mutableIntStateOf(0) }
    var previousOffset by remember { mutableIntStateOf(0) }

    val firstVisibleIndex by remember { derivedStateOf { listState.firstVisibleItemIndex } }
    val firstVisibleOffset by remember { derivedStateOf { listState.firstVisibleItemScrollOffset } }

    LaunchedEffect(firstVisibleIndex, firstVisibleOffset) {
        if (firstVisibleIndex == 0 && firstVisibleOffset <= 10) {
            isHeaderVisible = true
        } else if (firstVisibleIndex > previousIndex) {
            isHeaderVisible = false
        } else if (firstVisibleIndex < previousIndex) {
            isHeaderVisible = true
        } else {
            val delta = firstVisibleOffset - previousOffset
            if (delta > 12) {
                isHeaderVisible = false
            } else if (delta < -12) {
                isHeaderVisible = true
            }
        }
        previousIndex = firstVisibleIndex
        previousOffset = firstVisibleOffset
    }

    return isHeaderVisible
}
