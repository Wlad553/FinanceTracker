package com.vladyslavpetrenko.financetracker.domain.model

import java.time.LocalDate

data class TransactionDetails(
    val id: Long,
    val amount: Long,
    val date: LocalDate,
    val note: String,
    val categoryId: Long,
    val categoryName: String,
    val categoryColor: Long,
    val type: TransactionType
)