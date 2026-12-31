package com.resb.agencyonline.presentation.ui.screens.admin
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.LaunchedEffect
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
import com.resb.agencyonline.presentation.viewmodel.AreaViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.resb.agencyonline.data.models.AreaResponse
@Composable
fun AreaManagementScreen(
    viewModel: AreaViewModel = org.koin.compose.koinInject(),
) {
    val spacing = rememberResponsiveSpacing()
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp

    // Observe view model state
    val areaListState by viewModel.areaListState.collectAsStateWithLifecycle()
    val groupListState by viewModel.groupListState.collectAsStateWithLifecycle()
    val areaFormState by viewModel.areaFormState.collectAsStateWithLifecycle()
    val groupFormState by viewModel.groupFormState.collectAsStateWithLifecycle()

    // Table columns
    val areaColumns = remember { buildAreaColumns() }
    val groupColumns = remember { buildGroupColumns() }

    // Toolbar actions
    val showAreaDialog = remember { mutableStateOf(false) }
    val showGroupDialog = remember { mutableStateOf(false) }
    val searchQuery = remember { mutableStateOf("") }
    var selectedArea by remember { mutableStateOf<AreaRow?>(null) }
    var selectedGroup by remember { mutableStateOf<GroupRow?>(null) }

    // Tab selection
    val selectedTab = remember { mutableStateOf(0) } // 0 = Areas, 1 = Groups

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
                title = "Area Management",
                onMenuClick = { /* Handled by scaffold */ },
                actions = {
                    IconButton(onClick = {
                        if (selectedTab.value == 0) {
                            showAreaDialog.value = true
                            viewModel.clearAreaForm()
                        } else {
                            showGroupDialog.value = true
                            viewModel.clearGroupForm()
                        }
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                    }
                }
            )

            // Tab Row
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = spacing.md, end = spacing.md, top = spacing.sm),
                colors = CardDefaults.cardColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    androidx.compose.material3.TabRow(
                        selectedTabIndex = selectedTab.value,
                        indicator = { tabPositions ->
                            androidx.compose.material3.TabRowDefaults.PrimaryIndicator(
                                modifier = Modifier
                                    .offset(x = tabPositions[selectedTab.value].left)
                                    .width(tabPositions[selectedTab.value].right - tabPositions[selectedTab.value].left)
                            )
                        },
                        divider = { androidx.compose.material3.HorizontalDivider() }
                    ) {
                        androidx.compose.material3.Tab(text = { Text("Areas") }, selected = selectedTab.value == 0, onClick = { selectedTab.value = 0 })
                        androidx.compose.material3.Tab(text = { Text("Groups") }, selected = selectedTab.value == 1, onClick = { selectedTab.value = 1 })
                    }
                }
            }

            // Toolbar with search and filter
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
                            placeholder = { Text("Search ${if (selectedTab.value == 0) "areas" else "groups"}...") },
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

                        if (selectedTab.value == 0) {
                            com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { /* Group filter */ }) {
                                Text(text = "Group: All")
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
                if (selectedTab.value == 0) {
                    when (val current = areaListState) {
                        is AreaViewModel.AreaListState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.CircularProgressIndicator()
                            }
                        }
                        is AreaViewModel.AreaListState.Error -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                                ) {
                                    Text(text = "Error: ${current.message}", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                    Button(onClick = { viewModel.loadAreas() }) {
                                        Text("Retry")
                                    }
                                }
                            }
                        }
                        is AreaViewModel.AreaListState.Success -> {
                            PaginatedDataTable(
                                columns = areaColumns,
                                data = current.areas.map { it.toAreaRow() }.filter { it.name.contains(searchQuery.value, true) },
                                currentPage = current.currentPage,
                                totalPages = if (current.hasMore) current.currentPage + 2 else current.currentPage + 1,
                                hasMore = current.hasMore,
                                onPageChange = { page ->
                                    if (page > current.currentPage) viewModel.loadMoreAreas() else viewModel.loadAreas()
                                },
                                onRowClick = { selectedArea = it },
                                isLoading = false,
                                emptyMessage = "No areas found",
                                showSelection = false,
                                rowActions = { row ->
                                    listOf(
                                        RowAction("View", Icons.Default.Visibility, { selectedArea = row }),
                                        RowAction("Edit", Icons.Default.Edit, {
                                            val area = current.areas.firstOrNull { it.id == row.id }
                                            area?.let { viewModel.populateFromArea(it); showAreaDialog.value = true }
                                        }),
                                        RowAction("Delete", Icons.Default.Delete, { viewModel.deleteArea(row.id) { viewModel.loadAreas() } }, isDestructive = true),
                                    )
                                },
                            )
                        }
                    }
                } else {
                    when (val current = groupListState) {
                        is AreaViewModel.GroupListState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.material3.CircularProgressIndicator()
                            }
                        }
                        is AreaViewModel.GroupListState.Error -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                                ) {
                                    Text(text = "Error: ${current.message}", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                    Button(onClick = { viewModel.loadAreaGroups() }) {
                                        Text("Retry")
                                    }
                                }
                            }
                        }
                        is AreaViewModel.GroupListState.Success -> {
                            PaginatedDataTable(
                                columns = groupColumns,
                                data = current.groups.map { it.toGroupRow() }.filter { it.name.contains(searchQuery.value, true) },
                                currentPage = 0,
                                totalPages = 1,
                                hasMore = false,
                                onPageChange = { },
                                onRowClick = { selectedGroup = it },
                                isLoading = false,
                                emptyMessage = "No groups found",
                                showSelection = false,
                                rowActions = { row ->
                                    listOf(
                                        RowAction("View", Icons.Default.Visibility, { selectedGroup = row }),
                                        RowAction("Edit", Icons.Default.Edit, {
                                            val group = current.groups.firstOrNull { it.id == row.id }
                                            group?.let { viewModel.populateFromGroup(it); showGroupDialog.value = true }
                                        }),
                                        RowAction("Delete", Icons.Default.Delete, { /* delete group */ }, isDestructive = true),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    // Add/Edit Area Dialog
    if (showAreaDialog.value) {
        AreaDialog(
            viewModel = viewModel,
            groupListState = groupListState,
            onDismiss = { showAreaDialog.value = false; viewModel.clearAreaForm() },
        )
    }

    // Add/Edit Group Dialog
    if (showGroupDialog.value) {
        GroupDialog(
            viewModel = viewModel,
            onDismiss = { showGroupDialog.value = false; viewModel.clearGroupForm() },
        )
    }
    selectedArea?.let { area ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedArea = null },
            title = { Text(area.name) },
            text = { Text("Group: ${area.groupName}\nStatus: ${if (area.isActive) "Active" else "Inactive"}") },
            confirmButton = { TextButton(onClick = { selectedArea = null }) { Text("Close") } },
        )
    }
    selectedGroup?.let { group ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedGroup = null },
            title = { Text(group.name) },
            text = { Text(if (group.isActive) "Active" else "Inactive") },
            confirmButton = { TextButton(onClick = { selectedGroup = null }) { Text("Close") } },
        )
    }
}

