package com.elumi.worthhours.feature.calculator

import com.elumi.worthhours.feature.calculator.domain.WorkCostCalculator
import com.elumi.worthhours.feature.profile.domain.model.Profile
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkCostCalculatorTest {
    private val profile = Profile("1", "Kerja Utama", 8_000_000, setOf(1, 2, 3, 4, 5), 8.0, true)

    @Test fun hourlyRate_mondayToFriday_8hours() =
        assertEquals(46_153.8, WorkCostCalculator.hourlyRate(profile), 0.5)

    @Test fun hoursFor_twoMillion() {
        val hours = WorkCostCalculator.hoursFor(2_000_000, profile)
        assertEquals(43.3, hours, 0.1)
        assertEquals(5.4, WorkCostCalculator.daysFor(hours, profile), 0.05)
        assertEquals(25.0, WorkCostCalculator.percentOfSalary(2_000_000, profile), 0.01)
    }

    @Test fun sixWorkDays_lowersHourlyRate() {
        val six = profile.copy(workDays = setOf(1, 2, 3, 4, 5, 6))
        assert(WorkCostCalculator.hourlyRate(six) < WorkCostCalculator.hourlyRate(profile))
    }
}
