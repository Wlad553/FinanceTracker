package com.vladyslavpetrenko.financetracker.ui.categories

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vladyslavpetrenko.financetracker.FinanceApp
import com.vladyslavpetrenko.financetracker.R
import com.vladyslavpetrenko.financetracker.domain.model.Category
import com.vladyslavpetrenko.financetracker.domain.model.TransactionType
import com.vladyslavpetrenko.financetracker.ui.formatMoney

@Composable
fun CategoriesScreen(modifier: Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as FinanceApp
    val viewModel: CategoriesViewModel = viewModel { CategoriesViewModel(app.container.repository) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var categoryToDelete by remember { mutableStateOf<Category?>(null) }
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
            listOf(TransactionType.EXPENSE, TransactionType.INCOME).forEach { type ->
                val sectionTitle = if (type == TransactionType.EXPENSE) {
                    R.string.label_expense
                } else {
                    R.string.label_income
                }
                item {
                    Text(
                        text = stringResource(sectionTitle),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                    )
                }
                items(state.items.filter { it.category.type == type }) { item ->
                    CategoryRow(
                        item = item,
                        onClick = { viewModel.onEditClick(item.category) },
                        onDeleteClick = { categoryToDelete = item.category }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { viewModel.onAddClick() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.action_add_category))
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    val form = state.form
    if (form != null) {
        CategoryDialog(form = form, viewModel = viewModel)
    }

    val category = categoryToDelete
    if (category != null) {
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text(stringResource(R.string.dialog_delete_category_title)) },
            text = { Text(stringResource(R.string.dialog_delete_category_text)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteCategory(category.id)
                    categoryToDelete = null
                }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun CategoryRow(item: CategoryItem, onClick: () -> Unit, onDeleteClick: () -> Unit) {
    val category = item.category
    val limit = category.monthlyLimit

    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(Color(category.color), CircleShape)
            )
        },
        headlineContent = { Text(category.name) },
        supportingContent = {
            when {
                category.type == TransactionType.INCOME -> {
                    Text(stringResource(R.string.category_income_month, formatMoney(item.monthTotal)))
                }
                limit == null -> {
                    Text(stringResource(R.string.category_spent_no_limit, formatMoney(item.monthTotal)))
                }
                else -> {
                    val isOverLimit = item.monthTotal > limit
                    val color = if (isOverLimit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    Column {
                        Text(
                            text = stringResource(
                                R.string.category_spent_with_limit,
                                formatMoney(item.monthTotal),
                                formatMoney(limit)
                            ),
                            color = if (isOverLimit) MaterialTheme.colorScheme.error else Color.Unspecified
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (item.monthTotal.toFloat() / limit).coerceAtMost(1f) },
                            color = color,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        },
        trailingContent = {
            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.action_delete))
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryDialog(form: CategoryForm, viewModel: CategoriesViewModel) {
    val title = if (form.id == 0L) R.string.title_new_category else R.string.title_edit_category

    AlertDialog(
        onDismissRequest = { viewModel.onDismissForm() },
        title = { Text(stringResource(title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = form.name,
                    onValueChange = { viewModel.onNameChange(it) },
                    label = { Text(stringResource(R.string.label_name)) },
                    isError = form.nameError != null,
                    supportingText = {
                        val error = form.nameError
                        if (error != null) {
                            Text(stringResource(error))
                        }
                    },
                    singleLine = true
                )

                if (form.id == 0L) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = form.type == TransactionType.EXPENSE,
                            onClick = { viewModel.onTypeChange(TransactionType.EXPENSE) },
                            label = { Text(stringResource(R.string.type_expense)) }
                        )
                        FilterChip(
                            selected = form.type == TransactionType.INCOME,
                            onClick = { viewModel.onTypeChange(TransactionType.INCOME) },
                            label = { Text(stringResource(R.string.type_income)) }
                        )
                    }
                }

                if (form.type == TransactionType.EXPENSE) {
                    OutlinedTextField(
                        value = form.limitText,
                        onValueChange = { viewModel.onLimitChange(it) },
                        label = { Text(stringResource(R.string.label_monthly_limit)) },
                        isError = form.limitError != null,
                        supportingText = {
                            val error = form.limitError
                            if (error != null) {
                                Text(stringResource(error))
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }

                Text(stringResource(R.string.label_color), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categoryColors.forEach { color ->
                        val isSelected = color == form.color
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(color))
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape
                                )
                                .clickable { viewModel.onColorChange(color) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { viewModel.saveForm() }) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = { viewModel.onDismissForm() }) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}