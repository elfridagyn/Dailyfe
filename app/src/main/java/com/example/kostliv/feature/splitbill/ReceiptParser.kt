package com.example.kostliv.feature.splitbill

import com.google.mlkit.vision.text.Text as MlText
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Parser struk berbasis hasil OCR ML Kit.
 *
 * Alur:
 * 1. buildRows      -> gabungkan potongan teks yang sejajar secara vertikal jadi satu baris
 *                      (nama item di kiri + harga di kanan).
 * 2. findDate       -> cari tanggal di semua baris.
 * 3. title          -> baris teks pertama yang terlihat seperti nama toko.
 * 4. item/summary   -> klasifikasi tiap baris: item, subtotal, total, pajak, servis, diskon, dll.
 * 5. Pajak hanya diisi bila memang tertulis di struk (tidak ada PPN otomatis).
 */
internal fun parseReceipt(visionText: MlText): ReceiptReviewData =
    parseReceiptRows(buildRows(visionText))

// ----------------------------------------------------------------------------
// Regex & konstanta
// ----------------------------------------------------------------------------

private val MONTHS_ID = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

private val MONTH_PREFIX = mapOf(
    "jan" to 1, "feb" to 2, "mar" to 3, "apr" to 4, "mei" to 5, "may" to 5,
    "jun" to 6, "jul" to 7, "agu" to 8, "aug" to 8, "agt" to 8, "sep" to 9,
    "okt" to 10, "oct" to 10, "nov" to 11, "des" to 12, "dec" to 12
)

private val ISO_DATE = Regex("""(?<!\d)(\d{4})[/.\-](\d{1,2})[/.\-](\d{1,2})(?!\d)""")
private val NUMERIC_DATE = Regex("""(?<![\d.])(\d{1,2})[/.\-](\d{1,2})[/.\-](\d{2,4})(?!\d)""")
private val TEXT_DATE = Regex("""(?<!\d)(\d{1,2})\s*([A-Za-z]{3,9})\.?,?\s*(\d{2,4})(?!\d)""")
private val TIME = Regex("""(?<!\d)\d{1,2}:\d{2}(?::\d{2})?(?!\d)""")
private val PHONE = Regex("""(?<!\d)(?:\+62|0)\d{2,4}[-\s.]?\d{3,4}[-\s.]?\d{3,5}(?!\d)""")
private val PERCENT = Regex("""(\d{1,2}(?:[.,]\d+)?)\s*%""")

// Angka uang: "Rp 15.000", "15.000", "15000", "15.000,00"
private val AMOUNT = Regex(
    """(?:Rp\.?\s*)?(?<!\d)(\d{1,3}(?:[.,]\d{3})+|\d+)(?:[.,]\d{2})?(?!\d)""",
    RegexOption.IGNORE_CASE
)

// Quantity
private val MID_QTY = Regex("""(?<![\d.,])(\d{1,3})\s*[xX×@]\s*(?=(?:Rp\.?\s*)?\d)""")
private val LEAD_QTY_X = Regex("""^\s*(\d{1,3})\s*[xX×]\s*(?=\S)""")
// "2 Nasi Goreng" -> qty 2, tetapi "600 ml" / "1 kg" BUKAN qty (itu ukuran)
private val LEAD_QTY_LETTER = Regex(
    """^\s*(\d{1,3})\s+(?!(?:kg|kilo|gram|gr|g|mg|ons|liter|ltr|lt|l|ml|cl|cc|oz)(?![\p{L}]))(?=[\p{L}(])""",
    RegexOption.IGNORE_CASE
)

