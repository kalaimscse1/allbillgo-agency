package com.resb.agencyonline.presentation.ui.screens.sales

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import com.resb.agencyonline.data.models.SalesDetailsResponse
import com.resb.agencyonline.data.models.SalesMasterResponse
import com.resb.agencyonline.presentation.ui.components.DataColumn
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.viewmodel.SalesViewModel
import com.resb.agencyonline.presentation.viewmodel.isWithinSalesDateRange

private const val SALES_PAGE_SIZE = 20

@Composable
fun SalesScreen(viewModel: SalesViewModel = org.koin.compose.koinInject()) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = if (selectedTab == 0) "Sales Counter" else "Sales History",
                actions = {
                    IconButton(
                        onClick = {
                            if (selectedTab == 0) {
                                viewModel.loadSalesEntry(force = true)
                            } else {
                                viewModel.loadSales()
                            }
                        },
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh sales")
                    }
                },
            )
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Counter") },
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Sales History") },
                )
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                if (selectedTab == 0) {
                    SalesEntryScreen(viewModel)
                } else {
                    SalesHistoryContent(viewModel)
                }
            }
        }
    }
}

@Composable
private fun SalesHistoryContent(viewModel: SalesViewModel) {
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val fromDate by viewModel.fromDate.collectAsStateWithLifecycle()
    val toDate by viewModel.toDate.collectAsStateWithLifecycle()
    val selectedSale by viewModel.selectedSale.collectAsStateWithLifecycle()
    val detailsState by viewModel.detailsState.collectAsStateWithLifecycle()
    var page by remember { mutableIntStateOf(0) }
    var showDatePicker by remember { mutableStateOf(false) }
    var pickingFromDate by remember { mutableStateOf(true) }

    val sales = (historyState as? SalesViewModel.HistoryState.Success)?.sales.orEmpty()
    val validDateRange = fromDate <= toDate
    val filteredSales = remember(sales, query, fromDate, toDate) {
        val normalizedQuery = query.trim()
        sales.filter { sale ->
            validDateRange && isWithinSalesDateRange(sale.sales_date, fromDate, toDate) &&
                (
                    normalizedQuery.isEmpty() ||
                        listOf(
                            sale.sales_master_id,
                            sale.sales_date,
                            sale.ledger.ledger_name,
                            sale.transaction.transactionName.orEmpty(),
                        ).any { it.contains(normalizedQuery, ignoreCase = true) }
                    )
        }
    }

    LaunchedEffect(query, fromDate, toDate) {
        page = 0
    }
    val totalPages = ((filteredSales.size + SALES_PAGE_SIZE - 1) / SALES_PAGE_SIZE).coerceAtLeast(1)
    val currentPage = page.coerceIn(0, totalPages - 1)
    val pageItems = filteredSales
        .drop(currentPage * SALES_PAGE_SIZE)
        .take(SALES_PAGE_SIZE)

    val columns = remember {
        listOf(
            DataColumn<SalesMasterResponse>("Bill No", { Text(it.sales_master_id) }, width = 140.dp),
            DataColumn<SalesMasterResponse>("Date", { Text(it.sales_date) }, width = 130.dp),
            DataColumn<SalesMasterResponse>("Customer", { Text(it.ledger.ledger_name) }, width = 200.dp),
            DataColumn<SalesMasterResponse>(
                "Transaction",
                { Text(it.transaction.transactionName.orEmpty()) },
                width = 180.dp,
            ),
            DataColumn<SalesMasterResponse>("Qty", { Text(it.total_qty.toString()) }, width = 90.dp),
            DataColumn<SalesMasterResponse>("Amount", { Text(it.total_amount.toString()) }, width = 130.dp),
            DataColumn<SalesMasterResponse>("Tax", { Text(it.total_tax.toString()) }, width = 110.dp),
            DataColumn<SalesMasterResponse>("Net", { Text(it.net_amount.toString()) }, width = 130.dp),
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        pickingFromDate = true
                        showDatePicker = true
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("From: $fromDate")
                }
                OutlinedButton(
                    onClick = {
                        pickingFromDate = false
                        showDatePicker = true
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("To: $toDate")
                }
            }
            if (!validDateRange) {
                Text(
                    "Start date must not be after end date",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::updateSearchQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                singleLine = true,
                label = { Text("Search bill, customer, date, or transaction") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            )

            when (val state = historyState) {
                SalesViewModel.HistoryState.Loading -> CircularProgressIndicator(
                    Modifier.padding(24.dp),
                )
                is SalesViewModel.HistoryState.Error -> Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = viewModel::loadSales) { Text("Retry") }
                }
                is SalesViewModel.HistoryState.Success -> PaginatedDataTable(
                    columns = columns,
                    data = pageItems,
                    currentPage = currentPage,
                    totalPages = totalPages,
                    hasMore = currentPage < totalPages - 1,
                    onPageChange = { page = it.coerceIn(0, totalPages - 1) },
                    onRowClick = viewModel::selectSale,
                    emptyMessage = if (query.isBlank()) "No sales found" else "No matching sales",
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    if (showDatePicker) {
        SalesDatePickerDialog(
            initialDate = if (pickingFromDate) fromDate else toDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { date ->
                if (pickingFromDate) {
                    viewModel.updateDateRange(from = date)
                } else {
                    viewModel.updateDateRange(to = date)
                }
                showDatePicker = false
            },
        )
    }

    selectedSale?.let { sale ->
        SaleDetailsDialog(
            sale = sale,
            state = detailsState,
            onDismiss = viewModel::closeSaleDetails,
            onRetry = viewModel::retrySelectedSaleDetails,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SalesDatePickerDialog(
    initialDate: String,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit,
) {
    val date = runCatching { LocalDate.parse(initialDate) }.getOrNull()
    val initialMillis = date?.toEpochDays()?.toLong()?.times(86_400_000L)
    val state = androidx.compose.material3.rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onDateSelected(
                            Instant.fromEpochMilliseconds(millis)
                                .toLocalDateTime(TimeZone.UTC)
                                .date
                                .toString(),
                        )
                    }
                },
            ) {
                Text("Apply")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    ) {
        DatePicker(state = state)
    }
}

@Composable
private fun SaleDetailsDialog(
    sale: SalesMasterResponse,
    state: SalesViewModel.DetailsState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bill ${sale.sales_master_id}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${sale.ledger.ledger_name} · ${sale.sales_date}")
                Text("Net total: ${sale.net_amount}")
                when (state) {
                    SalesViewModel.DetailsState.Idle,
                    SalesViewModel.DetailsState.Loading -> CircularProgressIndicator()
                    is SalesViewModel.DetailsState.Error -> Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = onRetry) { Text("Retry") }
                    }
                    is SalesViewModel.DetailsState.Success -> SaleDetailRows(state.details)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun SaleDetailRows(details: List<SalesDetailsResponse>) {
    if (details.isEmpty()) {
        Text("No line items found for this bill")
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(details, key = { it.sales_details_id }) { detail ->
                SaleDetailRow(detail)
            }
        }
    }
}

@Composable
private fun SaleDetailRow(detail: SalesDetailsResponse) {
    Column {
        Text(detail.menu_item.menu_item_name, style = MaterialTheme.typography.titleSmall)
        Text(
            "${detail.qty} ${detail.unit.unit_name} × ${detail.rate} · " +
                "Discount ${detail.discount} · Tax ${detail.tax_amount} · Total ${detail.total}",
            style = MaterialTheme.typography.bodySmall,
        )
        if (detail.batch_id.isNotBlank()) {
            Text("Batch ${detail.batch_id}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
