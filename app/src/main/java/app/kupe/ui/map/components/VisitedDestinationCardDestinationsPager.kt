package app.kupe.ui.map.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import app.kupe.data.remote.DestinationVisitResponse
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.ui.components.DotsIndicator
import app.kupe.ui.map.placeKey

private val SectionGap = 12.dp
private const val MAX_DOTS = 7

internal object DestinationPageMetrics {
    val ButtonsHeight = 48.dp
    val BottomRowHeight = 36.dp
    val ChipTopGap = 8.dp
    val TripLineTopGap = 6.dp
    val ChipVerticalPadding = 3.dp
}

@Composable
fun rememberBodyHeight(): Dp {
    val density = LocalDensity.current
    val typography = MaterialTheme.typography
    return remember(density.density, density.fontScale, typography) {
        with(density) {
            val name = lineHeightDp(typography.headlineSmall)
            val country = lineHeightDp(typography.titleMedium)
            val chip = lineHeightDp(typography.labelLarge) + DestinationPageMetrics.ChipVerticalPadding * 2
            val trip = lineHeightDp(typography.bodyMedium)
            name + country + DestinationPageMetrics.ChipTopGap + chip + DestinationPageMetrics.TripLineTopGap + trip + 8.dp +
                    SectionGap + DestinationPageMetrics.ButtonsHeight + SectionGap + DestinationPageMetrics.BottomRowHeight
        }
    }
}

@Composable
fun VisitedDestinationCardDestinationsPager(
    items: List<TripDestinationResponse>,
    currentDestinationId: String,
    visitsByPlace: Map<String, List<DestinationVisitResponse>>,
    onDestinationFocused: (TripDestinationResponse) -> Unit,
    onVisitSelected: (DestinationVisitResponse) -> Unit,
    onTripDetails: (tripId: String) -> Unit,
    onCountryOverview: (countryIso2: String) -> Unit,
) {
    val pagerState = rememberPagerState(
        initialPage = items.indexOfFirst { it.id == currentDestinationId }.coerceAtLeast(0),
    ) { items.size }
    val currentId by rememberUpdatedState(currentDestinationId)
    val itemsNow by rememberUpdatedState(items)
    val bodyHeight = rememberBodyHeight()

    val pageKeys = remember(items) {
        val byPlace = items.map { placeKey(it.placeId) }
        if (byPlace.toSet().size == byPlace.size) byPlace else items.map { it.id }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collect { page ->
            val destination = itemsNow.getOrNull(page) ?: return@collect
            if (destination.id == currentId) return@collect
            if (itemsNow.any { it.id == currentId }) onDestinationFocused(destination)
        }
    }
    LaunchedEffect(currentDestinationId, items) {
        withFrameNanos { }
        val target = items.indexOfFirst { it.id == currentDestinationId }
        if (target < 0) return@LaunchedEffect
        val shown = items.getOrNull(pagerState.currentPage)
        if (shown == null || placeKey(shown.placeId) != placeKey(items[target].placeId)) {
            pagerState.animateScrollToPage(target)
        }
    }

    Box(Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            key = { pageKeys.getOrElse(it) { items[it].id } },
        ) { page ->
            val destination = items[page]
            VisitedDestinationCardDestinationPage(
                destination = destination,
                visits = visitsByPlace[placeKey(destination.placeId)],
                currentDestinationId = currentDestinationId,
                isSettledPage = pagerState.settledPage == page,
                bodyHeight = bodyHeight,
                onVisitSelected = onVisitSelected,
                onTripDetails = onTripDetails,
                onCountryOverview = onCountryOverview,
            )
        }

        if (items.size > 1) {
            val dots = minOf(items.size, MAX_DOTS)
            val windowStart = (pagerState.currentPage - dots / 2).coerceIn(0, items.size - dots)
            DotsIndicator(
                count = dots,
                selectedIndex = pagerState.currentPage - windowStart,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(DestinationPageMetrics.BottomRowHeight),
            )
        }
    }
}

private fun Density.lineHeightDp(style: TextStyle): Dp {
    val unit: TextUnit = if (style.lineHeight.isSpecified) style.lineHeight else style.fontSize * 1.25f
    return unit.toDp()
}