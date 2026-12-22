package com.sureshift.expenses.util

import kotlin.math.abs
import kotlin.math.roundToLong

const val RUPEE = "\u20b9"

/** Groups digits the Indian way: 12,34,567 */
private fun groupIndian(digits: String): String {
    if (digits.length <= 3) return digits
    val last3 = digits.takeLast(3)
    val rest = digits.dropLast(3)
    val parts = mutableListOf<String>()
    var i = rest.length
    while (i > 2) {
        parts.add(0, rest.substring(i - 2, i))
        i -= 2
    }
    if (i > 0) parts.add(0, rest.substring(0, i))
    return parts.joinToString(",") + "," + last3
}

/** 150000 paise -> "1,500" (paise dropped unless they are non-zero). */
fun Long.rupees(symbol: Boolean = true): String {
    val negative = this < 0
    val abs = abs(this)
    val whole = abs / 100
    val paise = abs % 100
    val body = buildString {
        append(groupIndian(whole.toString()))
        if (paise != 0L) append(".").append(paise.toString().padStart(2, '0'))
    }
    return buildString {
        if (negative) append("-")
        if (symbol) append(RUPEE)
        append(body)
    }
}

/** Short form for dashboards: 1.2L, 45.5K. */
fun Long.rupeesShort(): String {
    val negative = this < 0
    val whole = abs(this) / 100
    val body = when {
        whole >= 10_000_000 -> String.format("%.2fCr", whole / 10_000_000.0)
        whole >= 100_000 -> String.format("%.2fL", whole / 100_000.0)
        whole >= 1_000 -> String.format("%.1fK", whole / 1_000.0)
        else -> whole.toString()
    }
    return (if (negative) "-" else "") + RUPEE + body
}

/** What goes into a text field for editing: "1500" or "1500.50", blank for zero. */
fun Long.toAmountInput(): String {
    if (this == 0L) return ""
    val whole = this / 100
    val paise = this % 100
    return if (paise == 0L) whole.toString() else "$whole.${paise.toString().padStart(2, '0')}"
}

/** Accepts "1500", "1,500", "1500.50", " 1500 ". Returns null if it is not a number. */
fun parseAmountToPaise(text: String): Long? {
    val cleaned = text.trim().replace(",", "").replace(RUPEE, "")
    if (cleaned.isEmpty()) return 0L
    val value = cleaned.toDoubleOrNull() ?: return null
    if (value < 0) return null
    return (value * 100).roundToLong()
}

fun formatPercent(value: Double): String = String.format("%.1f%%", value)
