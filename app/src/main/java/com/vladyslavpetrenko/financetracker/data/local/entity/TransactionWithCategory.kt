package com.vladyslavpetrenko.financetracker.data.local.entity

import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import java.time.LocalDate

data class TransactionWithCategory(
    val id: Long,
    val amount: Long,
    val date: LocalDate,
    val note: String,
    val categoryId: Long,
    val categoryName: String,
    val categoryColor: Long,
    val type: TransactionType
)