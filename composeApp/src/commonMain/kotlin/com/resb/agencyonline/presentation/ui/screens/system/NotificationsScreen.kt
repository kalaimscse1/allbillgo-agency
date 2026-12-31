package com.resb.agencyonline.presentation.ui.screens.system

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
import com.resb.agencyonline.presentation.viewmodel.NotificationViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.resb.agencyonline.data.models.NotificationResponse
@Composable
fun NotificationsScreen(
    viewModel: NotificationViewModel = org.koin.compose.koinInject(),
) {
    val spacing = rememberResponsiveSpacing()
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp

    // Observe view model state
    val listState by viewModel.listState.collectAsStateWithLifecycle()

    // Table columns
    val columns = remember { buildNotificationColumns() }

    // Toolbar actions
    val searchQuery = remember { mutableStateOf("") }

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
                title = "Notifications",
                onMenuClick = { /* Handled by scaffold */ },
                actions = {
                    Row(
                        modifier = Modifier.padding(end = spacing.md),
                        horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                    ) {
                        Button(onClick = { viewModel.markAllAsRead { viewModel.loadNotifications() } }) {
                            Text("Mark All Read")
                        }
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
                            placeholder = { Text("Search notifications...") },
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
                    is NotificationViewModel.ListState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator()
                        }
                    }
                    is NotificationViewModel.ListState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(spacing.md)
                            ) {
                                Text(text = "Error: ${current.message}", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                                Button(onClick = { viewModel.loadNotifications() }) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                    is NotificationViewModel.ListState.Success -> {
                        PaginatedDataTable(
                            columns = columns,
                            data = current.notifications.map { it.toRow() }.filter {
                                it.title.contains(searchQuery.value, ignoreCase = true) ||
                                    it.message.contains(searchQuery.value, ignoreCase = true)
                            },
                            currentPage = current.currentPage,
                            totalPages = if (current.hasMore) current.currentPage + 2 else current.currentPage + 1,
                            hasMore = current.hasMore,
                            onPageChange = { page ->
                                if (page > current.currentPage) viewModel.loadMoreNotifications()
                                else viewModel.loadNotifications()
                            },
                            onRowClick = { row ->
                                viewModel.markAsRead(row.id) { viewModel.loadNotifications() }
                            },
                            isLoading = false,
                            emptyMessage = "No notifications",
                            showSelection = false,
                            rowActions = { row ->
                                if (!row.isRead) {
                                    listOf(
                                        RowAction("Mark Read", Icons.Default.Check, { viewModel.markAsRead(row.id) { viewModel.loadNotifications() } }),
                                    )
                                } else {
                                    listOf()
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun buildNotificationColumns(): List<DataColumn<NotificationRow>> {
    return listOf(
        DataColumn(
            header = "Title",
            cellContent = { row ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = row.title,
                        fontSize = 13.sp,
                        fontWeight = if (!row.isRead) FontWeight.Bold else FontWeight.Normal
                    )
                    Text(
                        text = row.message,
                        fontSize = 12.sp,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            },
            sortable = true,
            width = 300.dp
        ),
        DataColumn(
            header = "Type",
            cellContent = { row ->
                AssistChip(
                    onClick = {},
                    label = { Text(text = row.type, fontSize = 11.sp) },
                    colors = androidx.compose.material3.AssistChipDefaults.assistChipColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                    )
                )
            },
            width = 100.dp
        ),
        DataColumn(
            header = "Time",
            cellContent = { row ->
                Text(text = row.time, fontSize = 13.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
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

data class NotificationRow(
    val id: Long,
    val title: String,
    val message: String,
    val type: String,
    val time: String,
    val isRead: Boolean,
) {
    @Composable
    fun getStatus(): Pair<String, Color> {
        return if (isRead) {
            "Read" to androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            "Unread" to androidx.compose.material3.MaterialTheme.colorScheme.primary
        }
    }
}

// Extension to convert Notification to row

fun NotificationResponse.toRow(): NotificationRow {
    return NotificationRow(
        id = id ?: 0,
        title = title ?: "",
        message = message ?: "",
        type = type ?: "INFO",
        time = createdAt ?: "",
        isRead = isRead ?: false,
    )
}
