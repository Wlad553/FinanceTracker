package com.vladyslavpetrenko.financetracker.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.vladyslavpetrenko.financetracker.data.local.dao.CategoryDao
import com.vladyslavpetrenko.financetracker.data.local.dao.TransactionDao
import com.vladyslavpetrenko.financetracker.data.local.entity.CategoryEntity
import com.vladyslavpetrenko.financetracker.data.local.entity.TransactionEntity

@Database(
    entities = [CategoryEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
}