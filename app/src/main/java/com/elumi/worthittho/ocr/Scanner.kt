package com.elumi.worthittho.ocr

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/** OCR on-device (ML Kit, model ikut di dalam APK) sehingga foto tidak pernah keluar dari HP. */
object Scanner {
    private val recognizer by lazy { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    fun scan(context: Context, uri: Uri, onDone: (ScanResult) -> Unit) {
        val image = try {
            InputImage.fromFilePath(context, uri)
        } catch (e: Exception) {
            onDone(ScanResult(null, emptyList())); return
        }
        recognizer.process(image)
            .addOnSuccessListener { text ->
                val lines = text.textBlocks.flatMap { it.lines }
                    .mapNotNull { l -> l.boundingBox?.let { OcrLine(l.text, it.height(), it.top) } }
                    .sortedBy { it.top }
                onDone(PriceExtractor.extract(lines))
            }
            .addOnFailureListener { onDone(ScanResult(null, emptyList())) }
    }
}
