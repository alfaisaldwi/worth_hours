package com.elumi.worthhours.core.common

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class FmtTest {
    @Test
    fun rupiahAndWorkTimeFollowAppLocale() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("id-ID"))
            assertEquals("Rp 7.800.000", Fmt.rupiah(7_800_000))
            assertEquals("150 jam", Fmt.hours(150.0))
            assertEquals("sekitar 19 hari kerja", Fmt.days(19.0))

            Locale.setDefault(Locale.US)
            assertEquals("Rp 7,800,000", Fmt.rupiah(7_800_000))
            assertEquals("150 hours", Fmt.hours(150.0))
            assertEquals("about 19 workdays", Fmt.days(19.0))
        } finally {
            Locale.setDefault(previous)
        }
    }
}
