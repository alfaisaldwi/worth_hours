package com.elumi.worthittho.domain

import com.elumi.worthittho.data.Profile
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

object Calc {
    /** Hari kerja per bulan = hari per minggu x 52 / 12 (Senin-Jumat = 21,67). */
    fun hoursPerMonth(p: Profile) = p.workDays.size * 52.0 / 12.0 * p.hoursPerDay
    fun hourlyRate(p: Profile): Double = p.salary / hoursPerMonth(p)
    fun hoursFor(price: Long, p: Profile): Double = price / hourlyRate(p)
    fun daysFor(hours: Double, p: Profile): Double = hours / p.hoursPerDay
    fun percentOfSalary(price: Long, p: Profile): Double = price * 100.0 / p.salary
}

object Fmt {
    private val id = Locale("id", "ID")
    private val nf = NumberFormat.getIntegerInstance(id)

    fun rupiah(v: Long, space: Boolean = true) = (if (space) "Rp " else "Rp") + nf.format(v)

    private fun dec(v: Double): String =
        if (v % 1.0 == 0.0) v.toLong().toString() else String.format(id, "%.1f", v)

    fun hours(h: Double): String = when {
        h < 1 -> "${(h * 60).roundToLong().coerceAtLeast(1)} menit"
        h < 10 -> "${dec(Math.round(h * 10) / 10.0)} jam"
        else -> "${h.roundToLong()} jam"
    }

    fun days(d: Double): String = when {
        d < 1 -> "kurang dari 1 hari kerja"
        d < 2 -> "sekitar ${dec(Math.round(d * 10) / 10.0)} hari kerja"
        else -> "sekitar ${d.roundToLong()} hari kerja"
    }

    fun percent(p: Double): String = if (p < 1) "<1%" else "${p.roundToLong()}%"

    private val months = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli",
        "Agustus", "September", "Oktober", "November", "Desember",
    )
    fun monthName(millis: Long = System.currentTimeMillis()): String =
        months[Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.MONTH)]

    fun isThisMonth(millis: Long): Boolean {
        val a = Calendar.getInstance(); val b = Calendar.getInstance().apply { timeInMillis = millis }
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.MONTH) == b.get(Calendar.MONTH)
    }
}
