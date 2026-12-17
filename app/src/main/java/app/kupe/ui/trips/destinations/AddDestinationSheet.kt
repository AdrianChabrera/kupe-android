package app.kupe.ui.trips.destinations

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.trips.components.DestinationSheet
import app.kupe.utils.toDisplayDate

@Composable
fun AddDestinationSheet(
    viewModel: AddDestinationViewModel,
    searchViewModel: DestinationSearchViewModel,
    onAdded: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.tripId == null) return

    val search by searchViewModel.state.collectAsStateWithLifecycle()
    val locale = currentLocale()

    LaunchedEffect(locale) { searchViewModel.onLocaleChange(locale) }
    LaunchedEffect(Unit) { searchViewModel.onQueryChange("") }
    LaunchedEffect(state.added) {
        if (state.added) {
            viewModel.close()
            onAdded()
        }
    }

    val placeError = if (state.showErrors && state.place == null) {
        stringResource(R.string.error_destination_required)
    } else null
    val datesError = if (state.showErrors) state.datesErrorRes?.let { stringResource(it) } else null
    val tripStart = state.tripStart
    val tripEnd = state.tripEnd

    DestinationSheet(
        title = stringResource(R.string.add_destination_title),
        confirmText = stringResource(R.string.action_add),
        place = state.place,
        search = search.search,
        onQueryChange = searchViewModel::onQueryChange,
        onPlaceSelected = viewModel::onPlaceSelected,
        onPlaceCleared = viewModel::onPlaceCleared,
        startDate = state.startDate,
        endDate = state.endDate,
        onStartDateChange = viewModel::onStartDateChange,
        onEndDateChange = viewModel::onEndDateChange,
        onConfirm = viewModel::add,
        onDismiss = viewModel::close,
        placeError = placeError,
        datesError = datesError,
        otherRanges = state.otherRanges,
        ownRange = state.ownRange,
        endMaxMillis = state.maxEndMillis,
        datesHint = if (tripStart != null && tripEnd != null) {
            stringResource(
                R.string.add_destination_dates_hint,
                tripStart.toDisplayDate(),
                tripEnd.toDisplayDate(),
            )
        } else null,
        errorRes = state.errorRes,
        enabled = !state.isSaving,
        datesEnabled = !state.isSaving && !state.isLoadingTrip,
        loading = state.isSaving,
    )
}
