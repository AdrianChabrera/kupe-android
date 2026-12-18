package app.kupe.ui.trips.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import app.kupe.core.locale.currentLocale
import app.kupe.ui.components.KupeTopBar
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainNavigationBarClearance
import app.kupe.ui.navigation.MainScaffold
import app.kupe.ui.theme.Coral
import app.kupe.ui.trips.components.DestinationSheet
import app.kupe.ui.trips.form.components.TripForm
import app.kupe.ui.trips.list.LoadError

@Composable
fun TripFormScreen(
    viewModel: TripFormViewModel,
    searchViewModel: DestinationSearchViewModel,
    @StringRes titleRes: Int,
    @StringRes submitTextRes: Int,
    submitIcon: ImageVector,
    onBack: () -> Unit,
    onSaved: (tripId: String) -> Unit,
    onNavigate: (MainDestination) -> Unit,
    topBarTrailingContent: (@Composable () -> Unit)? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val search by searchViewModel.state.collectAsStateWithLifecycle()
    val locale = currentLocale()

    LaunchedEffect(locale) { searchViewModel.onLocaleChange(locale) }
    LaunchedEffect(state.savedTripId) { state.savedTripId?.let(onSaved) }
    LaunchedEffect(state.sheet != null) { searchViewModel.onQueryChange("") }
    BackHandler(enabled = state.isBusy) { }

    val enabled = !state.isBusy
    val bottomPadding = MainNavigationBarClearance + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    MainScaffold(current = MainDestination.Trips, onNavigate = onNavigate) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .imePadding(),
        ) {
            KupeTopBar(
                title = stringResource(titleRes),
                onBack = onBack,
                backEnabled = enabled,
                centerTitle = false,
                modifier = Modifier.padding(start = 12.dp, end = 12.dp),
                trailingContent = topBarTrailingContent,
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    state.isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Coral,
                    )

                    state.loadErrorRes != null -> LoadError(
                        messageRes = state.loadErrorRes!!,
                        onRetry = viewModel::load,
                        bottomPadding = bottomPadding,
                    )

                    else -> TripForm(
                        state = state,
                        viewModel = viewModel,
                        submitText = stringResource(submitTextRes),
                        submitIcon = submitIcon,
                        enabled = enabled,
                        bottomPadding = bottomPadding,
                    )
                }
            }
        }
    }

    val sheet = state.sheet
    if (sheet != null) {
        val placeError = if (sheet.showErrors && sheet.place == null) {
            stringResource(R.string.error_destination_required)
        } else null
        val datesError = if (sheet.showErrors) state.sheetDatesErrorRes?.let { stringResource(it) } else null

        DestinationSheet(
            title = stringResource(
                if (sheet.isEditing) R.string.edit_destination_title else R.string.add_destination_title,
            ),
            confirmText = stringResource(if (sheet.isEditing) R.string.action_save else R.string.action_add),
            place = sheet.place,
            search = search.search,
            onQueryChange = searchViewModel::onQueryChange,
            onPlaceSelected = viewModel::onSheetPlaceSelected,
            onPlaceCleared = viewModel::onSheetPlaceCleared,
            startDate = sheet.startDate,
            endDate = sheet.endDate,
            onStartDateChange = viewModel::onSheetStartDateChange,
            onEndDateChange = viewModel::onSheetEndDateChange,
            onConfirm = viewModel::confirmSheet,
            onDismiss = viewModel::dismissSheet,
            placeError = placeError,
            datesError = datesError,
            otherRanges = state.otherRanges,
        )
    }
}
