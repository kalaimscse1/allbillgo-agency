package com.resb.agencyonline.presentation.ui.screens.accounting
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.data.models.AreaResponse
import com.resb.agencyonline.data.models.CustomerResponse
import com.resb.agencyonline.presentation.theme.rememberResponsiveSpacing
import com.resb.agencyonline.presentation.ui.components.DataColumn
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.viewmodel.CustomerViewModel
import kotlinx.coroutines.delay

@Composable
fun CustomersScreen(viewModel: CustomerViewModel = org.koin.compose.koinInject()) {
    val spacing = rememberResponsiveSpacing()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val areas by viewModel.areas.collectAsStateWithLifecycle()
    val groups by viewModel.customerGroups.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var search by remember { mutableStateOf(viewModel.searchQuery) }
    var showForm by remember { mutableStateOf(false) }
    var selectedCustomer by remember { mutableStateOf<CustomerRow?>(null) }

    LaunchedEffect(search) {
        delay(300)
        viewModel.searchQuery = search
        viewModel.loadCustomers()
    }
    LaunchedEffect(formState) {
        when (val currentFormState = formState) {
            is CustomerViewModel.FormState.Success -> showForm = false
            is CustomerViewModel.FormState.Error -> snackbarHostState.showSnackbar(currentFormState.message)
            else -> Unit
        }
    }

    val success = state as? CustomerViewModel.UiState.Success
    val rows = success?.data.orEmpty().map(CustomerResponse::toRow).filter { row ->
        when (filterState.statusFilter) {
            "Active" -> row.isActive
            "Inactive" -> !row.isActive
            else -> true
        }
    }
    val columns = remember {
        listOf(
            DataColumn<CustomerRow>(
                header = "Customer",
                cellContent = { row ->
                    Column {
                        Text(row.name, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
                        Text("ID ${row.id}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                sortable = true,
                width = 200.dp,
            ),
            DataColumn<CustomerRow>(
                header = "Contact",
                cellContent = { row ->
                    Column {
                        Text(row.phone)
                        if (row.email.isNotBlank()) Text(row.email, fontSize = 11.sp)
                    }
                },
                width = 190.dp,
            ),
            DataColumn<CustomerRow>("Area", { Text(it.area) }, width = 130.dp),
            DataColumn<CustomerRow>("Group", { Text(it.group) }, width = 130.dp),
            DataColumn<CustomerRow>(
                header = "Credit limit",
                cellContent = { Text(it.creditLimit.toString(), fontSize = 13.sp) },
                width = 120.dp,
            ),
            DataColumn<CustomerRow>(
                header = "Outstanding",
                cellContent = { Text(it.outstanding.toString(), fontSize = 13.sp) },
                width = 130.dp,
            ),
            DataColumn<CustomerRow>(
                header = "Status",
                cellContent = { row ->
                    val color = if (row.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    AssistChip(
                        onClick = {},
                        label = { Text(if (row.isActive) "Active" else "Inactive") },
                        colors = AssistChipDefaults.assistChipColors(containerColor = color.copy(alpha = 0.14f)),
                    )
                },
                width = 110.dp,
            ),
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Customers",
                actions = {
                    IconButton(onClick = {
                        viewModel.clearEditingCustomer()
                        showForm = true
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add customer")
                    }
                },
            )
            Card(
                Modifier.fillMaxWidth().padding(spacing.md),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Column(
                    Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        label = { Text("Search customers") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        SelectionMenu(
                            label = filterState.selectedArea?.areaName ?: "All areas",
                            options = areas,
                            optionLabel = { it.areaName },
                            onSelect = viewModel::setAreaFilter,
                        )
                        SelectionMenu(
                            label = filterState.selectedGroup?.customerGroupName ?: "All groups",
                            options = groups.distinctBy { it.customerGroupId },
                            optionLabel = { it.customerGroupName ?: "Group" },
                            onSelect = viewModel::setGroupFilter,
                        )
                        SelectionMenu(
                            label = filterState.statusFilter ?: "All statuses",
                            options = listOf("Active", "Inactive"),
                            optionLabel = { it },
                            onSelect = viewModel::setStatusFilter,
                        )
                        TextButton(onClick = viewModel::clearFilters) { Text("Clear filters") }
                    }
                }
            }
            PaginatedDataTable(
                modifier = Modifier.fillMaxSize().padding(horizontal = spacing.md),
                columns = columns,
                data = rows,
                currentPage = success?.currentPage ?: 0,
                totalPages = success?.totalPages ?: 1,
                hasMore = success?.hasMore ?: false,
                onPageChange = viewModel::loadCustomers,
                onRowClick = { selectedCustomer = it },
                selectedItems = rows.filter { it.id in viewModel.selectedCustomers },
                onSelectionChange = { selected -> viewModel.selectedCustomers = selected.map { it.id } },
                showSelection = true,
                isLoading = state is CustomerViewModel.UiState.Loading,
                emptyMessage = "No customers found",
                rowActions = { row ->
                    listOf(
                        RowAction("View", Icons.Default.Visibility, { selectedCustomer = row }),
                        RowAction("Edit", Icons.Default.Edit, {
                            viewModel.editCustomer(row.id)
                            showForm = true
                        }),
                        RowAction("Delete", Icons.Default.Delete, {
                            viewModel.deleteCustomer(row.id) { viewModel.loadCustomers() }
                        }, isDestructive = true),
                    )
                },
            )
            SnackbarHost(snackbarHostState)
        }
    }

    if (showForm) {
        CustomerDialog(viewModel = viewModel, areas = areas, onDismiss = { showForm = false })
    }
    selectedCustomer?.let { row ->
        AlertDialog(
            onDismissRequest = { selectedCustomer = null },
            title = { Text(row.name) },
            text = {
                Text(
                    "Contact: ${row.phone}\nEmail: ${row.email}\nArea: ${row.area}\nGroup: ${row.group}\nOutstanding: ${row.outstanding}",
                )
            },
            confirmButton = { TextButton(onClick = { selectedCustomer = null }) { Text("Close") } },
        )
    }
}

@Composable
private fun <T> SelectionMenu(
    label: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelect: (T?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    androidx.compose.foundation.layout.Box {
        TextButton(onClick = { expanded = true }) { Text(label) }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("All") },
                onClick = { onSelect(null); expanded = false },
            )
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = { onSelect(option); expanded = false },
                )
            }
        }
    }
}

@Composable
private fun CustomerDialog(
    viewModel: CustomerViewModel,
    areas: List<AreaResponse>,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val isEditing = viewModel.editingCustomer != null
    var name by remember(viewModel.editingCustomer) { mutableStateOf(viewModel.customerName) }
    var contact by remember(viewModel.editingCustomer) { mutableStateOf(viewModel.contactNo) }
    var email by remember(viewModel.editingCustomer) { mutableStateOf(viewModel.email) }
    var address by remember(viewModel.editingCustomer) { mutableStateOf(viewModel.address) }
    var gst by remember(viewModel.editingCustomer) { mutableStateOf(viewModel.gstNumber) }
    var areaId by remember(viewModel.editingCustomer) { mutableStateOf(viewModel.areaId) }
    var creditLimit by remember(viewModel.editingCustomer) { mutableStateOf(viewModel.creditLimit.toString()) }
    var creditDays by remember(viewModel.editingCustomer) { mutableStateOf(viewModel.creditDays.toString()) }
    var active by remember(viewModel.editingCustomer) { mutableStateOf(viewModel.isActive) }
    val formState by viewModel.formState.collectAsState()
    var areaMenuExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Edit customer" else "New customer") },
        text = {
            Column(
                Modifier.width(480.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                OutlinedTextField(name, { name = it; viewModel.customerName = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(contact, { contact = it; viewModel.contactNo = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(email, { email = it; viewModel.email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(address, { address = it; viewModel.address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(gst, { gst = it; viewModel.gstNumber = it }, label = { Text("GST number") }, modifier = Modifier.fillMaxWidth())
                androidx.compose.foundation.layout.Box {
                    TextButton(onClick = { areaMenuExpanded = true }) {
                        Text(areas.firstOrNull { it.id == areaId }?.areaName ?: "Select area")
                    }
                    DropdownMenu(areaMenuExpanded, { areaMenuExpanded = false }) {
                        DropdownMenuItem(text = { Text("No area") }, onClick = { areaId = null; viewModel.areaId = null; areaMenuExpanded = false })
                        areas.forEach { area ->
                            DropdownMenuItem(
                                text = { Text(area.areaName) },
                                onClick = { areaId = area.id; viewModel.areaId = area.id; areaMenuExpanded = false },
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    OutlinedTextField(
                        creditLimit,
                        { creditLimit = it; viewModel.creditLimit = it.toDoubleOrNull() ?: 0.0 },
                        label = { Text("Credit limit") },
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        creditDays,
                        { creditDays = it; viewModel.creditDays = it.toIntOrNull() ?: 0 },
                        label = { Text("Credit days") },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Checkbox(active, { active = it; viewModel.isActive = it })
                    Text("Active")
                }
                when (formState) {
                    is CustomerViewModel.FormState.Error -> Text((formState as CustomerViewModel.FormState.Error).message, color = MaterialTheme.colorScheme.error)
                    is CustomerViewModel.FormState.Invalid -> Text((formState as CustomerViewModel.FormState.Invalid).errors.values.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error)
                    else -> Unit
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                viewModel.customerName = name
                viewModel.contactNo = contact
                viewModel.email = email
                viewModel.address = address
                viewModel.gstNumber = gst
                viewModel.areaId = areaId
                viewModel.creditLimit = creditLimit.toDoubleOrNull() ?: 0.0
                viewModel.creditDays = creditDays.toIntOrNull() ?: 0
                viewModel.isActive = active
                if (isEditing) viewModel.updateCustomer() else viewModel.createCustomer()
            }) {
                Text(if (isEditing) "Update" else "Create")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

data class CustomerRow(
    val id: Long,
    val name: String,
    val phone: String,
    val email: String,
    val area: String,
    val group: String,
    val creditLimit: Double,
    val outstanding: Double,
    val isActive: Boolean,
)

private fun CustomerResponse.toRow() = CustomerRow(
    id = id ?: 0L,
    name = customerName,
    phone = contactNo,
    email = email.orEmpty(),
    area = areaName.orEmpty(),
    group = customerGroupName.orEmpty(),
    creditLimit = creditLimit,
    outstanding = outstandingAmount,
    isActive = isActive,
)
