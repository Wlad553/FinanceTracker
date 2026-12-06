package com.vladyslavpetrenko.financetracker.domain

import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StatisticsTest {

    private fun transaction(
        amount: Long,
        categoryId: Long,
        categoryName: String,
        type: TransactionType = TransactionType.EXPENSE
    ) = TransactionDetails(
        id = 0,
        amount = amount,
        date = LocalDate.of(2026, 12, 1),
        note = "",
        categoryId = categoryId,
        categoryName = categoryName,
        categoryColor = 0xFF000000,
        type = type
    )

    @Test
    fun expenseShares_emptyList_returnsEmpty() {
        assertTrue(expenseShares(emptyList()).isEmpty())
    }

    @Test
    fun expenseShares_ignoresIncome() {
        val transactions = listOf(
            transaction(1000, 1, "Jedzenie"),
            transaction(500000, 2, "Wynagrodzenie", TransactionType.INCOME)
        )

        val shares = expenseShares(transactions)

        assertEquals(1, shares.size)
        assertEquals("Jedzenie", shares[0].categoryName)
    }

    @Test
    fun expenseShares_sumsSameCategory_andSortsDescending() {
        val transactions = listOf(
            transaction(1000, 1, "Jedzenie"),
            transaction(2000, 1, "Jedzenie"),
            transaction(5000, 2, "Mieszkanie")
        )

        val shares = expenseShares(transactions)

        assertEquals(2, shares.size)
        assertEquals("Mieszkanie", shares[0].categoryName)
        assertEquals(5000L, shares[0].amount)
        assertEquals("Jedzenie", shares[1].categoryName)
        assertEquals(3000L, shares[1].amount)
    }
}