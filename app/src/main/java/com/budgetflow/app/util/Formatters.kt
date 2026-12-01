package com.budgetflow.app.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Currency
import java.util.Locale

private val FR = Locale.FRANCE

fun formatMoney(cents: Long, currency: String = "EUR"): String {
    val f = NumberFormat.getCurrencyInstance(FR)
    f.currency = Currency.getInstance(currency)
    return f.format(cents / 100.0)
}

/** Version compacte pour les axes des graphiques : "1,2 k€". */
fun formatMoneyShort(cents: Long): String {
    val euros = cents / 100.0
    return if (euros >= 1000) String.format(FR, "%.1f k€", euros / 1000) else String.format(FR, "%.0f €", euros)
}

/** Analyse "12,50", "12.5" ou "1 200" → centimes. Renvoie null si invalide. */
fun parseAmountToCents(input: String): Long? {
    val cleaned = input.trim()
        .replace(" ", "")
        .replace(" ", "")
        .replace(" ", "")
        .replace(',', '.')
    if (cleaned.isEmpty() || cleaned.count { it == '.' } > 1) return null
    val value = cleaned.toBigDecimalOrNull() ?: return null
    if (value.scale() > 2) return null
    return value.movePointRight(2).toLong()
}

fun centsToInput(cents: Long): String =
    if (cents % 100 == 0L) (cents / 100).toString()
    else String.format(FR, "%d,%02d", cents / 100, cents % 100)

private val DAY_FMT = DateTimeFormatter.ofPattern("d MMM yyyy", FR)
fun LocalDate.formatDay(): String {
    val today = LocalDate.now()
    return when (this) {
        today -> "Aujourd'hui"
        today.minusDays(1) -> "Hier"
        else -> format(DAY_FMT)
    }
}

private val LONG_FMT = DateTimeFormatter.ofPattern("d MMMM yyyy", FR)
fun LocalDate.formatLong(): String = format(LONG_FMT)

fun YearMonth.labelLong(): String =
    month.getDisplayName(TextStyle.FULL, FR).replaceFirstChar { it.titlecase(FR) } + " " + year

fun YearMonth.labelShort(): String =
    month.getDisplayName(TextStyle.SHORT, FR).replaceFirstChar { it.titlecase(FR) }.removeSuffix(".")

fun formatPercent(value: Double): String = String.format(FR, "%+.1f %%", value)
