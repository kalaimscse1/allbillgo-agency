package com.resb.agencyonline.presentation.ui.screens.admin
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import com.resb.agencyonline.presentation.viewmodel.CounterViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.resb.agencyonline.data.models.CounterResponse
@Composable
fun CounterManagementScreen(
    viewModel: CounterViewModel = org.koin.compose.koinInject(),
) {
    val spacing = rememberResponsiveSpacing()
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp

    // Observe view model state
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val branches by viewModel.branches.collectAsStateWithLifecycle()

    // Table columns
    val columns = remember { buildCounterColumns() }

    // Toolbar actions
    val showAddDialog = remember { mutableStateOf(false) }
    val searchQuery = remember { mutableStateOf("") }
    var selectedCounter by remember { mutableStateOf<CounterRow?>(null) }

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
                title = "Counter Management",
                onMenuClick = { /* Handled by scaffold */ },
                actions = {
                    IconButton(onClick = { showAddDialog.value = true; viewModel.clearForm() }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Counter")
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
                            placeholder = { Text("Search counters...") },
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

                        com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { /* Branch filter */ }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = branches.firstOrNull { it.id == viewModel.branchFilter }?.branchName ?: "All Branches")
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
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
                    is CounterViewModel.ListState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator()
                        }
                    }
                    is CounterViewModel.ListState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(spacing.md)
                            ) {
                                Text(text = "Error: ${current.message}", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                Button(onClick = { viewModel.loadCounters() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                    is CounterViewModel.ListState.Success -> {
                        PaginatedDataTable(
                            columns = columns,
                            data = current.counters.map { it.toRow() }.filter {
                                it.name.contains(searchQuery.value, ignoreCase = true) ||
                                    it.branchName.contains(searchQuery.value, ignoreCase = true)
                            },
                            currentPage = 0,
                            totalPages = 1,
                            hasMore = false,
                            onPageChange = { },
                            onRowClick = { selectedCounter = it },
                            isLoading = false,
                            emptyMessage = "No counters found",
                            showSelection = false,
                            rowActions = { row ->
                                listOf(
                                    RowAction("View", Icons.Default.Visibility, { selectedCounter = row }),
                                    RowAction("Edit", Icons.Default.Edit, {
                                        val counter = current.counters.firstOrNull { it.id == row.id }
                                        counter?.let { viewModel.populateFromCounter(it); showAddDialog.value = true }
                                    }),
                                    RowAction("Delete", Icons.Default.Delete, { viewModel.deleteCounter(row.id) { viewModel.loadCounters() } }, isDestructive = true),
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    // Add/Edit Counter Dialog
    if (showAddDialog.value) {
        CounterDialog(
            viewModel = viewModel,
            branches = branches,
            onDismiss = { showAddDialog.value = false; viewModel.clearForm() },
        )
    }
    selectedCounter?.let { counter ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedCounter = null },
            title = { Text(counter.name) },
            text = { Text("Branch: ${counter.branchName}\nStatus: ${if (counter.isActive) "Active" else "Inactive"}") },
            confirmButton = { TextButton(onClick = { selectedCounter = null }) { Text("Close") } },
        )
    }
}

private fun buildCounterColumns(): List<DataColumn<CounterRow>> {
    return listOf(
        DataColumn(
            header = "Counter Name",
            cellContent = { row ->
                Text(text = row.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            },
            sortable = true,
            width = 200.dp
        ),
        DataColumn(
            header = "Branch",
            cellContent = { row ->
                Text(text = row.branchName, fontSize = 13.sp)
            },
            sortable = true,
            width = 150.dp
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

data class CounterRow(
    val id: Long,
    val name: String,
    val branchName: String,
    val isActive: Boolean,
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
fun CounterDialog(
    viewModel: CounterViewModel,
    branches: List<com.resb.agencyonline.data.models.BranchResponse>,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val isEditing = viewModel.formState.value is CounterViewModel.FormState.Success

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isEditing) "Edit Counter" else "New Counter", fontSize = 20.sp) },
        text = {
            Column(
                modifier = Modifier.padding(spacing.md).width(500.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                // Basic Info
                Text(text = "Basic Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = viewModel.counterName,
                    onValueChange = { viewModel.counterName = it },
                    label = { Text("Counter Name *") },
                    placeholder = { Text("Enter counter name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = viewModel.counterName.isBlank()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { /* Branch */ }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = branches.firstOrNull { it.id == viewModel.branchId }?.branchName ?: "Select Branch *")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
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
                    // updateCounter needs id
                    viewModel.createCounter()
                } else {
                    viewModel.createCounter()
                }
                onDismiss()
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

// Extension to convert Counter to row

fun CounterResponse.toRow(): CounterRow {
    return CounterRow(
        id = id ?: 0,
        name = counterName ?: "",
        branchName = branchId?.toString() ?: "",
        isActive = isActive ?: true,
    )
}
