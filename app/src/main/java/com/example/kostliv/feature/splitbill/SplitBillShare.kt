
package com.example.kostliv.feature.splitbill

import android.content.Context
import android.content.Intent

fun shareSplitBill(
    context: Context,
    title: String,
    date: String,
    payer: String,
    memberTotals: Map<String, Long>
) {
    val total = memberTotals.values.sum()

    fun rupiah(amount: Long): String {
        return java.text.NumberFormat
            .getCurrencyInstance(java.util.Locale("id", "ID"))
            .format(amount)
            .replace(",00", "")
            .replace("\u00A0", "")
    }

    val message = buildString {
        appendLine("📋 DETAIL SPLIT BILL")
        appendLine(title)
        appendLine("Tanggal: $date")
        appendLine()
        appendLine("💰 Total Tagihan: ${rupiah(total)}")
        appendLine("Dibayarkan terlebih dahulu oleh: $payer")
        appendLine()
        appendLine("RINCIAN PER ANGGOTA")

        memberTotals.forEach { (member, amount) ->
            appendLine("$member: ${rupiah(amount)}")
        }

        appendLine()
        appendLine("Yuk, segera selesaikan pembayaran masing-masing! 😊")
        appendLine()
        appendLine("Dibagikan melalui Dailyfe")
    }

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Split Bill - $title")
        putExtra(Intent.EXTRA_TEXT, message)
    }

    val chooser = Intent.createChooser(sendIntent, "Bagikan Split Bill")

    context.startActivity(chooser)
}
