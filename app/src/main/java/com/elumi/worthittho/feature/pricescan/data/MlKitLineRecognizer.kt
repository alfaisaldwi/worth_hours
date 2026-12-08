package com.elumi.worthittho.feature.pricescan.data

import android.content.Context
import android.net.Uri
import com.elumi.worthittho.feature.pricescan.domain.LineRecognizer
import com.elumi.worthittho.feature.pricescan.domain.OcrLine
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class MlKitLineRecognizer(private val context: Context) : LineRecognizer {
    private val recognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    override fun recognize(uri: Uri, onResult: (List<OcrLine>?) -> Unit) {
        val image = try {
            InputImage.fromFilePath(context, uri)
        } catch (e: Exception) {
            onResult(null); return
        }
        recognizer.process(image)
            .addOnSuccessListener { text ->
                onResult(
                    text.textBlocks.flatMap { it.lines }
                        .mapNotNull { l -> l.boundingBox?.let { OcrLine(l.text, it.height(), it.top) } }
                        .sortedBy { it.top },
                )
            }
            .addOnFailureListener { onResult(null) }
    }
}
