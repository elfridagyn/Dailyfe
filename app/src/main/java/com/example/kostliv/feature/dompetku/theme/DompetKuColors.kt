package com.example.kostliv.feature.dompetku.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.kostliv.feature.profile.SettingsManager
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

object DompetKuColors {
    // Header & Primary Gradient Colors (sampled from reference screenshots)
    val HeaderPink = Color(0xFFE693A6)
    val HeaderCoral = Color(0xFFEC9E99)
    val HeaderPeach = Color(0xFFF2AA8D)

    // Backgrounds & Surfaces
    val BackgroundWarm = Color(0xFFFCF4F1)
    val CardWhite = Color(0xFFFFFFFF)
    val SoftPinkCard = Color(0xFFFBE4EC)
    val SoftPeachCard = Color(0xFFFFE8DB)
    val UploadBoxPink = Color(0xFFF9E2EC)

    // Text Colors
    val TextPrimary = Color(0xFF3E3038)
    val TextSecondary = Color(0xFF8E7A84)
    val TextMuted = Color(0xFFB5A1AA)
    val TextRoseAccent = Color(0xFFC46888)

    // Interactive / Chips / Progress
    val ActiveChipPink = Color(0xFFCB6B8E)
    val InactiveChipBg = Color(0xFFFFFFFF)
    val ProgressFill = Color(0xFFD27E9D)
    val ProgressTrack = Color(0xFFF0E5E9)

    // Primary Gradient Button
    val ButtonPinkStart = Color(0xFFDF8699)
    val ButtonPeachEnd = Color(0xFFE79891)
    val DeleteButtonBg = Color(0xFFFBE4EC)
    val DeleteButtonText = Color(0xFFB35674)

    // Borders & Dividers
    val FieldBorder = Color(0xFFEADDE1)
    val DividerColor = Color(0xFFF3E9EC)

    // Transaction Semantic Colors
    val ExpenseAmountText = Color(0xFF3E3038)
    val ExpenseHighlightRed = Color(0xFFC94A6A)
    val IncomeGreen = Color(0xFF1E9E62)
    val IncomeIconBg = Color(0xFFDDF3EA)
    val ExpenseIconBg = Color(0xFFF9E2EC)

    // Category Pastel Backgrounds & Icon Tints
    val CatFoodBg = Color(0xFFFFE8DB)
    val CatFoodTint = Color(0xFFD97862)

    val CatTransportBg = Color(0xFFE6E9F8)
    val CatTransportTint = Color(0xFF7B82B8)

    val CatKosBg = Color(0xFFFFF2CF)
    val CatKosTint = Color(0xFFC88A4B)

    val CatHiburanBg = Color(0xFFF0E5FF)
    val CatHiburanTint = Color(0xFF9B6BBD)

    val CatLaundryBg = Color(0xFFFCE4EC)
    val CatLaundryTint = Color(0xFFC96585)

    val CatOtherBg = Color(0xFFF3E5EA)
    val CatOtherTint = Color(0xFF8E6D7B)

    val HeaderGradient: Brush
        get() = Brush.verticalGradient(
            colors = listOf(HeaderPink, HeaderCoral, HeaderPeach)
        )

    val PrimaryButtonGradient: Brush
        get() = Brush.horizontalGradient(
            colors = listOf(ButtonPinkStart, ButtonPeachEnd)
        )
}

fun formatRupiah(
    amount: Long,
    withSign: Boolean = false,
    isExpense: Boolean = false
): String {
    val hide = SettingsManager.isHideBalanceEnabled()
    val currencySetting = SettingsManager.getCurrencySetting()

    val symbol: String
    val convertedAmount: Double

    when {
        currencySetting.contains("USD") -> {
            symbol = "$"
            convertedAmount = amount / 15500.0
        }
        currencySetting.contains("EUR") -> {
            symbol = "€"
            convertedAmount = amount / 16800.0
        }
        currencySetting.contains("SGD") -> {
            symbol = "S$"
            convertedAmount = amount / 11500.0
        }
        else -> {
            symbol = "Rp"
            convertedAmount = amount.toDouble()
        }
    }

    if (hide) {
        return "$symbol •••••••"
    }

    val tag = when (symbol) {
        "$" -> Locale.US
        "€" -> Locale.GERMANY
        "S$" -> Locale.SIMPLIFIED_CHINESE
        else -> Locale.forLanguageTag("id-ID")
    }

    val formatter = NumberFormat.getInstance(tag).apply {
        if (symbol != "Rp") {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        } else {
            maximumFractionDigits = 0
        }
    }

    val formattedNumber = formatter.format(abs(convertedAmount))
    val formatted = "$symbol$formattedNumber"

    return when {
        !withSign -> formatted
        isExpense -> "-$formatted"
        else -> "+$formatted"
    }
}

fun formatNumberInput(amount: Long): String {
    if (amount <= 0L) return ""
    val formatter = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))
    return formatter.format(amount)
}

class ThousandSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }
        val formatted = StringBuilder()
        val len = original.length
        val originalToTransformed = IntArray(len + 1)
        val transformedToOriginal = mutableListOf<Int>()

        for (i in 0 until len) {
            originalToTransformed[i] = formatted.length
            formatted.append(original[i])
            transformedToOriginal.add(i)
            val remaining = len - 1 - i
            if (remaining > 0 && remaining % 3 == 0) {
                formatted.append('.')
                transformedToOriginal.add(i + 1)
            }
        }
        originalToTransformed[len] = formatted.length
        transformedToOriginal.add(len)

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return originalToTransformed[offset.coerceIn(0, len)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transformedToOriginal[offset.coerceIn(0, transformedToOriginal.lastIndex)]
            }
        }
        return TransformedText(AnnotatedString(formatted.toString()), offsetMapping)
    }
}
