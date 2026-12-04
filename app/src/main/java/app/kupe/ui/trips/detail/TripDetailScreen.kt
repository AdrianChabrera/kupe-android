package app.kupe.ui.trips.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.kupe.R
import app.kupe.ui.components.KupeButton

@Composable
fun TripDetailScreen(
    tripId: String,
    onAddDestinations: (tripId: String) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        KupeButton(
            text = stringResource(R.string.trip_add_destinations),
            onClick = { onAddDestinations(tripId) },
        )
    }
}