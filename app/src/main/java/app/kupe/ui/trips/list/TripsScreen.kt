package app.kupe.ui.trips.list

import androidx.compose.runtime.Composable
import app.kupe.ui.common.WorkInProgress
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainScaffold

// TODO: replace the placeholder with the real trip list.
@Composable
fun TripsScreen(onNavigate: (MainDestination) -> Unit) {
    MainScaffold(current = MainDestination.Trips, onNavigate = onNavigate) {
        WorkInProgress()
    }
}