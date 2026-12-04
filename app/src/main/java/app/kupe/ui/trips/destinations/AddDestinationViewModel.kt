package app.kupe.ui.trips.destinations

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.R
import app.kupe.data.remote.Place
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.common.toMessageRes
import app.kupe.ui.trips.TripValidators
import app.kupe.utils.DAY_MS
import app.kupe.utils.parseIsoDateUtc
import app.kupe.utils.toIsoDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddDestinationState(
    val place: Place? = null,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val tripStart: Long? = null,
    val tripEnd: Long? = null,
    val occupiedDays: Set<Long> = emptySet(),
    val isLoadingTrip: Boolean = true,
    val isSaving: Boolean = false,
    val showErrors: Boolean = false,
    val added: Boolean = false,
    @StringRes val errorRes: Int? = null,
) {
    val datesErrorRes: Int?
        get() = if (startDate == null || endDate == null) null
        else TripValidators.destinationDates(startDate, endDate, tripStart, tripEnd)
}

class AddDestinationViewModel(
    private val tripId: String,
    private val trips: TripsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AddDestinationState())
    val state: StateFlow<AddDestinationState> = _state.asStateFlow()

    init { loadTripRange() }

    fun loadTripRange() {
        _state.update { it.copy(isLoadingTrip = true, errorRes = null) }
        viewModelScope.launch {
            trips.tripDestinations(tripId).fold(
                onSuccess = { list ->
                    val starts = list.mapNotNull { parseIsoDateUtc(it.startDate) }
                    val ends = list.mapNotNull { parseIsoDateUtc(it.endDate) }
                    val tripStart = starts.minOrNull()
                    val tripEnd = ends.maxOrNull()
                    val occupied = buildSet {
                        list.forEach { d ->
                            val s = parseIsoDateUtc(d.startDate)?.div(DAY_MS) ?: return@forEach
                            val e = parseIsoDateUtc(d.endDate)?.div(DAY_MS) ?: return@forEach
                            for (day in s..e) add(day)
                        }
                    }
                    _state.update {
                        val suggested = tripEnd?.plus(DAY_MS)
                        it.copy(
                            isLoadingTrip = false,
                            tripStart = tripStart,
                            tripEnd = tripEnd,
                            occupiedDays = occupied,
                            startDate = it.startDate ?: suggested,
                            endDate = it.endDate ?: suggested,
                        )
                    }
                },
                onFailure = { e ->
                    _state.update { it.copy(isLoadingTrip = false, errorRes = e.toMessageRes()) }
                },
            )
        }
    }

    fun onPlaceSelected(place: Place) = _state.update { it.copy(place = place, errorRes = null) }
    fun onPlaceCleared() = _state.update { it.copy(place = null) }

    fun onStartDateChange(millis: Long) = _state.update {
        val end = it.endDate
        it.copy(startDate = millis, endDate = if (end == null || end < millis) millis else end, errorRes = null)
    }

    fun onEndDateChange(millis: Long) = _state.update { it.copy(endDate = millis, errorRes = null) }

    fun add() {
        val s = _state.value
        if (s.isSaving || s.added || s.isLoadingTrip) return
        _state.update { it.copy(showErrors = true) }
        val place = s.place ?: return
        val start = s.startDate ?: return
        val end = s.endDate ?: return
        if (s.datesErrorRes != null) return

        _state.update { it.copy(isSaving = true, errorRes = null) }
        viewModelScope.launch {
            trips.addDestination(tripId, place.id, start.toIsoDate(), end.toIsoDate()).fold(
                onSuccess = { _state.update { it.copy(isSaving = false, added = true) } },
                onFailure = { e -> _state.update { it.copy(isSaving = false, errorRes = e.toMessageRes()) } },
            )
        }
    }

    companion object {
        fun factory(container: AppContainer, tripId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { AddDestinationViewModel(tripId, container.tripsRepository) }
        }
    }
}