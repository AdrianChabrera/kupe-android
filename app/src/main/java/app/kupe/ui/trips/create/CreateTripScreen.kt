package app.kupe.ui.trips.create

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import app.kupe.R
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.trips.form.TripFormScreen

@Composable
fun CreateTripScreen(
    viewModel: CreateTripViewModel,
    searchViewModel: DestinationSearchViewModel,
    onBack: () -> Unit,
    onCreated: (tripId: String) -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    TripFormScreen(
        viewModel = viewModel,
        searchViewModel = searchViewModel,
        titleRes = R.string.create_trip_title,
        submitTextRes = R.string.action_create_trip,
        submitIcon = Icons.Default.Save,
        onBack = onBack,
        onSaved = onCreated,
        onNavigate = onNavigate,
    )
}
