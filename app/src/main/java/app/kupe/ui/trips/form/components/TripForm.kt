package app.kupe.ui.trips.form.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.ui.components.FormError
import app.kupe.ui.components.KupeButton
import app.kupe.ui.theme.Coral
import app.kupe.ui.trips.TripValidators
import app.kupe.ui.trips.components.TripFormFields
import app.kupe.ui.trips.form.TripFormState
import app.kupe.ui.trips.form.TripFormViewModel

@Composable
fun TripForm(
    state: TripFormState,
    viewModel: TripFormViewModel,
    submitText: String,
    submitIcon: ImageVector,
    enabled: Boolean,
    bottomPadding: Dp,
) {
    val nameError = if (state.showErrors) TripValidators.tripName(state.name)?.let { stringResource(it) } else null
    val descriptionError = if (state.showErrors) {
        TripValidators.tripDescription(state.description)?.let { stringResource(it) }
    } else null
    val destinationsError = state.destinationsErrorRes?.let { stringResource(it) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TripFormFields(
            name = state.name,
            description = state.description,
            visibility = state.visibility,
            onNameChange = viewModel::onNameChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onVisibilityChange = viewModel::onVisibilityChange,
            enabled = enabled,
            nameError = nameError,
            descriptionError = descriptionError,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.label_destinations),
                style = MaterialTheme.typography.labelMedium,
                color = Coral,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = viewModel::openAddSheet, enabled = enabled) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_destination_title),
                    tint = Coral,
                )
            }
        }

        if (state.destinations.isEmpty()) {
            Text(stringResource(R.string.trip_form_no_destinations), style = MaterialTheme.typography.bodyMedium)
        }
        state.destinations.forEach { destination ->
            DestinationEditCard(
                destination = destination,
                onEditDates = { viewModel.openEditSheet(destination.key) },
                onRemove = { viewModel.removeDestination(destination.key) },
                enabled = enabled,
            )
        }

        destinationsError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        FormError(state.errorRes)

        KupeButton(
            text = submitText,
            onClick = viewModel::save,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            enabled = !state.isDeleting,
            loading = state.isSaving,
            trailingIcon = submitIcon,
        )
    }
}
