package app.kupe.ui.trips.destinations.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kupe.ui.components.KupeDatePickerDialog
import app.kupe.ui.components.kupeFieldColors
import app.kupe.ui.theme.Coral
import app.kupe.utils.DayRange
import app.kupe.utils.toDisplayDate

@Composable
fun AddDestinationDateField(
    label: String,
    millis: Long?,
    enabled: Boolean,
    isError: Boolean,
    minMillis: Long?,
    maxMillis: Long?,
    ownRange: DayRange?,
    otherRanges: List<DayRange>,
    onPicked: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }

    Column(modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Coral,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Box {
            OutlinedTextField(
                value = millis?.toDisplayDate().orEmpty(),
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                isError = isError,
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = kupeFieldColors(),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Coral)
                },
            )
            Box(Modifier.matchParentSize().clickable(enabled = enabled) { open = true })
        }
    }

    if (open) {
        KupeDatePickerDialog(
            initialMillis = millis,
            minMillis = minMillis,
            maxMillis = maxMillis,
            ownRange = ownRange,
            otherRanges = otherRanges,
            onConfirm = {
                onPicked(it)
                open = false
            },
            onDismiss = { open = false },
        )
    }
}