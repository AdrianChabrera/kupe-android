package app.kupe.ui.trips.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.kupe.data.remote.Place
import app.kupe.ui.auth.SearchState
import app.kupe.ui.components.FormError
import app.kupe.ui.components.KupeButton
import app.kupe.utils.DayRange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationSheet(
    title: String,
    confirmText: String,
    place: Place?,
    search: SearchState<Place>,
    onQueryChange: (String) -> Unit,
    onPlaceSelected: (Place) -> Unit,
    onPlaceCleared: () -> Unit,
    startDate: Long?,
    endDate: Long?,
    onStartDateChange: (Long) -> Unit,
    onEndDateChange: (Long) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    placeError: String? = null,
    datesError: String? = null,
    otherRanges: List<DayRange> = emptyList(),
    ownRange: DayRange? = null,
    endMaxMillis: Long? = null,
    datesHint: String? = null,
    @StringRes errorRes: Int? = null,
    enabled: Boolean = true,
    datesEnabled: Boolean = enabled,
    loading: Boolean = false,
) {
    val currentEnabled by rememberUpdatedState(enabled)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true,
            confirmValueChange = { it != SheetValue.Hidden || currentEnabled },
        ),
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = enabled),
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            DestinationFormFields(
                place = place,
                search = search,
                onQueryChange = onQueryChange,
                onPlaceSelected = onPlaceSelected,
                onPlaceCleared = onPlaceCleared,
                startDate = startDate,
                endDate = endDate,
                onStartDateChange = onStartDateChange,
                onEndDateChange = onEndDateChange,
                placeError = placeError,
                datesError = datesError,
                otherRanges = otherRanges,
                ownRange = ownRange,
                endMaxMillis = endMaxMillis,
                datesHint = datesHint,
                enabled = enabled,
                datesEnabled = datesEnabled,
            )
            FormError(errorRes)
            KupeButton(
                text = confirmText,
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                enabled = datesEnabled,
                loading = loading,
            )
        }
    }
}
