package com.vladyslavpetrenko.financetracker.domain.model

data class Category(
    val id: Long = 0,
    val name: String,
    val type: TransactionType,
    val color: Long,
    val monthlyLimit: Long?
)