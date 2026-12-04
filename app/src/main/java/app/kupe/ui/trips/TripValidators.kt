package app.kupe.ui.trips

import androidx.annotation.StringRes
import app.kupe.R
import app.kupe.utils.DAY_MS
import app.kupe.utils.DayRange

object TripValidators {
    @StringRes
    fun tripName(value: String): Int? = when {
        value.isBlank() -> R.string.error_trip_name_required
        value.trim().length !in 2..255 -> R.string.error_trip_name_length
        else -> null
    }

    @StringRes
    fun tripDescription(value: String): Int? = when {
        value.trim().length >= 1000 -> R.string.error_trip_description_length
        else -> null
    }

    @StringRes
    fun destinationDates(
        start: Long,
        end: Long,
        tripStart: Long?,
        tripEnd: Long?,
        otherTrips: List<DayRange>,
    ): Int? {
        if (end < start) return R.string.error_destination_end_before_start
        val s = start / DAY_MS
        val e = end / DAY_MS
        if (otherTrips.any { s <= it.end && e >= it.start }) return R.string.error_destination_dates_overlap
        if (tripStart == null || tripEnd == null) return null
        val ts = tripStart / DAY_MS
        val te = tripEnd / DAY_MS
        val adjacent = s == te + 1 || s == te || e == ts - 1 || e == ts
        return if (adjacent) null else R.string.error_destination_dates_not_adjacent
    }



}
