package com.resb.agencyonline.presentation.ui.screens.reports
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

    val isCompact = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp() < 600.dp
    val availableReports = listOf(
        ReportViewModel.ReportType.SALES,
        ReportViewModel.ReportType.STOCK,
        ReportViewModel.ReportType.OUTSTANDING,
    )

    Surface(Modifier.fillMaxSize(), color = Color(0xFFF3F7FE)) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Reports",
                subtitle = "Business insights and summaries",
                actions = {
                    IconButton(onClick = {
                        when (selectedType) {
                            ReportViewModel.ReportType.SALES -> viewModel.loadSalesReport()
                            ReportViewModel.ReportType.STOCK -> viewModel.loadStockReport()
                            ReportViewModel.ReportType.OUTSTANDING -> viewModel.loadOutstandingReport()
                            else -> Unit
                        }
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
            )
            Column(
                Modifier.fillMaxSize().padding(if (isCompact) 12.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    availableReports.forEach { report ->
                        ReportSelectorCard(
                            report = report,
                            selected = selectedType == report,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedType = report },
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Report filters", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        if (selectedType == ReportViewModel.ReportType.SALES) {
                            if (isCompact) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(fromDate, { fromDate = it }, label = { Text("From date") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    OutlinedTextField(toDate, { toDate = it }, label = { Text("To date") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                }
                            } else {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(fromDate, { fromDate = it }, label = { Text("From date") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(toDate, { toDate = it }, label = { Text("To date") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                            }
                        }
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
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
                            },
                        ) { Text("Generate ${selectedType.title}") }
                    }
                }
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
private fun ReportSelectorCard(
    report: ReportViewModel.ReportType,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val accent = when (report) {
        ReportViewModel.ReportType.SALES -> Color(0xFFE41E26)
        ReportViewModel.ReportType.STOCK -> Color(0xFF0753B1)
        ReportViewModel.ReportType.OUTSTANDING -> Color(0xFF0783C9)
        else -> MaterialTheme.colorScheme.primary
    }
    val icon = when (report) {
        ReportViewModel.ReportType.SALES -> Icons.Default.Analytics
        ReportViewModel.ReportType.STOCK -> Icons.Default.Inventory
        ReportViewModel.ReportType.OUTSTANDING -> Icons.Default.AccountBalanceWallet
        else -> Icons.Default.Analytics
    }

    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFFEAF2FF) else Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 3.dp else 1.dp),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier.size(42.dp).background(accent.copy(alpha = 0.12f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Text(
                report.title,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                style = MaterialTheme.typography.labelLarge,
            )
        }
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
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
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