// Ekspresi ukuran/satuan yang BUKAN nama item: "1 kg", "600 ml", "500gr", "2 lusin", "pcs"
private val NON_NAME = Regex(
    """(?:\d+(?:[.,]\d+)?\s*)?(?<![\p{L}])(?:kg|kilo|gram|gr|mg|ons|liter|ltr|lt|ml|cl|cc|oz|lusin|lsn|iusin|kodi|gross|gros|rim|pcs|pc|pack|pak|bks|bungkus|dus|box|karton|ktn|btl|botol|buah|bh|biji|porsi|prs|ikat|sak|slop|renteng|rtg|lembar|lbr|sachet|sct|cup|gelas|potong|ptg|ekor|set)(?![\p{L}])|\d+(?:[.,]\d+)?\s*[lLgG](?![\p{L}])""",
    RegexOption.IGNORE_CASE
)

/** True bila teks mengandung nama sungguhan (bukan cuma "1 kg", "ml", "pcs", dll). */
private fun hasRealName(name: String): Boolean =
    NON_NAME.replace(name, " ").count { it.isLetter() } >= 2

/** True bila teks HANYA berisi ukuran/satuan, mis. "600 ml" atau "1 kg". */
private fun isMeasureOnly(name: String): Boolean =
    name.isNotBlank() && NON_NAME.replace(name, " ").none { it.isLetter() }
private val LEAD_QTY_NUM = Regex("""^\s*(\d{1,3})\s+(?=(?:Rp\.?\s*)?\d)""")

// Satuan hitung: "1 lusin x 36.000", "2 dus 90.000", "3pcs x 5.000"
// group 1 = jumlah, group 2 = satuan, group 3 = tanda x/@ (opsional)
private val UNIT_QTY = Regex(
    """(?<![\d.,])(\d{1,3})\s*(lusin|lsn|iusin|kodi|gross|gros|rim|pcs|pc|pack|pak|bks|bungkus|dus|box|karton|ktn|btl|botol|buah|bh|biji|porsi|prs|ikat|sak|slop|renteng|rtg|lembar|lbr|sachet|sct|cup|gelas|potong|ptg|ekor|set)\b\.?\s*(?:([xX×@])(?=\s*(?:Rp\.?\s*)?\d))?""",
    RegexOption.IGNORE_CASE
)

// Satuan berat/volume, hanya dianggap bila ada "x harga": "1,5 kg x 40.000" -> total = 1,5 * 40.000
private val UNIT_WEIGHT = Regex(
    """(?<![\d.,])(\d{1,3}(?:[.,]\d{1,3})?)\s*(kg|kilo|liter|ltr|lt|ons)\b\.?\s*([xX×@])(?=\s*(?:Rp\.?\s*)?\d)""",
    RegexOption.IGNORE_CASE
)

private fun normalizeUnit(raw: String): String = when (raw.lowercase()) {
    "lsn", "iusin" -> "lusin"
    "gros" -> "gross"
    "pc" -> "pcs"
    "pak" -> "pack"
    "bks" -> "bungkus"
    "ktn" -> "karton"
    "btl" -> "botol"
    "bh" -> "buah"
    "prs" -> "porsi"
    "rtg" -> "renteng"
    "lbr" -> "lembar"
    "sct" -> "sachet"
    "ptg" -> "potong"
    else -> raw.lowercase()
}

// Klasifikasi baris (dipakai pada teks lowercase)
private val RX_SUBTOTAL = Regex("""sub\s*-?\s*total""")
private val RX_TOTAL = Regex("""\b(grand\s*total|total)\b""")
private val RX_TOTAL_NOISE = Regex("""\b(items?|qty|menu|pcs|produk|barang)\b""")
private val RX_TAX = Regex("""\b(tax|pajak|ppn|pb\s?1|vat)\b""")
private val RX_SERVICE = Regex("""\b(service|servis|layanan|svc)\b""")
private val RX_DISCOUNT = Regex("""\b(disc|diskon|discount|potongan|promo|voucher|hemat)""")
private val RX_PAYMENT = Regex(
    """\b(tunai|cash|kembali|kembalian|change|debit|kredit|credit|qris|visa|mastercard|gopay|ovo|dana|shopeepay|bayar|dibayar|payment|bca|bni|bri|mandiri|edc|saldo)\b|e-?money|kartu|\bcard\b"""
)
private val RX_HEADER = Regex(
    """\bjl\b|\bjalan\b|telp|\btel\b|\bhp\b|\bwa\b|npwp|kasir|cashier|tanggal|\bdate\b|terima kasih|thank|welcome|selamat|\bmeja\b|\btable\b|\border\b|\bbill\b|\bno\.|\bnota\b|\bstruk\b|\breceipt\b|\binvoice\b|wifi|password|www|http|@|\bqty\b|\bharga\b|\bitems?\b|\bpesanan\b|\bnama\b|\bkota\b|\bkec\b|\bkab\b|\bdine\s?in\b|\btake\s?away\b|\bwaktu\b"""
)