private fun buildAreaColumns(): List<DataColumn<AreaRow>> {
    return listOf(
        DataColumn(
            header = "Area Name",
            cellContent = { row ->
                Text(text = row.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            },
            sortable = true,
            width = 200.dp
        ),
        DataColumn(
            header = "Group",
            cellContent = { row ->
                Text(text = row.groupName, fontSize = 13.sp)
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

private fun buildGroupColumns(): List<DataColumn<GroupRow>> {
    return listOf(
        DataColumn(
            header = "Group Name",
            cellContent = { row ->
                Text(text = row.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            },
            sortable = true,
            width = 200.dp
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

data class AreaRow(
    val id: Long,
    val name: String,
    val groupName: String,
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

data class GroupRow(
    val id: Long,
    val name: String,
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
fun AreaDialog(
    viewModel: AreaViewModel,
    groupListState: AreaViewModel.GroupListState,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val isEditing = viewModel.editingAreaId != null
    val formState by viewModel.areaFormState.collectAsStateWithLifecycle()
    var groupMenuExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(formState) {
        if (formState is AreaViewModel.FormState.Success) onDismiss()
    }
    val groups = when (groupListState) {
        is AreaViewModel.GroupListState.Success -> groupListState.groups
        else -> emptyList()
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isEditing) "Edit Area" else "New Area", fontSize = 20.sp) },
        text = {
            Column(
                modifier = Modifier.padding(spacing.md).width(500.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                // Basic Info
                Text(text = "Basic Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = viewModel.areaName,
                    onValueChange = { viewModel.areaName = it },
                    label = { Text("Area Name *") },
                    placeholder = { Text("Enter area name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = viewModel.areaName.isBlank()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    Box {
                        com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { groupMenuExpanded = true }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = groups.firstOrNull { it.id == viewModel.areaGroupId }?.areaName ?: "Select Group *")
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        }
                        androidx.compose.material3.DropdownMenu(
                            expanded = groupMenuExpanded,
                            onDismissRequest = { groupMenuExpanded = false },
                        ) {
                            groups.forEach { group ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(group.areaName) },
                                    onClick = {
                                        viewModel.areaGroupId = group.id
                                        groupMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
                when (val current = formState) {
                    is AreaViewModel.FormState.Error -> Text(current.message, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    is AreaViewModel.FormState.Invalid -> Text(current.errors.values.firstOrNull().orEmpty(), color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    else -> Unit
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
                    viewModel.editingAreaId?.let(viewModel::updateArea)
                } else {
                    viewModel.createArea()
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

@Composable
fun GroupDialog(
    viewModel: AreaViewModel,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val isEditing = viewModel.groupFormState.value is AreaViewModel.FormState.Success

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isEditing) "Edit Group" else "New Group", fontSize = 20.sp) },
        text = {
            Column(
                modifier = Modifier.padding(spacing.md).width(500.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                // Basic Info
                Text(text = "Basic Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = viewModel.groupName,
                    onValueChange = { viewModel.groupName = it },
                    label = { Text("Group Name *") },
                    placeholder = { Text("Enter group name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = viewModel.groupName.isBlank()
                )

                // Active checkbox
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = viewModel.groupIsActive,
                        onCheckedChange = { viewModel.groupIsActive = it },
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
                    // updateGroup not implemented
                    viewModel.createAreaGroup()
                } else {
                    viewModel.createAreaGroup()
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

// Extensions to convert to rows

fun AreaResponse.toAreaRow(): AreaRow {
    return AreaRow(
        id = id ?: 0,
        name = areaName ?: "",
        groupName = areaGroupId?.toString() ?: "",
        isActive = isActive ?: true,
    )
}

fun AreaResponse.toGroupRow(): GroupRow {
    return GroupRow(
        id = id ?: 0,
        name = areaName ?: "",
        isActive = isActive ?: true,
    )
}
