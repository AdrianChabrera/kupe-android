package app.kupe.ui.trips.destinations

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.ui.components.FormError
import app.kupe.ui.components.KupeButton
import app.kupe.ui.components.KupeTopBar
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.trips.components.DestinationFormFields
import app.kupe.utils.toDisplayDate

@Composable
fun AddDestinationScreen(
    viewModel: AddDestinationViewModel,
    searchViewModel: DestinationSearchViewModel,
    onBack: () -> Unit,
    onAdded: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val search by searchViewModel.state.collectAsStateWithLifecycle()
    val locale = currentLocale()

    LaunchedEffect(locale) { searchViewModel.onLocaleChange(locale) }
    LaunchedEffect(state.added) { if (state.added) onAdded() }
    BackHandler(enabled = state.isSaving) { }

    val enabled = !state.isSaving
    val placeError = if (state.showErrors && state.place == null) {
        stringResource(R.string.error_destination_required)
    } else null
    val datesError = if (state.showErrors) state.datesErrorRes?.let { stringResource(it) } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .padding(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 24.dp),
    ) {
        KupeTopBar(
            title = stringResource(R.string.add_destination_title),
            onBack = onBack,
            backEnabled = enabled,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val tripStart = state.tripStart
            val tripEnd = state.tripEnd
            DestinationFormFields(
                place = state.place,
                search = search.search,
                onQueryChange = searchViewModel::onQueryChange,
                onPlaceSelected = viewModel::onPlaceSelected,
                onPlaceCleared = viewModel::onPlaceCleared,
                startDate = state.startDate,
                endDate = state.endDate,
                onStartDateChange = viewModel::onStartDateChange,
                onEndDateChange = viewModel::onEndDateChange,
                enabled = enabled,
                datesEnabled = enabled && !state.isLoadingTrip,
                placeError = placeError,
                datesError = datesError,
                datesHint = if (tripStart != null && tripEnd != null) {
                    stringResource(
                        R.string.add_destination_dates_hint,
                        tripStart.toDisplayDate(),
                        tripEnd.toDisplayDate(),
                    )
                } else null,
                endMaxMillis = state.maxEndMillis,
                ownRange = state.ownRange,
                otherRanges = state.otherRanges,
            )
            FormError(state.errorRes)
        }

        KupeButton(
            text = stringResource(R.string.action_add),
            onClick = viewModel::add,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            loading = state.isSaving,
            enabled = !state.isLoadingTrip,
            trailingIcon = Icons.Default.Save,
        )
    }
}