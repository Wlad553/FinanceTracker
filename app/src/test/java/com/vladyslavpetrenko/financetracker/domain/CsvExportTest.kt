package com.vladyslavpetrenko.financetracker.domain

import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CsvExportTest {

    private val header = "Data;Typ;Kategoria;Kwota;Notatka"

    private fun transaction(note: String, type: TransactionType = TransactionType.EXPENSE) =
        TransactionDetails(
            id = 1,
            amount = 4550,
            date = LocalDate.of(2026, 12, 2),
            note = note,
            categoryId = 1,
            categoryName = "Jedzenie",
            categoryColor = 0xFF000000,
            type = type
        )

    @Test
    fun emptyList_returnsOnlyHeader() {
        assertEquals(header, transactionsToCsv(emptyList()))
    }

    @Test
    fun transaction_isWrittenAsOneRow() {
        val csv = transactionsToCsv(listOf(transaction("Biedronka")))

        assertEquals("$header\n2026-12-02;Wydatek;Jedzenie;45,50;Biedronka", csv)
    }

    @Test
    fun income_hasPolishTypeName() {
        val csv = transactionsToCsv(listOf(transaction("", TransactionType.INCOME)))

        assertEquals("$header\n2026-12-02;Przychód;Jedzenie;45,50;", csv)
    }

    @Test
    fun noteWithSemicolonAndQuote_isEscaped() {
        val csv = transactionsToCsv(listOf(transaction("Kawa; \"duża\"")))

        assertEquals("$header\n2026-12-02;Wydatek;Jedzenie;45,50;\"Kawa; \"\"duża\"\"\"", csv)
    }
}