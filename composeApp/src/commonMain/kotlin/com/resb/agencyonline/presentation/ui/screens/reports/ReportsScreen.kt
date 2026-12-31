package com.resb.agencyonline.presentation.ui.screens.reports
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.data.models.OutstandingReportItem
import com.resb.agencyonline.data.models.StockReportItem
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.viewmodel.ReportViewModel

@Composable
fun ReportsScreen(viewModel: ReportViewModel = org.koin.compose.koinInject()) {
    val salesState by viewModel.salesReportState.collectAsStateWithLifecycle()
    val stockState by viewModel.stockReportState.collectAsStateWithLifecycle()
    val outstandingState by viewModel.outstandingReportState.collectAsStateWithLifecycle()
    var selectedType by remember { mutableStateOf(ReportViewModel.ReportType.SALES) }
    var fromDate by remember { mutableStateOf(viewModel.salesFromDate) }
    var toDate by remember { mutableStateOf(viewModel.salesToDate) }
    var csvPreview by remember { mutableStateOf<String?>(null) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Reports",
                actions = {
                    androidx.compose.material3.IconButton(onClick = {
                        when (selectedType) {
                            ReportViewModel.ReportType.SALES -> viewModel.loadSalesReport()
                            ReportViewModel.ReportType.STOCK -> viewModel.loadStockReport()
                            ReportViewModel.ReportType.OUTSTANDING -> viewModel.loadOutstandingReport()
                            else -> Unit
                        }
                    }) {
                        androidx.compose.material3.Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
            )
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportViewModel.ReportType.values().filter {
                        it == ReportViewModel.ReportType.SALES ||
                            it == ReportViewModel.ReportType.STOCK ||
                            it == ReportViewModel.ReportType.OUTSTANDING
                    }.forEach { report ->
                        TextButton(onClick = { selectedType = report }) {
                            Text(report.title, color = if (selectedType == report) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
                if (selectedType == ReportViewModel.ReportType.SALES) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(fromDate, { fromDate = it }, label = { Text("From (YYYY-MM-DD)") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(toDate, { toDate = it }, label = { Text("To (YYYY-MM-DD)") }, modifier = Modifier.weight(1f))
                    }
                }
                Button(onClick = {
                    when (selectedType) {
                        ReportViewModel.ReportType.SALES -> {
                            viewModel.salesFromDate = fromDate
                            viewModel.salesToDate = toDate
                            viewModel.loadSalesReport()
                        }
                        ReportViewModel.ReportType.STOCK -> viewModel.loadStockReport()
                        ReportViewModel.ReportType.OUTSTANDING -> viewModel.loadOutstandingReport()
                        else -> Unit
                    }
                }) { Text("Generate ${selectedType.title}") }
                when (selectedType) {
                    ReportViewModel.ReportType.SALES -> ReportResult(
                        state = salesState,
                        rows = (salesState as? ReportViewModel.ReportState.Success)?.data?.map { it.toDisplay() }.orEmpty(),
                        onExport = {
                            val data = (salesState as? ReportViewModel.ReportState.Success)?.data
                            if (data != null) csvPreview = viewModel.exportToCsv(selectedType, data)
                        },
                    )
                    ReportViewModel.ReportType.STOCK -> ReportResult(
                        state = stockState,
                        rows = (stockState as? ReportViewModel.ReportState.Success)?.data?.map { it.toDisplay() }.orEmpty(),
                        onExport = {
                            val data = (stockState as? ReportViewModel.ReportState.Success)?.data
                            if (data != null) csvPreview = viewModel.exportToCsv(selectedType, data)
                        },
                    )
                    ReportViewModel.ReportType.OUTSTANDING -> ReportResult(
                        state = outstandingState,
                        rows = (outstandingState as? ReportViewModel.ReportState.Success)?.data?.map { it.toDisplay() }.orEmpty(),
                        onExport = {
                            val data = (outstandingState as? ReportViewModel.ReportState.Success)?.data
                            if (data != null) csvPreview = viewModel.exportToCsv(selectedType, data)
                        },
                    )
                    else -> Text("This report is not available through the configured API.")
                }
            }
        }
    }

    csvPreview?.let { csv ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { csvPreview = null },
            title = { Text("CSV export preview") },
            text = { Text(csv) },
            confirmButton = { TextButton(onClick = { csvPreview = null }) { Text("Close") } },
        )
    }
}

@Composable
private fun <T> ReportResult(
    state: ReportViewModel.ReportState<T>,
    rows: List<String>,
    onExport: () -> Unit,
) {
    when (state) {
        is ReportViewModel.ReportState.Loading -> Text(state.message)
        is ReportViewModel.ReportState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
        is ReportViewModel.ReportState.Success -> {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${rows.size} rows", style = MaterialTheme.typography.titleMedium)
                Button(onClick = onExport) { Text("Export CSV") }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(rows) { row ->
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        Text(row, Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}

private fun SalesDetailsReportResponse.toDisplay(): String =
    "$menu_item_name | Qty: $qty | Amount: $amount | Total: $total"

private fun StockReportItem.toDisplay(): String =
    "$productName | Stock: $currentStock | Valuation: $valuation"

private fun OutstandingReportItem.toDisplay(): String =
    "$partyName | $partyType | Outstanding: $outstandingAmount"
