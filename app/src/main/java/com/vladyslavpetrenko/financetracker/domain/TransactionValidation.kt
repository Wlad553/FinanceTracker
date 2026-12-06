package com.vladyslavpetrenko.financetracker.domain

val maxNoteLength = 100

val maxCategoryNameLength = 30

private val amountRegex = Regex("""\d{1,9}([.,]\d{1,2})?""")

fun parseAmount(text: String): Long? {
    val trimmed = text.trim()
    if (!amountRegex.matches(trimmed)) {
        return null
    }
    val parts = trimmed.replace(',', '.').split(".")
    val zloty = parts[0].toLong()
    val grosze = if (parts.size == 2) parts[1].padEnd(2, '0').toLong() else 0L
    val amount = zloty * 100 + grosze
    return if (amount > 0) amount else null
}

fun formatAmountForInput(amount: Long): String = "%d,%02d".format(amount / 100, amount % 100)

fun isNoteValid(note: String): Boolean = note.length <= maxNoteLength