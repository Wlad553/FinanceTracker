package com.vladyslavpetrenko.financetracker.ui

import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val polishLocale = Locale.forLanguageTag("pl-PL")
private val moneyFormat = NumberFormat.getCurrencyInstance(polishLocale)
private val monthFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", polishLocale)
private val dateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", polishLocale)
private val fullDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", polishLocale)

fun formatMoney(amount: Long): String = moneyFormat.format(amount / 100.0)

fun formatMonth(month: YearMonth): String =
    month.format(monthFormatter).replaceFirstChar { it.uppercase() }

fun formatDate(date: LocalDate): String = date.format(dateFormatter)

fun formatFullDate(date: LocalDate): String = date.format(fullDateFormatter)