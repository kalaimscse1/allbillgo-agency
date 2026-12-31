package com.resb.agencyonline.presentation.ui.screens.admin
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
import androidx.compose.material3.Switch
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.data.models.VoucherResponse
import com.resb.agencyonline.presentation.ui.components.DataColumn
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.viewmodel.VoucherViewModel

@Composable
fun VoucherManagementScreen(viewModel: VoucherViewModel = org.koin.compose.koinInject()) {
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val counters by viewModel.counters.collectAsStateWithLifecycle()
    val types by viewModel.voucherTypes.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var typeMenu by remember { mutableStateOf(false) }
    var counterMenu by remember { mutableStateOf(false) }
    var editingId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(Unit) { viewModel.loadVouchers() }
    LaunchedEffect(formState) {
        if (formState is VoucherViewModel.FormState.Success) showDialog = false
    }

    val columns = remember {
        listOf(
            DataColumn<VoucherResponse>("Voucher", { Text(it.voucherName) }, width = 190.dp),
            DataColumn<VoucherResponse>("Code", { Text(it.voucherCode.orEmpty()) }, width = 120.dp),
            DataColumn<VoucherResponse>("Type", { Text(it.voucherType) }, width = 120.dp),
            DataColumn<VoucherResponse>("Counter", { Text(it.counterName.orEmpty()) }, width = 150.dp),
            DataColumn<VoucherResponse>("Prefix", { Text(it.prefix.orEmpty()) }, width = 110.dp),
            DataColumn<VoucherResponse>("Next number", { Text(it.currentNumber.toString()) }, width = 120.dp),
            DataColumn<VoucherResponse>("Status", { Text(if (it.isActive) "Active" else "Inactive") }, width = 100.dp),
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Voucher Management",
                actions = {
                    IconButton(onClick = {
                        editingId = null
                        viewModel.clearForm()
                        showDialog = true
                    }) { Icon(Icons.Default.Add, contentDescription = "Add voucher") }
                },
            )
            when (val state = listState) {
                is VoucherViewModel.ListState.Loading -> CircularProgressIndicator(Modifier.padding(24.dp))
                is VoucherViewModel.ListState.Error -> Text(state.message, Modifier.padding(24.dp), color = MaterialTheme.colorScheme.error)
                is VoucherViewModel.ListState.Success -> PaginatedDataTable(
                    columns = columns,
                    data = state.vouchers,
                    currentPage = state.currentPage,
                    totalPages = state.currentPage + if (state.hasMore) 2 else 1,
                    hasMore = state.hasMore,
                    onPageChange = { page ->
                        if (page > state.currentPage) viewModel.loadMoreVouchers()
                        else viewModel.loadVouchers()
                    },
                    rowActions = { voucher ->
                        listOf(
                            RowAction("Edit", Icons.Default.Edit, {
                                editingId = voucher.id.toLongOrNull()
                                viewModel.populateFromVoucher(voucher)
                                showDialog = true
                            }),
                            RowAction("Delete", Icons.Default.Delete, {
                                voucher.id.toLongOrNull()?.let { id -> viewModel.deleteVoucher(id) { viewModel.loadVouchers() } }
                            }, isDestructive = true),
                        )
                    },
                    emptyMessage = "No voucher types found",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false; viewModel.clearForm() },
            title = { Text(if (editingId == null) "New voucher type" else "Edit voucher type") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(viewModel.voucherName, { viewModel.voucherName = it }, label = { Text("Voucher name") })
                    OutlinedTextField(viewModel.voucherCode, { viewModel.voucherCode = it }, label = { Text("Voucher code") })
                    androidx.compose.foundation.layout.Box {
                        TextButton(onClick = { typeMenu = true }) { Text("Type: ${viewModel.voucherType}") }
                        DropdownMenu(typeMenu, { typeMenu = false }) {
                            types.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = { viewModel.voucherType = type; typeMenu = false },
                                )
                            }
                        }
                    }
                    androidx.compose.foundation.layout.Box {
                        TextButton(onClick = { counterMenu = true }) {
                            Text("Counter: ${counters.firstOrNull { it.id == viewModel.counterId }?.counterName ?: "Select counter"}")
                        }
                        DropdownMenu(counterMenu, { counterMenu = false }) {
                            counters.forEach { counter ->
                                DropdownMenuItem(
                                    text = { Text(counter.counterName) },
                                    onClick = { counter.id?.let { viewModel.counterId = it }; counterMenu = false },
                                )
                            }
                        }
                    }
                    OutlinedTextField(viewModel.prefix, { viewModel.prefix = it }, label = { Text("Prefix") })
                    OutlinedTextField(
                        viewModel.startNumber.toString(),
                        { viewModel.startNumber = it.toIntOrNull() ?: 1 },
                        label = { Text("Starting number") },
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Active")
                        Switch(viewModel.isActive, { viewModel.isActive = it })
                    }
                    when (val state = formState) {
                        is VoucherViewModel.FormState.Invalid -> Text(state.errors.values.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error)
                        is VoucherViewModel.FormState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
                        else -> Unit
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val id = editingId
                    if (id == null) viewModel.createVoucher() else viewModel.updateVoucher(id)
                }) { Text(if (editingId == null) "Create" else "Update") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false; viewModel.clearForm() }) { Text("Cancel") } },
        )
    }
}
