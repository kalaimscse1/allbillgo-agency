package com.resb.agencyonline.presentation.ui.screens.inventory
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.resb.agencyonline.data.models.InvTransactionDetailsRequest
import com.resb.agencyonline.data.models.InvTransactionResponse
import com.resb.agencyonline.presentation.ui.components.DataColumn
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.viewmodel.TransactionViewModel

@Composable
fun TransactionsScreen(viewModel: TransactionViewModel = org.koin.compose.koinInject()) {
    val listState by viewModel.listState.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val detailState by viewModel.detailState.collectAsState()
    val transactionTypes by viewModel.transactionTypes.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var showDetails by remember { mutableStateOf(false) }
    var showLineForm by remember { mutableStateOf(false) }
    var typeMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadTransactions() }
    LaunchedEffect(formState) {
        if (formState is TransactionViewModel.FormState.Success) showForm = false
    }

    val columns = remember {
        listOf(
            DataColumn<InvTransactionResponse>("Transaction", { Text(it.transactionName ?: "") }, width = 190.dp),
            DataColumn<InvTransactionResponse>("Code", { Text(it.transactionCode) }, width = 130.dp),
            DataColumn<InvTransactionResponse>("Type", { Text(it.transactionType) }, width = 120.dp),
            DataColumn<InvTransactionResponse>("Date", { Text(it.transactionDate) }, width = 120.dp),
            DataColumn<InvTransactionResponse>("Branch", { Text(it.branchName.orEmpty()) }, width = 150.dp),
            DataColumn<InvTransactionResponse>("Amount", { Text(it.netAmount.toString()) }, width = 120.dp),
            DataColumn<InvTransactionResponse>("Status", { Text(if (it.status == true) "Active" else "Inactive") }, width = 110.dp),
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Transactions",
                actions = {
                    IconButton(onClick = {
                        editingId = null
                        viewModel.clearForm()
                        showForm = true
                    }) { Icon(Icons.Default.Add, contentDescription = "Create transaction") }
                },
            )
            when (val state = listState) {
                TransactionViewModel.ListState.Loading -> CircularProgressIndicator(Modifier.padding(24.dp))
                is TransactionViewModel.ListState.Error -> Text(state.message, Modifier.padding(24.dp), color = MaterialTheme.colorScheme.error)
                is TransactionViewModel.ListState.Success -> PaginatedDataTable(
                    columns = columns,
                    data = state.transactions,
                    currentPage = state.currentPage,
                    totalPages = state.currentPage + if (state.hasMore) 2 else 1,
                    hasMore = state.hasMore,
                    onPageChange = { page ->
                        if (page > state.currentPage) viewModel.loadMoreTransactions()
                        else viewModel.loadTransactions()
                    },
                    rowActions = { transaction ->
                        listOf(
                            RowAction("Details", Icons.Default.Visibility, {
                                transaction.id.toLongOrNull()?.let { viewModel.loadTransaction(it); showDetails = true }
                            }),
                            RowAction("Edit", Icons.Default.Edit, {
                                editingId = transaction.id.toLongOrNull()
                                viewModel.populateFromTransaction(transaction)
                                showForm = true
                            }),
                            RowAction("Delete", Icons.Default.Delete, {
                                transaction.id.toLongOrNull()?.let { id -> viewModel.deleteTransaction(id) { viewModel.loadTransactions() } }
                            }, isDestructive = true),
                        )
                    },
                    emptyMessage = "No transactions found",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        }
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false; viewModel.clearForm() },
            title = { Text(if (editingId == null) "New transaction" else "Edit transaction") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(viewModel.transactionName, { viewModel.transactionName = it }, label = { Text("Name") })
                    OutlinedTextField(viewModel.transactionCode, { viewModel.transactionCode = it }, label = { Text("Code") })
                    androidx.compose.foundation.layout.Box {
                        TextButton(onClick = { typeMenu = true }) { Text("Type: ${viewModel.transactionType}") }
                        DropdownMenu(typeMenu, { typeMenu = false }) {
                            transactionTypes.forEach { type ->
                                DropdownMenuItem(text = { Text(type) }, onClick = { viewModel.transactionType = type; typeMenu = false })
                            }
                        }
                    }
                    OutlinedTextField(
                        viewModel.branchId?.toString().orEmpty(),
                        { viewModel.branchId = it.toLongOrNull() },
                        label = { Text("Branch ID") },
                    )
                    OutlinedTextField(viewModel.transactionDate, { viewModel.transactionDate = it }, label = { Text("Date (YYYY-MM-DD)") })
                    OutlinedTextField(viewModel.narration, { viewModel.narration = it }, label = { Text("Narration") })
                    FormFeedback(formState)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val id = editingId
                    if (id == null) viewModel.createTransaction() else viewModel.updateTransaction(id)
                }) { Text(if (editingId == null) "Create" else "Save") }
            },
            dismissButton = { TextButton(onClick = { showForm = false; viewModel.clearForm() }) { Text("Cancel") } },
        )
    }

    if (showDetails) {
        when (val state = detailState) {
            is TransactionViewModel.DetailState.Loading -> AlertDialog(
                onDismissRequest = { showDetails = false },
                title = { Text("Transaction details") },
                text = { CircularProgressIndicator() },
                confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Close") } },
            )
            is TransactionViewModel.DetailState.Error -> AlertDialog(
                onDismissRequest = { showDetails = false },
                title = { Text("Unable to load transaction") },
                text = { Text(state.message) },
                confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Close") } },
            )
            is TransactionViewModel.DetailState.Success -> AlertDialog(
                onDismissRequest = { showDetails = false },
                title = { Text("${state.transaction.transactionName} - items") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (state.details.isEmpty()) Text("No line items")
                        state.details.forEach { item ->
                            Text("${item.productName ?: "Product #${item.productId}"} · ${item.quantity} × ${item.rate} = ${item.amount}")
                        }
                    }
                },
                confirmButton = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { showLineForm = true }) { Text("Add item") }
                        TextButton(onClick = { showDetails = false }) { Text("Close") }
                    }
                },
            )
        }
    }
    if (showLineForm) {
        val transaction = (detailState as? TransactionViewModel.DetailState.Success)?.transaction
        if (transaction != null) {
            val transactionId = transaction.id.toLongOrNull()
            if (transactionId != null) {
            TransactionLineDialog(
                transactionId = transactionId,
                onDismiss = { showLineForm = false },
                onSave = viewModel::addDetail,
            )
            }
        }
    }
}

