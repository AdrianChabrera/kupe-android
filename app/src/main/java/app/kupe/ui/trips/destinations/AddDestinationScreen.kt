package app.kupe.ui.trips.destinations

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.Flags
import app.kupe.ui.auth.SearchPicker
import app.kupe.ui.components.FormError
import app.kupe.ui.components.KupeButton
import app.kupe.ui.components.KupeTopBar
import app.kupe.ui.components.kupeFieldColors
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.theme.Coral
import app.kupe.ui.trips.destinations.components.AddDestinationDateField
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
    val focusManager = LocalFocusManager.current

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
            Text(
                text = stringResource(R.string.label_location),
                style = MaterialTheme.typography.labelMedium,
                color = Coral,
            )
            val place = state.place
            if (place == null) {
                SearchPicker(
                    state = search.search,
                    results = search.search.results,
                    onQueryChange = searchViewModel::onQueryChange,
                    onSelect = {
                        focusManager.clearFocus()
                        viewModel.onPlaceSelected(it)
                        searchViewModel.onQueryChange("")
                    },
                    itemKey = { it.id },
                    itemLabel = { it.displayLabel(locale) },
                    itemFlag = { Flags.forCountry(it.countryIso2) },
                    placeholder = stringResource(R.string.search_destinations_hint),
                    modifier = Modifier.heightIn(max = 360.dp),
                )
                placeError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            } else {
                OutlinedTextField(
                    value = place.displayLabel(locale),
                    onValueChange = {},
                    readOnly = true,
                    enabled = enabled,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = kupeFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = viewModel::onPlaceCleared, enabled = enabled) {
                            Icon(Icons.Default.Close, stringResource(R.string.action_close), tint = Coral)
                        }
                    },
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                AddDestinationDateField(
                    label = stringResource(R.string.label_start_date),
                    millis = state.startDate,
                    enabled = enabled && !state.isLoadingTrip,
                    isError = datesError != null,
                    minMillis = null,
                    maxMillis = null,
                    ownRange = state.ownRange,
                    otherRanges = state.otherRanges,
                    onPicked = viewModel::onStartDateChange,
                    modifier = Modifier.weight(1f),
                )
                AddDestinationDateField(
                    label = stringResource(R.string.label_end_date),
                    millis = state.endDate,
                    enabled = enabled && !state.isLoadingTrip,
                    isError = datesError != null,
                    minMillis = state.startDate,
                    maxMillis = state.maxEndMillis,
                    ownRange = state.ownRange,
                    otherRanges = state.otherRanges,
                    onPicked = viewModel::onEndDateChange,
                    modifier = Modifier.weight(1f),
                )
            }

            val tripStart = state.tripStart
            val tripEnd = state.tripEnd
            if (tripStart != null && tripEnd != null) {
                Text(
                    text = stringResource(
                        R.string.add_destination_dates_hint,
                        tripStart.toDisplayDate(),
                        tripEnd.toDisplayDate(),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            datesError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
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