package com.openlane.theblock.core.presentation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

// Collapses on a downward scroll once the list is more than 48dp from the top. Expands after 12dp of
// upward scroll, or when the list is back at the top.
@Composable
fun rememberCollapseOnScroll(listState: LazyListState, onCollapsedChange: (Boolean) -> Unit): NestedScrollConnection {
    val density = LocalDensity.current
    val collapseAfter = with(density) { CollapseAfter.toPx() }
    val expandAfter = with(density) { ExpandAfter.toPx() }
    val onChange by rememberUpdatedState(onCollapsedChange)

    LaunchedEffect(listState) {
        snapshotFlow { listState.canScrollBackward }.collect { if (!it) onChange(false) }
    }
    return remember(listState, collapseAfter, expandAfter) {
        object : NestedScrollConnection {
            private var upward = 0f

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val scrolledPast = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > collapseAfter
                if (available.y < 0) {
                    upward = 0f
                    if (scrolledPast) onChange(true)
                } else {
                    upward += available.y
                    if (upward > expandAfter) onChange(false)
                }
                return Offset.Zero
            }
        }
    }
}

// Scrolls to the top when the key (search, filters, sort, tab) changes. It scrolls again when the new list
// arrives, because keyed items keep the old first item in view across a reorder.
@Composable
fun ScrollToTopOnChange(listState: LazyListState, key: Any?, items: Any?) {
    val currentItems by rememberUpdatedState(items)
    val lastKey = remember { mutableStateOf(key) }
    LaunchedEffect(key) {
        if (key == lastKey.value) return@LaunchedEffect
        lastKey.value = key
        listState.requestScrollToItem(0)
        withTimeoutOrNull(NewListTimeout) { snapshotFlow { currentItems }.drop(1).first() }
        listState.requestScrollToItem(0)
    }
}

private const val NewListTimeout = 1_000L
private val CollapseAfter = 48.dp
private val ExpandAfter = 12.dp

val CollapsibleEnter: EnterTransition = expandVertically() + fadeIn()
val CollapsibleExit: ExitTransition = shrinkVertically() + fadeOut()
