package com.elumi.worthhours.feature.calculator.domain

import com.elumi.worthhours.feature.profile.domain.model.Profile

object WorkCostCalculator {
    fun hoursPerMonth(p: Profile): Double = p.workDays.size * 52.0 / 12.0 * p.hoursPerDay
    fun hourlyRate(p: Profile): Double = p.salary / hoursPerMonth(p)
    fun hoursFor(price: Long, p: Profile): Double = price / hourlyRate(p)
    fun daysFor(hours: Double, p: Profile): Double = hours / p.hoursPerDay
    fun percentOfSalary(price: Long, p: Profile): Double = price * 100.0 / p.salary
}
