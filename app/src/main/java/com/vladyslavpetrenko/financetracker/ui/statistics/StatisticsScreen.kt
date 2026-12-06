package com.vladyslavpetrenko.financetracker.ui.statistics

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vladyslavpetrenko.financetracker.FinanceApp
import com.vladyslavpetrenko.financetracker.R
import com.vladyslavpetrenko.financetracker.domain.CategoryShare
import com.vladyslavpetrenko.financetracker.ui.components.MonthSelector
import com.vladyslavpetrenko.financetracker.ui.formatMoney
import java.time.LocalDate

@Composable
fun StatisticsScreen(modifier: Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as FinanceApp
    val viewModel: StatisticsViewModel = viewModel {
        StatisticsViewModel(app.container.repository, app.container.csvFileWriter)
    }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val messageId = state.message
    val message = if (messageId != null) stringResource(messageId) else null

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv(uri)
        }
    }

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.onMessageShown()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MonthSelector(
                month = state.month,
                onPrevious = { viewModel.previousMonth() },
                onNext = { viewModel.nextMonth() }
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.label_month_expenses),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = formatMoney(state.totalExpense),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            OutlinedButton(
                onClick = { exportLauncher.launch("finanse_${LocalDate.now()}.csv") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.FileDownload, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_export_csv))
            }

            if (state.shares.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_expenses),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                PieChart(
                    shares = state.shares,
                    total = state.totalExpense,
                    modifier = Modifier
                        .size(220.dp)
                        .align(Alignment.CenterHorizontally)
                )
                Column {
                    state.shares.forEach { share ->
                        LegendRow(share = share, total = state.totalExpense)
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun PieChart(shares: List<CategoryShare>, total: Long, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.chart_description)

    Canvas(modifier = modifier.semantics { contentDescription = description }) {
        var startAngle = -90f
        shares.forEach { share ->
            val sweepAngle = 360f * share.amount / total
            drawArc(
                color = Color(share.color),
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = true
            )
            startAngle += sweepAngle
        }
    }
}

@Composable
private fun LegendRow(share: CategoryShare, total: Long) {
    val percent = share.amount * 100 / total

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(16.dp)
                .background(Color(share.color), CircleShape)
        )
        Text(text = share.categoryName, modifier = Modifier.weight(1f))
        Text(text = "$percent%", style = MaterialTheme.typography.bodySmall)
        Text(text = formatMoney(share.amount))
    }
}