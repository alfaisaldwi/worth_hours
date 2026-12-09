package com.elumi.worthhours.feature.pricescan.presentation

import com.elumi.worthhours.feature.pricescan.domain.PriceCandidate

sealed interface ScanUi {
    data object Loading : ScanUi
    data class Done(val main: PriceCandidate?, val others: List<PriceCandidate>) : ScanUi
}
