package com.resb.agencyonline.presentation.ui.screens.inventory
import com.resb.agencyonline.data.models.*
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.TextButton
import androidx.compose.foundation.background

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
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
import com.resb.agencyonline.presentation.viewmodel.ProductViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import com.resb.agencyonline.data.models.InvProductMasterResponse
@Composable
fun ProductsScreen(
    viewModel: ProductViewModel = org.koin.compose.koinInject(),
) {
    val spacing = rememberResponsiveSpacing()
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp

    // Observe view model state
    val uiState by viewModel.listState.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val groups by viewModel.groups.collectAsStateWithLifecycle()
    val units by viewModel.units.collectAsStateWithLifecycle()
    val taxes by viewModel.taxes.collectAsStateWithLifecycle()

    // Table columns
    val columns = remember { buildProductColumns() }

    // Toolbar actions
    val showAddDialog = remember { mutableStateOf(false) }
    val exportPreview = remember { mutableStateOf<String?>(null) }
    var categoryMenu by remember { mutableStateOf(false) }
    var groupMenu by remember { mutableStateOf(false) }
    var taxMenu by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(viewModel.searchQuery.orEmpty()) }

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
                title = "Products",
                onMenuClick = { /* Handled by scaffold */ },
                actions = {
                    IconButton(onClick = { showAddDialog.value = true }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Product")
                    }
                    IconButton(onClick = { viewModel.importProducts() }) {
                        Icon(imageVector = Icons.Default.UploadFile, contentDescription = "Import")
                    }
                    IconButton(onClick = { exportPreview.value = viewModel.exportProducts() }) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = "Export")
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
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                viewModel.searchQuery = it
                            },
                            label = { Text("Search") },
                            placeholder = { Text("Search products...") },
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

                        com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { categoryMenu = true }) {
                            Text(text = "Category: ${categories.firstOrNull { it.id.toLongOrNull() == viewModel.categoryFilter }?.categoryName ?: "All"}")
                        }
                    }

                    if (!isCompact) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(spacing.md),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { groupMenu = true }) {
                                Text(text = "Group: ${groups.firstOrNull { it.id.toLongOrNull() == viewModel.groupFilter }?.categoryName ?: "All"}")
                            }
                            com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { taxMenu = true }) {
                                Text(text = "Tax: ${taxes.firstOrNull()?.taxName ?: "All"}")
                            }
                            com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { /* Status filter */ }) {
                                Text(text = "Status: ${viewModel.activeFilter?.let { if (it) "Active" else "Inactive" } ?: "All"}")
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
                    is ProductViewModel.ListState.Loading -> { }
                    is ProductViewModel.ListState.Error -> Text(current.message, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    is ProductViewModel.ListState.Success -> {
                        PaginatedDataTable(
                            columns = columns,
                            data = current.products.map { it.toRow() }.filter { row ->
                                val query = searchQuery.trim()
                                query.isBlank() || row.name.contains(query, ignoreCase = true) ||
                                    row.code.contains(query, ignoreCase = true)
                            },
                            currentPage = current.currentPage,
                            totalPages = current.currentPage + if (current.hasMore) 2 else 1,
                            hasMore = current.hasMore,
                            onPageChange = { page ->
                                if (page > current.currentPage) viewModel.loadMoreProducts()
                                else viewModel.loadProducts()
                            },
                            onRowClick = { row ->
                                viewModel.viewProductDetail(row.id)
                            },
                            isLoading = false,
                            emptyMessage = "No products found",
                            showSelection = true,
                            onSelectionChange = { selected -> viewModel.selectedProducts = selected.map { it.id } },
                            rowActions = { row ->
                                listOf(
                                    RowAction("View", Icons.Default.Visibility, { viewModel.viewProductDetail(row.id) }),
                                    RowAction("Edit", Icons.Default.Edit, { viewModel.editProduct(row.id); showAddDialog.value = true }),
                                    RowAction("Stock", Icons.Default.Inventory2, { viewModel.viewProductStock(row.id) }),
                                    RowAction("Delete", Icons.Default.Delete, { viewModel.deleteProduct(row.id) { viewModel.loadProducts() } }, isDestructive = true),
                                )
                            },
                        )
                    }
                }
            }
        }
    }

    // Add/Edit Product Dialog
    if (showAddDialog.value || viewModel.editingProduct != null) {
        ProductDialog(
            viewModel = viewModel,
            categories = categories,
            groups = groups,
            units = units,
            taxes = taxes,
            onDismiss = {
                showAddDialog.value = false
                viewModel.clearEditingProduct()
            },
        )
    }
    androidx.compose.material3.DropdownMenu(categoryMenu, { categoryMenu = false }) {
        androidx.compose.material3.DropdownMenuItem(
            text = { Text("All") },
            onClick = { viewModel.categoryFilter = null; categoryMenu = false; viewModel.loadProducts() },
        )
        categories.forEach { category ->
            androidx.compose.material3.DropdownMenuItem(
                text = { Text(category.categoryName) },
                onClick = { viewModel.categoryFilter = category.id.toLongOrNull(); categoryMenu = false; viewModel.loadProducts() },
            )
        }
    }
    androidx.compose.material3.DropdownMenu(groupMenu, { groupMenu = false }) {
        androidx.compose.material3.DropdownMenuItem(
            text = { Text("All") },
            onClick = { viewModel.groupFilter = null; groupMenu = false; viewModel.loadProducts() },
        )
        groups.forEach { group ->
            androidx.compose.material3.DropdownMenuItem(
                text = { Text(group.categoryName) },
                onClick = { viewModel.groupFilter = group.id.toLongOrNull(); groupMenu = false; viewModel.loadProducts() },
            )
        }
    }
    androidx.compose.material3.DropdownMenu(taxMenu, { taxMenu = false }) {
        taxes.forEach { tax ->
            androidx.compose.material3.DropdownMenuItem(
                text = { Text(tax.taxName) },
                onClick = { taxMenu = false },
            )
        }
    }
    exportPreview.value?.let { csv ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { exportPreview.value = null },
            title = { Text("Product CSV export") },
            text = { Text(csv) },
            confirmButton = { TextButton(onClick = { exportPreview.value = null }) { Text("Close") } },
        )
    }
}

