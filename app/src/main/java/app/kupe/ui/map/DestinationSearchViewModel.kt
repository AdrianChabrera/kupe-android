package app.kupe.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.data.remote.Place
import app.kupe.data.repository.GeoRepository
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.auth.SearchState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

data class SelectedDestination(
    val place: Place,
    val visited: Boolean? = null,
)

data class MarkerPlace(
    val place: Place,
    val upcoming: Boolean,
)

data class DestinationSearchState(
    val search: SearchState<Place> = SearchState(),
    val selected: SelectedDestination? = null,
    val markerPlaces: List<MarkerPlace> = emptyList(),
)

class DestinationSearchViewModel(
    private val geo: GeoRepository,
    private val trips: TripsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DestinationSearchState())
    val state: StateFlow<DestinationSearchState> = _state.asStateFlow()

    private var language: String = Locale.getDefault().language
    private var searchJob: Job? = null
    private var visitedJob: Job? = null
    private var markerPlacesJob: Job? = null

    fun onLocaleChange(locale: Locale) {
        if (locale.language == language) return
        language = locale.language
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
        visitedJob?.cancel()
        _state.update { it.copy(search = SearchState(), selected = SelectedDestination(place)) }
        visitedJob = viewModelScope.launch {
            trips.destinations(language).onSuccess { destinations ->
                val today = todayIso()
                val visited = destinations.any {
                    it.placeId.equals(place.id, ignoreCase = true) && it.startDate <= today
                }
                _state.update { s ->
                    val current = s.selected
                    if (current != null && current.place.id == place.id) {
                        s.copy(selected = current.copy(visited = visited))
                    } else s
                }
            }
        }
    }

    fun refreshMarkerPlaces() {
        markerPlacesJob?.cancel()
        markerPlacesJob = viewModelScope.launch {
            trips.destinations(language).onSuccess { destinations ->
                val today = todayIso()
                val places = destinations
                    .groupBy { it.placeId.lowercase(Locale.ROOT) }
                    .values
                    .mapNotNull { group ->
                        val withCoords = group.firstOrNull { it.placeLat != null && it.placeLon != null }
                            ?: return@mapNotNull null
                        MarkerPlace(
                            place = Place(
                                id = withCoords.placeId,
                                translatedName = withCoords.placeName,
                                countryIso2 = withCoords.placeCountryCode,
                                lat = withCoords.placeLat!!,
                                lon = withCoords.placeLon!!,
                            ),
                            upcoming = group.none { it.startDate <= today },
                        )
                    }
                _state.update { it.copy(markerPlaces = places) }
            }
        }
    }

    fun selectMarkerPlace(placeId: String) {
        _state.value.markerPlaces
            .firstOrNull { it.place.id.equals(placeId, ignoreCase = true) }
            ?.let { select(it.place) }
    }

    fun clearSelection() {
        visitedJob?.cancel()
        _state.update { it.copy(selected = null) }
    }

    private fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    companion object {
        private const val MAX_QUERY_LENGTH = 100
        private const val DEBOUNCE_MS = 300L

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { DestinationSearchViewModel(container.geoRepository, container.tripsRepository) }
        }
    }
}