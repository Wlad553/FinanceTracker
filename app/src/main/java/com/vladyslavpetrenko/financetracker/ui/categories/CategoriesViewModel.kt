package com.vladyslavpetrenko.financetracker.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vladyslavpetrenko.financetracker.R
import com.vladyslavpetrenko.financetracker.domain.formatAmountForInput
import com.vladyslavpetrenko.financetracker.domain.maxCategoryNameLength
import com.vladyslavpetrenko.financetracker.domain.model.Category
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import com.vladyslavpetrenko.financetracker.domain.parseAmount
import com.vladyslavpetrenko.financetracker.domain.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.YearMonth

data class CategoryItem(
    val category: Category,
    val monthTotal: Long
)

data class CategoryForm(
    val id: Long = 0,
    val name: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val color: Long = categoryColors.first(),
    val limitText: String = "",
    val nameError: Int? = null,
    val limitError: Int? = null
)

data class CategoriesUiState(
    val items: List<CategoryItem> = emptyList(),
    val form: CategoryForm? = null,
    val message: Int? = null
)

val categoryColors = listOf(
    0xFFE57373,
    0xFF64B5F6,
    0xFFFFB74D,
    0xFFBA68C8,
    0xFF4DB6AC,
    0xFFF06292,
    0xFF81C784,
    0xFF90A4AE
)

class CategoriesViewModel(private val repository: FinanceRepository) : ViewModel() {

    private val month = YearMonth.now()
    private val form = MutableStateFlow<CategoryForm?>(null)
    private val message = MutableStateFlow<Int?>(null)

    private val items = combine(
        repository.observeCategories(),
        repository.observeTransactions(month.atDay(1), month.atEndOfMonth())
    ) { categories, transactions ->
        categories.map { category ->
            val total = transactions.filter { it.categoryId == category.id }.sumOf { it.amount }
            CategoryItem(category, total)
        }
    }.catch {
        message.value = R.string.error_database
        emit(emptyList())
    }

    val uiState: StateFlow<CategoriesUiState> =
        combine(items, form, message) { items, form, message ->
            CategoriesUiState(items, form, message)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CategoriesUiState())

    fun onAddClick() {
        form.value = CategoryForm()
    }

    fun onEditClick(category: Category) {
        val limit = category.monthlyLimit
        form.value = CategoryForm(
            id = category.id,
            name = category.name,
            type = category.type,
            color = category.color,
            limitText = if (limit != null) formatAmountForInput(limit) else ""
        )
    }

    fun onDismissForm() {
        form.value = null
    }

    fun onNameChange(value: String) {
        form.value = form.value?.copy(name = value, nameError = null)
    }

    fun onTypeChange(value: TransactionType) {
        form.value = form.value?.copy(type = value)
    }

    fun onColorChange(value: Long) {
        form.value = form.value?.copy(color = value)
    }

    fun onLimitChange(value: String) {
        form.value = form.value?.copy(limitText = value, limitError = null)
    }

    fun saveForm() {
        val current = form.value ?: return

        viewModelScope.launch {
            try {
                val name = current.name.trim()
                val limit = parseAmount(current.limitText)

                val nameError = when {
                    name.isEmpty() -> R.string.error_name_required
                    name.length > maxCategoryNameLength -> R.string.error_name_too_long
                    repository.isCategoryNameTaken(name, current.id) -> R.string.error_name_taken
                    else -> null
                }
                val limitError = if (current.limitText.isNotBlank() && limit == null) {
                    R.string.error_amount_invalid
                } else {
                    null
                }

                if (nameError != null || limitError != null) {
                    form.value = current.copy(nameError = nameError, limitError = limitError)
                } else {
                    val category = Category(
                        id = current.id,
                        name = name,
                        type = current.type,
                        color = current.color,
                        monthlyLimit = if (current.type == TransactionType.EXPENSE) limit else null
                    )
                    repository.saveCategory(category)
                    form.value = null
                    message.value = R.string.message_category_saved
                }
            } catch (e: Exception) {
                message.value = R.string.error_database
            }
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            try {
                if (repository.isCategoryUsed(id)) {
                    message.value = R.string.error_category_used
                } else {
                    repository.deleteCategory(id)
                    message.value = R.string.message_category_deleted
                }
            } catch (e: Exception) {
                message.value = R.string.error_database
            }
        }
    }

    fun onMessageShown() {
        message.value = null
    }
}