private enum class Kind { SUBTOTAL, TOTAL, TAX, SERVICE, DISCOUNT, PAYMENT, HEADER }

private data class Amount(val value: Long, val range: IntRange)

private data class RowInfo(
    val name: String,
    val qty: Int?,
    val qtyIsMultiplier: Boolean, // true untuk pola "2 x 15.000" (harga setelah x = harga satuan)
    val amounts: List<Long>,
    val unitLabel: String? = null // mis. "lusin", "dus", "1,5 kg"
)

private class Totals {
    var subtotal: Long? = null
    var total: Long? = null
    var tax: Long? = null
    var taxPct: Int? = null
    var service: Long = 0
    var discount: Long = 0

    fun apply(kind: Kind, value: Long) {
        when (kind) {
            Kind.SUBTOTAL -> subtotal = value
            Kind.TOTAL -> total = maxOf(total ?: 0L, value)
            Kind.TAX -> tax = value
            Kind.SERVICE -> service = value
            Kind.DISCOUNT -> discount = value
            else -> Unit
        }
    }
}

// ----------------------------------------------------------------------------
// 1. Susun baris dari bounding box
// ----------------------------------------------------------------------------

private data class OcrLine(val text: String, val left: Int, val centerY: Int, val height: Int)

private fun buildRows(visionText: MlText): List<String> {
    val lines = visionText.textBlocks
        .flatMap { it.lines }
        .mapNotNull { line ->
            val box = line.boundingBox ?: return@mapNotNull null
            val text = line.text.trim()
            if (text.isEmpty()) null
            else OcrLine(text, box.left, box.centerY(), box.height().coerceAtLeast(1))
        }

    if (lines.isEmpty()) {
        return visionText.text.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }

    val groups = mutableListOf<MutableList<OcrLine>>()
    for (line in lines.sortedBy { it.centerY }) {
        val group = groups.lastOrNull()
        if (group != null) {
            val avgY = group.map { it.centerY }.average()
            val avgH = group.map { it.height }.average()
            if (abs(line.centerY - avgY) <= avgH * 0.6) {
                group.add(line)
                continue
            }
        }
        groups.add(mutableListOf(line))
    }

    return groups.map { g -> g.sortedBy { it.left }.joinToString("  ") { it.text } }
}

// ----------------------------------------------------------------------------
// 2. Tanggal
// ----------------------------------------------------------------------------

private fun formatDate(d: Int, m: Int, y: Int): String? =
    if (d in 1..31 && m in 1..12 && y in 2000..2100) "$d ${MONTHS_ID[m - 1]} $y" else null

private fun findDate(text: String): String? {
    ISO_DATE.find(text)?.let { m ->
        formatDate(
            m.groupValues[3].toInt(),
            m.groupValues[2].toInt(),
            m.groupValues[1].toInt()
        )?.let { return it }
    }

    NUMERIC_DATE.find(text)?.let { m ->
        var d = m.groupValues[1].toInt()
        var mo = m.groupValues[2].toInt()
        var y = m.groupValues[3].toInt()
        if (m.groupValues[3].length == 2) y += 2000
        if (mo > 12 && d <= 12) {
            val t = d; d = mo; mo = t
        }
        formatDate(d, mo, y)?.let { return it }
    }

    for (m in TEXT_DATE.findAll(text)) {
        val mo = MONTH_PREFIX[m.groupValues[2].lowercase().take(3)] ?: continue
        var y = m.groupValues[3].toInt()
        if (m.groupValues[3].length == 2) y += 2000
        formatDate(m.groupValues[1].toInt(), mo, y)?.let { return it }
    }
    return null
}

