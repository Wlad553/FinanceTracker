package com.vladyslavpetrenko.financetracker.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.vladyslavpetrenko.financetracker.data.local.entity.TransactionEntity
import com.vladyslavpetrenko.financetracker.data.local.entity.TransactionWithCategory
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface TransactionDao {

    @Query(
        """
        SELECT t.id, t.amount, t.date, t.note, t.categoryId,
               c.name AS categoryName, c.color AS categoryColor, c.type AS type
        FROM transactions t
        INNER JOIN categories c ON c.id = t.categoryId
        WHERE t.date BETWEEN :from AND :to
        ORDER BY t.date DESC, t.id DESC
        """
    )
    fun observeBetween(from: LocalDate, to: LocalDate): Flow<List<TransactionWithCategory>>

    @Query(
        """
        SELECT t.id, t.amount, t.date, t.note, t.categoryId,
               c.name AS categoryName, c.color AS categoryColor, c.type AS type
        FROM transactions t
        INNER JOIN categories c ON c.id = t.categoryId
        ORDER BY t.date DESC, t.id DESC
        """
    )
    suspend fun getAll(): List<TransactionWithCategory>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getById(id: Long): TransactionEntity?

    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :categoryId")
    suspend fun countByCategory(categoryId: Long): Int

    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)
}