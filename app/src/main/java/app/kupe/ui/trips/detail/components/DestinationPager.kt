package app.kupe.ui.trips.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.Flags
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.ui.components.DotsIndicator
import app.kupe.ui.components.FlagImage
import app.kupe.utils.formatDestinationDate

private val HeaderHeight = 64.dp
private val DotsAreaHeight = 52.dp
private val FlagSize = DpSize(width = 86.dp, height = 62.dp)

@Composable
fun DestinationsPager(destinations: List<TripDestinationResponse>, pagerState: PagerState) {
    Box(modifier = Modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            key = { destinations[it].id },
        ) { page ->
            DestinationPage(destinations[page])
        }

        DotsIndicator(
            count = destinations.size,
            selectedIndex = pagerState.currentPage,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(y = HeaderHeight)
                .fillMaxWidth()
                .height(DotsAreaHeight),
        )
    }
}

@Composable
private fun DestinationPage(destination: TripDestinationResponse) {
    val locale = currentLocale()
    val datePattern = stringResource(R.string.destination_date_pattern)
    val dates = remember(destination.startDate, destination.endDate, datePattern, locale) {
        "${formatDestinationDate(destination.startDate, datePattern, locale)} - " +
                formatDestinationDate(destination.endDate, datePattern, locale)
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(HeaderHeight),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FlagImage(
                Flags.forCountryLarge(destination.placeCountryCode),
                Modifier.padding(start = 8.dp),
                FlagSize,
            )
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center,
            ) {
                DestinationFitText(
                    text = destination.placeName,
                    maxFontSize = 20.sp, minFontSize = 14.sp, lineHeight = 26.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                )
                DestinationFitText(
                    text = destination.countryName(locale),
                    maxFontSize = 15.sp, minFontSize = 12.sp, lineHeight = 19.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.fillMaxWidth(),
                )
                DestinationFitText(
                    text = dates,
                    maxFontSize = 13.sp, minFontSize = 10.sp, lineHeight = 17.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(DotsAreaHeight))

        DestinationPhotoPlaceholder()
    }
}

@Composable
private fun DestinationFitText(
    text: String,
    maxFontSize: TextUnit,
    minFontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
) {
    var fontSize by remember(text) { mutableStateOf(maxFontSize) }
    Text(
        text = text,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        textAlign = TextAlign.Start,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && fontSize > minFontSize) {
                fontSize = (fontSize.value * 0.92f).coerceAtLeast(minFontSize.value).sp
            }
        },
        modifier = modifier,
    )
}