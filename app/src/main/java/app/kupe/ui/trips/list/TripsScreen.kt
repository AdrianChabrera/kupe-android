package app.kupe.ui.trips.list

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.ui.components.KupeButton
import app.kupe.ui.map.DestinationSearchViewModel
import app.kupe.ui.trips.destinations.AddDestinationSheet
import app.kupe.ui.trips.destinations.AddDestinationViewModel
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainNavigationBarClearance
import app.kupe.ui.navigation.MainScaffold
import app.kupe.ui.theme.Coral
import app.kupe.ui.theme.Ink
import app.kupe.ui.trips.list.components.TripCard

@Composable
fun TripsScreen(
    viewModel: TripsViewModel,
    addDestinationViewModel: AddDestinationViewModel,
    searchViewModel: DestinationSearchViewModel,
    onNavigate: (MainDestination) -> Unit,
    onCreateTrip: () -> Unit,
    onTripClick: (tripId: String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    val trips = state.trips
    val bottomPadding = MainNavigationBarClearance + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    MainScaffold(current = MainDestination.Trips, onNavigate = onNavigate) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding(),
        ) {
            TripsHeader(showCreate = !trips.isNullOrEmpty(), onCreateTrip = onCreateTrip)

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    trips == null && state.isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Coral,
                    )

                    trips == null -> LoadError(
                        messageRes = state.errorRes ?: R.string.error_generic,
                        onRetry = viewModel::refresh,
                        bottomPadding = bottomPadding,
                    )

                    trips.isEmpty() -> EmptyTrips(onCreateTrip = onCreateTrip, bottomPadding = bottomPadding)

                    else -> PullToRefreshBox(
                        isRefreshing = state.isRefreshing,
                        onRefresh = { viewModel.refresh(fromPull = true) },
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 22.dp, end = 22.dp, bottom = bottomPadding),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            items(trips, key = { it.id }) { trip ->
                                TripCard(
                                    trip = trip,
                                    onClick = { onTripClick(trip.id) },
                                    onAddDestinations = { addDestinationViewModel.open(trip.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    AddDestinationSheet(
        viewModel = addDestinationViewModel,
        searchViewModel = searchViewModel,
        onAdded = { viewModel.refresh() },
    )
}

@Composable
private fun TripsHeader(showCreate: Boolean, onCreateTrip: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.trips_title),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Medium,
        )
        if (showCreate) {
            FilledIconButton(
                onClick = onCreateTrip,
                modifier = Modifier.size(40.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Coral, contentColor = Ink),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.action_create_trip),
                )
            }
        }
    }
}

@Composable
private fun EmptyTrips(onCreateTrip: () -> Unit, bottomPadding: Dp) {
    Column(
        modifier = Modifier.fillMaxSize().padding(start = 32.dp, end = 32.dp, bottom = bottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.trips_empty_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        KupeButton(text = stringResource(R.string.trips_empty_action), onClick = onCreateTrip)
    }
}

@Composable
internal fun LoadError(@StringRes messageRes: Int, onRetry: () -> Unit, bottomPadding: Dp) {
    Column(
        modifier = Modifier.fillMaxSize().padding(start = 32.dp, end = 32.dp, bottom = bottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        KupeButton(text = stringResource(R.string.action_retry), onClick = onRetry)
    }
}