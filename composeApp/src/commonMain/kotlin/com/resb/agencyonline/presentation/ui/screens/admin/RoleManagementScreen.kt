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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import com.resb.agencyonline.presentation.viewmodel.RoleViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.resb.agencyonline.data.models.RoleResponse
@Composable
fun RoleManagementScreen(
    viewModel: RoleViewModel = org.koin.compose.koinInject(),
) {
    val spacing = rememberResponsiveSpacing()
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp

    // Observe view model state
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val allPermissions by viewModel.allPermissions.collectAsStateWithLifecycle()

    // Table columns
    val columns = remember { buildRoleColumns() }

    // Toolbar actions
    val showAddDialog = remember { mutableStateOf(false) }
    val searchQuery = remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf<RoleRow?>(null) }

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
                title = "Role Management",
                onMenuClick = { /* Handled by scaffold */ },
                actions = {
                    IconButton(onClick = { showAddDialog.value = true; viewModel.clearForm() }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Role")
                    }
                }
            )

            // Toolbar with search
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
                            placeholder = { Text("Search roles...") },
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
                    }
                }
            }

            // Data Table
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(start = spacing.md, end = spacing.md, bottom = spacing.md)
            ) {
                when (val current = listState) {
                    is RoleViewModel.ListState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator()
                        }
                    }
                    is RoleViewModel.ListState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(spacing.md)
                            ) {
                                Text(text = "Error: ${current.message}", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                Button(onClick = { viewModel.loadRoles() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                    is RoleViewModel.ListState.Success -> {
                        PaginatedDataTable(
                            columns = columns,
                            data = current.roles.map { it.toRow() }.filter {
                                it.name.contains(searchQuery.value, ignoreCase = true)
                            },
                            currentPage = current.currentPage,
                            totalPages = if (current.hasMore) current.currentPage + 2 else current.currentPage + 1,
                            hasMore = current.hasMore,
                            onPageChange = { page ->
                                if (page > current.currentPage) viewModel.loadMoreRoles()
                                else viewModel.loadRoles()
                            },
                            onRowClick = { selectedRole = it },
                            isLoading = false,
                            emptyMessage = "No roles found",
                            showSelection = false,
                            rowActions = { row ->
                                listOf(
                                    RowAction("View", Icons.Default.Visibility, { selectedRole = row }),
                                    RowAction("Edit", Icons.Default.Edit, {
                                        val role = current.roles.firstOrNull { it.id.toLongOrNull() == row.id }
                                        role?.let { viewModel.populateFromRole(it); showAddDialog.value = true }
                                    }),
                                    RowAction("Delete", Icons.Default.Delete, { viewModel.deleteRole(row.id) { viewModel.loadRoles() } }, isDestructive = true),
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    // Add/Edit Role Dialog
    if (showAddDialog.value) {
        RoleDialog(
            viewModel = viewModel,
            allPermissions = allPermissions,
            onDismiss = { showAddDialog.value = false; viewModel.clearForm() },
        )
    }
    selectedRole?.let { role ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedRole = null },
            title = { Text(role.name) },
            text = { Text("Description: ${role.description}\nPermissions: ${role.permissions.joinToString()}\nStatus: ${if (role.isActive) "Active" else "Inactive"}") },
            confirmButton = { TextButton(onClick = { selectedRole = null }) { Text("Close") } },
        )
    }
}

private fun buildRoleColumns(): List<DataColumn<RoleRow>> {
    return listOf(
        DataColumn(
            header = "Role Name",
            cellContent = { row ->
                Text(text = row.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            },
            sortable = true,
            width = 180.dp
        ),
        DataColumn(
            header = "Description",
            cellContent = { row ->
                Text(text = row.description, fontSize = 13.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            },
            width = 200.dp
        ),
        DataColumn(
            header = "Permissions",
            cellContent = { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    row.permissions.take(3).forEach { perm ->
                        AssistChip(
                            onClick = {},
                            label = { Text(text = perm, fontSize = 10.sp) },
                            colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                    if (row.permissions.size > 3) {
                        AssistChip(
                            onClick = {},
                            label = { Text(text = "+${row.permissions.size - 3} more", fontSize = 10.sp) },
                            colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        )
                    }
                }
            },
            width = 250.dp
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

data class RoleRow(
    val id: Long,
    val name: String,
    val description: String,
    val permissions: List<String>,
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
fun RoleDialog(
    viewModel: RoleViewModel,
    allPermissions: List<String>,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val isEditing = viewModel.formState.value is RoleViewModel.FormState.Success

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isEditing) "Edit Role" else "New Role", fontSize = 20.sp) },
        text = {
            Column(
                modifier = Modifier.padding(spacing.md).width(600.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                // Basic Info
                Text(text = "Basic Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = viewModel.roleName,
                    onValueChange = { viewModel.roleName = it },
                    label = { Text("Role Name *") },
                    placeholder = { Text("Enter role name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = viewModel.roleName.isBlank()
                )

                OutlinedTextField(
                    value = viewModel.description,
                    onValueChange = { viewModel.description = it },
                    label = { Text("Description") },
                    placeholder = { Text("Enter description") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3,
                )

                // Permissions
                Text(text = "Permissions", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = spacing.md))

                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(vertical = spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allPermissions) { permission ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = permission.replace('_', ' ').lowercase().split(' ')
                                    .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } },
                                fontSize = 13.sp,
                            )
                            Checkbox(
                                checked = viewModel.permissions.contains(permission),
                                onCheckedChange = { viewModel.togglePermission(permission) },
                                colors = androidx.compose.material3.CheckboxDefaults.colors(
                                    checkedColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }
                }

                // Active checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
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
                    viewModel.editingRoleId?.let(viewModel::updateRole)
                } else {
                    viewModel.createRole()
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

// Extension to convert Role to row

fun RoleResponse.toRow(): RoleRow {
    return RoleRow(
        id = id.toLongOrNull() ?: 0,
        name = roleName ?: "",
        description = description ?: "",
        permissions = permissions ?: emptyList(),
        isActive = isActive ?: true,
    )
}
