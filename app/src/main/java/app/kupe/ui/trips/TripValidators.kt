package app.kupe.ui.trips

import androidx.annotation.StringRes
import app.kupe.R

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

}
