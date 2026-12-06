package com.vladyslavpetrenko.financetracker

import android.content.Context
import androidx.room.Room
import com.vladyslavpetrenko.financetracker.data.CsvFileWriter
import com.vladyslavpetrenko.financetracker.data.local.AppDatabase
import com.vladyslavpetrenko.financetracker.data.repository.FinanceRepositoryImpl
import com.vladyslavpetrenko.financetracker.domain.repository.FinanceRepository

class AppContainer(context: Context) {

    private val database = Room.databaseBuilder(context, AppDatabase::class.java, "finance.db").build()

    val repository: FinanceRepository =
        FinanceRepositoryImpl(database.categoryDao(), database.transactionDao())

    val csvFileWriter = CsvFileWriter(context)
}