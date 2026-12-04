package app.kupe.utils

import java.text.DateFormatSymbols
import java.util.Locale

private val DATE_PREFIX = Regex("""^(\d{4})-(\d{2})-\d{2}""")

private data class YearMonth(val year: Int, val month: Int)

private fun parseYearMonth(value: String?): YearMonth? {
    val match = value?.let(DATE_PREFIX::find) ?: return null
    val (year, month) = match.destructured
    val monthNumber = month.toInt()
    return if (monthNumber in 1..12) YearMonth(year.toInt(), monthNumber) else null
}

fun formatTripDates(startDate: String?, endDate: String?, locale: Locale): String? {
    val start = parseYearMonth(startDate) ?: return null
    val end = parseYearMonth(endDate) ?: start
    val symbols = DateFormatSymbols.getInstance(locale)

    fun full(month: Int) = symbols.months[month - 1].capitalized(locale)
    fun short(month: Int) = symbols.shortMonths[month - 1].capitalized(locale)

    return when {
        start == end -> "${full(start.month)} ${start.year}"
        start.year == end.year -> "${full(start.month)} - ${full(end.month)} ${end.year}"
        else -> "${short(start.month)} ${start.year} - ${short(end.month)} ${end.year}"
    }
}

private fun String.capitalized(locale: Locale) = replaceFirstChar { it.titlecase(locale) }