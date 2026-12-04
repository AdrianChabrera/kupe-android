package app.kupe.ui.trips.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import app.kupe.data.remote.TripSummaryResponse
import app.kupe.ui.theme.PlaceholderGrey
import app.kupe.ui.theme.PlaceholderIcon

private const val CARD_ASPECT_RATIO = 0.85f

@Composable
fun TripCard(
    trip: TripSummaryResponse,
    onClick: () -> Unit,
    onAddDestinations: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(CARD_ASPECT_RATIO)
                .clip(RoundedCornerShape(12.dp))
                .background(PlaceholderGrey),
        ) {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = null,
                tint = PlaceholderIcon,
                modifier = Modifier.align(Alignment.Center).size(56.dp),
            )
            TripTitleBanner(trip.name, Modifier.align(Alignment.TopStart))
            TripFlags(
                trip.countryCodes.orEmpty(),
                Modifier.align(Alignment.BottomStart).padding(8.dp)
            )
            TripVisibilityBadge(trip.visibility, Modifier.align(Alignment.BottomEnd).padding(8.dp))
        }

        Spacer(Modifier.height(6.dp))

        if (trip.destinationsCount > 0) {
            TripDatesRow(trip)
        } else {
            TripListAddDestinationsButton(onAddDestinations)
        }
    }
}