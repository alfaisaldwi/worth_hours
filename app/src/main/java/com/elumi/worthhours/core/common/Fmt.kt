package com.elumi.worthhours.core.common

import java.text.DateFormatSymbols
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

object Fmt {
    private val indonesian = Locale.forLanguageTag("id-ID")

    private fun locale(): Locale =
        if (Locale.getDefault().language == "en") Locale.getDefault() else indonesian

    private fun decimal(value: Double, locale: Locale): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else String.format(locale, "%.1f", value)

    fun rupiah(value: Long, space: Boolean = true): String =
        (if (space) "Rp " else "Rp") + NumberFormat.getIntegerInstance(locale()).format(value)

    fun rupiahShort(value: Long): String {
        if (value < 1_000_000) return rupiah(value, false)
        val current = locale()
        val number = decimal(value / 1_000_000.0, current)
        return if (current.language == "en") "Rp${number}M" else "Rp${number} juta"
    }

    fun hours(hours: Double): String {
        val current = locale()
        if (hours < 1) {
            val minutes = (hours * 60).roundToLong().coerceAtLeast(1)
            return if (current.language == "en") {
                "$minutes ${if (minutes == 1L) "minute" else "minutes"}"
            } else "$minutes menit"
        }
        val count = if (hours < 10) Math.round(hours * 10) / 10.0 else hours.roundToLong().toDouble()
        val number = decimal(count, current)
        return if (current.language == "en") {
            "$number ${if (count == 1.0) "hour" else "hours"}"
        } else "$number jam"
    }

    fun days(days: Double): String {
        val current = locale()
        if (days < 1) return if (current.language == "en") "less than 1 workday" else "kurang dari 1 hari kerja"
        val value = if (days < 2) Math.round(days * 10) / 10.0 else days.roundToLong().toDouble()
        val number = decimal(value, current)
        return if (current.language == "en") {
            "about $number ${if (value == 1.0) "workday" else "workdays"}"
        } else {
            "sekitar $number hari kerja"
        }
    }

    fun percent(percent: Double): String = if (percent < 1) "<1%" else "${percent.roundToLong()}%"

    fun hoursPerDay(hours: Double): String {
        val current = locale()
        val number = decimal(hours, current)
        return if (current.language == "en") "$number ${if (hours == 1.0) "hour" else "hours"}" else "$number jam"
    }

    fun monthName(millis: Long = System.currentTimeMillis()): String {
        val current = locale()
        val month = Calendar.getInstance(current).apply { timeInMillis = millis }.get(Calendar.MONTH)
        return DateFormatSymbols(current).months[month]
    }

    fun isThisMonth(millis: Long): Boolean {
        val now = Calendar.getInstance()
        val item = Calendar.getInstance().apply { timeInMillis = millis }
        return now.get(Calendar.YEAR) == item.get(Calendar.YEAR) && now.get(Calendar.MONTH) == item.get(Calendar.MONTH)
    }
}