@Composable
private fun FormFeedback(state: TransactionViewModel.FormState) {
    when (state) {
        is TransactionViewModel.FormState.Invalid -> Text(state.errors.values.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error)
        is TransactionViewModel.FormState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
        else -> Unit
    }
}

@Composable
private fun TransactionLineDialog(
    transactionId: Long,
    onDismiss: () -> Unit,
    onSave: (InvTransactionDetailsRequest) -> Unit,
) {
    var productId by remember { mutableStateOf("") }
    var productName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var rate by remember { mutableStateOf("0") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add transaction item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(productId, { productId = it }, label = { Text("Product ID") })
                OutlinedTextField(productName, { productName = it }, label = { Text("Product name") })
                OutlinedTextField(quantity, { quantity = it }, label = { Text("Quantity") })
                OutlinedTextField(rate, { rate = it }, label = { Text("Rate") })
            }
        },
        confirmButton = {
            Button(
                enabled = productId.toLongOrNull() != null && (quantity.toDoubleOrNull() ?: 0.0) > 0,
                onClick = {
                    val qty = quantity.toDoubleOrNull() ?: 0.0
                    val unitRate = rate.toDoubleOrNull() ?: 0.0
                    onSave(
                        InvTransactionDetailsRequest(
                            id = 0,
                            transactionId = transactionId.toString(),
                            transactionDate = "",
                            member = "",
                            memberId = "",
                            billNo = "",
                            name = productName.ifBlank { null },
                            percentage = unitRate,
                            amount = (qty * unitRate).toString(),
                            dataType = "",
                            locked = "",
                            tableName = "",
                            accounts = "",
                            col_name = "",
                            isActive = true,
                        ),
                    )
                    onDismiss()
                },
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
