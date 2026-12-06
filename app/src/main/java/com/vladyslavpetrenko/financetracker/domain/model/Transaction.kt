package com.vladyslavpetrenko.financetracker.domain.model

import java.time.LocalDate

data class Transaction(
    val id: Long = 0,
    val amount: Long,
    val categoryId: Long,
    val date: LocalDate,
    val note: String
)