private fun today(): String {
    val c = Calendar.getInstance()
    return "${c.get(Calendar.DAY_OF_MONTH)} ${MONTHS_ID[c.get(Calendar.MONTH)]} ${c.get(Calendar.YEAR)}"
}

// ----------------------------------------------------------------------------
// 3. Utilitas teks
// ----------------------------------------------------------------------------

private fun classify(text: String): Kind? {
    val t = text.lowercase()
    return when {
        RX_SUBTOTAL.containsMatchIn(t) -> Kind.SUBTOTAL
        RX_TOTAL.containsMatchIn(t) ->
            if (RX_TOTAL_NOISE.containsMatchIn(t)) Kind.HEADER else Kind.TOTAL
        RX_HEADER.containsMatchIn(t) || findDate(text) != null || TIME.containsMatchIn(t) -> Kind.HEADER
        RX_TAX.containsMatchIn(t) -> Kind.TAX
        RX_SERVICE.containsMatchIn(t) -> Kind.SERVICE
        RX_DISCOUNT.containsMatchIn(t) -> Kind.DISCOUNT
        RX_PAYMENT.containsMatchIn(t) -> Kind.PAYMENT
        else -> null
    }
}

private fun extractAmounts(text: String): List<Amount> =
    AMOUNT.findAll(text).mapNotNull { m ->
        val raw = m.groupValues[1]
        val value = raw.filter { it.isDigit() }.toLongOrNull() ?: return@mapNotNull null
        val hasRp = m.value.trimStart().startsWith("rp", ignoreCase = true)
        val grouped = raw.any { it == '.' || it == ',' }

        when {
            value > 99_999_999L -> null                       // barcode / nomor panjang
            !(hasRp || grouped || value >= 1000) -> null     // angka kecil = qty, bukan harga
            value in 2020..2035 && !hasRp && !grouped -> null // tahun
            else -> Amount(value, m.range)
        }
    }.toList()

private fun cleanName(raw: String): String {
    var s = raw
        .replace(Regex("""(?i)\brp\b\.?"""), " ")
        .replace(Regex("""[|_=~*#\\]+"""), " ")
        .replace(Regex("""\s+"""), " ")
        .trim()
    s = s.replace(Regex("""^[xX×@]\s+"""), "").replace(Regex("""\s+[xX×@]$"""), "")
    return s.trim { !it.isLetterOrDigit() && it != '(' && it != ')' }.take(50)
}

private fun prettify(s: String): String {
    val t = s.trim().replace(Regex("""\s+"""), " ")
    val letters = t.filter { it.isLetter() }
    return if (letters.isNotEmpty() && letters.all { it.isUpperCase() }) {
        t.lowercase().split(" ").joinToString(" ") { w ->
            w.replaceFirstChar { it.uppercase() }
        }
    } else t
}

private fun isTitleCandidate(row: String): Boolean {
    val t = row.trim()
    if (t.length !in 3..40) return false
    if (classify(t) != null) return false
    if (extractAmounts(t).isNotEmpty()) return false
    val letters = t.count { it.isLetter() }
    if (letters < 3) return false
    if (letters.toDouble() / t.length < 0.6) return false
    if (t.count { it.isDigit() } > 3) return false
    return true
}

