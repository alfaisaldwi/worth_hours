package com.elumi.worthittho.ocr

/** Satu baris teks hasil OCR beserta tinggi huruf (pendekatan ukuran font) dan posisi vertikalnya. */
data class OcrLine(val text: String, val height: Int, val top: Int)

enum class Kind { FINAL, ORIGINAL, INSTALLMENT, COMPUTED }

data class PriceCandidate(val amount: Long, val kind: Kind, val score: Double, val note: String)

data class ScanResult(val main: PriceCandidate?, val others: List<PriceCandidate>)

/**
 * Fungsi murni: daftar baris OCR masuk, harga akhir + alternatif keluar.
 * OCR hanya mengusulkan; pengguna selalu bisa memilih kandidat lain.
 */
object PriceExtractor {
    private val money = Regex(
        """(rp\.?\s*)?(\d+(?:[.,]\d+)*)\s*(jt|juta|rb|ribu|k)?(?![\w%])""",
        RegexOption.IGNORE_CASE,
    )
    private val thousands = Regex("""\d{1,3}([.,]\d{3})+""")
    private val percent = Regex("""(\d{1,2})\s*%""")
    private val installBefore = Regex("""\d+\s*x\s*$""")

    private val skipWords = listOf("ongkir", "ongkos kirim", "biaya layanan", "biaya admin", "admin", "ppn", "pajak")
    private val cutWords = listOf("hemat", "diskon", "potongan", "cashback", "voucher", "off")
    private val installWords = listOf("/bln", "/bulan", "per bulan", "cicilan", "tenor", "angsuran")
    private val normalWords = listOf("harga normal", "normal", "sebelum", "retail", "was ", "coret")
    private val promoWords = listOf("promo", "spesial", "sekarang", "now", "flash", "total", "bayar", "akhir", "net")

    fun extract(lines: List<OcrLine>): ScanResult {
        val maxH = (lines.maxOfOrNull { it.height } ?: 1).coerceAtLeast(1)
        val finals = mutableListOf<PriceCandidate>()
        val originals = mutableListOf<PriceCandidate>()
        val installments = mutableListOf<PriceCandidate>()

        for ((i, line) in lines.withIndex()) {
            val t = line.text.lowercase()
            if (skipWords.any { t.contains(it) }) continue
            val prev = lines.getOrNull(i - 1)?.text.orEmpty().lowercase()
            val next = lines.getOrNull(i + 1)?.text.orEmpty().lowercase()
            val near = "$prev $t $next"

            for (m in money.findAll(line.text)) {
                val hasRp = m.groupValues[1].isNotEmpty()
                val raw = m.groupValues[2]
                val suffix = m.groupValues[3].ifEmpty { null }
                val hasSep = raw.contains('.') || raw.contains(',')
                if (!hasRp && !hasSep && suffix == null) continue          // angka biasa (qty, tahun, berat)
                if (raw.count { it.isDigit() } > 11) continue               // mirip barcode / SKU / telepon
                val amount = parse(raw, suffix) ?: continue
                if (amount < 500 || amount > 10_000_000_000L) continue

                val before = line.text.substring(0, m.range.first).lowercase().trimEnd()
                if (before.endsWith("-") || cutWords.any { before.contains(it) }) continue // nominal potongan

                val score = 10.0 * line.height / maxH +
                    (if (promoWords.any { near.contains(it) }) 4 else 0) + (if (hasRp) 1 else 0)
                when {
                    installWords.any { t.contains(it) } || installBefore.containsMatchIn(before) ->
                        installments += PriceCandidate(amount, Kind.INSTALLMENT, 0.0, "cicilan per bulan")
                    normalWords.any { (prev + " " + t).contains(it) } ->
                        originals += PriceCandidate(amount, Kind.ORIGINAL, 0.0, "harga sebelum diskon")
                    else -> finals += PriceCandidate(amount, Kind.FINAL, score, "")
                }
            }
        }

        val pct = lines.firstNotNullOfOrNull { l ->
            if (l.text.lowercase().let { "ppn" in it || "pajak" in it }) null
            else percent.find(l.text)?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it in 5..90 }
        }
        val hasCut = originals.isNotEmpty() || pct != null

        var main: PriceCandidate? = finals.maxByOrNull { it.score }?.let {
            it.copy(note = if (hasCut) "Harga setelah diskon, terbaca dari foto." else "Terbaca dari foto.")
        }
        val extra = mutableListOf<PriceCandidate>()
        if (main == null && pct != null && originals.isNotEmpty()) {
            val base = originals.maxOf { it.amount }
            main = PriceCandidate(base * (100 - pct) / 100, Kind.COMPUTED, 0.0, "Dihitung dari diskon $pct%.")
        }
        extra += finals.sortedByDescending { it.score }.map { it.copy(note = "harga lain di foto") }
        extra += originals.sortedByDescending { it.amount }
        extra += installments
        val others = extra.filter { it.amount != main?.amount }.distinctBy { it.amount }.take(4)
        return ScanResult(main, others)
    }

    private fun parse(raw: String, suffix: String?): Long? {
        val num = if (thousands.matches(raw)) raw.replace(Regex("[.,]"), "").toDouble()
        else raw.replace(',', '.').toDoubleOrNull() ?: return null
        val mult = when (suffix?.lowercase()) {
            "jt", "juta" -> 1_000_000.0
            "rb", "ribu", "k" -> 1_000.0
            else -> 1.0
        }
        return (num * mult).toLong()
    }
}
