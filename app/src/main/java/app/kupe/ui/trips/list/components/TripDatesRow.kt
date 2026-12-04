package app.kupe.ui.trips.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.R
import app.kupe.data.remote.TripSummaryResponse
import app.kupe.ui.theme.Ink
import app.kupe.ui.theme.TripDaysGreen
import app.kupe.utils.formatTripDates

@Composable
fun TripDatesRow(trip: TripSummaryResponse) {
    val locale = LocalConfiguration.current.locales[0]
    val dates = remember(trip.startDate, trip.endDate, locale) {
        formatTripDates(trip.startDate, trip.endDate, locale)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = dates.orEmpty(),
            color = Ink,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trip.daysCount > 0) {
            Text(
                text = pluralStringResource(R.plurals.trip_days, trip.daysCount, trip.daysCount),
                color = Color.White,
                fontSize = 12.sp,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(TripDaysGreen)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}