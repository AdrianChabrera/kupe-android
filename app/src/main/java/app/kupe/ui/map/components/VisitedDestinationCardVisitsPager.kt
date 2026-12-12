package app.kupe.ui.map.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kupe.data.remote.DestinationVisitResponse
import app.kupe.ui.components.VerticalDotsIndicator
import kotlinx.coroutines.flow.drop

private const val MAX_VISIT_DOTS = 5

@Composable
fun VisitedDestinationCardVisitsPager(
    newestFirst: List<DestinationVisitResponse>,
    ownIndex: Int,
    currentDestinationId: String,
    isSettledPage: Boolean,
    bodyHeight: Dp,
    onVisitSelected: (DestinationVisitResponse) -> Unit,
    content: @Composable (DestinationVisitResponse) -> Unit,
) {
    val verticalState = rememberPagerState(initialPage = ownIndex) { newestFirst.size }
    val currentId by rememberUpdatedState(currentDestinationId)
    val isActivePage by rememberUpdatedState(isSettledPage)
    val onSelected by rememberUpdatedState(onVisitSelected)
    val visitsNow by rememberUpdatedState(newestFirst)
    val flingBehavior = PagerDefaults.flingBehavior(
        state = verticalState,
        pagerSnapDistance = PagerSnapDistance.atMost(1),
    )

    LaunchedEffect(verticalState) {
        snapshotFlow { verticalState.settledPage }.drop(1).collect { page ->
            val visit = visitsNow.getOrNull(page) ?: return@collect
            if (isActivePage && visit.destinationId != currentId) onSelected(visit)
        }
    }
    LaunchedEffect(ownIndex, isSettledPage) {
        if (!isSettledPage && !verticalState.isScrollInProgress && verticalState.currentPage != ownIndex) {
            verticalState.scrollToPage(ownIndex)
        }
    }

    Box(Modifier.fillMaxWidth().height(bodyHeight)) {
        VerticalPager(
            state = verticalState,
            modifier = Modifier.fillMaxWidth().height(bodyHeight),
            flingBehavior = flingBehavior,
            key = { newestFirst[it].destinationId },
        ) { page -> content(newestFirst[page]) }

        VisitsScrollHint(
            count = newestFirst.size,
            selectedIndex = verticalState.currentPage,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
private fun VisitsScrollHint(count: Int, selectedIndex: Int, modifier: Modifier = Modifier) {
    val dots = minOf(count, MAX_VISIT_DOTS)
    val windowStart = (selectedIndex - dots / 2).coerceIn(0, count - dots)
    VerticalDotsIndicator(
        count = dots,
        selectedIndex = selectedIndex - windowStart,
        modifier = modifier.padding(end = 2.dp),
    )
}