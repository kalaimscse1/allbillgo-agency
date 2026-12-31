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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import com.resb.agencyonline.data.models.DayCloseResponse
import com.resb.agencyonline.presentation.ui.components.DataColumn
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.viewmodel.DayCloseViewModel

@Composable
fun DayCloseScreen(viewModel: DayCloseViewModel = org.koin.compose.koinInject()) {
    val state by viewModel.listState.collectAsStateWithLifecycle()
    val staff by viewModel.staffList.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedClose by remember { mutableStateOf<DayCloseResponse?>(null) }

    LaunchedEffect(formState) {
        when (val current = formState) {
            is DayCloseViewModel.FormState.Success -> showCreateDialog = false
            is DayCloseViewModel.FormState.Error -> snackbar.showSnackbar(current.message)
            else -> Unit
        }
    }

    val success = state as? DayCloseViewModel.ListState.Success
    val columns = remember {
        listOf(
            DataColumn<DayCloseResponse>("Date", { Text(it.closeDate) }, width = 130.dp),
            DataColumn<DayCloseResponse>("Staff", { Text(it.staffName.orEmpty()) }, width = 160.dp),
            DataColumn<DayCloseResponse>("Branch", { Text(it.branchName.orEmpty()) }, width = 150.dp),
            DataColumn<DayCloseResponse>("Sales", { Text(it.totalSales.toString()) }, width = 120.dp),
            DataColumn<DayCloseResponse>("Collections", { Text(it.totalCollections.toString()) }, width = 140.dp),
            DataColumn<DayCloseResponse>("Expenses", { Text(it.totalExpenses.toString()) }, width = 120.dp),
            DataColumn<DayCloseResponse>("Status", { Text(it.status) }, width = 100.dp),
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Day Close",
                actions = {
                    IconButton(onClick = {
                        viewModel.clearForm()
                        showCreateDialog = true
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Close day")
                    }
                },
            )
            when (state) {
                is DayCloseViewModel.ListState.Loading -> CircularProgressIndicator(Modifier.padding(24.dp))
                is DayCloseViewModel.ListState.Error -> Text(
                    (state as DayCloseViewModel.ListState.Error).message,
                    Modifier.padding(24.dp),
                    color = MaterialTheme.colorScheme.error,
                )
                is DayCloseViewModel.ListState.Success -> PaginatedDataTable(
                    columns = columns,
                    data = success?.dayCloses.orEmpty(),
                    currentPage = success?.currentPage ?: 0,
                    totalPages = (success?.currentPage ?: 0) + if (success?.hasMore == true) 2 else 1,
                    hasMore = success?.hasMore ?: false,
                    onPageChange = { viewModel.loadMoreDayCloses() },
                    onRowClick = { selectedClose = it },
                    rowActions = { row ->
                        listOf(RowAction("View", Icons.Default.Visibility, { selectedClose = row }))
                    },
                    isLoading = false,
                    emptyMessage = "No day-close records found",
                    modifier = Modifier.fillMaxSize(),
                )
            }
            SnackbarHost(snackbar)
        }
    }

    if (showCreateDialog) {
        var expanded by remember { mutableStateOf(false) }
        val selectedStaff = staff.firstOrNull { it.staff_id == viewModel.staffId }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Close day") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.foundation.layout.Box {
                        TextButton(onClick = { expanded = true }) {
                            Text(selectedStaff?.staff_name ?: "Select staff")
                        }
                        DropdownMenu(expanded, { expanded = false }) {
                            staff.forEach { person ->
                                DropdownMenuItem(
                                    text = { Text(person.staff_name) },
                                    onClick = {
                                        person.staff_id?.let { viewModel.staffId = it }
                                        expanded = false
                                    },
                                )
                            }
                        }
                    }
                    if (formState is DayCloseViewModel.FormState.Invalid) {
                        Text(
                            (formState as DayCloseViewModel.FormState.Invalid).errors.values.firstOrNull().orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = viewModel::createDayClose) { Text("Close day") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            },
        )
    }

    selectedClose?.let { close ->
        AlertDialog(
            onDismissRequest = { selectedClose = null },
            title = { Text("Day close ${close.closeDate}") },
            text = {
                Text(
                    "Staff: ${close.staffName.orEmpty()}\nSales: ${close.totalSales}\nCollections: ${close.totalCollections}\nExpenses: ${close.totalExpenses}\nCash in hand: ${close.cashInHand}",
                )
            },
            confirmButton = { TextButton(onClick = { selectedClose = null }) { Text("Close") } },
        )
    }
}
