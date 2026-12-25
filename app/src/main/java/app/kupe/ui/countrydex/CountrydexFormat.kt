package app.kupe.ui.countrydex

import android.icu.text.CompactDecimalFormat
import android.os.Build
import app.kupe.R
import app.kupe.data.remote.CountrydexEntry
import java.util.Currency
import java.util.Locale

internal const val UNKNOWN = "?????"

internal fun CountrydexEntry.localizedName(locale: Locale): String =
    Locale("", iso2).getDisplayCountry(locale)
        .takeUnless { it.isBlank() || it.equals(iso2, ignoreCase = true) } ?: name

internal val CountrydexEntry.dexLabel: String
    get() = dexNumber.toString().padStart(3, '0')

internal fun continentRes(continent: String): Int? = when (continent.uppercase(Locale.ROOT)) {
    "AF", "AFRICA" -> R.string.countrydex_continent_af
    "AN", "ANTARCTICA" -> R.string.countrydex_continent_an
    "AS", "ASIA" -> R.string.countrydex_continent_as
    "EU", "EUROPE" -> R.string.countrydex_continent_eu
    "NA", "NORTH AMERICA" -> R.string.countrydex_continent_na
    "OC", "OCEANIA" -> R.string.countrydex_continent_oc
    "SA", "SOUTH AMERICA" -> R.string.countrydex_continent_sa
    else -> null
}

internal fun formatPopulation(population: Long, locale: Locale): String =
    CompactDecimalFormat.getInstance(locale, CompactDecimalFormat.CompactStyle.SHORT)
        .apply { maximumSignificantDigits = 3 }
        .format(population)

internal fun formatCurrency(code: String, locale: Locale): String =
    runCatching {
        val currency = Currency.getInstance(code)
        val name = currency.getDisplayName(locale).replaceFirstChar { it.titlecase(locale) }
        val symbol = currencySymbol(currency, locale)
        val detail = if (symbol == currency.currencyCode) symbol else "${currency.currencyCode}, $symbol"
        "$name ($detail)"
    }.getOrDefault(code)

private fun currencySymbol(currency: Currency, locale: Locale): String =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        android.icu.util.Currency.getInstance(currency.currencyCode)
            .getName(locale, android.icu.util.Currency.NARROW_SYMBOL_NAME, null)
    } else {
        currency.getSymbol(locale)
    }