private fun buildProductColumns(): List<DataColumn<ProductRow>> {
    return listOf(
        DataColumn(
            header = "Product",
            cellContent = { row ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Inventory, contentDescription = null, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(8.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(text = row.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(text = row.code, fontSize = 11.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            sortable = true,
            width = 200.dp
        ),
        DataColumn(
            header = "Category",
            cellContent = { row ->
                Text(text = row.category, fontSize = 13.sp)
            },
            sortable = true,
            width = 120.dp
        ),
        DataColumn(
            header = "Group",
            cellContent = { row ->
                Text(text = row.group, fontSize = 13.sp)
            },
            width = 120.dp
        ),
        DataColumn(
            header = "Unit",
            cellContent = { row ->
                Text(text = row.unit, fontSize = 13.sp)
            },
            width = 80.dp
        ),
        DataColumn(
            header = "Sale Rate",
            cellContent = { row ->
                Text(text = "â‚¹${row.saleRate}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
            },
            sortable = true,
            width = 100.dp,
            alignment = Alignment.End
        ),
        DataColumn(
            header = "Purchase Rate",
            cellContent = { row ->
                Text(text = "â‚¹${row.purchaseRate}", fontSize = 13.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.secondary)
            },
            width = 100.dp,
            alignment = Alignment.End
        ),
        DataColumn(
            header = "Stock",
            cellContent = { row ->
                val color = when {
                    row.stock <= 0 -> androidx.compose.material3.MaterialTheme.colorScheme.error
                    row.stock < row.minStock -> androidx.compose.material3.MaterialTheme.colorScheme.tertiary
                    else -> androidx.compose.material3.MaterialTheme.colorScheme.onSurface
                }
                Text(
                    text = row.stock.toString(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = color
                )
            },
            sortable = true,
            width = 80.dp,
            alignment = Alignment.End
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
            width = 100.dp
        ),
    )
}

data class ProductRow(
    val id: Long,
    val name: String,
    val code: String,
    val category: String,
    val group: String,
    val unit: String,
    val saleRate: Double,
    val purchaseRate: Double,
    val stock: Double,
    val minStock: Double,
    val imageUrl: String,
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
fun ProductDialog(
    viewModel: ProductViewModel,
    categories: List<com.resb.agencyonline.data.models.CategoryResponse>,
    groups: List<com.resb.agencyonline.data.models.CategoryResponse>,
    units: List<com.resb.agencyonline.data.models.UnitResponse>,
    taxes: List<com.resb.agencyonline.data.models.TaxResponse>,
    onDismiss: () -> Unit,
) {
    val spacing = rememberResponsiveSpacing()
    val isEditing = viewModel.editingProduct != null
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    var categoryMenu by remember { mutableStateOf(false) }
    var groupMenu by remember { mutableStateOf(false) }
    var unitMenu by remember { mutableStateOf(false) }
    var taxMenu by remember { mutableStateOf(false) }
    LaunchedEffect(formState) {
        if (formState is ProductViewModel.FormState.Success) onDismiss()
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = if (isEditing) "Edit Product" else "New Product", fontSize = 20.sp) },
        text = {
            Column(
                modifier = Modifier.padding(spacing.md).width(500.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.md)
            ) {
                // Basic Info Section
                Text(text = "Basic Information", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                androidx.compose.material3.OutlinedTextField(
                    value = viewModel.productName,
                    onValueChange = { viewModel.productName = it },
                    label = { Text("Product Name *") },
                    placeholder = { Text("Enter product name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = viewModel.productName.isBlank()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    androidx.compose.material3.OutlinedTextField(
                        value = viewModel.productCode,
                        onValueChange = { viewModel.productCode = it },
                        label = { Text("Product Code") },
                        placeholder = { Text("Auto-generated") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { categoryMenu = true }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = categories.firstOrNull { it.id.toLongOrNull() == viewModel.categoryId }?.categoryName ?: "Select Category")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                    com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { groupMenu = true }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = groups.firstOrNull { it.id.toLongOrNull() == viewModel.groupId }?.categoryName ?: "Select Group")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { unitMenu = true }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = units.firstOrNull { it.id == viewModel.unitId?.toString() }?.unitName ?: "Select Unit")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                    com.resb.agencyonline.presentation.ui.components.MenuButton(onClick = { taxMenu = true }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = taxes.firstOrNull()?.taxName ?: "Select Tax")
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }

                        androidx.compose.material3.DropdownMenu(categoryMenu, { categoryMenu = false }) {
                            categories.forEach { category ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(category.categoryName) },
                                    onClick = { viewModel.categoryId = category.id.toLongOrNull(); categoryMenu = false },
                                )
                            }
                        }
                        androidx.compose.material3.DropdownMenu(groupMenu, { groupMenu = false }) {
                            groups.forEach { group ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(group.categoryName) },
                                    onClick = { viewModel.groupId = group.id.toLongOrNull(); groupMenu = false },
                                )
                            }
                        }
                        androidx.compose.material3.DropdownMenu(unitMenu, { unitMenu = false }) {
                            units.forEach { unit ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(unit.unitName) },
                                    onClick = { viewModel.unitId = unit.id.toLongOrNull(); unitMenu = false },
                                )
                            }
                        }
                        androidx.compose.material3.DropdownMenu(taxMenu, { taxMenu = false }) {
                            taxes.forEach { tax ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(tax.taxName) },
                                    onClick = { viewModel.gstPercent = tax.taxPercent; taxMenu = false },
                                )
                            }
                        }
                    }
                }

                // Pricing Section
                Text(text = "Pricing & Stock", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = spacing.md))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    androidx.compose.material3.OutlinedTextField(
                        value = viewModel.saleRate.toString(),
                        onValueChange = { viewModel.saleRate = it.toDoubleOrNull() ?: 0.0 },
                        label = { Text("Sale Rate *") },
                        placeholder = { Text("0.00") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = viewModel.purchaseRate.toString(),
                        onValueChange = { viewModel.purchaseRate = it.toDoubleOrNull() ?: 0.0 },
                        label = { Text("Purchase Rate") },
                        placeholder = { Text("0.00") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    androidx.compose.material3.OutlinedTextField(
                        value = viewModel.minStockLevel.toString(),
                        onValueChange = { viewModel.minStockLevel = it.toDoubleOrNull() ?: 0.0 },
                        label = { Text("Min Stock Level") },
                        placeholder = { Text("0") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    )
                    androidx.compose.material3.OutlinedTextField(
                        value = viewModel.maxStockLevel.toString(),
                        onValueChange = { viewModel.maxStockLevel = it.toDoubleOrNull() ?: 0.0 },
                        label = { Text("Max Stock Level") },
                        placeholder = { Text("0") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    )
                }
                when (val state = formState) {
                    is ProductViewModel.FormState.Error -> Text(state.message, color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    is ProductViewModel.FormState.Invalid -> Text(state.errors.values.firstOrNull().orEmpty(), color = androidx.compose.material3.MaterialTheme.colorScheme.error)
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
                    viewModel.updateProduct()
                } else {
                    viewModel.createProduct()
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

// Extension to convert Product to row

fun InvProductMasterResponse.toRow(): ProductRow {
    return ProductRow(
        id = id.toLongOrNull() ?: 0,
        name = productName ?: "",
        code = productCode ?: "",
        category = categoryName ?: "",
        group = groupName ?: "",
        unit = unitName ?: "",
        saleRate = 0.0,
        purchaseRate = 0.0,
        stock = 0.0,
        minStock = minStockLevel ?: 0.0,
        imageUrl = "",
        isActive = isActive ?: true,
    )
}
