package app.kupe.ui.trips.create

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
import app.kupe.ui.components.FormError
import app.kupe.ui.components.KupeButton
import app.kupe.ui.components.KupeTopBar
import app.kupe.ui.trips.TripValidators
import app.kupe.ui.trips.components.TripFormFields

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

            TripFormFields(
                name = state.name,
                description = state.description,
                visibility = state.visibility,
                onNameChange = viewModel::onNameChange,
                onDescriptionChange = viewModel::onDescriptionChange,
                onVisibilityChange = viewModel::onVisibilityChange,
                enabled = formEnabled,
                nameError = nameError,
                descriptionError = descriptionError,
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
