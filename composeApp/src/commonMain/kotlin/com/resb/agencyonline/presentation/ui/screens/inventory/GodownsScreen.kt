package com.resb.agencyonline.presentation.ui.screens.inventory
import com.resb.agencyonline.data.models.*
import androidx.compose.foundation.layout.width
import androidx.compose.material3.TextButton

import androidx.compose.material.icons.filled.*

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.DataColumn

import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.theme.rememberResponsiveSpacing
import com.resb.agencyonline.presentation.viewmodel.GodownViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import com.resb.agencyonline.data.models.TblGodown
@Composable
fun GodownsScreen(
    viewModel: GodownViewModel = org.koin.compose.koinInject(),
) {
    val spacing = rememberResponsiveSpacing()
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp

    // Observe view model state
    val uiState by viewModel.listState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val branches by viewModel.branches.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }

    // Table columns
    val columns = remember { buildGodownColumns() }

    // Toolbar actions
    val showAddDialog = remember { mutableStateOf(false) }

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
                title = "Godowns",
                onMenuClick = { /* Handled by scaffold */ },
                actions = {
                    IconButton(onClick = { showAddDialog.value = true; viewModel.clearForm() }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Godown")
                    }
                }
            )

            // Toolbar with search and branch filter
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
                        androidx.compose.material3.OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search") },
                            placeholder = { Text("Search godowns...") },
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
                                modifier = Modifier.width(if (isCompact) 120.dp else 200.dp),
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
                when (val current = uiState) {
                    is GodownViewModel.ListState.Loading -> { }
                    is GodownViewModel.ListState.Error -> { }
                    is GodownViewModel.ListState.Success -> {
                        PaginatedDataTable(
                            columns = columns,
                            data = current.godowns.map { it.toRow() }.filter {
                                it.name.contains(searchQuery, ignoreCase = true) ||
                                    it.code.contains(searchQuery, ignoreCase = true)
                            },
                            currentPage = 0,
                            totalPages = 1,
                            hasMore = false,
                            onPageChange = { },
                            onRowClick = { row ->
                                current.godowns.firstOrNull { it.godown_id == row.id }?.let(viewModel::populateFromGodown)
                                showAddDialog.value = true
                            },
                            isLoading = false,
                            emptyMessage = "No godowns found",
                            showSelection = false,
                            rowActions = { row ->
                                listOf(
                                    RowAction("Edit", Icons.Default.Edit, {
                                        current.godowns.firstOrNull { it.godown_id == row.id }?.let(viewModel::populateFromGodown)
                                        showAddDialog.value = true
                                    }),
                                    RowAction("Delete", Icons.Default.Delete, { viewModel.deleteGodown(row.id, { }) }, isDestructive = true),
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    // Add/Edit Godown Dialog
    if (showAddDialog.value) {
        GodownDialog(
            viewModel = viewModel,
            branches = branches,
            onDismiss = { showAddDialog.value = false; viewModel.clearForm() },
        )
    }
}

private fun buildGodownColumns(): List<DataColumn<GodownRow>> {
    return listOf(
        DataColumn(
            header = "Name",
            cellContent = { row ->
                Text(text = row.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            },
            sortable = true,
            width = 180.dp
        ),
        DataColumn(
            header = "Code",
            cellContent = { row ->
                Text(text = row.code, fontSize = 13.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            },
            width = 100.dp
        ),
        DataColumn(
            header = "Branch",
            cellContent = { row ->
                Text(text = row.branch, fontSize = 13.sp)
            },
            sortable = true,
            width = 150.dp
        ),
        DataColumn(
            header = "Address",
            cellContent = { row ->
                Text(text = row.address, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            width = 200.dp
        ),
        DataColumn(
            header = "Status",
            cellContent = { row ->
                val (status, color) = row.getStatus()
                androidx.compose.material3.AssistChip(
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

data class GodownRow(
    val id: String,
    val name: String,
    val code: String,
    val branch: String,
    val address: String,
    val isActive: Boolean,
    val branchId: Long,
) {
    @Composable
    fun getStatus(): Pair<String, Color> {
        return if (isActive) {
            "Active" to androidx.compose.material3.MaterialTheme.colorScheme.primary
        } else {
            "Inactive" to androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        }
    }

    fun toGodown(): com.resb.agencyonline.data.models.TblGodown {
        return com.resb.agencyonline.data.models.TblGodown(
            godown_id = id,
            godown_name = name,
            full_name = code,
            order_by = 0,
            tamil_text = address,
            under_by = branchId.toString(),
            is_active = isActive
        )
    }
}

@Composable
fun GodownDialog(
    viewModel: GodownViewModel,
    branches: List<com.resb.agencyonline.data.models.BranchResponse>,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val isEditing = viewModel.editingGodownId != null
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    var branchMenuExpanded by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(formState) {
        if (formState is GodownViewModel.FormState.Success) onDismiss()
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isEditing) "Edit Godown" else "New Godown", fontSize = 20.sp) },
        text = {
            Column(
                modifier = Modifier.padding(spacing.md).width(450.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                // Godown Name
                androidx.compose.material3.OutlinedTextField(
                    value = viewModel.godownName,
                    onValueChange = { viewModel.godownName = it },
                    label = { Text("Godown Name *") },
                    placeholder = { Text("Enter godown name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = viewModel.godownName.isBlank()
                )

                // Godown Code
                androidx.compose.material3.OutlinedTextField(
                    value = viewModel.godownCode,
                    onValueChange = { viewModel.godownCode = it },
                    label = { Text("Godown Code") },
                    placeholder = { Text("Auto-generated or enter manually") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )

                // Branch Selector
                androidx.compose.foundation.layout.Box {
                    com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { branchMenuExpanded = true }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = branches.firstOrNull { it.id == viewModel.branchId }?.branchName ?: "Select Branch *")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = branchMenuExpanded,
                        onDismissRequest = { branchMenuExpanded = false },
                    ) {
                        branches.forEach { branch ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(branch.branchName) },
                                onClick = {
                                    viewModel.branchId = branch.id
                                    branchMenuExpanded = false
                                },
                            )
                        }
                    }
                }
                when (val state = formState) {
                    is GodownViewModel.FormState.Error -> Text(state.message, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    is GodownViewModel.FormState.Invalid -> Text(state.errors.values.firstOrNull().orEmpty(), color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    else -> Unit
                }

                // Address
                androidx.compose.material3.OutlinedTextField(
                    value = viewModel.address,
                    onValueChange = { viewModel.address = it },
                    label = { Text("Address") },
                    placeholder = { Text("Enter address") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3,
                )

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
                    viewModel.updateGodown(viewModel.editingGodownId!!)
                } else {
                    viewModel.createGodown()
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

// Extension to convert Godown to row

fun TblGodown.toRow(): GodownRow {
    return GodownRow(
        id = godown_id,
        name = godown_name,
        code = full_name,
        branch = under_by,
        address = tamil_text,
        isActive = is_active,
        branchId = under_by.toLongOrNull() ?: 0,
    )
}
