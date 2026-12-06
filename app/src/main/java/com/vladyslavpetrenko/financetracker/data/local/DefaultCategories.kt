package com.vladyslavpetrenko.financetracker.data.local

import com.vladyslavpetrenko.financetracker.data.local.entity.CategoryEntity
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType.EXPENSE
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType.INCOME

val defaultCategories = listOf(
    CategoryEntity(name = "Jedzenie", type = EXPENSE, color = 0xFFE57373, monthlyLimit = null),
    CategoryEntity(name = "Transport", type = EXPENSE, color = 0xFF64B5F6, monthlyLimit = null),
    CategoryEntity(name = "Mieszkanie", type = EXPENSE, color = 0xFFFFB74D, monthlyLimit = null),
    CategoryEntity(name = "Rozrywka", type = EXPENSE, color = 0xFFBA68C8, monthlyLimit = null),
    CategoryEntity(name = "Zdrowie", type = EXPENSE, color = 0xFF4DB6AC, monthlyLimit = null),
    CategoryEntity(name = "Zakupy", type = EXPENSE, color = 0xFFF06292, monthlyLimit = null),
    CategoryEntity(name = "Inne wydatki", type = EXPENSE, color = 0xFF90A4AE, monthlyLimit = null),
    CategoryEntity(name = "Wynagrodzenie", type = INCOME, color = 0xFF81C784, monthlyLimit = null),
    CategoryEntity(name = "Prezenty", type = INCOME, color = 0xFFAED581, monthlyLimit = null),
    CategoryEntity(name = "Inne przychody", type = INCOME, color = 0xFFA1887F, monthlyLimit = null)
)