private fun analyzeRow(text: String): RowInfo {
    var work = text.replace(TIME, " ").replace(PHONE, " ")
    var qty: Int? = null
    var multiplier = false
    var unitLabel: String? = null
    var weightFactor: Double? = null

    val countUnit = UNIT_QTY.find(work)
    val weightUnit = if (countUnit == null) UNIT_WEIGHT.find(work) else null

    if (countUnit != null) {
        // "1 lusin x 36.000" -> qty 1, satuan "lusin", harga per lusin
        qty = countUnit.groupValues[1].toIntOrNull()
        unitLabel = normalizeUnit(countUnit.groupValues[2])
        multiplier = countUnit.groupValues[3].isNotEmpty()
        work = work.removeRange(countUnit.range)
    } else if (weightUnit != null) {
        // "1,5 kg x 40.000" -> qty 1, total = 1,5 * 40.000
        val num = weightUnit.groupValues[1]
        weightFactor = num.replace(',', '.').toDoubleOrNull()
        unitLabel = "$num ${weightUnit.groupValues[2].lowercase()}"
        qty = 1
        work = work.removeRange(weightUnit.range)
    } else {
        val mid = MID_QTY.find(work)
        if (mid != null) {
            qty = mid.groupValues[1].toIntOrNull()
            multiplier = true
            work = work.removeRange(mid.range)
        } else {
            val lead = LEAD_QTY_X.find(work)
                ?: LEAD_QTY_LETTER.find(work)
                ?: LEAD_QTY_NUM.find(work)
            if (lead != null) {
                qty = lead.groupValues[1].toIntOrNull()
                work = work.removeRange(lead.range)
            }
        }
    }

    val amounts = extractAmounts(work)
    val sb = StringBuilder(work)
    amounts.sortedByDescending { it.range.first }
        .forEach { sb.delete(it.range.first, it.range.last + 1) }

    var values = amounts.map { it.value }
    val factor = weightFactor
    if (factor != null && values.isNotEmpty()) {
        values = if (values.size >= 2) listOf(values.last())
        else listOf((values.first() * factor).roundToLong())
    }

    return RowInfo(
        name = cleanName(sb.toString()),
        qty = qty,
        qtyIsMultiplier = multiplier,
        amounts = values,
        unitLabel = unitLabel
    )
}

private fun buildItem(id: Int, info: RowInfo, name: String): ReceiptReviewItem {
    var q = (info.qty ?: 1).coerceAtLeast(1)
    val a = info.amounts
    var unit: Long

    if (a.size >= 2) {
        val first = a.first()
        val last = a.last()
        unit = when {
            last == first * q -> first
            info.qty == null && first > 0 && last % first == 0L && last / first in 2..99 -> {
                q = (last / first).toInt()
                first
            }
            last % q == 0L -> last / q
            else -> {
                q = 1
                last
            }
        }
    } else {
        val p = a[0]
        unit = when {
            info.qtyIsMultiplier || q == 1 -> p      // "2 x 15.000" -> harga satuan
            p % q == 0L -> p / q                      // "2 Nasi 30.000" -> total baris
            else -> {
                q = 1
                p
            }
        }
    }

    val label = info.unitLabel
    val fullName = if (label != null) "${prettify(name)} ($label)" else prettify(name)

    return ReceiptReviewItem(id = id, name = fullName, quantity = q, price = unit)
}

// ----------------------------------------------------------------------------
// 4. Parser utama
// ----------------------------------------------------------------------------

