package com.elumi.worthhours.feature.pricescan.domain

import android.net.Uri

interface LineRecognizer {
    fun recognize(uri: Uri, onResult: (List<OcrLine>?) -> Unit)
}
