package com.example.ui.billing

import com.example.domain.AppLanguage
import com.example.domain.BillingCalculator

private val BANGLA_DIGITS = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

fun localizeDigits(raw: String, language: AppLanguage): String {
    if (language != AppLanguage.BN) return raw
    return buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') {
                append(BANGLA_DIGITS[ch - '0'])
            } else {
                append(ch)
            }
        }
    }
}

fun normalizeAsciiDigits(raw: String): String = buildString(raw.length) {
    for (ch in raw) {
        val banglaIdx = BANGLA_DIGITS.indexOf(ch)
        if (banglaIdx >= 0) {
            append(('0'.code + banglaIdx).toChar())
        } else {
            append(ch)
        }
    }
}

fun formatLocalizedCurrency(cents: Long, language: AppLanguage): String {
    return localizeDigits(BillingCalculator.formatCurrency(cents), language)
}

fun formatLocalizedInt(value: Int, language: AppLanguage): String {
    return localizeDigits(value.toString(), language)
}
