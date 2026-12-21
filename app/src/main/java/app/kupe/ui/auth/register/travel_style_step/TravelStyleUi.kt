package app.kupe.ui.auth.register.travel_style_step

import androidx.annotation.StringRes
import app.kupe.R

enum class TravelStyleUi(
    val code: String,
    @StringRes val nameRes: Int,
    @StringRes val descriptionRes: Int,
) {
    ADVENTURER("adventurer", R.string.style_adventurer_name, R.string.style_adventurer_desc),
    PLANNER("planner", R.string.style_planner_name, R.string.style_planner_desc),
    RELAXER("relaxer", R.string.style_relaxer_name, R.string.style_relaxer_desc),
    IMPROVISER("improviser", R.string.style_improviser_name, R.string.style_improviser_desc);

    val iconUri: String
        get() = "file:///android_asset/travel-styles/$code.svg"

    companion object {
        fun fromCode(code: String): TravelStyleUi? = entries.firstOrNull { it.code == code }
    }
}