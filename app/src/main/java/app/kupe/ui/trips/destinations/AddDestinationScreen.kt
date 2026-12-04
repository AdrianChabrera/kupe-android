package app.kupe.ui.trips.destinations

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.ui.common.WorkInProgress
import app.kupe.ui.components.KupeTopBar

@Composable
fun AddDestinationScreen(tripId: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .padding(start = 24.dp, top = 8.dp, end = 24.dp),
    ) {
        KupeTopBar(title = stringResource(R.string.trip_add_destinations), onBack = onBack)
        WorkInProgress(modifier = Modifier.weight(1f), withSystemBarsPadding = false)
    }
}