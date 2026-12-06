package com.vladyslavpetrenko.financetracker

import com.vladyslavpetrenko.financetracker.domain.model.Category
import com.vladyslavpetrenko.financetracker.domain.model.Transaction
import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import com.vladyslavpetrenko.financetracker.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate

class FakeFinanceRepository : FinanceRepository {

    val categories = MutableStateFlow(
        listOf(
            Category(id = 1, name = "Jedzenie", type = TransactionType.EXPENSE, color = 0xFFE57373, monthlyLimit = null),
            Category(id = 2, name = "Wynagrodzenie", type = TransactionType.INCOME, color = 0xFF81C784, monthlyLimit = null)
        )
    )

    val savedTransactions = mutableListOf<Transaction>()

    override fun observeCategories(): Flow<List<Category>> = categories

    override fun observeTransactions(from: LocalDate, to: LocalDate): Flow<List<TransactionDetails>> =
        flowOf(emptyList())

    override suspend fun getAllTransactions(): List<TransactionDetails> = emptyList()

    override suspend fun getTransaction(id: Long): Transaction? =
        savedTransactions.find { it.id == id }

    override suspend fun saveTransaction(transaction: Transaction) {
        savedTransactions.add(transaction)
    }

    override suspend fun deleteTransaction(id: Long) {
        savedTransactions.removeAll { it.id == id }
    }

    override suspend fun saveCategory(category: Category) {
        categories.value = categories.value + category
    }

    override suspend fun deleteCategory(id: Long) {
        categories.value = categories.value.filter { it.id != id }
    }

    override suspend fun isCategoryNameTaken(name: String, excludeId: Long): Boolean =
        categories.value.any { it.name.equals(name, ignoreCase = true) && it.id != excludeId }

    override suspend fun isCategoryUsed(id: Long): Boolean =
        savedTransactions.any { it.categoryId == id }

    override suspend fun addDefaultCategoriesIfEmpty() {
    }
}