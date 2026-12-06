package com.vladyslavpetrenko.financetracker.data.repository

import com.vladyslavpetrenko.financetracker.data.local.dao.CategoryDao
import com.vladyslavpetrenko.financetracker.data.local.dao.TransactionDao
import com.vladyslavpetrenko.financetracker.data.local.defaultCategories
import com.vladyslavpetrenko.financetracker.data.local.toDomain
import com.vladyslavpetrenko.financetracker.data.local.toEntity
import com.vladyslavpetrenko.financetracker.domain.model.Category
import com.vladyslavpetrenko.financetracker.domain.model.Transaction
import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails
import com.vladyslavpetrenko.financetracker.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class FinanceRepositoryImpl(
    private val categoryDao: CategoryDao,
    private val transactionDao: TransactionDao
) : FinanceRepository {

    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeTransactions(from: LocalDate, to: LocalDate): Flow<List<TransactionDetails>> =
        transactionDao.observeBetween(from, to).map { list -> list.map { it.toDomain() } }

    override suspend fun getAllTransactions(): List<TransactionDetails> =
        transactionDao.getAll().map { it.toDomain() }

    override suspend fun getTransaction(id: Long): Transaction? =
        transactionDao.getById(id)?.toDomain()

    override suspend fun saveTransaction(transaction: Transaction) {
        if (transaction.id == 0L) {
            transactionDao.insert(transaction.toEntity())
        } else {
            transactionDao.update(transaction.toEntity())
        }
    }

    override suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteById(id)
    }

    override suspend fun saveCategory(category: Category) {
        if (category.id == 0L) {
            categoryDao.insert(category.toEntity())
        } else {
            categoryDao.update(category.toEntity())
        }
    }

    override suspend fun deleteCategory(id: Long) {
        categoryDao.deleteById(id)
    }

    override suspend fun isCategoryNameTaken(name: String, excludeId: Long): Boolean =
        categoryDao.countByName(name.trim(), excludeId) > 0

    override suspend fun isCategoryUsed(id: Long): Boolean =
        transactionDao.countByCategory(id) > 0

    override suspend fun addDefaultCategoriesIfEmpty() {
        if (categoryDao.count() == 0) {
            categoryDao.insertAll(defaultCategories)
        }
    }
}