package com.vladyslavpetrenko.financetracker.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vladyslavpetrenko.financetracker.data.local.AppDatabase
import com.vladyslavpetrenko.financetracker.data.local.entity.CategoryEntity
import com.vladyslavpetrenko.financetracker.data.local.entity.TransactionEntity
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class TransactionDaoTest {

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private suspend fun insertFoodCategory(): Long =
        database.categoryDao().insert(
            CategoryEntity(name = "Jedzenie", type = TransactionType.EXPENSE, color = 0xFFE57373, monthlyLimit = null)
        )

    @Test
    fun observeBetween_returnsOnlyTransactionsFromRange_withCategoryName() = runTest {
        val categoryId = insertFoodCategory()
        val dao = database.transactionDao()
        dao.insert(TransactionEntity(amount = 1000, categoryId = categoryId, date = LocalDate.of(2026, 12, 5), note = "Grudzień"))
        dao.insert(TransactionEntity(amount = 2000, categoryId = categoryId, date = LocalDate.of(2026, 11, 30), note = "Listopad"))

        val result = dao.observeBetween(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).first()

        assertEquals(1, result.size)
        assertEquals(1000L, result[0].amount)
        assertEquals("Jedzenie", result[0].categoryName)
        assertEquals(TransactionType.EXPENSE, result[0].type)
    }

    @Test
    fun deletingCategoryWithTransactions_isBlockedByForeignKey() = runTest {
        val categoryId = insertFoodCategory()
        database.transactionDao().insert(
            TransactionEntity(amount = 1000, categoryId = categoryId, date = LocalDate.of(2026, 12, 5), note = "")
        )

        val result = runCatching { database.categoryDao().deleteById(categoryId) }

        assertTrue(result.isFailure)
        assertEquals(1, database.categoryDao().count())
    }

    @Test
    fun countByName_ignoresCase_andExcludedId() = runTest {
        val categoryId = insertFoodCategory()
        val dao = database.categoryDao()

        assertEquals(1, dao.countByName("jedzenie", 0))
        assertEquals(0, dao.countByName("jedzenie", categoryId))
    }
}