package com.vladyslavpetrenko.financetracker.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladyslavpetrenko.financetracker.R
import com.vladyslavpetrenko.financetracker.domain.formatAmountForInput
import com.vladyslavpetrenko.financetracker.domain.isNoteValid
import com.vladyslavpetrenko.financetracker.domain.model.Category
import com.vladyslavpetrenko.financetracker.domain.model.Transaction
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import com.vladyslavpetrenko.financetracker.domain.parseAmount
import com.vladyslavpetrenko.financetracker.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

data class EditTransactionUiState(
    val amountText: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val categoryId: Long? = null,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val categories: List<Category> = emptyList(),
    val amountError: Int? = null,
    val categoryError: Int? = null,
    val noteError: Int? = null,
    val message: Int? = null,
    val isSaved: Boolean = false
)

class EditTransactionViewModel(private val repository: FinanceRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(EditTransactionUiState())
    val uiState: StateFlow<EditTransactionUiState> = _uiState.asStateFlow()

    private var transactionId = 0L
    private var isStarted = false

    init {
        viewModelScope.launch {
            repository.observeCategories()
                .catch { _uiState.value = _uiState.value.copy(message = R.string.error_database) }
                .collect { categories -> _uiState.value = _uiState.value.copy(categories = categories) }
        }
    }

    fun start(id: Long) {
        if (isStarted) {
            return
        }
        isStarted = true
        transactionId = id
        if (id != 0L) {
            loadTransaction(id)
        }
    }

    fun finish() {
        isStarted = false
        _uiState.value = EditTransactionUiState(categories = _uiState.value.categories)
    }

    private fun loadTransaction(id: Long) {
        viewModelScope.launch {
            try {
                val transaction = repository.getTransaction(id)
                val categories = repository.observeCategories().first()
                val category = categories.find { it.id == transaction?.categoryId }
                if (transaction == null || category == null) {
                    _uiState.value = _uiState.value.copy(message = R.string.error_transaction_not_found)
                } else {
                    _uiState.value = _uiState.value.copy(
                        amountText = formatAmountForInput(transaction.amount),
                        type = category.type,
                        categoryId = transaction.categoryId,
                        date = transaction.date,
                        note = transaction.note
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = R.string.error_database)
            }
        }
    }

    fun onAmountChange(value: String) {
        _uiState.value = _uiState.value.copy(amountText = value, amountError = null)
    }

    fun onTypeChange(value: TransactionType) {
        if (_uiState.value.type != value) {
            _uiState.value = _uiState.value.copy(type = value, categoryId = null)
        }
    }

    fun onCategoryChange(id: Long) {
        _uiState.value = _uiState.value.copy(categoryId = id, categoryError = null)
    }

    fun onDateChange(value: LocalDate) {
        _uiState.value = _uiState.value.copy(date = value)
    }

    fun onNoteChange(value: String) {
        _uiState.value = _uiState.value.copy(note = value, noteError = null)
    }

    fun onMessageShown() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    fun save() {
        val state = _uiState.value
        val amount = parseAmount(state.amountText)

        val amountError = when {
            state.amountText.isBlank() -> R.string.error_amount_required
            amount == null -> R.string.error_amount_invalid
            else -> null
        }
        val categoryError = if (state.categoryId == null) R.string.error_category_required else null
        val noteError = if (!isNoteValid(state.note)) R.string.error_note_too_long else null

        _uiState.value = state.copy(
            amountError = amountError,
            categoryError = categoryError,
            noteError = noteError
        )

        if (amount == null || state.categoryId == null || noteError != null) {
            return
        }

        val transaction = Transaction(
            id = transactionId,
            amount = amount,
            categoryId = state.categoryId,
            date = state.date,
            note = state.note.trim()
        )

        viewModelScope.launch {
            try {
                repository.saveTransaction(transaction)
                _uiState.value = _uiState.value.copy(isSaved = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(message = R.string.error_database)
            }
        }
    }
}
