package com.elumi.worthittho.feature.pricescan.domain

import android.net.Uri

class ScanPriceUseCase(private val recognizer: LineRecognizer) {
    operator fun invoke(uri: Uri, onDone: (ScanResult) -> Unit) =
        recognizer.recognize(uri) { lines ->
            onDone(lines?.let(PriceExtractor::extract) ?: ScanResult(null, emptyList()))
        }
}
