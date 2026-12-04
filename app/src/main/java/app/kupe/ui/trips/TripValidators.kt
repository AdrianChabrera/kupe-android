package app.kupe.ui.trips

import androidx.annotation.StringRes
import app.kupe.R
import app.kupe.utils.DAY_MS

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
    fun destinationDates(start: Long, end: Long, tripStart: Long?, tripEnd: Long?): Int? {
        if (end < start) return R.string.error_destination_end_before_start
        if (tripStart == null || tripEnd == null) return null
        val day = DAY_MS
        val adjacent = start == tripEnd + day || start == tripEnd ||
                end == tripStart - day || end == tripStart
        return if (adjacent) null else R.string.error_destination_dates_not_adjacent
    }

}
