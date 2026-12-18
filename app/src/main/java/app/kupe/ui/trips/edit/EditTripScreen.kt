package app.kupe.ui.trips.edit

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.ui.components.KupeConfirmDialog
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.theme.ErrorRed
import app.kupe.ui.trips.form.TripFormScreen

@Composable
fun EditTripScreen(
    viewModel: EditTripViewModel,
    searchViewModel: DestinationSearchViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    onDeleted: () -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isDeleted) { if (state.isDeleted) onDeleted() }

    TripFormScreen(
        viewModel = viewModel,
        searchViewModel = searchViewModel,
        titleRes = R.string.edit_trip_title,
        submitTextRes = R.string.action_save,
        submitIcon = Icons.Default.Save,
        onBack = onBack,
        onSaved = { onSaved() },
        onNavigate = onNavigate,
        topBarTrailingContent = if (!state.isLoading && state.loadErrorRes == null) {
            {
                IconButton(onClick = viewModel::onDeleteClick, enabled = !state.isBusy) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(R.string.action_delete_trip),
                        tint = ErrorRed,
                    )
                }
            }
        } else null,
    )

    if (state.showDeleteConfirm) {
        KupeConfirmDialog(
            title = stringResource(R.string.delete_trip_title),
            message = stringResource(R.string.delete_trip_message),
            confirmText = stringResource(R.string.action_delete),
            onConfirm = viewModel::confirmDelete,
            onDismiss = viewModel::onDeleteDismiss,
            isDestructive = true,
            isLoading = state.isDeleting,
        )
    }
}
