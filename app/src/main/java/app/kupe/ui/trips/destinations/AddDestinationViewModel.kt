package app.kupe.ui.trips.destinations

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.core.network.ApiException
import app.kupe.data.remote.ErrorCodes
import app.kupe.data.remote.Place
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.common.toMessageRes
import app.kupe.ui.trips.TripValidators
import app.kupe.utils.DAY_MS
import app.kupe.utils.DayRange
import app.kupe.utils.parseIsoEpochDay
import app.kupe.utils.toIsoDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal fun maxEndDay(startDay: Long, own: DayRange?, others: List<DayRange>): Long? {
    val ownCap = if (own != null && startDay < own.end) own.start else null
    val othersCap = others.filter { it.start > startDay }.minOfOrNull { it.start }?.minus(1)
    return listOfNotNull(ownCap, othersCap).minOrNull()
}

data class AddDestinationState(
    val place: Place? = null,
    val startDate: Long? = null,                    // millis UTC
    val endDate: Long? = null,
    val ownRange: DayRange? = null,                 // rango de ESTE viaje (null si aún no tiene destinos)
    val otherRanges: List<DayRange> = emptyList(),  // rangos de los demás viajes
    val isLoadingTrip: Boolean = true,
    val isSaving: Boolean = false,
    val showErrors: Boolean = false,
    val added: Boolean = false,
    @StringRes val errorRes: Int? = null,
) {
    val tripStart: Long? get() = ownRange?.let { it.start * DAY_MS }
    val tripEnd: Long? get() = ownRange?.let { it.end * DAY_MS }

    val maxEndMillis: Long?
        get() = startDate?.let { maxEndDay(it / DAY_MS, ownRange, otherRanges) }?.times(DAY_MS)

    val datesErrorRes: Int?
        get() {
            val s = startDate ?: return null
            val e = endDate ?: return null
            return TripValidators.destinationDates(s, e, tripStart, tripEnd, otherRanges)
        }
}

class AddDestinationViewModel(
    private val tripId: String,
    private val trips: TripsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AddDestinationState())
    val state: StateFlow<AddDestinationState> = _state.asStateFlow()

    init { loadOccupied(silent = false) }

    fun reload() = loadOccupied(silent = false)

    private fun loadOccupied(silent: Boolean) {
        if (!silent) _state.update { it.copy(isLoadingTrip = true, errorRes = null) }
        viewModelScope.launch {
            trips.occupiedDates()
                .onSuccess { list ->
                    val ranges = list.mapNotNull { r ->
                        val s = parseIsoEpochDay(r.startDate) ?: return@mapNotNull null
                        val e = parseIsoEpochDay(r.endDate) ?: return@mapNotNull null
                        r.tripId to DayRange(s, e)
                    }
                    val (mine, others) = ranges.partition { it.first.equals(tripId, ignoreCase = true) }
                    val own = mine.firstOrNull()?.second
                    val otherRanges = others.map { it.second }

                    _state.update {
                        val base = it.copy(isLoadingTrip = false, ownRange = own, otherRanges = otherRanges)
                        if (base.startDate != null) base
                        else {
                            val suggested = suggestDay(own, otherRanges)?.times(DAY_MS)
                            base.copy(startDate = suggested, endDate = suggested)
                        }
                    }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(isLoadingTrip = false, errorRes = if (silent) it.errorRes else e.toMessageRes())
                    }
                }
        }
    }

    private fun suggestDay(own: DayRange?, others: List<DayRange>): Long? {
        if (own == null) return null
        return listOf(own.end + 1, own.start - 1).firstOrNull { day -> others.none { day in it } }
    }

    fun onPlaceSelected(place: Place) = _state.update { it.copy(place = place, errorRes = null) }
    fun onPlaceCleared() = _state.update { it.copy(place = null) }

    fun onStartDateChange(millis: Long) = _state.update {
        val max = maxEndDay(millis / DAY_MS, it.ownRange, it.otherRanges)
        val end = it.endDate
        val endInvalid = end == null || end < millis || (max != null && end / DAY_MS > max)
        it.copy(startDate = millis, endDate = if (endInvalid) millis else end, errorRes = null)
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
            trips.addDestination(tripId, place.id, start.toIsoDate(), end.toIsoDate())
                .onSuccess { _state.update { it.copy(isSaving = false, added = true) } }
                .onFailure { e ->
                    _state.update { it.copy(isSaving = false, errorRes = e.toMessageRes()) }
                    if ((e as? ApiException)?.hasCode(ErrorCodes.DESTINATION_DATES_OVERLAP) == true) {
                        loadOccupied(silent = true)
                    }
                }
        }
    }

    companion object {
        fun factory(container: AppContainer, tripId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { AddDestinationViewModel(tripId, container.tripsRepository) }
        }
    }
}