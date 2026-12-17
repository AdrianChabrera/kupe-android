package app.kupe.ui.trips.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kupe.core.network.ApiException
import app.kupe.data.remote.ErrorCodes
import app.kupe.data.remote.OccupiedDatesResponse
import app.kupe.data.remote.Place
import app.kupe.data.remote.TripVisibility
import app.kupe.data.repository.TripsRepository
import app.kupe.ui.common.toMessageRes
import app.kupe.ui.trips.TripValidators
import app.kupe.utils.DAY_MS
import app.kupe.utils.DayRange
import app.kupe.utils.parseIsoEpochDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

abstract class TripFormViewModel(
    protected val trips: TripsRepository,
    private val tripId: String?,
    initialState: TripFormState,
) : ViewModel() {

    protected val mutableState = MutableStateFlow(initialState)
    val state: StateFlow<TripFormState> = mutableState.asStateFlow()

    protected abstract suspend fun persist(form: TripFormState): Result<String>

    open fun load() = Unit

    protected fun reloadOccupiedDates() {
        viewModelScope.launch {
            trips.occupiedDates().onSuccess { list ->
                mutableState.update { it.copy(otherRanges = list.otherTripsRanges()) }
            }
        }
    }

    protected fun List<OccupiedDatesResponse>.otherTripsRanges(): List<DayRange> =
        filterNot { it.tripId.equals(tripId, ignoreCase = true) }
            .mapNotNull { r ->
                val s = parseIsoEpochDay(r.startDate) ?: return@mapNotNull null
                val e = parseIsoEpochDay(r.endDate) ?: return@mapNotNull null
                DayRange(s, e)
            }

    fun onNameChange(value: String) =
        mutableState.update { it.copy(name = value.take(TripValidators.NAME_MAX), errorRes = null) }

    fun onDescriptionChange(value: String) =
        mutableState.update { it.copy(description = value.take(TripValidators.DESCRIPTION_MAX), errorRes = null) }

    fun onVisibilityChange(value: TripVisibility) =
        mutableState.update { it.copy(visibility = value, errorRes = null) }

    fun removeDestination(key: String) = mutableState.update { s ->
        s.copy(destinations = s.destinations.filterNot { it.key == key }, errorRes = null)
    }

    fun openAddSheet() = mutableState.update { s ->
        val suggested = suggestStartDay(s)?.times(DAY_MS)
        s.copy(sheet = DestinationSheetState(startDate = suggested, endDate = suggested))
    }

    fun openEditSheet(key: String) = mutableState.update { s ->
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

    fun dismissSheet() = mutableState.update { it.copy(sheet = null) }

    fun onSheetPlaceSelected(place: Place) = updateSheet { it.copy(place = place) }
    fun onSheetPlaceCleared() = updateSheet { it.copy(place = null) }

    fun onSheetStartDateChange(millis: Long) = updateSheet {
        val end = it.endDate
        it.copy(startDate = millis, endDate = if (end == null || end < millis) millis else end)
    }

    fun onSheetEndDateChange(millis: Long) = updateSheet { it.copy(endDate = millis) }

    private fun updateSheet(transform: (DestinationSheetState) -> DestinationSheetState) = mutableState.update { s ->
        val sheet = s.sheet ?: return@update s
        s.copy(sheet = transform(sheet))
    }

    fun confirmSheet() {
        val s = mutableState.value
        val sheet = s.sheet ?: return
        mutableState.update { it.copy(sheet = sheet.copy(showErrors = true)) }
        val place = sheet.place ?: return
        val start = sheet.startDate ?: return
        val end = sheet.endDate ?: return
        if (s.sheetDatesErrorRes != null) return

        mutableState.update { current ->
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

    private fun suggestStartDay(s: TripFormState): Long? {
        val lastEnd = s.destinations.maxOfOrNull { it.endDate / DAY_MS } ?: return null
        return listOf(lastEnd + 1, lastEnd).firstOrNull { day -> s.otherRanges.none { day in it } }
    }

    fun save() {
        val s = mutableState.value
        if (s.isSaving || s.savedTripId != null || s.isLoading || s.loadErrorRes != null) return
        mutableState.update { it.copy(showErrors = true) }
        if (TripValidators.tripName(s.name) != null) return
        if (TripValidators.tripDescription(s.description) != null) return
        if (s.destinationsErrorRes != null) return

        mutableState.update { it.copy(isSaving = true, errorRes = null) }
        viewModelScope.launch {
            persist(s)
                .onSuccess { id -> mutableState.update { it.copy(isSaving = false, savedTripId = id) } }
                .onFailure { e ->
                    mutableState.update { it.copy(isSaving = false, errorRes = e.toMessageRes()) }
                    if ((e as? ApiException)?.hasCode(ErrorCodes.DESTINATION_DATES_OVERLAP) == true) {
                        reloadOccupiedDates()
                    }
                }
        }
    }

    protected companion object {
        val DRAFT_ORDER = compareBy<DraftDestination>({ it.startDate }, { it.endDate })
    }
}
