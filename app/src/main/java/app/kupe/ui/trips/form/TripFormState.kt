package app.kupe.ui.trips.form

import androidx.annotation.StringRes
import app.kupe.R
import app.kupe.data.remote.Place
import app.kupe.data.remote.TripDestinationRequest
import app.kupe.data.remote.TripVisibility
import app.kupe.ui.trips.TripValidators
import app.kupe.utils.DAY_MS
import app.kupe.utils.DayRange
import app.kupe.utils.toIsoDate

data class DraftDestination(
    val key: String,
    val destinationId: String?,
    val place: Place,
    val startDate: Long,
    val endDate: Long,
) {
    val range: DayRange get() = DayRange(startDate / DAY_MS, endDate / DAY_MS)

    fun toRequest() = TripDestinationRequest(
        destinationId = destinationId,
        placeId = place.id,
        startDate = startDate.toIsoDate(),
        endDate = endDate.toIsoDate(),
    )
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

data class TripFormState(
    val isLoading: Boolean = false,
    @StringRes val loadErrorRes: Int? = null,
    val name: String = "",
    val description: String = "",
    val visibility: TripVisibility = TripVisibility.Private,
    val destinations: List<DraftDestination> = emptyList(),
    val otherRanges: List<DayRange> = emptyList(),
    val sheet: DestinationSheetState? = null,
    val isSaving: Boolean = false,
    val showErrors: Boolean = false,
    val savedTripId: String? = null,
    @StringRes val errorRes: Int? = null,
    val showDeleteConfirm: Boolean = false,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
) {
    val isBusy: Boolean get() = isSaving || isDeleting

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
