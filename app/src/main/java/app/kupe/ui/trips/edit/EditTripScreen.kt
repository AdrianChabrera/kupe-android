package app.kupe.ui.trips.edit

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import app.kupe.R
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.trips.form.TripFormScreen

@Composable
fun EditTripScreen(
    viewModel: EditTripViewModel,
    searchViewModel: DestinationSearchViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    TripFormScreen(
        viewModel = viewModel,
        searchViewModel = searchViewModel,
        titleRes = R.string.edit_trip_title,
        submitTextRes = R.string.action_save,
        submitIcon = Icons.Default.Save,
        onBack = onBack,
        onSaved = { onSaved() },
        onNavigate = onNavigate,
    )
}
