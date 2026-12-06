package com.vladyslavpetrenko.financetracker.data.local

import com.vladyslavpetrenko.financetracker.data.local.entity.CategoryEntity
import com.vladyslavpetrenko.financetracker.data.local.entity.TransactionEntity
import com.vladyslavpetrenko.financetracker.data.local.entity.TransactionWithCategory
import com.vladyslavpetrenko.financetracker.domain.model.Category
import com.vladyslavpetrenko.financetracker.domain.model.Transaction
import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails

fun CategoryEntity.toDomain() = Category(id, name, type, color, monthlyLimit)

fun Category.toEntity() = CategoryEntity(id, name, type, color, monthlyLimit)

fun TransactionEntity.toDomain() = Transaction(id, amount, categoryId, date, note)

fun Transaction.toEntity() = TransactionEntity(id, amount, categoryId, date, note)

fun TransactionWithCategory.toDomain() =
    TransactionDetails(id, amount, date, note, categoryId, categoryName, categoryColor, type)