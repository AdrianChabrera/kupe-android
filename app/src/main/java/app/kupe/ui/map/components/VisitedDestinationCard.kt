package app.kupe.ui.map.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.data.remote.DestinationVisitResponse
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.ui.map.TripDestinations
import app.kupe.ui.theme.Ink

@Composable
fun VisitedDestinationCard(
    trip: TripDestinations,
    currentDestinationId: String,
    visitsByPlace: Map<String, List<DestinationVisitResponse>>,
    onDestinationFocused: (TripDestinationResponse) -> Unit,
    onVisitSelected: (DestinationVisitResponse) -> Unit,
    onClose: () -> Unit,
    onTripDetails: (tripId: String) -> Unit,
    onCountryOverview: (countryIso2: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DestinationCardSurface,
        contentColor = Ink,
        shadowElevation = 4.dp,
    ) {
        Box(
            Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp)
        ) {
            VisitedDestinationCardDestinationsPager(
                items = trip.items,
                currentDestinationId = currentDestinationId,
                visitsByPlace = visitsByPlace,
                onDestinationFocused = onDestinationFocused,
                onVisitSelected = onVisitSelected,
                onTripDetails = onTripDetails,
                onCountryOverview = onCountryOverview,
            )
            IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close))
            }
        }
    }
}