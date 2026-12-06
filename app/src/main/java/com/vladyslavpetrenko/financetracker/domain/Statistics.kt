package com.vladyslavpetrenko.financetracker.domain

import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType

data class CategoryShare(
    val categoryName: String,
    val color: Long,
    val amount: Long
)

fun expenseShares(transactions: List<TransactionDetails>): List<CategoryShare> =
    transactions
        .filter { it.type == TransactionType.EXPENSE }
        .groupBy { it.categoryId }
        .map { (_, items) ->
            CategoryShare(
                categoryName = items.first().categoryName,
                color = items.first().categoryColor,
                amount = items.sumOf { it.amount }
            )
        }
        .sortedByDescending { it.amount }