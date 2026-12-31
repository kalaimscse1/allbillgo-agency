package com.resb.agencyonline.presentation.ui.screens.admin
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.data.models.MenuItemResponse
import com.resb.agencyonline.presentation.ui.components.DataColumn
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.viewmodel.MenuViewModel

@Composable
fun MenuManagementScreen(viewModel: MenuViewModel = org.koin.compose.koinInject()) {
    val menusState by viewModel.menuListState.collectAsStateWithLifecycle()
    val itemsState by viewModel.menuItemState.collectAsStateWithLifecycle()
    val menuForm by viewModel.menuFormState.collectAsStateWithLifecycle()
    val itemForm by viewModel.menuItemFormState.collectAsStateWithLifecycle()
    val menus = (menusState as? MenuViewModel.MenuListState.Success)?.menus.orEmpty()
    var selectedMenu by remember { mutableStateOf<String?>(null) }
    var showMenuDialog by remember { mutableStateOf(false) }
    var showItemDialog by remember { mutableStateOf(false) }
    var menuPicker by remember { mutableStateOf(false) }
    var editingItemId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(menusState) {
        if (selectedMenu == null) {
            selectedMenu = menus.firstOrNull()?.id
            selectedMenu?.toLongOrNull()?.let(viewModel::loadMenuItems)
        }
    }
    LaunchedEffect(menuForm) {
        if (menuForm is MenuViewModel.FormState.Success) showMenuDialog = false
    }
    LaunchedEffect(itemForm) {
        if (itemForm is MenuViewModel.FormState.Success) showItemDialog = false
    }

    val columns = remember {
        listOf(
            DataColumn<MenuItemResponse>("Item", { Text(it.menuItemName) }, width = 220.dp),
            DataColumn<MenuItemResponse>("Category", { Text(it.categoryName.orEmpty()) }, width = 140.dp),
            DataColumn<MenuItemResponse>("Price", { Text(it.price.toString()) }, width = 100.dp),
            DataColumn<MenuItemResponse>("Type", { Text(if (it.isVeg) "Vegetarian" else "Non-vegetarian") }, width = 150.dp),
            DataColumn<MenuItemResponse>("Status", { Text(if (it.isActive) "Active" else "Inactive") }, width = 100.dp),
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Menu Management",
                actions = {
                    IconButton(onClick = { viewModel.clearMenuForm(); showMenuDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add menu")
                    }
                },
            )
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.foundation.layout.Box {
                    TextButton(onClick = { menuPicker = true }) {
                        Text(menus.firstOrNull { it.id == selectedMenu }?.menuName ?: "Select menu")
                    }
                    DropdownMenu(menuPicker, { menuPicker = false }) {
                        menus.forEach { menu ->
                            DropdownMenuItem(
                                text = { Text(menu.menuName) },
                                onClick = {
                                    selectedMenu = menu.id
                                    menu.id.toLongOrNull()?.let(viewModel::loadMenuItems)
                                    menuPicker = false
                                },
                            )
                        }
                    }
                }
                Button(
                    enabled = selectedMenu != null,
                    onClick = {
                        editingItemId = null
                        viewModel.currentMenuId = selectedMenu?.toLongOrNull() ?: 0
                        viewModel.clearMenuItemForm()
                        showItemDialog = true
                    },
                ) { Text("Add item") }
            }
            when (val state = menusState) {
                is MenuViewModel.MenuListState.Loading -> CircularProgressIndicator(Modifier.padding(24.dp))
                is MenuViewModel.MenuListState.Error -> Text(state.message, Modifier.padding(24.dp), color = MaterialTheme.colorScheme.error)
                is MenuViewModel.MenuListState.Success -> when (val itemState = itemsState) {
                is MenuViewModel.MenuItemState.Loading -> {
                    if (selectedMenu == null) Text("Create a menu to add menu items", Modifier.padding(24.dp))
                    else CircularProgressIndicator(Modifier.padding(24.dp))
                }
                    is MenuViewModel.MenuItemState.Error -> Text(itemState.message, Modifier.padding(24.dp), color = MaterialTheme.colorScheme.error)
                    is MenuViewModel.MenuItemState.Success -> PaginatedDataTable(
                        columns = columns,
                        data = itemState.items,
                        currentPage = itemState.currentPage,
                        totalPages = itemState.currentPage + if (itemState.hasMore) 2 else 1,
                        hasMore = itemState.hasMore,
                        onPageChange = { page ->
                            if (page > itemState.currentPage) viewModel.loadMoreMenuItems()
                            else selectedMenu?.toLongOrNull()?.let(viewModel::loadMenuItems)
                        },
                        rowActions = { item ->
                            listOf(
                                RowAction("Edit", Icons.Default.Edit, {
                                    item.id.toLongOrNull()?.let {
                                        editingItemId = it
                                        viewModel.populateFromMenuItem(item)
                                        showItemDialog = true
                                    }
                                }),
                                RowAction("Delete", Icons.Default.Delete, {
                                    item.id.toLongOrNull()?.let { id -> viewModel.deleteMenuItem(id) {
                                        selectedMenu?.toLongOrNull()?.let(viewModel::loadMenuItems)
                                    } }
                                }, isDestructive = true),
                            )
                        },
                        emptyMessage = "No items in this menu",
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (showMenuDialog) {
        AlertDialog(
            onDismissRequest = { showMenuDialog = false; viewModel.clearMenuForm() },
            title = { Text("Add menu") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(viewModel.menuName, { viewModel.menuName = it }, label = { Text("Menu name") })
                    OutlinedTextField(viewModel.menuDescription, { viewModel.menuDescription = it }, label = { Text("Description") })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Active")
                        Switch(viewModel.menuIsActive, { viewModel.menuIsActive = it })
                    }
                    FormMessage(menuForm)
                }
            },
            confirmButton = { Button(onClick = viewModel::createMenu) { Text("Create") } },
            dismissButton = { TextButton(onClick = { showMenuDialog = false }) { Text("Cancel") } },
        )
    }
    if (showItemDialog) {
        AlertDialog(
            onDismissRequest = { showItemDialog = false; viewModel.clearMenuItemForm() },
            title = { Text(if (editingItemId == null) "Add menu item" else "Edit menu item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(viewModel.menuItemName, { viewModel.menuItemName = it }, label = { Text("Item name") })
                    OutlinedTextField(
                        viewModel.price.toString(),
                        { viewModel.price = it.toDoubleOrNull() ?: 0.0 },
                        label = { Text("Price") },
                    )
                    OutlinedTextField(viewModel.description, { viewModel.description = it }, label = { Text("Description") })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Vegetarian")
                        Switch(viewModel.isVeg, { viewModel.isVeg = it })
                    }
                    FormMessage(itemForm)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val id = editingItemId
                    if (id == null) viewModel.createMenuItem() else viewModel.updateMenuItem(id)
                }) { Text(if (editingItemId == null) "Create" else "Save") }
            },
            dismissButton = { TextButton(onClick = { showItemDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun FormMessage(state: MenuViewModel.FormState) {
    when (state) {
        is MenuViewModel.FormState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
        is MenuViewModel.FormState.Invalid -> Text(state.errors.values.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error)
        else -> Unit
    }
}
