package app.kupe.ui.map.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.DestinationStatus
import app.kupe.data.remote.DestinationVisitResponse
import app.kupe.data.remote.Flags
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.ui.components.FlagImage
import app.kupe.ui.components.KupeButton
import app.kupe.ui.theme.Coral
import app.kupe.ui.theme.Ink
import app.kupe.utils.formatTripDates

@Composable
fun VisitedDestinationCardDestinationPage(
    destination: TripDestinationResponse,
    visits: List<DestinationVisitResponse>?,
    currentDestinationId: String,
    isSettledPage: Boolean,
    bodyHeight: Dp,
    onVisitSelected: (DestinationVisitResponse) -> Unit,
    onTripDetails: (tripId: String) -> Unit,
    onCountryOverview: (countryIso2: String) -> Unit,
) {
    val chronological = visits.orEmpty()
    val newestFirst = remember(visits) { chronological.asReversed() }
    val ownIndex = newestFirst.indexOfFirst { it.destinationId == destination.id }
    val hasVisitDots = newestFirst.size >= 2 && ownIndex >= 0

    @Composable
    fun Body(visit: DestinationVisitResponse?) = PageBody(
        destination = destination,
        visit = visit,
        visitNumber = visit?.let { v -> chronological.indexOfFirst { it.destinationId == v.destinationId } + 1 } ?: 0,
        totalVisits = chronological.size,
        bodyHeight = bodyHeight,
        hasVisitDots = hasVisitDots,
        onTripDetails = onTripDetails,
        onCountryOverview = onCountryOverview,
    )

    if (!hasVisitDots) {
        Body(newestFirst.getOrNull(ownIndex))
    } else {
        VisitedDestinationCardVisitsPager(
            newestFirst = newestFirst,
            ownIndex = ownIndex,
            currentDestinationId = currentDestinationId,
            isSettledPage = isSettledPage,
            bodyHeight = bodyHeight,
            onVisitSelected = onVisitSelected,
        ) { visit -> Body(visit) }
    }
}

@Composable
private fun PageBody(
    destination: TripDestinationResponse,
    visit: DestinationVisitResponse?,
    visitNumber: Int,
    totalVisits: Int,
    bodyHeight: Dp,
    hasVisitDots: Boolean,
    onTripDetails: (tripId: String) -> Unit,
    onCountryOverview: (countryIso2: String) -> Unit,
) {
    val locale = currentLocale()
    val upcoming = visit?.status == DestinationStatus.UPCOMING
    val chipText = when {
        visit == null -> null
        upcoming -> stringResource(R.string.visit_upcoming)
        totalVisits > 1 -> stringResource(R.string.visit_number, visitNumber)
        else -> null
    }
    val dates = remember(visit?.startDate, visit?.endDate, locale) {
        visit?.let { formatTripDates(it.startDate, it.endDate, locale) }
    }

    Column(
        modifier = Modifier.fillMaxWidth().height(bodyHeight),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.fillMaxWidth().padding(end = 40.dp)) {
            Text(
                text = destination.placeName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = destination.countryName(locale),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (chipText != null) {
                Spacer(Modifier.height(DestinationPageMetrics.ChipTopGap))
                VisitChip(text = chipText, upcoming = upcoming)
            }
            if (visit != null) {
                Spacer(Modifier.height(DestinationPageMetrics.TripLineTopGap))
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Coral)) { append(visit.tripName) }
                        if (dates != null) {
                            append("  ")
                            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(dates) }
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = if (hasVisitDots) 28.dp else 8.dp)
                .height(DestinationPageMetrics.ButtonsHeight),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KupeButton(
                text = stringResource(R.string.destination_view_trip_details),
                onClick = { visit?.let { onTripDetails(it.tripId) } },
                enabled = visit != null,
                modifier = Modifier.weight(1f),
            )
            KupeButton(
                text = stringResource(R.string.destination_country_overview),
                onClick = { onCountryOverview(destination.placeCountryCode) },
                modifier = Modifier.weight(1f),
            )
        }

        Row(Modifier.fillMaxWidth().height(DestinationPageMetrics.BottomRowHeight), verticalAlignment = Alignment.CenterVertically) {
            FlagImage(Flags.forCountry(destination.placeCountryCode))
        }
    }
}

@Composable
private fun VisitChip(text: String, upcoming: Boolean) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .then(
                if (upcoming) Modifier.dashedPillBorder(Coral)
                else Modifier
                    .background(Coral.copy(alpha = 0.25f))
                    .border(1.dp, Coral, shape)
            )
            .padding(horizontal = 12.dp, vertical = DestinationPageMetrics.ChipVerticalPadding),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Ink,
            maxLines = 1,
        )
    }
}

private fun Modifier.dashedPillBorder(
    color: Color,
    width: Dp = 1.dp,
    dash: Dp = 4.dp,
    gap: Dp = 3.dp,
): Modifier = drawBehind {
    val stroke = width.toPx()
    val inset = stroke / 2f
    drawRoundRect(
        color = color,
        topLeft = Offset(inset, inset),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius((size.height - stroke) / 2f),
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), gap.toPx())),
        ),
    )
}