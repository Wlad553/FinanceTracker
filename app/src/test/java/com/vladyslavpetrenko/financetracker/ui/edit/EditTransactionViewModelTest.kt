package com.vladyslavpetrenko.financetracker.ui.edit

import com.vladyslavpetrenko.financetracker.FakeFinanceRepository
import com.vladyslavpetrenko.financetracker.R
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditTransactionViewModelTest {

    private lateinit var repository: FakeFinanceRepository
    private lateinit var viewModel: EditTransactionViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeFinanceRepository()
        viewModel = EditTransactionViewModel(repository)
        viewModel.start(0L)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun save_emptyForm_showsErrorsAndDoesNotSave() {
        viewModel.save()

        val state = viewModel.uiState.value
        assertEquals(R.string.error_amount_required, state.amountError)
        assertEquals(R.string.error_category_required, state.categoryError)
        assertFalse(state.isSaved)
        assertTrue(repository.savedTransactions.isEmpty())
    }

    @Test
    fun save_invalidAmount_showsAmountError() {
        viewModel.onAmountChange("12,345")
        viewModel.onCategoryChange(1L)

        viewModel.save()

        assertEquals(R.string.error_amount_invalid, viewModel.uiState.value.amountError)
        assertTrue(repository.savedTransactions.isEmpty())
    }

    @Test
    fun save_validData_savesTransaction() {
        viewModel.onAmountChange("45,50")
        viewModel.onCategoryChange(1L)
        viewModel.onNoteChange("  Biedronka  ")

        viewModel.save()

        assertTrue(viewModel.uiState.value.isSaved)
        assertEquals(1, repository.savedTransactions.size)
        val saved = repository.savedTransactions[0]
        assertEquals(4550L, saved.amount)
        assertEquals(1L, saved.categoryId)
        assertEquals("Biedronka", saved.note)
    }

    @Test
    fun changingType_clearsSelectedCategory() {
        viewModel.onCategoryChange(1L)

        viewModel.onTypeChange(TransactionType.INCOME)

        assertNull(viewModel.uiState.value.categoryId)
    }

    @Test
    fun editingAmount_clearsAmountError() {
        viewModel.save()

        viewModel.onAmountChange("10")

        assertNull(viewModel.uiState.value.amountError)
    }
}