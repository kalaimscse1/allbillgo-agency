package com.resb.agencyonline.presentation.ui.screens.accounting
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.data.models.TblLedgerDetailsIdResponse
import com.resb.agencyonline.presentation.ui.components.DataColumn
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.viewmodel.LedgerViewModel
import com.resb.agencyonline.presentation.viewmodel.LedgerMasterViewModel
import com.resb.agencyonline.presentation.ui.screens.admin.LedgerMasterList

@Composable
fun LedgerScreen(
    viewModel: LedgerViewModel = org.koin.compose.koinInject(),
    masterViewModel: LedgerMasterViewModel = org.koin.compose.koinInject(),
) {
    var selectedTab by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Ledger Masters") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Ledger Entries") })
        }
        if (selectedTab == 0) {
            LedgerMasterList(viewModel = masterViewModel, modifier = Modifier.weight(1f))
        } else {
            LedgerEntriesScreen(viewModel = viewModel, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun LedgerEntriesScreen(
    viewModel: LedgerViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    val ledgers by viewModel.ledgers.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showForm by remember { mutableStateOf(false) }
    var selectedEntry by remember { mutableStateOf<TblLedgerDetailsIdResponse?>(null) }

    LaunchedEffect(formState) {
        when (val current = formState) {
            is LedgerViewModel.FormState.Success -> showForm = false
            is LedgerViewModel.FormState.Error -> snackbar.showSnackbar(current.message)
            else -> Unit
        }
    }

    val success = state as? LedgerViewModel.ListState.Success
    val columns = remember {
        listOf(
            DataColumn<TblLedgerDetailsIdResponse>("Date", { Text(it.transactionDate) }, width = 130.dp),
            DataColumn<TblLedgerDetailsIdResponse>("Ledger", { Text(it.ledgerName.orEmpty()) }, width = 180.dp),
            DataColumn<TblLedgerDetailsIdResponse>("Type", { Text(it.transactionType) }, width = 130.dp),
            DataColumn<TblLedgerDetailsIdResponse>("Debit", { Text(it.debitAmount.toString()) }, width = 120.dp),
            DataColumn<TblLedgerDetailsIdResponse>("Credit", { Text(it.creditAmount.toString()) }, width = 120.dp),
            DataColumn<TblLedgerDetailsIdResponse>("Balance", { Text(it.balance.toString()) }, width = 120.dp),
            DataColumn<TblLedgerDetailsIdResponse>("Narration", { Text(it.narration.orEmpty()) }, width = 200.dp),
        )
    }

    Surface(modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Ledger",
                actions = {
                    IconButton(onClick = {
                        viewModel.clearForm()
                        showForm = true
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add ledger entry")
                    }
                },
            )
            when (state) {
                is LedgerViewModel.ListState.Loading ->
                    androidx.compose.material3.CircularProgressIndicator(Modifier.padding(24.dp))
                is LedgerViewModel.ListState.Error ->
                    Text((state as LedgerViewModel.ListState.Error).message, Modifier.padding(24.dp), color = MaterialTheme.colorScheme.error)
                is LedgerViewModel.ListState.Success -> PaginatedDataTable(
                    columns = columns,
                    data = success?.entries.orEmpty(),
                    currentPage = success?.currentPage ?: 0,
                    totalPages = (success?.currentPage ?: 0) + if (success?.hasMore == true) 2 else 1,
                    hasMore = success?.hasMore ?: false,
                    onPageChange = { viewModel.loadMoreEntries() },
                    onRowClick = { selectedEntry = it },
                    rowActions = { entry ->
                        listOf(RowAction("View", Icons.Default.Visibility, { selectedEntry = entry }))
                    },
                    emptyMessage = "No ledger entries found",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            SnackbarHost(snackbar)
        }
    }

    if (showForm) {
        var ledgerMenu by remember { mutableStateOf(false) }
        var transactionId by remember { mutableStateOf(viewModel.transactionId.toString()) }
        var debit by remember { mutableStateOf(viewModel.debitAmount.toString()) }
        var credit by remember { mutableStateOf(viewModel.creditAmount.toString()) }
        var narration by remember { mutableStateOf(viewModel.narration) }
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text("Add ledger entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.foundation.layout.Box {
                        TextButton(onClick = { ledgerMenu = true }) {
                            Text(ledgers.firstOrNull { it.id == viewModel.ledgerId }?.customerName ?: "Select customer ledger")
                        }
                        DropdownMenu(ledgerMenu, { ledgerMenu = false }) {
                            ledgers.forEach { ledger ->
                                DropdownMenuItem(
                                    text = { Text(ledger.customerName) },
                                    onClick = {
                                        ledger.id?.let { viewModel.ledgerId = it }
                                        ledgerMenu = false
                                    },
                                )
                            }
                        }
                    }
                    OutlinedTextField(transactionId, { transactionId = it }, label = { Text("Transaction ID") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(debit, { debit = it }, label = { Text("Debit amount") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(credit, { credit = it }, label = { Text("Credit amount") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(narration, { narration = it }, label = { Text("Narration") }, modifier = Modifier.fillMaxWidth())
                    when (val current = formState) {
                        is LedgerViewModel.FormState.Error -> Text(current.message, color = MaterialTheme.colorScheme.error)
                        is LedgerViewModel.FormState.Invalid -> Text(current.errors.values.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error)
                        else -> Unit
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.transactionId = transactionId.toLongOrNull() ?: 0L
                    viewModel.debitAmount = debit.toDoubleOrNull() ?: 0.0
                    viewModel.creditAmount = credit.toDoubleOrNull() ?: 0.0
                    viewModel.narration = narration
                    viewModel.addLedgerEntry()
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showForm = false }) { Text("Cancel") } },
        )
    }
    selectedEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { selectedEntry = null },
            title = { Text(entry.ledgerName.orEmpty()) },
            text = { Text("${entry.transactionType} ${entry.transactionDate}\nDebit: ${entry.debitAmount}\nCredit: ${entry.creditAmount}\nBalance: ${entry.balance}") },
            confirmButton = { TextButton(onClick = { selectedEntry = null }) { Text("Close") } },
        )
    }
}
