package com.vladyslavpetrenko.financetracker.domain.repository

import com.vladyslavpetrenko.financetracker.domain.model.Category
import com.vladyslavpetrenko.financetracker.domain.model.Transaction
import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface FinanceRepository {

    fun observeCategories(): Flow<List<Category>>

    fun observeTransactions(from: LocalDate, to: LocalDate): Flow<List<TransactionDetails>>

    suspend fun getAllTransactions(): List<TransactionDetails>

    suspend fun getTransaction(id: Long): Transaction?

    suspend fun saveTransaction(transaction: Transaction)

    suspend fun deleteTransaction(id: Long)

    suspend fun saveCategory(category: Category)

    suspend fun deleteCategory(id: Long)

    suspend fun isCategoryNameTaken(name: String, excludeId: Long): Boolean

    suspend fun isCategoryUsed(id: Long): Boolean

    suspend fun addDefaultCategoriesIfEmpty()
}