package com.elumi.worthittho.feature.pricescan.presentation

import com.elumi.worthittho.feature.pricescan.domain.PriceCandidate

sealed interface ScanUi {
    data object Loading : ScanUi
    data class Done(val main: PriceCandidate?, val others: List<PriceCandidate>) : ScanUi
}
