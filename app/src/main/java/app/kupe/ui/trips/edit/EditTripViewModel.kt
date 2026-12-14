package app.kupe.ui.trips.edit

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kupe.R
import app.kupe.core.network.ApiException
import app.kupe.data.remote.ErrorCodes
import app.kupe.data.remote.OccupiedDatesResponse
import app.kupe.data.remote.Place
import app.kupe.data.remote.TripDestinationEditRequest
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.data.remote.TripVisibility
import app.kupe.data.repository.TripsRepository
import app.kupe.di.AppContainer
import app.kupe.ui.common.toMessageRes
import app.kupe.ui.trips.TripValidators
import app.kupe.utils.DAY_MS
import app.kupe.utils.DayRange
import app.kupe.utils.parseIsoDateUtc
import app.kupe.utils.parseIsoEpochDay
import app.kupe.utils.toIsoDate
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

data class DraftDestination(
    val key: String,
    val destinationId: String?,
    val place: Place,
    val startDate: Long,
    val endDate: Long,
) {
    val range: DayRange get() = DayRange(startDate / DAY_MS, endDate / DAY_MS)
}

data class DestinationSheetState(
    val editingKey: String? = null,
    val place: Place? = null,
    val startDate: Long? = null,
    val endDate: Long? = null,
    val showErrors: Boolean = false,
) {
    val isEditing: Boolean get() = editingKey != null
}

data class EditTripState(
    val isLoading: Boolean = true,
    @StringRes val loadErrorRes: Int? = null,
    val name: String = "",
    val description: String = "",
    val visibility: TripVisibility = TripVisibility.Private,
    val destinations: List<DraftDestination> = emptyList(),
    val originalDestinations: List<DraftDestination> = emptyList(),
    val otherRanges: List<DayRange> = emptyList(),
    val sheet: DestinationSheetState? = null,
    val isSaving: Boolean = false,
    val showErrors: Boolean = false,
    val saved: Boolean = false,
    @StringRes val errorRes: Int? = null,
) {
    val destinationsChanged: Boolean get() = destinations != originalDestinations

    @get:StringRes
    val destinationsErrorRes: Int?
        get() = TripValidators.destinationRanges(destinations.map { it.range }, otherRanges)

    @get:StringRes
    val sheetDatesErrorRes: Int?
        get() {
            val sheet = sheet ?: return null
            val start = sheet.startDate
            val end = sheet.endDate
            if (start == null || end == null) return R.string.error_destination_dates_required
            val others = destinations.filter { it.key != sheet.editingKey }.map { it.range }
            return TripValidators.destinationRanges(others + DayRange(start / DAY_MS, end / DAY_MS), otherRanges)
        }
}

