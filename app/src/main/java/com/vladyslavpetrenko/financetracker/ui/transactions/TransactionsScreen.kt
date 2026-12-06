package com.vladyslavpetrenko.financetracker.ui.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vladyslavpetrenko.financetracker.FinanceApp
import com.vladyslavpetrenko.financetracker.R
import com.vladyslavpetrenko.financetracker.domain.model.TransactionDetails
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import com.vladyslavpetrenko.financetracker.ui.components.MonthSelector
import com.vladyslavpetrenko.financetracker.ui.formatDate
import com.vladyslavpetrenko.financetracker.ui.formatMoney
import com.vladyslavpetrenko.financetracker.ui.theme.IncomeColor

@Composable
fun TransactionsScreen(
    onTransactionClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val app = LocalContext.current.applicationContext as FinanceApp
    val viewModel: TransactionsViewModel = viewModel { TransactionsViewModel(app.container.repository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var transactionToDelete by remember { mutableStateOf<TransactionDetails?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val messageId = state.message
    val message = if (messageId != null) stringResource(messageId) else null

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp)
        ) {
            item {
                MonthSelector(
                    month = state.month,
                    onPrevious = { viewModel.previousMonth() },
                    onNext = { viewModel.nextMonth() }
                )
            }
            item {
                SummaryCard(income = state.totalIncome, expense = state.totalExpense)
            }
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = { viewModel.onQueryChange(it) },
                    label = { Text(stringResource(R.string.label_search)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
            }
            item {
                TypeFilterRow(
                    selected = state.typeFilter,
                    onSelect = { viewModel.onTypeFilterChange(it) }
                )
            }

            if (state.transactions.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.empty_transactions),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp)
                    )
                }
            } else {
                state.transactions.groupBy { it.date }.forEach { (date, dayTransactions) ->
                    item {
                        Text(
                            text = formatDate(date),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                        )
                    }
                    items(dayTransactions) { transaction ->
                        TransactionRow(
                            transaction = transaction,
                            onClick = { onTransactionClick(transaction.id) },
                            onDeleteClick = { transactionToDelete = transaction }
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    val transaction = transactionToDelete
    if (transaction != null) {
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = { Text(stringResource(R.string.dialog_delete_transaction_title)) },
            text = { Text(stringResource(R.string.dialog_delete_transaction_text)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteTransaction(transaction.id)
                    transactionToDelete = null
                }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun SummaryCard(income: Long, expense: Long) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SummaryItem(R.string.label_income, income, IncomeColor)
            SummaryItem(R.string.label_expense, expense, MaterialTheme.colorScheme.error)
            SummaryItem(R.string.label_balance, income - expense, MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun SummaryItem(label: Int, amount: Long, color: Color) {
    Column {
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium)
        Text(formatMoney(amount), style = MaterialTheme.typography.titleMedium, color = color)
    }
}

@Composable
private fun TypeFilterRow(selected: TransactionType?, onSelect: (TransactionType?) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text(stringResource(R.string.filter_all)) }
        )
        FilterChip(
            selected = selected == TransactionType.INCOME,
            onClick = { onSelect(TransactionType.INCOME) },
            label = { Text(stringResource(R.string.label_income)) }
        )
        FilterChip(
            selected = selected == TransactionType.EXPENSE,
            onClick = { onSelect(TransactionType.EXPENSE) },
            label = { Text(stringResource(R.string.label_expense)) }
        )
    }
}

@Composable
private fun TransactionRow(
    transaction: TransactionDetails,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isIncome = transaction.type == TransactionType.INCOME
    val sign = if (isIncome) "+" else "-"
    val amountColor = if (isIncome) IncomeColor else MaterialTheme.colorScheme.error

    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(Color(transaction.categoryColor), CircleShape)
            )
        },
        headlineContent = { Text(transaction.categoryName) },
        supportingContent = {
            if (transaction.note.isNotBlank()) {
                Text(transaction.note)
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$sign${formatMoney(transaction.amount)}", color = amountColor)
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
                }
            }
        }
    )
}