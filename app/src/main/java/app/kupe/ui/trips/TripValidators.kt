package app.kupe.ui.trips

import androidx.annotation.StringRes
import app.kupe.R
import app.kupe.utils.DAY_MS
import app.kupe.utils.DayRange

object TripValidators {
    const val NAME_MAX = 255
    const val DESCRIPTION_MAX = 1000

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

    @StringRes
    fun destinationRanges(ranges: List<DayRange>, otherTrips: List<DayRange>): Int? {
        if (ranges.isEmpty()) return null
        if (ranges.any { it.end < it.start }) return R.string.error_destination_end_before_start

        val ordered = ranges.sortedWith(compareBy({ it.start }, { it.end }))
        for (i in 1 until ordered.size) {
            val prev = ordered[i - 1]
            val curr = ordered[i]
            if (curr.start != prev.end && curr.start != prev.end + 1) {
                return R.string.error_destination_dates_not_contiguous
            }
        }

        val tripStart = ordered.minOf { it.start }
        val tripEnd = ordered.maxOf { it.end }
        if (otherTrips.any { tripStart <= it.end && tripEnd >= it.start }) {
            return R.string.error_destination_dates_overlap
        }
        return null
    }
}

fun suggestStartDay(lastEndDay: Long?, otherTrips: List<DayRange>): Long? {
    if (lastEndDay == null) return null
    return listOf(lastEndDay + 1, lastEndDay).firstOrNull { day -> otherTrips.none { day in it } }
}
