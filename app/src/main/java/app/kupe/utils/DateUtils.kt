package app.kupe.utils

import java.text.DateFormatSymbols
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val DAY_MS = 86_400_000L

private val DATE_PREFIX = Regex("""^(\d{4})-(\d{2})-\d{2}""")

private data class YearMonth(val year: Int, val month: Int)

data class DayRange(val start: Long, val end: Long) {
    operator fun contains(day: Long) = day in start..end
}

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

private fun utcFormat(pattern: String) =
    SimpleDateFormat(pattern, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }

fun Long.toIsoDate(): String = utcFormat("yyyy-MM-dd").format(Date(this))
fun Long.toDisplayDate(): String = utcFormat("dd-MM-yyyy").format(Date(this))
fun parseIsoDateUtc(value: String): Long? =
    runCatching { utcFormat("yyyy-MM-dd").parse(value.take(10))?.time }.getOrNull()

fun parseIsoEpochDay(value: String): Long? = parseIsoDateUtc(value)?.div(DAY_MS)

fun formatDestinationDate(isoDate: String, pattern: String, locale: Locale): String =
    runCatching { LocalDate.parse(isoDate.take(10)).format(DateTimeFormatter.ofPattern(pattern, locale)) }
        .getOrDefault(isoDate)
