package com.vladyslavpetrenko.financetracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: TransactionType,
    val color: Long,
    val monthlyLimit: Long?
)