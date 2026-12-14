package app.kupe.ui.trips.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.data.remote.TripVisibility
import app.kupe.ui.components.KupeChoiceChips
import app.kupe.ui.components.KupeTextField
import app.kupe.ui.theme.Coral

@Composable
fun TripFormFields(
    name: String,
    description: String,
    visibility: TripVisibility,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onVisibilityChange: (TripVisibility) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    nameError: String? = null,
    descriptionError: String? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        KupeTextField(
            label = stringResource(R.string.label_trip_name),
            value = name,
            onValueChange = onNameChange,
            enabled = enabled,
            error = nameError,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
        )
        KupeTextField(
            label = stringResource(R.string.label_trip_description),
            value = description,
            onValueChange = onDescriptionChange,
            enabled = enabled,
            error = descriptionError,
            singleLine = false,
            minLines = 3,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
        )
        Text(
            text = stringResource(R.string.label_trip_visibility),
            style = MaterialTheme.typography.labelMedium,
            color = Coral,
        )
        KupeChoiceChips(
            options = listOf(TripVisibility.Private, TripVisibility.Public),
            selected = visibility,
            onSelect = onVisibilityChange,
            label = { stringResource(it.labelRes()) },
            enabled = enabled,
        )
    }
}

@StringRes
fun TripVisibility.labelRes(): Int = when (this) {
    TripVisibility.Public -> R.string.trip_visibility_public
    TripVisibility.Private -> R.string.trip_visibility_private
}
