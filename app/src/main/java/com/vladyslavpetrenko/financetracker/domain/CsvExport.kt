package com.vladyslavpetrenko.financetracker.domain

import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType

fun transactionsToCsv(transactions: List<TransactionDetails>): String {
    val header = "Data;Typ;Kategoria;Kwota;Notatka"
    val rows = transactions.map { transaction ->
        listOf(
            transaction.date.toString(),
            if (transaction.type == TransactionType.INCOME) "Przychód" else "Wydatek",
            transaction.categoryName,
            formatAmountForInput(transaction.amount),
            transaction.note
        ).joinToString(";") { escapeCsv(it) }
    }
    return (listOf(header) + rows).joinToString("\n")
}

private fun escapeCsv(value: String): String =
    if (value.contains(';') || value.contains('"') || value.contains('\n')) {
        "\"" + value.replace("\"", "\"\"") + "\""
    } else {
        value
    }