class EditTripViewModel(
    private val tripId: String,
    private val trips: TripsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(EditTripState())
    val state: StateFlow<EditTripState> = _state.asStateFlow()

    private val language: String get() = Locale.getDefault().language

    init { load() }

    fun load() {
        _state.update { it.copy(isLoading = true, loadErrorRes = null) }
        viewModelScope.launch {
            val (tripResult, occupiedResult) = coroutineScope {
                val trip = async { trips.trip(tripId, language) }
                val occupied = async { trips.occupiedDates() }
                trip.await() to occupied.await()
            }
            tripResult
                .onSuccess { trip ->
                    val drafts = trip.destinations
                        .map { it.toDraft() }
                        .sortedWith(DRAFT_ORDER)
                    _state.update {
                        it.copy(
                            isLoading = false,
                            name = trip.name,
                            description = trip.description.orEmpty(),
                            visibility = trip.visibility ?: TripVisibility.Private,
                            destinations = drafts,
                            originalDestinations = drafts,
                            otherRanges = occupiedResult.getOrNull()?.otherTripsRanges().orEmpty(),
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(isLoading = false, loadErrorRes = e.toMessageRes()) } }
        }
    }

    private fun reloadOccupiedDates() {
        viewModelScope.launch {
            trips.occupiedDates().onSuccess { list ->
                _state.update { it.copy(otherRanges = list.otherTripsRanges()) }
            }
        }
    }

    private fun List<OccupiedDatesResponse>.otherTripsRanges(): List<DayRange> =
        filterNot { it.tripId.equals(tripId, ignoreCase = true) }
            .mapNotNull { r ->
                val s = parseIsoEpochDay(r.startDate) ?: return@mapNotNull null
                val e = parseIsoEpochDay(r.endDate) ?: return@mapNotNull null
                DayRange(s, e)
            }

    fun onNameChange(value: String) =
        _state.update { it.copy(name = value.take(TripValidators.NAME_MAX), errorRes = null) }

    fun onDescriptionChange(value: String) =
        _state.update { it.copy(description = value.take(TripValidators.DESCRIPTION_MAX), errorRes = null) }

    fun onVisibilityChange(value: TripVisibility) =
        _state.update { it.copy(visibility = value, errorRes = null) }

    fun removeDestination(key: String) = _state.update { s ->
        s.copy(destinations = s.destinations.filterNot { it.key == key }, errorRes = null)
    }

    fun openAddSheet() = _state.update { s ->
        val suggested = suggestStartDay(s)?.times(DAY_MS)
        s.copy(sheet = DestinationSheetState(startDate = suggested, endDate = suggested))
    }

    fun openEditSheet(key: String) = _state.update { s ->
        val draft = s.destinations.firstOrNull { it.key == key } ?: return@update s
        s.copy(
            sheet = DestinationSheetState(
                editingKey = key,
                place = draft.place,
                startDate = draft.startDate,
                endDate = draft.endDate,
            ),
        )
    }

    fun dismissSheet() = _state.update { it.copy(sheet = null) }

    fun onSheetPlaceSelected(place: Place) = updateSheet { it.copy(place = place) }
    fun onSheetPlaceCleared() = updateSheet { it.copy(place = null) }

    fun onSheetStartDateChange(millis: Long) = updateSheet {
        val end = it.endDate
        it.copy(startDate = millis, endDate = if (end == null || end < millis) millis else end)
    }

    fun onSheetEndDateChange(millis: Long) = updateSheet { it.copy(endDate = millis) }

    private fun updateSheet(transform: (DestinationSheetState) -> DestinationSheetState) = _state.update { s ->
        val sheet = s.sheet ?: return@update s
        s.copy(sheet = transform(sheet))
    }

    fun confirmSheet() {
        val s = _state.value
        val sheet = s.sheet ?: return
        _state.update { it.copy(sheet = sheet.copy(showErrors = true)) }
        val place = sheet.place ?: return
        val start = sheet.startDate ?: return
        val end = sheet.endDate ?: return
        if (s.sheetDatesErrorRes != null) return

        _state.update { current ->
            val existing = current.destinations.firstOrNull { it.key == sheet.editingKey }
            val draft = DraftDestination(
                key = existing?.key ?: UUID.randomUUID().toString(),
                destinationId = existing?.destinationId,
                place = place,
                startDate = start,
                endDate = end,
            )
            val updated = if (existing == null) {
                current.destinations + draft
            } else {
                current.destinations.map { if (it.key == draft.key) draft else it }
            }
            current.copy(destinations = updated.sortedWith(DRAFT_ORDER), sheet = null, errorRes = null)
        }
    }

    private fun suggestStartDay(s: EditTripState): Long? {
        val lastEnd = s.destinations.maxOfOrNull { it.endDate / DAY_MS } ?: return null
        return listOf(lastEnd + 1, lastEnd).firstOrNull { day -> s.otherRanges.none { day in it } }
    }

    fun save() {
        val s = _state.value
        if (s.isSaving || s.saved || s.isLoading || s.loadErrorRes != null) return
        _state.update { it.copy(showErrors = true) }
        if (TripValidators.tripName(s.name) != null) return
        if (TripValidators.tripDescription(s.description) != null) return
        if (s.destinationsErrorRes != null) return

        val destinations = if (s.destinationsChanged) {
            s.destinations.map {
                TripDestinationEditRequest(
                    destinationId = it.destinationId,
                    placeId = it.place.id,
                    startDate = it.startDate.toIsoDate(),
                    endDate = it.endDate.toIsoDate(),
                )
            }
        } else null

        _state.update { it.copy(isSaving = true, errorRes = null) }
        viewModelScope.launch {
            trips.editTrip(tripId, s.name, s.description, s.visibility, destinations, language)
                .onSuccess { _state.update { it.copy(isSaving = false, saved = true) } }
                .onFailure { e ->
                    _state.update { it.copy(isSaving = false, errorRes = e.toMessageRes()) }
                    if ((e as? ApiException)?.hasCode(ErrorCodes.DESTINATION_DATES_OVERLAP) == true) {
                        reloadOccupiedDates()
                    }
                }
        }
    }

    private fun TripDestinationResponse.toDraft() = DraftDestination(
        key = id,
        destinationId = id,
        place = Place(
            id = placeId,
            translatedName = placeName,
            countryIso2 = placeCountryCode,
            lat = placeLat,
            lon = placeLon,
        ),
        startDate = parseIsoDateUtc(startDate) ?: 0L,
        endDate = parseIsoDateUtc(endDate) ?: 0L,
    )

    companion object {
        private val DRAFT_ORDER = compareBy<DraftDestination>({ it.startDate }, { it.endDate })

        fun factory(container: AppContainer, tripId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer { EditTripViewModel(tripId, container.tripsRepository) }
        }
    }
}
