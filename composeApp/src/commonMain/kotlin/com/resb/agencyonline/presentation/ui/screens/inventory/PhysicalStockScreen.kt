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
import com.resb.agencyonline.data.models.InvPhysicalStockProductRequest
import com.resb.agencyonline.data.models.InvPhysicalStockResponse
import com.resb.agencyonline.presentation.ui.components.DataColumn
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.viewmodel.PhysicalStockViewModel

@Composable
fun PhysicalStockScreen(viewModel: PhysicalStockViewModel = org.koin.compose.koinInject()) {
    val listState by viewModel.listState.collectAsState()
    val detailState by viewModel.detailState.collectAsState()
    val formState by viewModel.formState.collectAsState()
    var showForm by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }
    var showProductForm by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) { viewModel.loadPhysicalStocks() }
    LaunchedEffect(formState) {
        if (formState is PhysicalStockViewModel.FormState.Success) showForm = false
    }

    val columns = remember {
        listOf(
            DataColumn<InvPhysicalStockResponse>("Date", { Text(it.physicalStockDate) }, width = 130.dp),
            DataColumn<InvPhysicalStockResponse>("Branch", { Text(it.branchName.orEmpty()) }, width = 180.dp),
            DataColumn<InvPhysicalStockResponse>("Godown", { Text(it.godownName.orEmpty()) }, width = 180.dp),
            DataColumn<InvPhysicalStockResponse>("Narration", { Text(it.narration.orEmpty()) }, width = 220.dp),
            DataColumn<InvPhysicalStockResponse>("Status", { Text(it.status) }, width = 120.dp),
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Physical Stock",
                actions = {
                    IconButton(onClick = {
                        editingId = null
                        viewModel.clearForm()
                        showForm = true
                    }) { Icon(Icons.Default.Add, contentDescription = "Create physical stock count") }
                },
            )
            when (val state = listState) {
                is PhysicalStockViewModel.ListState.Loading -> CircularProgressIndicator(Modifier.padding(24.dp))
                is PhysicalStockViewModel.ListState.Error -> Text(state.message, Modifier.padding(24.dp), color = MaterialTheme.colorScheme.error)
                is PhysicalStockViewModel.ListState.Success -> PaginatedDataTable(
                    columns = columns,
                    data = state.stocks,
                    currentPage = state.currentPage,
                    totalPages = state.currentPage + if (state.hasMore) 2 else 1,
                    hasMore = state.hasMore,
                    onPageChange = { page ->
                        if (page > state.currentPage) viewModel.loadMorePhysicalStocks()
                        else viewModel.loadPhysicalStocks()
                    },
                    rowActions = { stock ->
                        listOf(
                            RowAction("Details", Icons.Default.Visibility, {
                                stock.id?.let { viewModel.loadPhysicalStock(it); showDetails = true }
                            }),
                            RowAction("Edit", Icons.Default.Edit, {
                                editingId = stock.id
                                viewModel.populateFromStock(stock)
                                showForm = true
                            }),
                            RowAction("Delete", Icons.Default.Delete, {
                                stock.id?.let { id -> viewModel.deletePhysicalStock(id) { viewModel.loadPhysicalStocks() } }
                            }, isDestructive = true),
                        )
                    },
                    emptyMessage = "No physical stock counts found",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        }
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false; viewModel.clearForm() },
            title = { Text(if (editingId == null) "New physical stock count" else "Edit physical stock count") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(viewModel.physicalStockDate, { viewModel.physicalStockDate = it }, label = { Text("Date (YYYY-MM-DD)") })
                    OutlinedTextField(viewModel.branchId.takeIf { it > 0 }?.toString().orEmpty(), { viewModel.branchId = it.toLongOrNull() ?: 0 }, label = { Text("Branch ID") })
                    OutlinedTextField(viewModel.godownId?.toString().orEmpty(), { viewModel.godownId = it.toLongOrNull() }, label = { Text("Godown ID (optional)") })
                    OutlinedTextField(viewModel.narration, { viewModel.narration = it }, label = { Text("Narration") })
                    StockFormFeedback(formState)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val id = editingId
                    if (id == null) viewModel.createPhysicalStock() else viewModel.updatePhysicalStock(id)
                }) { Text(if (editingId == null) "Create" else "Save") }
            },
            dismissButton = { TextButton(onClick = { showForm = false; viewModel.clearForm() }) { Text("Cancel") } },
        )
    }

    if (showDetails) {
        when (val state = detailState) {
            is PhysicalStockViewModel.DetailState.Loading -> AlertDialog(
                onDismissRequest = { showDetails = false },
                title = { Text("Physical stock items") },
                text = { CircularProgressIndicator() },
                confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Close") } },
            )
            is PhysicalStockViewModel.DetailState.Error -> AlertDialog(
                onDismissRequest = { showDetails = false },
                title = { Text("Unable to load stock count") },
                text = { Text(state.message) },
                confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Close") } },
            )
            is PhysicalStockViewModel.DetailState.Success -> AlertDialog(
                onDismissRequest = { showDetails = false },
                title = { Text("Items - ${state.stock.physicalStockDate}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (state.products.isEmpty()) Text("No products counted")
                        state.products.forEach { product ->
                            Text("${product.productName ?: "Product #${product.productId}"} · system ${product.systemQty}, counted ${product.physicalQty}, difference ${product.differenceQty}")
                        }
                    }
                },
                confirmButton = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { showProductForm = true }) { Text("Add item") }
                        TextButton(onClick = { showDetails = false }) { Text("Close") }
                    }
                },
            )
        }
    }
    if (showProductForm) {
        val stock = (detailState as? PhysicalStockViewModel.DetailState.Success)?.stock
        if (stock?.id != null) {
            PhysicalStockProductDialog(
                stockId = stock.id,
                onDismiss = { showProductForm = false },
                onSave = { viewModel.addProduct(it) },
            )
        }
    }
}

