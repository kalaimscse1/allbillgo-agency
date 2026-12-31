package com.resb.agencyonline.presentation.ui.screens.admin
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.data.models.TblStaff
import com.resb.agencyonline.presentation.ui.components.DataColumn
import com.resb.agencyonline.presentation.ui.components.PaginatedDataTable
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.RowAction
import com.resb.agencyonline.presentation.viewmodel.StaffViewModel
import kotlinx.coroutines.delay

@Composable
fun StaffManagementScreen(viewModel: StaffViewModel = org.koin.compose.koinInject()) {
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val roles by viewModel.roles.collectAsStateWithLifecycle()
    val branches by viewModel.branches.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var search by remember { mutableStateOf(viewModel.searchQuery.orEmpty()) }
    var showForm by remember { mutableStateOf(false) }
    var selectedStaff by remember { mutableStateOf<StaffRow?>(null) }

    LaunchedEffect(search) {
        delay(300)
        viewModel.searchQuery = search.ifBlank { null }
        viewModel.loadStaff()
    }
    LaunchedEffect(formState) {
        when (val state = formState) {
            is StaffViewModel.FormState.Success -> showForm = false
            is StaffViewModel.FormState.Error -> snackbar.showSnackbar(state.message)
            else -> Unit
        }
    }

    val columns = remember {
        listOf(
            DataColumn<StaffRow>("Name", { Text(it.name) }, width = 180.dp),
            DataColumn<StaffRow>("Mobile", { Text(it.mobile) }, width = 130.dp),
            DataColumn<StaffRow>("Email", { Text(it.email) }, width = 200.dp),
            DataColumn<StaffRow>("Role", { Text(it.role) }, width = 140.dp),
            DataColumn<StaffRow>("Branch", { Text(it.branch) }, width = 140.dp),
            DataColumn<StaffRow>("Status", { Text(if (it.active) "Active" else "Inactive") }, width = 100.dp),
        )
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Staff Management",
                actions = {
                    IconButton(onClick = { viewModel.clearForm(); showForm = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add staff")
                    }
                },
            )
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Search staff") },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                singleLine = true,
            )
            when (val current = listState) {
                is StaffViewModel.ListState.Loading -> CircularProgressIndicator(Modifier.padding(24.dp))
                is StaffViewModel.ListState.Error -> Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(current.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::loadStaff) { Text("Retry") }
                }
                is StaffViewModel.ListState.Success -> PaginatedDataTable(
                    columns = columns,
                    data = current.staff.map(TblStaff::toStaffRow),
                    currentPage = current.currentPage,
                    totalPages = current.currentPage + if (current.hasMore) 2 else 1,
                    hasMore = current.hasMore,
                    onPageChange = { page ->
                        if (page > current.currentPage) viewModel.loadMoreStaff()
                        else viewModel.loadStaff()
                    },
                    onRowClick = { selectedStaff = it },
                    rowActions = { staff ->
                        listOf(
                            RowAction("View", Icons.Default.Visibility, { selectedStaff = staff }),
                            RowAction("Edit", Icons.Default.Edit, {
                                viewModel.editStaff(staff.id)
                                showForm = true
                            }),
                            RowAction("Delete", Icons.Default.Delete, {
                                viewModel.deleteStaff(staff.id) { viewModel.loadStaff() }
                            }, isDestructive = true),
                        )
                    },
                    emptyMessage = "No staff members found",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
            SnackbarHost(snackbar)
        }
    }

    if (showForm) {
        StaffDialog(
            viewModel = viewModel,
            roles = roles,
            branches = branches,
            onDismiss = { showForm = false; viewModel.clearForm() },
        )
    }
    selectedStaff?.let { staff ->
        AlertDialog(
            onDismissRequest = { selectedStaff = null },
            title = { Text(staff.name) },
            text = { Text("Mobile: ${staff.mobile}\nEmail: ${staff.email}\nRole: ${staff.role}\nBranch: ${staff.branch}") },
            confirmButton = { TextButton(onClick = { selectedStaff = null }) { Text("Close") } },
        )
    }
}

private data class StaffRow(
    val id: String,
    val name: String,
    val mobile: String,
    val email: String,
    val role: String,
    val branch: String,
    val active: Boolean,
)

private fun TblStaff.toStaffRow() = StaffRow(
    id = staff_id,
    name = staff_name,
    mobile = contact_no.orEmpty(),
    email = "",
    role = role.orEmpty(),
    branch = "",
    active = true,
)

@Composable
private fun StaffDialog(
    viewModel: StaffViewModel,
    roles: List<com.resb.agencyonline.data.models.RoleResponse>,
    branches: List<com.resb.agencyonline.data.models.BranchResponse>,
    onDismiss: () -> Unit,
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    var roleMenu by remember { mutableStateOf(false) }
    var branchMenu by remember { mutableStateOf(false) }
    val editing = viewModel.editingStaffId != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editing) "Edit staff" else "Add staff") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.width(450.dp)) {
                OutlinedTextField(viewModel.staffName, { viewModel.staffName = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(viewModel.email, { viewModel.email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(viewModel.mobile, { viewModel.mobile = it }, label = { Text("Mobile") }, modifier = Modifier.fillMaxWidth())
                if (!editing) {
                    OutlinedTextField(viewModel.password, { viewModel.password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth())
                }
                androidx.compose.foundation.layout.Box {
                    TextButton(onClick = { roleMenu = true }) {
                        Text(roles.firstOrNull { it.id.toLongOrNull() == viewModel.roleId }?.roleName ?: "Select role")
                    }
                    DropdownMenu(roleMenu, { roleMenu = false }) {
                        roles.forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role.roleName) },
                                onClick = { role.id.toLongOrNull()?.let { viewModel.roleId = it }; roleMenu = false },
                            )
                        }
                    }
                }
                androidx.compose.foundation.layout.Box {
                    TextButton(onClick = { branchMenu = true }) {
                        Text(branches.firstOrNull { it.id == viewModel.branchId }?.branchName ?: "Select branch")
                    }
                    DropdownMenu(branchMenu, { branchMenu = false }) {
                        branches.forEach { branch ->
                            DropdownMenuItem(
                                text = { Text(branch.branchName) },
                                onClick = { viewModel.branchId = branch.id; branchMenu = false },
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Active")
                    Switch(viewModel.isActive, { viewModel.isActive = it })
                }
                when (val state = formState) {
                    is StaffViewModel.FormState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
                    is StaffViewModel.FormState.Invalid -> Text(state.errors.values.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error)
                    else -> Unit
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (editing) viewModel.editingStaffId?.let(viewModel::updateStaff)
                else viewModel.createStaff()
            }) { Text(if (editing) "Update" else "Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
