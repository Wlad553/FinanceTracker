package com.vladyslavpetrenko.financetracker.ui.statistics

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladyslavpetrenko.financetracker.R
import com.vladyslavpetrenko.financetracker.data.CsvFileWriter
import com.vladyslavpetrenko.financetracker.domain.CategoryShare
import com.vladyslavpetrenko.financetracker.domain.expenseShares
import com.vladyslavpetrenko.financetracker.domain.repository.FinanceRepository
import com.vladyslavpetrenko.financetracker.domain.transactionsToCsv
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

data class StatisticsUiState(
    val month: YearMonth = YearMonth.now(),
    val shares: List<CategoryShare> = emptyList(),
    val totalExpense: Long = 0,
    val message: Int? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatisticsViewModel(
    private val repository: FinanceRepository,
    private val csvFileWriter: CsvFileWriter
) : ViewModel() {

    private val month = MutableStateFlow(YearMonth.now())
    private val message = MutableStateFlow<Int?>(null)

    private val monthTransactions = month.flatMapLatest { month ->
        repository.observeTransactions(month.atDay(1), month.atEndOfMonth())
            .catch {
                message.value = R.string.error_database
                emit(emptyList())
            }
    }

    val uiState: StateFlow<StatisticsUiState> =
        combine(month, monthTransactions, message) { month, transactions, message ->
            val shares = expenseShares(transactions)
            StatisticsUiState(
                month = month,
                shares = shares,
                totalExpense = shares.sumOf { it.amount },
                message = message
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatisticsUiState())

    fun previousMonth() {
        month.value = month.value.minusMonths(1)
    }

    fun nextMonth() {
        month.value = month.value.plusMonths(1)
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            try {
                val csv = transactionsToCsv(repository.getAllTransactions())
                csvFileWriter.write(uri, csv)
                message.value = R.string.message_export_done
            } catch (e: Exception) {
                message.value = R.string.error_export
            }
        }
    }

    fun onMessageShown() {
        message.value = null
    }
}