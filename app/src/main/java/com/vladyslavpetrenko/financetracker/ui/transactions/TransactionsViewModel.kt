package com.vladyslavpetrenko.financetracker.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladyslavpetrenko.financetracker.R
import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import com.vladyslavpetrenko.financetracker.domain.repository.FinanceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

data class TransactionsUiState(
    val month: YearMonth = YearMonth.now(),
    val query: String = "",
    val typeFilter: TransactionType? = null,
    val transactions: List<TransactionDetails> = emptyList(),
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val message: Int? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModel(private val repository: FinanceRepository) : ViewModel() {

    private val month = MutableStateFlow(YearMonth.now())
    private val query = MutableStateFlow("")
    private val typeFilter = MutableStateFlow<TransactionType?>(null)
    private val message = MutableStateFlow<Int?>(null)

    private val monthTransactions = month.flatMapLatest { month ->
        repository.observeTransactions(month.atDay(1), month.atEndOfMonth())
            .catch {
                message.value = R.string.error_database
                emit(emptyList())
            }
    }

    val uiState: StateFlow<TransactionsUiState> =
        combine(month, query, typeFilter, monthTransactions, message) { month, query, typeFilter, transactions, message ->
            TransactionsUiState(
                month = month,
                query = query,
                typeFilter = typeFilter,
                transactions = transactions.filter { matches(it, query, typeFilter) },
                totalIncome = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                totalExpense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
                message = message
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TransactionsUiState())

    fun previousMonth() {
        month.value = month.value.minusMonths(1)
    }

    fun nextMonth() {
        month.value = month.value.plusMonths(1)
    }

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun onTypeFilterChange(value: TransactionType?) {
        typeFilter.value = value
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            try {
                repository.deleteTransaction(id)
                message.value = R.string.message_transaction_deleted
            } catch (e: Exception) {
                message.value = R.string.error_database
            }
        }
    }

    fun onMessageShown() {
        message.value = null
    }

    private fun matches(transaction: TransactionDetails, query: String, type: TransactionType?): Boolean {
        val typeMatches = type == null || transaction.type == type
        val queryMatches = query.isBlank() ||
                transaction.note.contains(query, ignoreCase = true) ||
                transaction.categoryName.contains(query, ignoreCase = true)
        return typeMatches && queryMatches
    }
}