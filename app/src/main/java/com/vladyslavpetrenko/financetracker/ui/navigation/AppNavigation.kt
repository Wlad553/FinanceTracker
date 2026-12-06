package com.vladyslavpetrenko.financetracker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.vladyslavpetrenko.financetracker.R
import com.vladyslavpetrenko.financetracker.ui.categories.CategoriesScreen
import com.vladyslavpetrenko.financetracker.ui.edit.EditTransactionScreen
import com.vladyslavpetrenko.financetracker.ui.statistics.StatisticsScreen
import com.vladyslavpetrenko.financetracker.ui.transactions.TransactionsScreen

enum class Tab(val title: Int, val icon: ImageVector) {
    TRANSACTIONS(R.string.nav_transactions, Icons.AutoMirrored.Filled.ReceiptLong),
    CATEGORIES(R.string.nav_categories, Icons.Filled.Category),
    STATISTICS(R.string.nav_statistics, Icons.Filled.PieChart)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    var selectedTab by rememberSaveable { mutableStateOf(Tab.TRANSACTIONS) }
    var editedTransactionId by rememberSaveable { mutableStateOf<Long?>(null) }

    val transactionId = editedTransactionId

    if (transactionId != null) {
        EditTransactionScreen(
            transactionId = transactionId,
            onBack = { editedTransactionId = null }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text(stringResource(selectedTab.title)) })
            },
            bottomBar = {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == selectedTab,
                            onClick = { selectedTab = tab },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.title)) }
                        )
                    }
                }
            },
            floatingActionButton = {
                if (selectedTab == Tab.TRANSACTIONS) {
                    FloatingActionButton(onClick = { editedTransactionId = 0L }) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = stringResource(R.string.action_add_transaction)
                        )
                    }
                }
            }
        ) { innerPadding ->
            val modifier = Modifier.padding(innerPadding)
            when (selectedTab) {
                Tab.TRANSACTIONS -> TransactionsScreen(
                    onTransactionClick = { editedTransactionId = it },
                    modifier = modifier
                )
                Tab.CATEGORIES -> CategoriesScreen(modifier)
                Tab.STATISTICS -> StatisticsScreen(modifier)
            }
        }
    }
}