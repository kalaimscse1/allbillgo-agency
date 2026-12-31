package com.resb.agencyonline.presentation.ui.screens.admin
import com.resb.agencyonline.data.models.*
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clip
import kotlinx.datetime.plus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.resb.agencyonline.presentation.ui.components.MenuButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.unit.sp
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.DataColumn

import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.theme.rememberResponsiveSpacing
import com.resb.agencyonline.presentation.viewmodel.VehicleViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.resb.agencyonline.data.models.VehicleResponse
@Composable
fun VehicleManagementScreen(
    viewModel: VehicleViewModel = org.koin.compose.koinInject(),
) {
    val spacing = rememberResponsiveSpacing()
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp

    // Observe view model state
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()

    // Table columns
    val columns = remember { buildVehicleColumns() }

    // Toolbar actions
    val showAddDialog = remember { mutableStateOf(false) }
    val searchQuery = remember { mutableStateOf("") }
    var selectedVehicle by remember { mutableStateOf<VehicleRow?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = androidx.compose.material3.MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {
            // App Bar
            ResponsiveAppBar(
                title = "Vehicle Management",
                onMenuClick = { /* Handled by scaffold */ },
                actions = {
                    IconButton(onClick = { showAddDialog.value = true; viewModel.clearForm() }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Vehicle")
                    }
                }
            )

            // Toolbar with search and filters
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.md),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.md),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery.value,
                            onValueChange = { searchQuery.value = it },
                            label = { Text("Search") },
                            placeholder = { Text("Search vehicles...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .width(if (isCompact) 0.dp else 300.dp),
                            singleLine = true,
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
                            )
                        )

                        com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { /* Group filter */ }) {
                            Text(text = "Group: All")
                        }
                    }
                }
            }

            // Data Table
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(start = spacing.md, end = spacing.md, bottom = spacing.md)
            ) {
                when (val current = listState) {
                    is VehicleViewModel.ListState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator()
                        }
                    }
                    is VehicleViewModel.ListState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(spacing.md)
                            ) {
                                Text(text = "Error: ${current.message}", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                Button(onClick = { viewModel.loadVehicles() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                    is VehicleViewModel.ListState.Success -> {
                        PaginatedDataTable(
                            columns = columns,
                            data = current.vehicles.map { it.toRow() }.filter {
                                it.name.contains(searchQuery.value, ignoreCase = true) ||
                                    it.registrationNumber.contains(searchQuery.value, ignoreCase = true)
                            },
                            currentPage = current.currentPage,
                            totalPages = if (current.hasMore) current.currentPage + 2 else current.currentPage + 1,
                            hasMore = current.hasMore,
                            onPageChange = { page ->
                                if (page > current.currentPage) viewModel.loadMoreVehicles()
                                else viewModel.loadVehicles()
                            },
                            onRowClick = { selectedVehicle = it },
                            isLoading = false,
                            emptyMessage = "No vehicles found",
                            showSelection = false,
                            rowActions = { row ->
                                listOf(
                                    RowAction("View", Icons.Default.Visibility, { selectedVehicle = row }),
                                    RowAction("Edit", Icons.Default.Edit, {
                                        val vehicle = current.vehicles.firstOrNull { it.id.toLongOrNull() == row.id }
                                        vehicle?.let { viewModel.populateFromVehicle(it); showAddDialog.value = true }
                                    }),
                                    RowAction("Delete", Icons.Default.Delete, { viewModel.deleteVehicle(row.id) { viewModel.loadVehicles() } }, isDestructive = true),
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    // Add/Edit Vehicle Dialog
    if (showAddDialog.value) {
        VehicleDialog(
            viewModel = viewModel,
            onDismiss = { showAddDialog.value = false; viewModel.clearForm() },
        )
    }
    selectedVehicle?.let { vehicle ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedVehicle = null },
            title = { Text(vehicle.name) },
            text = { Text("Registration: ${vehicle.registrationNumber}\nDriver: ${vehicle.driverName}\nCapacity: ${vehicle.capacity}\nStatus: ${if (vehicle.isActive) "Active" else "Inactive"}") },
            confirmButton = { TextButton(onClick = { selectedVehicle = null }) { Text("Close") } },
        )
    }
}

private fun buildVehicleColumns(): List<DataColumn<VehicleRow>> {
    return listOf(
        DataColumn(
            header = "Vehicle",
            cellContent = { row ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(text = row.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(text = row.registrationNumber, fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            sortable = true,
            width = 200.dp
        ),
        DataColumn(
            header = "Group",
            cellContent = { row ->
                Text(text = row.group, fontSize = 13.sp)
            },
            sortable = true,
            width = 120.dp
        ),
        DataColumn(
            header = "Driver",
            cellContent = { row ->
                Text(text = row.driverName, fontSize = 13.sp)
            },
            width = 150.dp
        ),
        DataColumn(
            header = "Capacity",
            cellContent = { row ->
                Text(text = "${row.capacity} kg", fontSize = 13.sp)
            },
            width = 100.dp,
            alignment = Alignment.End
        ),
        DataColumn(
            header = "Insurance Expiry",
            cellContent = { row ->
                val expiry = row.insuranceExpiry?.let(kotlinx.datetime.LocalDate::parse)
                val warningDate = com.resb.agencyonline.core.time.currentLocalDate().plus(kotlinx.datetime.DatePeriod(days = 30))
                val color = if (expiry != null && expiry < warningDate) {
                    androidx.compose.material3.MaterialTheme.colorScheme.error
                } else {
                    androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                }
                Text(text = row.insuranceExpiry ?: "N/A", fontSize = 13.sp, color = color)
            },
            sortable = true,
            width = 120.dp
        ),
        DataColumn(
            header = "Status",
            cellContent = { row ->
                val (status, color) = row.getStatus()
                AssistChip(
                    onClick = {},
                    label = { Text(text = status, fontSize = 11.sp) },
                    colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                        containerColor = color.copy(alpha = 0.15f)
                    )
                )
            },
            sortable = true,
            width = 100.dp
        ),
    )
}

data class VehicleRow(
    val id: Long,
    val name: String,
    val registrationNumber: String,
    val group: String,
    val driverName: String,
    val capacity: Double,
    val insuranceExpiry: String?,
    val isActive: Boolean,
    val imageUrl: String = "",
) {
    @Composable
    fun getStatus(): Pair<String, Color> {
        return if (isActive) {
            "Active" to androidx.compose.material3.MaterialTheme.colorScheme.primary
        } else {
            "Inactive" to androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
}

@Composable
fun VehicleDialog(
    viewModel: VehicleViewModel,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val isEditing = viewModel.editingVehicleId != null
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(formState) {
        if (formState is VehicleViewModel.FormState.Success) onDismiss()
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isEditing) "Edit Vehicle" else "New Vehicle", fontSize = 20.sp) },
        text = {
            Column(
                modifier = Modifier.padding(spacing.md).width(500.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                // Basic Info
                Text(text = "Basic Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = viewModel.vehicleName,
                    onValueChange = { viewModel.vehicleName = it },
                    label = { Text("Vehicle Name *") },
                    placeholder = { Text("Enter vehicle name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = viewModel.vehicleName.isBlank()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    OutlinedTextField(
                        value = viewModel.vehicleNumber,
                        onValueChange = { viewModel.vehicleNumber = it },
                        label = { Text("Registration No *") },
                        placeholder = { Text("Enter registration number") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { /* Group */ }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Select Group")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        when (val state = formState) {
                            is VehicleViewModel.FormState.Error -> Text(state.message, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                            is VehicleViewModel.FormState.Invalid -> Text(state.errors.values.firstOrNull().orEmpty(), color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                            else -> Unit
                        }
                    }
                }

                // Driver
                Text(text = "Driver Information", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = spacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    OutlinedTextField(
                        value = viewModel.driverName,
                        onValueChange = { viewModel.driverName = it },
                        label = { Text("Driver Name") },
                        placeholder = { Text("Enter driver name") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = viewModel.driverContact,
                        onValueChange = { viewModel.driverContact = it },
                        label = { Text("Driver Phone") },
                        placeholder = { Text("Enter phone") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone),
                    )
                }

                // Capacity & Insurance
                Text(text = "Vehicle Details", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = spacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    OutlinedTextField(
                        value = viewModel.capacity.toString(),
                        onValueChange = { viewModel.capacity = it.toDoubleOrNull() ?: 0.0 },
                        label = { Text("Capacity (kg)") },
                        placeholder = { Text("0") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    )
                    OutlinedTextField(
                        value = "",
                        onValueChange = { },
                        label = { Text("Insurance Expiry") },
                        placeholder = { Text("DD/MM/YYYY") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }

                // Active checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = viewModel.isActive,
                        onCheckedChange = { viewModel.isActive = it },
                        colors = androidx.compose.material3.CheckboxDefaults.colors(
                            checkedColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
                        )
                    )
                    Text(text = "Active", modifier = Modifier.padding(8.dp))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (isEditing) {
                    viewModel.editingVehicleId?.let(viewModel::updateVehicle)
                } else {
                    viewModel.createVehicle()
                }
            }) {
                Text(if (isEditing) "Update" else "Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Extension to convert Vehicle to row

fun VehicleResponse.toRow(): VehicleRow {
    return VehicleRow(
        id = id.toLongOrNull() ?: 0,
        name = vehicleName ?: "",
        registrationNumber = vehicleNumber ?: "",
        group = vehicleGroupId?.toString() ?: "",
        driverName = driverName ?: "",
        capacity = capacity ?: 0.0,
        insuranceExpiry = null,
        isActive = isActive ?: true,
    )
}
