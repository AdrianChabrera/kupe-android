package app.kupe.ui.trips.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.data.remote.TripDetailResponse
import app.kupe.ui.components.KupeButton
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.trips.destinations.AddDestinationSheet
import app.kupe.ui.trips.destinations.AddDestinationViewModel
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainNavigationBarClearance
import app.kupe.ui.navigation.MainScaffold
import app.kupe.ui.theme.Coral
import app.kupe.ui.trips.detail.components.DestinationChips
import app.kupe.ui.trips.detail.components.DestinationsPager
import app.kupe.ui.trips.detail.components.TripDescription
import app.kupe.ui.trips.detail.components.TripDetailTopBar
import app.kupe.ui.trips.list.LoadError
import kotlinx.coroutines.launch

private val ScreenPadding = 24.dp

@Composable
fun TripDetailScreen(
    viewModel: TripDetailViewModel,
    addDestinationViewModel: AddDestinationViewModel,
    searchViewModel: DestinationSearchViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    val trip = state.trip
    val bottomPadding = MainNavigationBarClearance + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    MainScaffold(current = MainDestination.Trips, onNavigate = onNavigate) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding(),
        ) {
            TripDetailTopBar(trip = trip, onBack = onBack, onEdit = onEdit)

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    trip == null && state.isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Coral,
                    )

                    trip == null -> LoadError(
                        messageRes = state.errorRes ?: R.string.error_generic,
                        onRetry = viewModel::refresh,
                        bottomPadding = bottomPadding,
                    )

                    state.destinations.isEmpty() -> TripWithoutDestinations(
                        trip = trip,
                        onAddDestinations = { addDestinationViewModel.open(trip.id) },
                        bottomPadding = bottomPadding,
                    )

                    else -> TripWithDestinations(
                        trip = trip,
                        destinations = state.destinations,
                        onAddDestinations = { addDestinationViewModel.open(trip.id) },
                        bottomPadding = bottomPadding,
                    )
                }
            }
        }
    }

    AddDestinationSheet(
        viewModel = addDestinationViewModel,
        searchViewModel = searchViewModel,
        onAdded = viewModel::refresh,
    )
}

@Composable
private fun TripWithoutDestinations(
    trip: TripDetailResponse,
    onAddDestinations: () -> Unit,
    bottomPadding: Dp,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 16.dp, bottom = bottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TripDescription(trip.description, ScreenPadding)
        Spacer(Modifier.height(32.dp))
        KupeButton(text = stringResource(R.string.trip_add_destinations), onClick = onAddDestinations)
    }
}

@Composable
private fun TripWithDestinations(
    trip: TripDetailResponse,
    destinations: List<TripDestinationResponse>,
    onAddDestinations: () -> Unit,
    bottomPadding: Dp,
) {
    val pagerState = rememberPagerState { destinations.size }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = bottomPadding),
    ) {
        DestinationChips(
            destinations = destinations,
            selectedIndex = pagerState.targetPage,
            onSelect = { index -> scope.launch { pagerState.animateScrollToPage(index) } },
            onAddDestinations = onAddDestinations,
            ScreenPadding
        )

        Spacer(Modifier.height(16.dp))
        TripDescription(trip.description, ScreenPadding)
        Spacer(Modifier.height(24.dp))

        DestinationsPager(destinations = destinations, pagerState = pagerState)
    }
}