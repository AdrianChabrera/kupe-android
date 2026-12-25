package app.kupe.ui.countrydex.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.CountrydexEntry
import app.kupe.ui.countrydex.*
import app.kupe.ui.theme.Ink
import app.kupe.ui.theme.NeutralGrey
import app.kupe.ui.theme.PlaceholderGrey
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import kotlinx.coroutines.flow.drop

internal val COLLAPSED_HEIGHT = 150.dp
private val DRAG_THRESHOLD = 32.dp
private const val PRELOADED_PAGES = 2

@Composable
internal fun CountryPanel(
    entries: List<CountrydexEntry>,
    selectedIndex: Int,
    expanded: Boolean,
    progress: State<Float>,
    collapsedHeight: Dp,
    expandedHeight: Dp,
    onSelect: (Int) -> Unit,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val closeOnDragUp = rememberCloseOnDragUp { onExpandedChange(false) }
    val fraction = progress.value
    val pagerState = rememberPagerState(initialPage = selectedIndex) { entries.size }
    val currentOnSelect by rememberUpdatedState(onSelect)

    LaunchedEffect(selectedIndex) {
        if (pagerState.settledPage != selectedIndex) pagerState.scrollToPage(selectedIndex)
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.drop(1).collect { currentOnSelect(it) }
    }

    HorizontalPager(
        state = pagerState,
        modifier = modifier
            .height(lerp(collapsedHeight, expandedHeight, fraction))
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .pointerInput(Unit) {},
        beyondViewportPageCount = PRELOADED_PAGES,
        key = { entries[it].countryId },
        verticalAlignment = Alignment.Top,
    ) { page ->
        Column(Modifier.fillMaxSize()) {
            Banner(entries[page], expanded, fraction, collapsedHeight, onExpandedChange)
            if (expanded || fraction > 0f) {
                Details(
                    entries[page],
                    Modifier
                        .weight(1f)
                        .nestedScroll(closeOnDragUp)
                        .graphicsLayer { alpha = progress.value }
                        .verticalScroll(rememberScrollState()),
                )
            }
        }
    }
}

@Composable
private fun rememberCloseOnDragUp(onClose: () -> Unit): NestedScrollConnection {
    val currentOnClose by rememberUpdatedState(onClose)
    val threshold = with(LocalDensity.current) { DRAG_THRESHOLD.toPx() }
    return remember(threshold) {
        object : NestedScrollConnection {
            private var dragged = 0f
            private var hasScrolled = false

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    if (consumed.y != 0f) hasScrolled = true
                    dragged = if (available.y < 0f && !hasScrolled) dragged + available.y else 0f
                    if (dragged < -threshold) {
                        dragged = 0f
                        currentOnClose()
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                dragged = 0f
                hasScrolled = false
                return Velocity.Zero
            }
        }
    }
}

@Composable
private fun Banner(
    entry: CountrydexEntry,
    expanded: Boolean,
    fraction: Float,
    collapsedHeight: Dp,
    onExpandedChange: (Boolean) -> Unit,
) {
    val currentExpandedChange by rememberUpdatedState(onExpandedChange)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val fullHeight = maxWidth * (3f / 4f)
        val height = lerp(collapsedHeight, fullHeight, fraction)
        val actionLabel = stringResource(
            if (expanded) R.string.countrydex_collapse else R.string.countrydex_expand,
        )
        val context = LocalPlatformContext.current
        val photo = remember(context, entry.iso2) {
            ImageRequest.Builder(context)
                .data("file:///android_asset/banners/${entry.iso2.lowercase()}.jpg")
                .crossfade(false)
                .build()
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(height)
                .clipToBounds()
                .background(PlaceholderGrey)
                .clickable(onClickLabel = actionLabel) { onExpandedChange(!expanded) }
                .pointerInput(Unit) {
                    val threshold = DRAG_THRESHOLD.toPx()
                    var dragged = 0f
                    detectVerticalDragGestures(onDragStart = { dragged = 0f }) { change, amount ->
                        change.consume()
                        dragged += amount
                        if (dragged > threshold) currentExpandedChange(true)
                        if (dragged < -threshold) currentExpandedChange(false)
                    }
                },
        ) {
            AsyncImage(
                model = photo,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = if (entry.visited) null
                else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
                modifier = Modifier.align(Alignment.Center).fillMaxWidth().requiredHeight(fullHeight),
            )
            if (!entry.visited) Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.5f)))
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Ink.copy(alpha = 0.75f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val name = if (entry.visited) entry.localizedName(currentLocale()) else UNKNOWN
                Text(
                    text = "${entry.dexLabel} $name",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
private fun Details(entry: CountrydexEntry, modifier: Modifier) {
    val locale = currentLocale()
    val data = entry.takeIf { it.visited }
    val continent = data?.continent?.let { raw -> continentRes(raw)?.let { stringResource(it) } ?: raw }

    Column(modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Field(R.string.countrydex_capital, data?.capital, Modifier.weight(1f), large = true)
            CountryBubble(entry, size = 48.dp)
        }
        DashedDivider()
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val column = Modifier.weight(1f)
            Field(R.string.countrydex_continent, continent, column)
            Field(R.string.countrydex_population, data?.population?.let { formatPopulation(it, locale) }, column)
            Field(R.string.countrydex_currency, data?.currencyCode?.let { formatCurrency(it, locale) }, Modifier.weight(1.4f))
        }
        DashedDivider()
        Text(text = stringResource(R.string.countrydex_stamps), fontSize = 12.sp)
        // TODO: replace with the real stamps once the feature exists.
        Text(
            text = stringResource(
                if (entry.visited) R.string.countrydex_stamps_soon else R.string.countrydex_unexplored,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, PlaceholderGrey, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 16.dp),
        )
    }
}

@Composable
private fun DashedDivider() {
    Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = NeutralGrey,
            start = Offset(0f, center.y),
            end = Offset(size.width, center.y),
            strokeWidth = size.height,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
        )
    }
}

@Composable
private fun Field(labelRes: Int, value: String?, modifier: Modifier, large: Boolean = false) {
    Column(modifier) {
        Text(text = stringResource(labelRes), fontSize = 12.sp)
        Text(
            text = value ?: UNKNOWN,
            fontSize = if (large) 26.sp else 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
