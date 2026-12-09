package com.elumi.worthhours.feature.pricescan

import com.elumi.worthhours.feature.pricescan.domain.Kind
import com.elumi.worthhours.feature.pricescan.domain.OcrLine
import com.elumi.worthhours.feature.pricescan.domain.PriceExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceExtractorTest {
    @Test fun picksLargestDiscountedPrice_andKeepsOthersAsAlternatives() {
        val r = PriceExtractor.extract(
            listOf(
                OcrLine("Sepatu Lari Pro", 30, 0),
                OcrLine("Harga normal", 20, 40),
                OcrLine("Rp1.499.000", 24, 70),
                OcrLine("Rp1.099.000", 60, 120),
                OcrLine("Hemat 27%", 18, 170),
                OcrLine("12x Rp95.000 per bulan", 18, 200),
            ),
        )
        assertEquals(1_099_000L, r.main?.amount)
        assertTrue(r.others.any { it.amount == 1_499_000L && it.kind == Kind.ORIGINAL })
        assertTrue(r.others.any { it.amount == 95_000L && it.kind == Kind.INSTALLMENT })
    }

    @Test fun computesPriceFromPercentDiscount_whenOnlyOriginalIsVisible() {
        val r = PriceExtractor.extract(listOf(OcrLine("Harga normal Rp500.000", 30, 0), OcrLine("Diskon 30%", 30, 50)))
        assertEquals(350_000L, r.main?.amount)
        assertEquals(Kind.COMPUTED, r.main?.kind)
    }

    @Test fun parsesShortForms() {
        assertEquals(1_200_000L, PriceExtractor.extract(listOf(OcrLine("Rp1,2jt", 30, 0))).main?.amount)
        assertEquals(129_900L, PriceExtractor.extract(listOf(OcrLine("129.900,-", 30, 0))).main?.amount)
    }

    @Test fun ignoresShippingAndInstallmentOnly() {
        assertNull(PriceExtractor.extract(listOf(OcrLine("Ongkir Rp10.000", 30, 0))).main)
        assertNull(PriceExtractor.extract(listOf(OcrLine("Rp95.000 /bulan", 30, 0))).main)
    }

    @Test fun ignoresBarcodesAndPlainNumbers() {
        assertNull(PriceExtractor.extract(listOf(OcrLine("8999999123456", 30, 0), OcrLine("500 gram", 20, 40))).main)
    }
}
