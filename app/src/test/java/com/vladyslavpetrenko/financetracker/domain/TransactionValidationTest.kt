package com.vladyslavpetrenko.financetracker.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionValidationTest {

    @Test
    fun parseAmount_wholeNumber_returnsGrosze() {
        assertEquals(1200L, parseAmount("12"))
    }

    @Test
    fun parseAmount_commaOrDot_returnsGrosze() {
        assertEquals(1250L, parseAmount("12,5"))
        assertEquals(1250L, parseAmount("12.50"))
        assertEquals(1L, parseAmount("0,01"))
    }

    @Test
    fun parseAmount_trimsSpaces() {
        assertEquals(4550L, parseAmount("  45,50 "))
    }

    @Test
    fun parseAmount_invalidText_returnsNull() {
        assertNull(parseAmount(""))
        assertNull(parseAmount("abc"))
        assertNull(parseAmount("12,345"))
        assertNull(parseAmount("-5"))
        assertNull(parseAmount("1234567890"))
    }

    @Test
    fun parseAmount_zero_returnsNull() {
        assertNull(parseAmount("0"))
        assertNull(parseAmount("0,00"))
    }

    @Test
    fun formatAmountForInput_formatsWithComma() {
        assertEquals("12,50", formatAmountForInput(1250))
        assertEquals("0,05", formatAmountForInput(5))
    }

    @Test
    fun isNoteValid_checksMaxLength() {
        assertTrue(isNoteValid("a".repeat(100)))
        assertFalse(isNoteValid("a".repeat(101)))
    }
}