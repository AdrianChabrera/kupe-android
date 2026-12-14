package app.kupe.ui.trips.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.Flags
import app.kupe.data.remote.Place
import app.kupe.ui.auth.SearchPicker
import app.kupe.ui.auth.SearchState
import app.kupe.ui.components.kupeFieldColors
import app.kupe.ui.theme.Coral
import app.kupe.utils.DayRange

@Composable
fun DestinationFormFields(
    place: Place?,
    search: SearchState<Place>,
    onQueryChange: (String) -> Unit,
    onPlaceSelected: (Place) -> Unit,
    onPlaceCleared: () -> Unit,
    startDate: Long?,
    endDate: Long?,
    onStartDateChange: (Long) -> Unit,
    onEndDateChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    datesEnabled: Boolean = enabled,
    placeError: String? = null,
    datesError: String? = null,
    datesHint: String? = null,
    endMaxMillis: Long? = null,
    ownRange: DayRange? = null,
    otherRanges: List<DayRange> = emptyList(),
) {
    val locale = currentLocale()
    val focusManager = LocalFocusManager.current

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.label_location),
            style = MaterialTheme.typography.labelMedium,
            color = Coral,
        )
        if (place == null) {
            SearchPicker(
                state = search,
                results = search.results,
                onQueryChange = onQueryChange,
                onSelect = {
                    focusManager.clearFocus()
                    onPlaceSelected(it)
                    onQueryChange("")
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
                    IconButton(onClick = onPlaceCleared, enabled = enabled) {
                        Icon(Icons.Default.Close, stringResource(R.string.action_close), tint = Coral)
                    }
                },
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            DestinationDateField(
                label = stringResource(R.string.label_start_date),
                millis = startDate,
                enabled = datesEnabled,
                isError = datesError != null,
                minMillis = null,
                maxMillis = null,
                ownRange = ownRange,
                otherRanges = otherRanges,
                onPicked = onStartDateChange,
                modifier = Modifier.weight(1f),
            )
            DestinationDateField(
                label = stringResource(R.string.label_end_date),
                millis = endDate,
                enabled = datesEnabled,
                isError = datesError != null,
                minMillis = startDate,
                maxMillis = endMaxMillis,
                ownRange = ownRange,
                otherRanges = otherRanges,
                onPicked = onEndDateChange,
                modifier = Modifier.weight(1f),
            )
        }

        datesHint?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        datesError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}
