package com.resb.agencyonline.presentation.ui.screens.accounting
import com.resb.agencyonline.data.models.*
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.LaunchedEffect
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
import com.resb.agencyonline.presentation.viewmodel.SchemeViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import com.resb.agencyonline.data.models.Scheme
@Composable
fun SchemesScreen(
    viewModel: SchemeViewModel = org.koin.compose.koinInject(),
) {
    val spacing = rememberResponsiveSpacing()
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp

    // Observe view model state
    val uiState by viewModel.listState.collectAsStateWithLifecycle()
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val showAddDialog = remember { mutableStateOf(false) }
    val showDetailDialog = remember { mutableStateOf(false) }
    LaunchedEffect(formState) {
        if (formState is SchemeViewModel.FormState.Success) showAddDialog.value = false
    }
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }

    // Table columns
    val columns = remember { buildSchemeColumns() }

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
                title = "Schemes",
                onMenuClick = { /* Handled by scaffold */ },
                actions = {
                    IconButton(onClick = { showAddDialog.value = true; viewModel.clearForm() }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Scheme")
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
                        androidx.compose.material3.OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search") },
                            placeholder = { Text("Search schemes...") },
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

                        com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = {
                            statusFilter = when (statusFilter) {
                                "All" -> "Active"
                                "Active" -> "Inactive"
                                else -> "All"
                            }
                        }) {
                            Text(text = "Status: $statusFilter")
                        }
                    }
                }
            }

            // Data Table
            Box(modifier = Modifier
                .fillMaxSize()
                .padding(start = spacing.md, end = spacing.md, bottom = spacing.md)
            ) {
                when (val list = uiState) {
                    is SchemeViewModel.ListState.Loading -> { }
                    is SchemeViewModel.ListState.Error -> { }
                    is SchemeViewModel.ListState.Success -> {
                        val rows = list.schemes.map { it.toRow() }.filter { row ->
                            row.name.contains(searchQuery, ignoreCase = true) ||
                                row.code.contains(searchQuery, ignoreCase = true)
                        }.filter { row ->
                            statusFilter == "All" || (statusFilter == "Active") == row.isActive
                        }
                        PaginatedDataTable(
                            columns = columns,
                            data = rows,
                            currentPage = list.currentPage,
                            totalPages = list.currentPage + if (list.hasMore) 2 else 1,
                            hasMore = list.hasMore,
                            onPageChange = { page ->
                                if (page > list.currentPage) viewModel.loadMoreSchemes()
                                else viewModel.loadSchemes()
                            },
                            onRowClick = { row ->
                                viewModel.loadScheme(row.id)
                                showDetailDialog.value = true
                            },
                            isLoading = false,
                            emptyMessage = "No schemes found",
                            showSelection = false,
                            rowActions = { row ->
                                listOf(
                                    RowAction("View Details", Icons.Default.Visibility, {
                                        viewModel.loadScheme(row.id)
                                        showDetailDialog.value = true
                                    }),
                                    RowAction("Edit", Icons.Default.Edit, {
                                        viewModel.populateFromScheme(row.toScheme())
                                        showAddDialog.value = true
                                    }),
                                    RowAction("Delete", Icons.Default.Delete, { viewModel.deleteScheme(row.id, { }) }, isDestructive = true),
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    // Add/Edit Scheme Dialog
    if (showAddDialog.value) {
        SchemeDialog(
            viewModel = viewModel,
            onDismiss = { showAddDialog.value = false; viewModel.clearForm() },
        )
    }

    // Scheme Detail Dialog
    if (showDetailDialog.value) {
        SchemeDetailDialog(
            viewModel = viewModel,
            onDismiss = { showDetailDialog.value = false },
        )
    }
}

private fun buildSchemeColumns(): List<DataColumn<SchemeRow>> {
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
            header = "Period",
            cellContent = { row ->
                Text(text = "${row.startDate} - ${row.endDate}", fontSize = 13.sp)
            },
            sortable = true,
            width = 180.dp
        ),
        DataColumn(
            header = "Details",
            cellContent = { row ->
                Text(text = "${row.detailCount} items", fontSize = 13.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            },
            width = 100.dp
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

data class SchemeRow(
    val id: Long,
    val name: String,
    val code: String,
    val startDate: String,
    val endDate: String,
    val detailCount: Int,
    val isActive: Boolean,
) {
    @Composable
    fun getStatus(): Pair<String, Color> {
        val now = com.resb.agencyonline.core.time.currentLocalDate()
        val end = kotlinx.datetime.LocalDate.parse(endDate)
        return if (!isActive) {
            "Inactive" to androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        } else if (end < now) {
            "Expired" to androidx.compose.material3.MaterialTheme.colorScheme.error
        } else {
            "Active" to androidx.compose.material3.MaterialTheme.colorScheme.primary
        }
    }

    fun toScheme(): com.resb.agencyonline.data.models.Scheme {
        return com.resb.agencyonline.data.models.Scheme(
            scheme_id = id.toString(),
            scheme_name = name,
            full_name = code,
            profit = 0.0,
            tamil_text = "",
            display_order = 0,
            is_active = isActive
        )
    }
}

@Composable
fun SchemeDialog(
    viewModel: SchemeViewModel,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val isEditing = viewModel.editingSchemeId != null

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isEditing) "Edit Scheme" else "New Scheme", fontSize = 20.sp) },
        text = {
            Column(
                modifier = Modifier.padding(spacing.md).width(500.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                // Scheme Name
                androidx.compose.material3.OutlinedTextField(
                    value = viewModel.schemeName,
                    onValueChange = { viewModel.schemeName = it },
                    label = { Text("Scheme Name *") },
                    placeholder = { Text("Enter scheme name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = viewModel.schemeName.isBlank()
                )

                // Scheme Code
                androidx.compose.material3.OutlinedTextField(
                    value = viewModel.schemeCode,
                    onValueChange = { viewModel.schemeCode = it },
                    label = { Text("Scheme Code") },
                    placeholder = { Text("Auto-generated or enter manually") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )

                // Description
                androidx.compose.material3.OutlinedTextField(
                    value = viewModel.description,
                    onValueChange = { viewModel.description = it },
                    label = { Text("Description") },
                    placeholder = { Text("Enter description") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3,
                )

                // Date Range
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    androidx.compose.material3.OutlinedTextField(
                        value = viewModel.startDate,
                        onValueChange = { viewModel.startDate = it },
                        label = { Text("Start Date *") },
                        placeholder = { Text("DD/MM/YYYY") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        isError = viewModel.startDate.isBlank()
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = viewModel.endDate,
                        onValueChange = { viewModel.endDate = it },
                        label = { Text("End Date *") },
                        placeholder = { Text("DD/MM/YYYY") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        isError = viewModel.endDate.isBlank()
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

                // Scheme Details Section
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = spacing.lg))
                Text(text = "Scheme Details", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                // Add detail button
                Button(onClick = { /* Show add detail dialog */ }) {
                    Text("Add Detail Item")
                }

                // Details list
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    items(viewModel.details.value) { detail ->
                        DetailRow(detail = detail)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (isEditing) {
                    viewModel.updateScheme(viewModel.editingSchemeId!!)
                } else {
                    viewModel.createScheme()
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
fun DetailRow(
    detail: com.resb.agencyonline.data.models.SchemeDetailsResponse,
) {
    val spacing = rememberResponsiveSpacing()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = detail.productName ?: "", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(text = "Discount: ${detail.discountPercent}% | Free: ${detail.freeQty} | Min: ${detail.minQty}", fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SchemeDetailDialog(
    viewModel: SchemeViewModel,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = { Text(text = "Scheme Details", fontSize = 20.sp) },
        text = {
            Column(
                modifier = Modifier.padding(spacing.md).width(500.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                when (val current = detailState) {
                    is SchemeViewModel.DetailState.Loading -> {
                        androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.fillMaxWidth().padding(spacing.lg))
                    }
                    is SchemeViewModel.DetailState.Success -> {
                        val scheme = current.scheme
                        val details = current.details

                        // Scheme header
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            androidx.compose.foundation.layout.Box(modifier = Modifier.padding(spacing.lg)) {
                                Column(
                                    horizontalAlignment = Alignment.Start,
                                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                                ) {
                                    Text(text = scheme.scheme_name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text(text = "Code: ${scheme.scheme_id}", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text(text = "Period: - ", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                                    Text(text = scheme.full_name, fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }

                        // Details list
                        if (details.isEmpty()) {
                            Text(text = "No details configured", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth().padding(spacing.lg))
                        } else {
                            androidx.compose.foundation.lazy.LazyColumn(
                                modifier = Modifier.fillMaxWidth().height(300.dp),
                                verticalArrangement = Arrangement.spacedBy(spacing.xs)
                            ) {
                                items(details) { detail ->
                                    DetailRow(detail = detail)
                                }
                            }
                        }
                    }
                    is SchemeViewModel.DetailState.Error -> {
                        Text(text = "Error: ${current.message}", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth().padding(spacing.lg))
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

// Extension to convert Scheme to row

fun Scheme.toRow(): SchemeRow {
    return SchemeRow(
        id = scheme_id.toLongOrNull() ?: 0,
        name = scheme_name,
        code = scheme_id,
        startDate = "",
        endDate = "",
        detailCount = 0, // Would need to fetch
        isActive = is_active,
    )
}
