package app.kupe.ui.trips.create

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.data.remote.TripVisibility
import app.kupe.ui.components.FormError
import app.kupe.ui.components.KupeButton
import app.kupe.ui.components.KupeChoiceChips
import app.kupe.ui.components.KupeTextField
import app.kupe.ui.components.KupeTopBar
import app.kupe.ui.theme.Coral
import app.kupe.ui.trips.TripValidators

@Composable
fun CreateTripScreen(
    viewModel: CreateTripViewModel,
    onBack: () -> Unit,
    onCreated: (tripId: String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    BackHandler(enabled = state.isLoading) { }
    LaunchedEffect(state.createdTripId) { state.createdTripId?.let(onCreated) }

    val nameError = if (state.showErrors) TripValidators.tripName(state.name)?.let { stringResource(it) } else null
    val descriptionError = if (state.showErrors) TripValidators.tripDescription(state.description)?.let { stringResource(it) } else null

    val formEnabled = !state.isLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .padding(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 24.dp),
    ) {
        KupeTopBar(
            title = stringResource(R.string.create_trip_title),
            onBack = onBack,
            backEnabled = formEnabled,
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .padding(top = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(R.string.create_trip_prompt), style = MaterialTheme.typography.bodyMedium)

            KupeTextField(
                label = stringResource(R.string.label_trip_name),
                value = state.name,
                onValueChange = viewModel::onNameChange,
                enabled = formEnabled,
                error = nameError,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            KupeTextField(
                label = stringResource(R.string.label_trip_description),
                value = state.description,
                onValueChange = viewModel::onDescriptionChange,
                enabled = formEnabled,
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
                selected = state.visibility,
                onSelect = viewModel::onVisibilityChange,
                label = { stringResource(it.labelRes()) },
                enabled = formEnabled,
            )

            FormError(state.errorRes)
        }
        KupeButton(
            text = stringResource(R.string.action_create_trip),
            onClick = viewModel::createTrip,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            loading = state.isLoading,
        )
    }
}

@StringRes
private fun TripVisibility.labelRes(): Int = when (this) {
    TripVisibility.Public -> R.string.trip_visibility_public
    TripVisibility.Private -> R.string.trip_visibility_private
}