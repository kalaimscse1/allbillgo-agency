package com.resb.agencyonline.presentation.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.resb.agencyonline.data.models.TblBankDetails
import com.resb.agencyonline.data.models.TblGroupDetails
import com.resb.agencyonline.data.models.TblGroupRequest
import com.resb.agencyonline.data.models.TblLedgerDetails
import com.resb.agencyonline.data.models.TblLedgerRequest
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.viewmodel.FormState
import com.resb.agencyonline.presentation.viewmodel.LedgerMasterViewModel

@Composable
fun GroupManagementScreen(viewModel: LedgerMasterViewModel = org.koin.compose.koinInject()) {
    val state by viewModel.groups.collectAsState()
    val natures by viewModel.groupNatures.collectAsState()
    val formState by viewModel.formState.collectAsState()
    var query by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TblGroupDetails?>(null) }
    var deleting by remember { mutableStateOf<TblGroupDetails?>(null) }

    LaunchedEffect(Unit) { viewModel.loadGroups(); viewModel.loadGroupNatures() }
    LaunchedEffect(formState) {
        if (formState is FormState.Submitted) showEditor = false
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Groups",
                subtitle = "${state.items.size} groups",
                actions = {
                    IconButton(onClick = viewModel::loadGroups) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh groups")
                    }
                    IconButton(onClick = {
                        viewModel.resetFormState()
                        editing = null
                        showEditor = true
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Add group")
                    }
                },
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search groups") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true,
            )
            when {
                state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.error != null -> Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = viewModel::loadGroups) { Text("Retry") }
                }
                else -> {
                    val rows = state.items.filter {
                        it.group_name.contains(query, true) ||
                            it.group_fullname.contains(query, true) ||
                            it.group_nature.contains(query, true)
                    }
                    if (rows.isEmpty()) {
                        Text(
                            if (query.isBlank()) "No groups found" else "No matching groups found",
                            Modifier.padding(24.dp),
                        )
                    } else {
                        LazyColumn(
                            Modifier.fillMaxSize(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            items(rows, key = { it.group_id }) { group ->
                                GroupRow(
                                    group = group,
                                    parentName = state.items.firstOrNull { it.group_id == group.group_by }?.group_name
                                        ?: group.group_by,
                                    onEdit = { viewModel.resetFormState(); editing = group; showEditor = true },
                                    onDelete = { deleting = group },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        GroupEditorDialog(
            group = editing,
            groups = state.items,
            natures = natures,
            defaultOrder = viewModel.nextGroupOrder(),
            formState = formState,
            onDismiss = { showEditor = false },
            onSave = viewModel::saveGroup,
        )
    }
    deleting?.let { group ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete group?") },
            text = { Text("Delete ${group.group_name}? This cannot be undone.") },
            confirmButton = {
                Button(onClick = { viewModel.deleteGroup(group); deleting = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun GroupRow(
    group: TblGroupDetails,
    parentName: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(group.group_name, style = MaterialTheme.typography.titleMedium)
                Text(group.group_fullname, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${group.group_nature} · Parent: $parentName · Order ${group.group_order}" +
                        if (group.is_active) " · Active" else " · Inactive",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit group") }
            if (!group.is_default) {
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete group") }
            }
        }
    }
}

@Composable
private fun GroupEditorDialog(
    group: TblGroupDetails?,
    groups: List<TblGroupDetails>,
    natures: List<com.resb.agencyonline.data.models.TblGroupNature>,
    defaultOrder: Int,
    formState: FormState,
    onDismiss: () -> Unit,
    onSave: (TblGroupRequest, Boolean) -> Unit,
) {
    var name by remember(group) { mutableStateOf(group?.group_name.orEmpty()) }
    var fullName by remember(group) { mutableStateOf(group?.group_fullname.orEmpty()) }
    var order by remember(group, defaultOrder) { mutableStateOf(group?.group_order?.toString() ?: defaultOrder.toString()) }
    var subGroup by remember(group) { mutableStateOf(group?.sub_group.orEmpty()) }
    var nature by remember(group) { mutableStateOf(group?.group_nature.orEmpty()) }
    var grossProfit by remember(group) { mutableStateOf(group?.gross_profit ?: "NO") }
    var tamilText by remember(group) { mutableStateOf(group?.tamil_text.orEmpty()) }
    var parent by remember(group) { mutableStateOf(group?.group_by?.ifBlank { "Primary" } ?: "Primary") }
    var isDefault by remember(group) { mutableStateOf(group?.is_default ?: false) }
    var isActive by remember(group) { mutableStateOf(group?.is_active ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (group == null) "Add group" else "Edit group") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MasterTextField("Group name *", name) { name = it; fullName = it }
                MasterTextField("Description", fullName) { fullName = it }
                MasterTextField("Order", order, numeric = true) { order = it.filter(Char::isDigit) }
                MasterDropdown(
                    label = "Group nature *",
                    selectedValue = nature,
                    options = natures.map { it.g_nature_name to it.g_nature_name },
                    onSelected = { nature = it },
                )
                MasterDropdown(
                    label = "Parent group *",
                    selectedValue = parent,
                    options = listOf("Primary" to "Primary") + groups
                        .filter { it.group_id != group?.group_id }
                        .map { it.group_name to it.group_id },
                    onSelected = { parent = it },
                )
                MasterDropdown(
                    label = "Sub group",
                    selectedValue = subGroup,
                    options = listOf("Yes" to "YES", "No" to "NO"),
                    onSelected = { subGroup = it },
                )
                MasterDropdown(
                    label = "Gross profit effect",
                    selectedValue = grossProfit,
                    options = listOf("Yes" to "YES", "No" to "NO"),
                    onSelected = { grossProfit = it },
                )
                MasterTextField("Tamil text", tamilText) { tamilText = it }
                MasterSwitch("Default group", isDefault) { isDefault = it }
                MasterSwitch("Active", isActive) { isActive = it }
                FormMessage(formState)
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && nature.isNotBlank() &&
                    parent.isNotBlank() && formState !is FormState.Submitting,
                onClick = {
                    val request = TblGroupRequest(
                        group_id = group?.group_id.orEmpty(),
                        group_name = name.trim(),
                        group_fullname = fullName,
                        group_order = order.toIntOrNull() ?: 0,
                        sub_group = subGroup,
                        group_nature = nature,
                        gross_profit = grossProfit,
                        tamil_text = tamilText,
                        is_default = isDefault,
                        is_active = isActive,
                        group_by = parent,
                    )
                    onSave(request, group != null)
                },
            ) { Text(if (formState is FormState.Submitting) "Saving..." else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun LedgerMasterList(
    viewModel: LedgerMasterViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.ledgers.collectAsState()
    val groupsState by viewModel.groups.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val bank by viewModel.bankDetails.collectAsState()
    var query by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TblLedgerDetails?>(null) }
    var deleting by remember { mutableStateOf<TblLedgerDetails?>(null) }

    LaunchedEffect(Unit) { viewModel.loadLedgers(); viewModel.loadGroups() }
    LaunchedEffect(formState) {
        if (formState is FormState.Submitted) showEditor = false
    }
    LaunchedEffect(editing?.ledger_id, editing?.bank_details) {
        if (editing?.bank_details.equals("YES", ignoreCase = true)) {
            viewModel.loadBankDetails(editing?.ledger_name.orEmpty())
        }
    }

    Column(modifier.fillMaxSize()) {
        ResponsiveAppBar(
            title = "Ledger List",
            subtitle = "${state.items.size} ledgers",
            actions = {
                IconButton(onClick = viewModel::loadLedgers) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh ledgers")
                }
                IconButton(onClick = {
                    viewModel.resetFormState()
                    viewModel.clearBankDetails()
                    editing = null
                    showEditor = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add ledger")
                }
            },
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search ledgers") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            singleLine = true,
        )
        when {
            state.loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.error != null -> Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(state.error.orEmpty(), color = MaterialTheme.colorScheme.error)
                OutlinedButton(onClick = viewModel::loadLedgers) { Text("Retry") }
            }
            else -> {
                val rows = state.items.filter {
                    it.ledger_name.contains(query, true) ||
                        it.ledger_fullname.contains(query, true) ||
                        it.contact_no.contains(query, true) ||
                        it.group.group_name.contains(query, true)
                }
                if (rows.isEmpty()) {
                    Text(
                        if (query.isBlank()) "No ledgers found" else "No matching ledgers found",
                        Modifier.padding(24.dp),
                    )
                } else {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(rows, key = { it.ledger_id }) { ledger ->
                            LedgerMasterRow(
                                ledger = ledger,
                                onEdit = { viewModel.resetFormState(); editing = ledger; showEditor = true },
                                onDelete = { deleting = ledger },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        LedgerEditorDialog(
            ledger = editing,
            groups = groupsState.items,
            defaultOrder = viewModel.nextLedgerOrder(),
            loadedBank = bank,
            formState = formState,
            onDismiss = { showEditor = false },
            onSave = { request, bankDetails, bankExists ->
                viewModel.saveLedger(request, editing != null, bankDetails, bankExists)
            },
        )
    }
    deleting?.let { ledger ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete ledger?") },
            text = { Text("Delete ${ledger.ledger_name}? This cannot be undone.") },
            confirmButton = {
                Button(onClick = { viewModel.deleteLedger(ledger); deleting = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun LedgerMasterRow(ledger: TblLedgerDetails, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(ledger.ledger_name, style = MaterialTheme.typography.titleMedium)
                Text("${ledger.group.group_name} · ${ledger.ledger_fullname}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    listOf(ledger.contact_no, ledger.email, if (ledger.is_active) "Active" else "Inactive")
                        .filter(String::isNotBlank).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit ledger") }
            if (!ledger.is_default) {
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete ledger") }
            }
        }
    }
}

@Composable
private fun LedgerEditorDialog(
    ledger: TblLedgerDetails?,
    groups: List<TblGroupDetails>,
    defaultOrder: Int,
    loadedBank: TblBankDetails?,
    formState: FormState,
    onDismiss: () -> Unit,
    onSave: (TblLedgerRequest, TblBankDetails?, Boolean) -> Unit,
) {
    var name by remember(ledger) { mutableStateOf(ledger?.ledger_name.orEmpty()) }
    var fullName by remember(ledger) { mutableStateOf(ledger?.ledger_fullname.orEmpty()) }
    var order by remember(ledger, defaultOrder) { mutableStateOf(ledger?.order_by?.toString() ?: defaultOrder.toString()) }
    var groupId by remember(ledger, groups) { mutableStateOf(ledger?.group?.group_id ?: groups.firstOrNull()?.group_id.orEmpty()) }
    var address by remember(ledger) { mutableStateOf(ledger?.address.orEmpty()) }
    var address1 by remember(ledger) { mutableStateOf(ledger?.address1.orEmpty()) }
    var place by remember(ledger) { mutableStateOf(ledger?.place.orEmpty()) }
    var pincode by remember(ledger) { mutableStateOf(ledger?.pincode?.takeIf { it != 0 }?.toString().orEmpty()) }
    var country by remember(ledger) { mutableStateOf(ledger?.country ?: "India") }
    var contact by remember(ledger) { mutableStateOf(ledger?.contact_no.orEmpty()) }
    var secondaryContact by remember(ledger) { mutableStateOf(ledger?.secondary_contact.orEmpty()) }
    var email by remember(ledger) { mutableStateOf(ledger?.email.orEmpty()) }
    var gst by remember(ledger) { mutableStateOf(ledger?.gst_no.orEmpty()) }
    var pan by remember(ledger) { mutableStateOf(ledger?.pan_no.orEmpty()) }
    var stateCode by remember(ledger) { mutableStateOf(ledger?.state_code.orEmpty()) }
    var stateName by remember(ledger) { mutableStateOf(ledger?.state_name.orEmpty()) }
    var sac by remember(ledger) { mutableStateOf(ledger?.sac_code.orEmpty()) }
    var igst by remember(ledger) { mutableStateOf(ledger?.igst_status ?: "NO") }
    var opening by remember(ledger) { mutableStateOf(ledger?.opening_balance.orEmpty()) }
    var dueDate by remember(ledger) {
        mutableStateOf(ledger?.due_date.orEmpty().ifBlank { com.resb.agencyonline.core.time.currentLocalDate().toString() })
    }
    var bankFlag by remember(ledger) { mutableStateOf(ledger?.bank_details ?: "NO") }
    var tamil by remember(ledger) { mutableStateOf(ledger?.tamil_text.orEmpty()) }
    var distance by remember(ledger) { mutableStateOf(ledger?.distance?.takeIf { it != 0.0 }?.toString().orEmpty()) }
    var defaultFlag by remember(ledger) { mutableStateOf(ledger?.is_default ?: false) }
    var transactionType by remember(ledger) { mutableStateOf(ledger?.transaction_type ?: "DR") }
    var creditLimit by remember(ledger) { mutableStateOf(ledger?.credit_limit.orEmpty()) }
    var creditDays by remember(ledger) { mutableStateOf(ledger?.credit_days?.takeIf { it != 0L }?.toString().orEmpty()) }
    var scheme by remember(ledger) { mutableStateOf(ledger?.scheme.orEmpty()) }
    var active by remember(ledger) { mutableStateOf(ledger?.is_active ?: true) }
    var bankName by remember(ledger, loadedBank) { mutableStateOf(loadedBank?.bank_name.orEmpty()) }
    var accountNo by remember(ledger, loadedBank) { mutableStateOf(loadedBank?.account_no.orEmpty()) }
    var ifsc by remember(ledger, loadedBank) { mutableStateOf(loadedBank?.ifsc_code.orEmpty()) }
    var upi by remember(ledger, loadedBank) { mutableStateOf(loadedBank?.upi_id.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (ledger == null) "Add ledger" else "Edit ledger") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 600.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MasterTextField("Ledger name *", name) { name = it }
                MasterTextField("Ledger description", fullName) { fullName = it }
                MasterTextField("Order", order, numeric = true) { order = it.filter(Char::isDigit) }
                MasterDropdown(
                    label = "Ledger group *",
                    selectedValue = groupId,
                    options = groups.map { it.group_name to it.group_id },
                    onSelected = { groupId = it },
                )
                MasterTextField("Address", address) { address = it }
                MasterTextField("Address line 2", address1) { address1 = it }
                MasterTextField("Place", place) { place = it }
                MasterTextField("Pincode", pincode, numeric = true) { pincode = it.filter(Char::isDigit) }
                MasterTextField("Country", country) { country = it }
                MasterTextField("Contact number", contact) { contact = it.filter { char -> char.isDigit() || char == '+' } }
                MasterTextField("Secondary contact", secondaryContact) { secondaryContact = it }
                MasterTextField("Email", email) { email = it }
                MasterTextField("GST number", gst) { gst = it }
                MasterTextField("PAN number", pan) { pan = it }
                MasterTextField("State code", stateCode) { stateCode = it }
                MasterTextField("State name", stateName) { stateName = it }
                MasterTextField("SAC code", sac) { sac = it }
                MasterDropdown("IGST status", igst, listOf("Yes" to "YES", "No" to "NO")) { igst = it }
                MasterTextField("Opening balance", opening, numeric = true) { opening = it }
                MasterDropdown(
                    "Opening balance type",
                    transactionType,
                    listOf("Debit" to "DR", "Credit" to "CR"),
                ) { transactionType = it }
                MasterTextField("Due date (YYYY-MM-DD)", dueDate) { dueDate = it }
                MasterTextField("Credit limit", creditLimit, numeric = true) { creditLimit = it }
                MasterTextField("Credit days", creditDays, numeric = true) { creditDays = it.filter(Char::isDigit) }
                MasterTextField("Scheme", scheme) { scheme = it }
                MasterDropdown("Bank details", bankFlag, listOf("Yes" to "YES", "No" to "NO")) { bankFlag = it }
                if (bankFlag == "YES") {
                    MasterTextField("Bank name", bankName) { bankName = it }
                    MasterTextField("Account number", accountNo) { accountNo = it }
                    MasterTextField("IFSC code", ifsc) { ifsc = it.uppercase() }
                    MasterTextField("UPI ID", upi) { upi = it }
                }
                MasterTextField("Tamil text", tamil) { tamil = it }
                MasterTextField("Distance", distance, numeric = true) { distance = it }
                MasterSwitch("Default ledger", defaultFlag) { defaultFlag = it }
                MasterSwitch("Active", active) { active = it }
                FormMessage(formState)
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank() && groupId.isNotBlank() && formState !is FormState.Submitting,
                onClick = {
                    val request = TblLedgerRequest(
                        ledger_id = ledger?.ledger_id.orEmpty(),
                        ledger_name = name.trim(),
                        ledger_fullname = fullName,
                        order_by = order.toIntOrNull() ?: 0,
                        group_id = groupId,
                        address = address,
                        address1 = address1,
                        place = place,
                        pincode = pincode.toIntOrNull() ?: 0,
                        country = country,
                        contact_no = contact,
                        email = email,
                        gst_no = gst,
                        pan_no = pan,
                        state_code = stateCode,
                        state_name = stateName,
                        sac_code = sac,
                        igst_status = igst,
                        opening_balance = opening,
                        due_date = dueDate,
                        bank_details = bankFlag,
                        tamil_text = tamil,
                        distance = distance.toDoubleOrNull() ?: 0.0,
                        is_default = defaultFlag,
                        secondary_contact = secondaryContact,
                        credit_limit = creditLimit,
                        credit_days = creditDays.toLongOrNull() ?: 0L,
                        scheme = scheme,
                        is_active = active,
                        transaction_type = transactionType,
                    )
                    val bankDetails = if (bankFlag == "YES") TblBankDetails(
                        ledger_id = ledger?.ledger_id.orEmpty(),
                        bank_name = bankName,
                        account_no = accountNo,
                        ifsc_code = ifsc,
                        upi_id = upi,
                    ) else null
                    onSave(request, bankDetails, loadedBank != null)
                },
            ) { Text(if (formState is FormState.Submitting) "Saving..." else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun MasterTextField(
    label: String,
    value: String,
    numeric: Boolean = false,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = if (numeric) androidx.compose.ui.text.input.KeyboardType.Decimal else androidx.compose.ui.text.input.KeyboardType.Text,
        ),
    )
}

@Composable
private fun MasterDropdown(
    label: String,
    selectedValue: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(options.firstOrNull { it.second == selectedValue }?.first ?: "Select $label")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (text, value) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = { onSelected(value); expanded = false },
                )
            }
        }
    }
}

@Composable
private fun MasterSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun FormMessage(state: FormState) {
    when (state) {
        is FormState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
        is FormState.Invalid -> Text(
            state.errors.values.firstOrNull().orEmpty(),
            color = MaterialTheme.colorScheme.error,
        )
        else -> Unit
    }
}
