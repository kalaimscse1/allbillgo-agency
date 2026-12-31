package com.resb.agencyonline.presentation.ui.components

import androidx.compose.material.icons.filled.*

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import kotlin.math.max
import kotlin.math.min
import androidx.compose.ui.draw.rotate
import com.resb.agencyonline.presentation.theme.SpacingValues
import com.resb.agencyonline.presentation.theme.rememberResponsiveSpacing

@Composable
private fun Table(
    modifier: Modifier,
    density: TableDensity,
    content: @Composable ColumnScope.() -> Unit,
) {
    val rowSpacing = when (density) {
        TableDensity.Compact -> 0.dp
        TableDensity.Comfortable -> 1.dp
        TableDensity.Spacious -> 2.dp
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(rowSpacing),
        content = content,
    )
}

@Composable
private fun TableRow(
    modifier: Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
private fun TableCell(
    modifier: Modifier,
    columnIndex: Int,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        content()
    }
}

@Composable
fun <T> ResponsiveDataTable(
    columns: List<DataColumn<T>>,
    data: List<T>,
    onRowClick: ((T) -> Unit)? = null,
    onSelectionChange: ((List<T>) -> Unit)? = null,
    selectedItems: List<T> = emptyList(),
    isLoading: Boolean = false,
    emptyMessage: String = "No data available",
    modifier: Modifier = Modifier,
    showSelection: Boolean = false,
    sortColumn: DataColumn<T>? = null,
    sortAscending: Boolean = true,
    onSort: ((DataColumn<T>, Boolean) -> Unit)? = null,
    rowActions: ((T) -> List<RowAction>)? = null,
    stickyHeader: Boolean = true,
    density: TableDensity = TableDensity.Comfortable,
) {
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp
    val spacing = rememberResponsiveSpacing()

    val columnWidths = remember(columns, data, isCompact) {
        calculateColumnWidths(columns, data, isCompact)
    }

    val scrollState = rememberScrollState()

    Column(modifier = modifier.fillMaxSize()) {
        // Toolbar
        if (showSelection && selectedItems.isNotEmpty()) {
            SelectionToolbar(
                selectedCount = selectedItems.size,
                onClearSelection = { onSelectionChange?.invoke(emptyList()) },
                spacing = spacing
            )
        }

        // Table
        Box(modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
        ) {
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (data.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Inbox,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp).padding(bottom = spacing.md)
                        )
                        Text(
                            text = emptyMessage,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                Table(
                    modifier = Modifier.fillMaxWidth(),
                    density = density
                ) {
                    // Header
                    TableRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    ) {
                        if (showSelection) {
                            TableCell(
                                modifier = Modifier
                                    .width(columnWidths[0])
                                    .padding(spacing.md),
                                columnIndex = -1
                            ) {
                                Checkbox(
                                    checked = data.all { it in selectedItems },
                                    onCheckedChange = { checked ->
                                        onSelectionChange?.invoke(if (checked) data else emptyList())
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = MaterialTheme.colorScheme.primary,
                                        uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }

                        columns.forEachIndexed { index, column ->
                            TableCell(
                                modifier = Modifier
                                    .width(if (showSelection) columnWidths[index + 1] else columnWidths[index])
                                    .padding(spacing.md)
                                    .fillMaxWidth(),
                                columnIndex = index
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = column.header,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = if (isCompact) 12.sp else 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (column.sortable && onSort != null) {
                                        val isSorted = sortColumn == column
                                        IconButton(onClick = { onSort(column, !sortAscending) }) {
                                            Icon(
                                                imageVector = if (isSorted) {
                                                    if (sortAscending)
                                                        androidx.compose.material.icons.Icons.Default.ArrowUpward
                                                    else
                                                        androidx.compose.material.icons.Icons.Default.ArrowDownward
                                                } else {
                                                    androidx.compose.material.icons.Icons.Default.ArrowUpward
                                                },
                                                contentDescription = if (isSorted) {
                                                    if (sortAscending) "Sort descending" else "Sort ascending"
                                                } else "Sort",
                                                tint = if (isSorted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .padding(start = spacing.xs)
                                                    .rotate(if (isSorted && !sortAscending) 180f else 0f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (rowActions != null) {
                            TableCell(
                                modifier = Modifier
                                    .width(56.dp)
                                    .padding(spacing.md),
                                columnIndex = columns.size + (if (showSelection) 1 else 0)
                            ) {
                                Text(
                                    text = "Actions",
                                    fontWeight = FontWeight.Medium,
                                    fontSize = if (isCompact) 12.sp else 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Rows
                    data.forEachIndexed { rowIndex, item ->
                        val isSelected = item in selectedItems
                        val rowColor = when {
                            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            rowIndex % 2 == 0 -> MaterialTheme.colorScheme.surface
                            else -> MaterialTheme.colorScheme.surfaceContainerLowest
                        }

                        TableRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowColor)
                                .clip(RoundedCornerShape(0.dp))
                                .then(if (onRowClick != null || rowActions != null) {
                                    Modifier
                                        .fillMaxWidth()
                                        .pointerInput(Unit) {
                                            detectTapGestures(onTap = { onRowClick?.invoke(item) })
                                        }
                                } else Modifier)
                        ) {
                            if (showSelection) {
                                TableCell(
                                    modifier = Modifier
                                        .width(columnWidths[0])
                                        .padding(spacing.md),
                                    columnIndex = -1
                                ) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            val newSelection = if (checked) selectedItems + item else selectedItems - item
                                            onSelectionChange?.invoke(newSelection)
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MaterialTheme.colorScheme.primary,
                                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }

                            columns.forEachIndexed { index, column ->
                                TableCell(
                                    modifier = Modifier
                                        .width(if (showSelection) columnWidths[index + 1] else columnWidths[index])
                                        .padding(spacing.md)
                                        .fillMaxWidth(),
                                    columnIndex = index
                                ) {
                                    column.cellContent(item)
                                }
                            }

                            if (rowActions != null) {
                                TableCell(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .padding(spacing.md),
                                    columnIndex = columns.size + (if (showSelection) 1 else 0)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val actions = rowActions(item)
                                        if (actions.size == 1) {
                                            IconButton(onClick = actions[0].onClick) {
                                                Icon(
                                                    imageVector = actions[0].icon,
                                                    contentDescription = actions[0].label,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        } else if (actions.isNotEmpty()) {
                                            DropdownMenuButton(actions = actions)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pagination info
        if (!isLoading && data.isNotEmpty()) {
            TablePaginationInfo(
                itemCount = data.size,
                spacing = spacing
            )
        }
    }
}

@Composable
private fun SelectionToolbar(
    selectedCount: Int,
    onClearSelection: () -> Unit,
    spacing: SpacingValues,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md, vertical = spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$selectedCount selected",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            TextButton(onClick = onClearSelection) {
                Text(text = "Clear selection", color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun TablePaginationInfo(
    itemCount: Int,
    spacing: SpacingValues,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Showing $itemCount items",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DropdownMenuButton(actions: List<RowAction>) {
    var expanded by remember { mutableStateOf(false) }
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        properties = PopupProperties(focusable = true)
    ) {
        actions.forEach { action ->
            DropdownMenuItem(
                text = { Text(text = action.label) },
                leadingIcon = { Icon(imageVector = action.icon, contentDescription = null) },
                onClick = {
                    action.onClick()
                    expanded = false
                }
            )
        }
    }
    IconButton(onClick = { expanded = !expanded }) {
        Icon(
            imageVector = androidx.compose.material.icons.Icons.Default.MoreVert,
            contentDescription = "More actions",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

data class DataColumn<T>(
    val header: String,
    val cellContent: @Composable (T) -> Unit,
    val sortable: Boolean = false,
    val width: Dp? = null,
    val minWidth: Dp = 80.dp,
    val maxWidth: Dp? = null,
    val alignment: Alignment.Horizontal = Alignment.Start,
)

data class RowAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
    val isDestructive: Boolean = false,
)

enum class TableDensity {
    Compact,
    Comfortable,
    Spacious,
}

fun <T> calculateColumnWidths(
    columns: List<DataColumn<T>>,
    data: List<T>,
    isCompact: Boolean
): List<Dp> {
    return columns.map { column ->
        column.width ?: column.minWidth
    }
}

// Paginated Data Table with built-in pagination
@Composable
fun <T> PaginatedDataTable(
    columns: List<DataColumn<T>>,
    data: List<T>,
    currentPage: Int,
    totalPages: Int,
    hasMore: Boolean,
    onPageChange: (Int) -> Unit,
    onRowClick: ((T) -> Unit)? = null,
    onSelectionChange: ((List<T>) -> Unit)? = null,
    selectedItems: List<T> = emptyList(),
    isLoading: Boolean = false,
    emptyMessage: String = "No data available",
    modifier: Modifier = Modifier,
    showSelection: Boolean = false,
    sortColumn: DataColumn<T>? = null,
    sortAscending: Boolean = true,
    onSort: ((DataColumn<T>, Boolean) -> Unit)? = null,
    rowActions: ((T) -> List<RowAction>)? = null,
) {
    val spacing = rememberResponsiveSpacing()

    Column(modifier = modifier.fillMaxSize()) {
        ResponsiveDataTable(
            columns = columns,
            data = data,
            onRowClick = onRowClick,
            onSelectionChange = onSelectionChange,
            selectedItems = selectedItems,
            isLoading = isLoading,
            emptyMessage = emptyMessage,
            modifier = Modifier.weight(1f),
            showSelection = showSelection,
            sortColumn = sortColumn,
            sortAscending = sortAscending,
            onSort = onSort,
            rowActions = rowActions,
        )

        // Pagination controls
        if (totalPages > 1) {
            PaginationControls(
                currentPage = currentPage,
                totalPages = totalPages,
                hasMore = hasMore,
                onPageChange = onPageChange,
                spacing = spacing
            )
        }
    }
}

@Composable
fun PaginationControls(
    currentPage: Int,
    totalPages: Int,
    hasMore: Boolean,
    onPageChange: (Int) -> Unit,
    spacing: SpacingValues,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { onPageChange(0) },
            enabled = currentPage > 0
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.FirstPage,
                contentDescription = "First page"
            )
        }
        IconButton(
            onClick = { onPageChange(currentPage - 1) },
            enabled = currentPage > 0
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.ChevronLeft,
                contentDescription = "Previous page"
            )
        }

        // Page numbers
        val startPage = max(0, currentPage - 2)
        val endPage = min(totalPages - 1, currentPage + 2)

        if (startPage > 0) {
            Text(text = "1", fontSize = 14.sp, modifier = Modifier.padding(horizontal = spacing.xs))
            if (startPage > 1) {
                Text(text = "...", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = spacing.xs))
            }
        }

        for (page in startPage..endPage) {
            val isCurrent = page == currentPage
            Text(
                text = "${page + 1}",
                fontSize = 14.sp,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(horizontal = spacing.xs, vertical = spacing.xs)
                    .background(if (isCurrent) MaterialTheme.colorScheme.primaryContainer else Color.Transparent, shape = MaterialTheme.shapes.small)
                    .widthIn(min = 32.dp)
                    .clickable { onPageChange(page) }
                    .padding(horizontal = spacing.xs)
            )
        }

        if (endPage < totalPages - 1) {
            if (endPage < totalPages - 2) {
                Text(text = "...", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = spacing.xs))
            }
            Text(text = "$totalPages", fontSize = 14.sp, modifier = Modifier.padding(horizontal = spacing.xs))
        }

        IconButton(
            onClick = { onPageChange(currentPage + 1) },
            enabled = currentPage < totalPages - 1 || hasMore
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.ChevronRight,
                contentDescription = "Next page"
            )
        }
        IconButton(
            onClick = { onPageChange(totalPages - 1) },
            enabled = currentPage < totalPages - 1
        ) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.LastPage,
                contentDescription = "Last page"
            )
        }
    }
}