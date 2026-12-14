package app.kupe.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.remote.DestinationStatus
import app.kupe.data.remote.DestinationVisitResponse
import app.kupe.data.remote.Place
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.data.repository.GeoRepository
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.auth.SearchState
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

data class SelectedDestination(
    val place: Place,
    val currentDestinationId: String? = null,
)

data class MarkerPlace(
    val place: Place,
    val upcoming: Boolean,
)

data class TripDestinations(
    val tripId: String,
    val items: List<TripDestinationResponse>,
)

data class DestinationSearchState(
    val search: SearchState<Place> = SearchState(),
    val selected: SelectedDestination? = null,
    val markerPlaces: List<MarkerPlace> = emptyList(),
    val tripDestinations: TripDestinations? = null,
    val visitsByPlace: Map<String, List<DestinationVisitResponse>> = emptyMap(),
)

fun placeKey(placeId: String): String = placeId.lowercase(Locale.ROOT)

class DestinationSearchViewModel(
    private val geo: GeoRepository,
    private val trips: TripsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DestinationSearchState())
    val state: StateFlow<DestinationSearchState> = _state.asStateFlow()

    private var language: String = Locale.getDefault().language
    private var searchJob: Job? = null
    private var cardJob: Job? = null
    private var markerPlacesJob: Job? = null
    private val tripDestinationsCache = HashMap<String, TripDestinations>()

    fun onLocaleChange(locale: Locale) {
        if (locale.language == language) return
        language = locale.language
        tripDestinationsCache.clear()
        refreshMarkerPlaces()
        val query = _state.value.search.query
        if (query.isNotBlank()) onQueryChange(query)
    }

    fun onQueryChange(value: String) {
        val query = value.take(MAX_QUERY_LENGTH)
        val term = query.trim()
        searchJob?.cancel()
        if (term.isEmpty()) {
            _state.update { it.copy(search = SearchState(query = query)) }
            return
        }
        _state.update { it.copy(search = it.search.copy(query = query, loading = true, error = false)) }
        searchJob = viewModelScope.launch {
            delay(DEBOUNCE_MS.milliseconds)
            geo.searchPlaces(term, language).fold(
                onSuccess = { places ->
                    _state.update { it.copy(search = it.search.copy(results = places, loading = false)) }
                },
                onFailure = {
                    _state.update { it.copy(search = it.search.copy(results = emptyList(), loading = false, error = true)) }
                },
            )
        }
    }

    fun select(place: Place) {
        searchJob?.cancel()
        cardJob?.cancel()
        tripDestinationsCache.clear()
        _state.update {
            it.copy(
                search = SearchState(),
                selected = SelectedDestination(place),
                tripDestinations = null,
                visitsByPlace = emptyMap(),
            )
        }
        cardJob = viewModelScope.launch {
            val visits = fetchVisits(place.id) ?: return@launch
            val visit = defaultVisit(visits) ?: return@launch
            showVisit(place.id, visit)
        }
    }

    fun refreshMarkerPlaces() {
        markerPlacesJob?.cancel()
        markerPlacesJob = viewModelScope.launch {
            trips.visitedDestinations(language).onSuccess { markers ->
                val places = markers.map {
                    MarkerPlace(
                        place = Place(
                            id = it.placeId,
                            translatedName = it.name,
                            countryIso2 = it.countryCode,
                            lat = it.lat,
                            lon = it.lon,
                        ),
                        upcoming = it.status == DestinationStatus.UPCOMING,
                    )
                }
                _state.update { it.copy(markerPlaces = places) }
            }
        }
    }

    fun refresh() {
        tripDestinationsCache.clear()
        refreshMarkerPlaces()

        val selected = _state.value.selected ?: return
        cardJob?.cancel()
        cardJob = viewModelScope.launch {
            val visits = trips.destinationVisits(selected.place.id).getOrNull()
                ?.sortedWith(compareBy({ it.startDate }, { it.endDate }))
                ?: return@launch

            val current = visits.firstOrNull { it.destinationId == selected.currentDestinationId }
                ?: defaultVisit(visits)

            if (current == null) {
                _state.update { it.copy(selected = null, tripDestinations = null, visitsByPlace = emptyMap()) }
                return@launch
            }

            _state.update { it.copy(visitsByPlace = mapOf(placeKey(selected.place.id) to visits)) }
            showVisit(selected.place.id, current)
        }
    }

    fun selectMarkerPlace(placeId: String) {
        _state.value.markerPlaces
            .firstOrNull { it.place.id.equals(placeId, ignoreCase = true) }
            ?.let { select(it.place) }
    }

    fun focusDestination(destination: TripDestinationResponse) {
        val state = _state.value
        val selected = state.selected ?: return
        if (selected.currentDestinationId == destination.id) return
        if (state.tripDestinations?.items?.any { it.id == destination.id } != true) return
        _state.update {
            it.copy(
                selected = SelectedDestination(
                    place = Place(
                        id = destination.placeId,
                        translatedName = destination.placeName,
                        countryIso2 = destination.placeCountryCode,
                        lat = destination.placeLat,
                        lon = destination.placeLon,
                    ),
                    currentDestinationId = destination.id,
                ),
            )
        }
        if (!state.visitsByPlace.containsKey(placeKey(destination.placeId))) {
            viewModelScope.launch { fetchVisits(destination.placeId) }
        }
    }

    fun selectVisit(visit: DestinationVisitResponse) {
        val state = _state.value
        val selected = state.selected ?: return
        if (selected.currentDestinationId == visit.destinationId) return
        _state.update { it.copy(selected = selected.copy(currentDestinationId = visit.destinationId)) }
        if (state.tripDestinations?.tripId != visit.tripId) {
            cardJob?.cancel()
            cardJob = viewModelScope.launch { loadTripDestinations(visit.tripId) }
        }
    }

    fun clearSelection() {
        cardJob?.cancel()
        _state.update { it.copy(selected = null, tripDestinations = null, visitsByPlace = emptyMap()) }
    }

    private suspend fun showVisit(placeId: String, visit: DestinationVisitResponse) {
        _state.update { s ->
            val selected = s.selected
            if (selected != null && selected.place.id.equals(placeId, ignoreCase = true)) {
                s.copy(selected = selected.copy(currentDestinationId = visit.destinationId))
            } else s
        }
        loadTripDestinations(visit.tripId)
    }

    private suspend fun fetchVisits(placeId: String): List<DestinationVisitResponse>? {
        _state.value.visitsByPlace[placeKey(placeId)]?.let { return it }
        val visits = trips.destinationVisits(placeId).getOrNull()
            ?.sortedWith(compareBy({ it.startDate }, { it.endDate }))
            ?: return null
        _state.update { it.copy(visitsByPlace = it.visitsByPlace + (placeKey(placeId) to visits)) }
        return visits
    }

    private suspend fun loadTripDestinations(tripId: String) {
        val loaded = tripDestinationsCache[tripId]
            ?: trips.tripDestinations(tripId, language).getOrNull()?.let { list ->
                TripDestinations(tripId, list.sortedWith(compareBy({ it.startDate }, { it.endDate })))
            }?.also { tripDestinationsCache[tripId] = it }
            ?: return
        _state.update { it.copy(tripDestinations = loaded) }
        prefetchVisits(loaded.items)
    }

    private suspend fun prefetchVisits(items: List<TripDestinationResponse>) = coroutineScope {
        items.map { it.placeId }
            .distinctBy(::placeKey)
            .filterNot { _state.value.visitsByPlace.containsKey(placeKey(it)) }
            .map { id -> async { fetchVisits(id) } }
            .awaitAll()
    }

    private fun defaultVisit(visits: List<DestinationVisitResponse>): DestinationVisitResponse? =
        visits.lastOrNull { it.status == DestinationStatus.VISITED } ?: visits.firstOrNull()

    companion object {
        private const val MAX_QUERY_LENGTH = 100
        private const val DEBOUNCE_MS = 300L

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { DestinationSearchViewModel(container.geoRepository, container.tripsRepository) }
        }
    }
}
