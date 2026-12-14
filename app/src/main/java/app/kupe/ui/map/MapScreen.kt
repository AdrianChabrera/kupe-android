package app.kupe.ui.map

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.Flags
import app.kupe.ui.auth.SearchPicker
import app.kupe.ui.components.KupeButton
import app.kupe.ui.components.KupeButtonStyle
import app.kupe.ui.map.components.KupeMap
import app.kupe.ui.map.components.KupeMapController
import app.kupe.ui.map.components.MapMarker
import app.kupe.ui.map.components.NotVisitedDestinationCard
import app.kupe.ui.map.components.VisitedDestinationCard
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainScaffold
import app.kupe.ui.theme.Coral
import app.kupe.ui.theme.Ink

@Composable
fun MapScreen(
    viewModel: DestinationSearchViewModel,
    onCreateTrip: () -> Unit,
    onLogout: () -> Unit,
    onNavigate: (MainDestination) -> Unit,
    onTripDetails: (tripId: String) -> Unit,
    onCountryOverview: (countryIso2: String) -> Unit = {}, // TODO: navigate once the screen exists
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val locale = currentLocale()
    val focusManager = LocalFocusManager.current
    val selected = state.selected
    var mapController by remember { mutableStateOf<KupeMapController?>(null) }

    LaunchedEffect(locale) { viewModel.onLocaleChange(locale) }

    LaunchedEffect(mapController, selected?.place?.id) {
        val controller = mapController ?: return@LaunchedEffect
        val place = selected?.place
        if (place == null) controller.clearDestination()
        else controller.showDestination(place.lat, place.lon)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    LaunchedEffect(mapController, state.markerPlaces) {
        val controller = mapController ?: return@LaunchedEffect
        controller.setMarkers(
            state.markerPlaces.map { MapMarker(it.place.id, it.place.lat, it.place.lon, it.upcoming) }
        )
    }

    BackHandler(enabled = selected != null, onBack = viewModel::clearSelection)

    MainScaffold(current = MainDestination.Map, onNavigate = onNavigate) {
        KupeMap(
            modifier = Modifier.fillMaxSize(),
            onMapReady = { mapController = it },
            onMarkerClick = viewModel::selectMarkerPlace,
        )

        if (selected == null) {
            KupeButton(
                text = stringResource(R.string.action_logout),
                onClick = onLogout,
                style = KupeButtonStyle.Neutral,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .systemBarsPadding()
                    .padding(start = 16.dp, top = 84.dp),
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .systemBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                SearchPicker(
                    state = state.search,
                    results = state.search.results,
                    onQueryChange = viewModel::onQueryChange,
                    onSelect = { place ->
                        focusManager.clearFocus()
                        viewModel.select(place)
                    },
                    itemKey = { it.id },
                    itemLabel = { it.displayLabel(locale) },
                    itemFlag = { Flags.forCountry(it.countryIso2) },
                    placeholder = stringResource(R.string.search_destinations_hint),
                    modifier = Modifier.weight(1f).heightIn(max = 360.dp),
                )
                FilledIconButton(
                    onClick = onCreateTrip,
                    modifier = Modifier.size(52.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Coral,
                        contentColor = Ink,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.action_create_trip),
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        } else {
            val place = selected.place
            val tripDestinations = state.tripDestinations
            val currentDestinationId = selected.currentDestinationId
            if (tripDestinations != null && currentDestinationId != null) {
                VisitedDestinationCard(
                    trip = tripDestinations,
                    currentDestinationId = currentDestinationId,
                    visitsByPlace = state.visitsByPlace,
                    onDestinationFocused = viewModel::focusDestination,
                    onVisitSelected = viewModel::selectVisit,
                    onClose = viewModel::clearSelection,
                    onTripDetails = onTripDetails,
                    onCountryOverview = onCountryOverview,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            } else {
                val visits = state.visitsByPlace[placeKey(place.id)]
                NotVisitedDestinationCard(
                    title = place.displayLabel(locale),
                    visited = if (visits != null && visits.isEmpty()) false else null,
                    flagUrl = Flags.forCountry(place.countryIso2),
                    onClose = viewModel::clearSelection,
                    onCountryOverview = { onCountryOverview(place.countryIso2) },
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}