internal fun parseReceiptRows(rows: List<String>): ReceiptReviewData {
    val date = rows.firstNotNullOfOrNull { findDate(it) } ?: today()

    val titleIndex = rows.take(8).indexOfFirst { isTitleCandidate(it) }
    val title = if (titleIndex >= 0) prettify(cleanName(rows[titleIndex])) else "Struk Belanja"

    val items = mutableListOf<ReceiptReviewItem>()
    val totals = Totals()

    var pendingKind: Kind? = null
    var pending: RowInfo? = null
    var pendingRows = 0

    for ((index, row) in rows.withIndex()) {
        if (index <= titleIndex) continue

        val kind = classify(row)

        // --- baris ringkasan: subtotal / total / pajak / servis / diskon ---
        if (kind == Kind.SUBTOTAL || kind == Kind.TOTAL || kind == Kind.TAX ||
            kind == Kind.SERVICE || kind == Kind.DISCOUNT
        ) {
            pending = null
            pendingRows = 0
            if (kind == Kind.TAX) {
                PERCENT.find(row)?.let { m ->
                    totals.taxPct = m.groupValues[1].replace(',', '.').toDoubleOrNull()?.roundToInt()
                }
            }
            val value = extractAmounts(row).lastOrNull()?.value
            if (value != null) {
                totals.apply(kind, value)
                pendingKind = null
            } else {
                pendingKind = kind // nilainya mungkin ada di baris berikutnya
            }
            continue
        }

        // --- pembayaran / header / footer: abaikan ---
        if (kind == Kind.PAYMENT || kind == Kind.HEADER) {
            pending = null
            pendingRows = 0
            pendingKind = null
            continue
        }

        // --- baris biasa: kemungkinan item ---
        val info = analyzeRow(row)
        val hasName = hasRealName(info.name)
        val hasAmount = info.amounts.isNotEmpty()

        val pk = pendingKind
        if (pk != null && !hasName && hasAmount) {
            totals.apply(pk, info.amounts.last())
            pendingKind = null
            pending = null
            pendingRows = 0
            continue
        }
        pendingKind = null

        val p = pending
        when {
            hasName && hasAmount -> {
                items.add(buildItem(items.size + 1, info, info.name))
                pending = null
                pendingRows = 0
            }

            hasName -> {
                // Nama item tanpa harga: harga mungkin di baris berikutnya
                if (p != null && pendingRows < 2) {
                    pending = p.copy(
                        name = (p.name + " " + info.name).take(50),
                        qty = p.qty ?: info.qty,
                        unitLabel = p.unitLabel ?: info.unitLabel
                    )
                    pendingRows++
                } else {
                    pending = info
                    pendingRows = 1
                }
            }

            hasAmount && p != null -> {
                // "Gula Pasir" + "1 kg  15.000" -> "Gula Pasir 1 kg"
                val fullName =
                    if (isMeasureOnly(info.name)) "${p.name} ${info.name}".trim() else p.name
                val merged = RowInfo(
                    name = fullName,
                    qty = info.qty ?: p.qty,
                    qtyIsMultiplier = if (info.qty != null) info.qtyIsMultiplier else p.qtyIsMultiplier,
                    amounts = info.amounts,
                    unitLabel = info.unitLabel ?: p.unitLabel
                )
                items.add(buildItem(items.size + 1, merged, fullName))
                pending = null
                pendingRows = 0
            }

            !hasAmount && p != null && isMeasureOnly(info.name) -> {
                pending = p.copy(
                    name = "${p.name} ${info.name}".trim(),
                    qty = p.qty ?: info.qty,
                    unitLabel = p.unitLabel ?: info.unitLabel
                )
            }

            else -> {
                pending = null
                pendingRows = 0
            }
        }
    }

    if (items.isEmpty()) {
        items.add(
            ReceiptReviewItem(
                id = 1,
                name = "Item Belanja",
                quantity = 1,
                price = totals.subtotal ?: totals.total ?: 0L
            )
        )
    }

    val calcSubtotal = items.sumOf { it.price * it.quantity }

    // Pajak HANYA bila tertulis di struk. Tidak ada default 10%.
    val taxAmount: Long? = totals.tax
    val taxPercent: Int = totals.taxPct
        ?: if (taxAmount != null && taxAmount > 0 && calcSubtotal > 0) {
            ((taxAmount * 100.0) / calcSubtotal).roundToInt()
        } else 0

    val effectiveTax = taxAmount ?: (calcSubtotal * taxPercent / 100)

    // Selisih total struk vs hitungan = "Lainnya" (pembulatan, biaya lain, dll)
    val other = totals.total?.let {
        it - (calcSubtotal + effectiveTax + totals.service - totals.discount)
    } ?: 0L

    return ReceiptReviewData(
        title = title,
        date = date,
        items = items,
        taxPercent = taxPercent,
        taxAmount = taxAmount,
        service = totals.service,
        discount = totals.discount,
        other = other
    )
}