@Composable
private fun StockFormFeedback(state: PhysicalStockViewModel.FormState) {
    when (state) {
        is PhysicalStockViewModel.FormState.Invalid -> Text(state.errors.values.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error)
        is PhysicalStockViewModel.FormState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
        else -> Unit
    }
}

@Composable
private fun PhysicalStockProductDialog(
    stockId: Long,
    onDismiss: () -> Unit,
    onSave: (InvPhysicalStockProductRequest) -> Unit,
) {
    var productId by remember { mutableStateOf("") }
    var productName by remember { mutableStateOf("") }
    var systemQty by remember { mutableStateOf("0") }
    var physicalQty by remember { mutableStateOf("0") }
    var rate by remember { mutableStateOf("0") }
    val parsedId = productId.toLongOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add counted product") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(productId, { productId = it }, label = { Text("Product ID") })
                OutlinedTextField(productName, { productName = it }, label = { Text("Product name") })
                OutlinedTextField(systemQty, { systemQty = it }, label = { Text("System quantity") })
                OutlinedTextField(physicalQty, { physicalQty = it }, label = { Text("Physical quantity") })
                OutlinedTextField(rate, { rate = it }, label = { Text("Rate") })
            }
        },
        confirmButton = {
            Button(
                enabled = parsedId != null && systemQty.toDoubleOrNull() != null && physicalQty.toDoubleOrNull() != null && rate.toDoubleOrNull() != null,
                onClick = {
                    val system = systemQty.toDouble()
                    val physical = physicalQty.toDouble()
                    val unitRate = rate.toDouble()
                    onSave(
                        InvPhysicalStockProductRequest(
                            physical_stock_product_id = 0,
                            product_id = parsedId!!.toString(),
                            ledger_id = "",
                            godown_id = stockId.toString(),
                            product_date = "",
                            member = "",
                            member_id = "",
                            row = "",
                            bill_no = "",
                            purpose = "",
                            bagin = system,
                            bagout = physical,
                            is_active = true,
                        ),
                    )
                    onDismiss()
                },
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
