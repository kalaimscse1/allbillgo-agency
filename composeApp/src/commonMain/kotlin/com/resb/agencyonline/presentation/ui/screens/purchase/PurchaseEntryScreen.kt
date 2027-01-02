package com.resb.agencyonline.presentation.ui.screens.purchase

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import allbillgo_agency.composeapp.generated.resources.Res
import allbillgo_agency.composeapp.generated.resources.allbillgo_logo
import com.resb.agencyonline.core.time.currentLocalDate
import com.resb.agencyonline.data.models.InvTransactionResponse
import com.resb.agencyonline.data.models.TblLedgerDetails
import com.resb.agencyonline.data.models.TblMenuItemResponse
import com.resb.agencyonline.data.models.calculateSalesEntryLineAmounts
import com.resb.agencyonline.presentation.ui.components.Breakpoints
import com.resb.agencyonline.presentation.ui.components.AccountLedgerSelector
import com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp
import com.resb.agencyonline.presentation.viewmodel.PurchaseEntryData
import com.resb.agencyonline.presentation.viewmodel.PurchaseEntryLineInput
import com.resb.agencyonline.presentation.viewmodel.PurchaseEntrySaveState
import com.resb.agencyonline.presentation.viewmodel.PurchaseEntryState
import com.resb.agencyonline.presentation.viewmodel.PurchaseEntryViewModel
import org.koin.compose.koinInject
import org.jetbrains.compose.resources.painterResource
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs
import kotlin.math.roundToLong

private val PurchaseBlue = Color(0xFF0756B8)
private val PurchaseNavy = Color(0xFF0B2D66)
private val PurchaseCyan = Color(0xFFF1F6FD)
private val PurchaseGridBorder = Color(0xFFD3E0F2)
private val PurchaseBlueSoft = Color(0xFFDCEBFC)
private val PurchaseRed = Color(0xFFE11D2A)
private val PurchaseBorder = Color(0xFFD6DFEB)
private val PurchaseText = Color(0xFF0F172A)
private val PurchaseMuted = Color(0xFF64748B)

internal fun purchaseFocusDirectionForTab(
    key: Key,
    eventType: KeyEventType,
    isShiftPressed: Boolean,
): FocusDirection? = when {
    key != Key.Tab || eventType != KeyEventType.KeyDown -> null
    isShiftPressed -> FocusDirection.Previous
    else -> FocusDirection.Next
}

internal fun handlePurchaseTabKey(
    key: Key,
    eventType: KeyEventType,
    isShiftPressed: Boolean,
    moveFocus: (FocusDirection) -> Boolean,
): Boolean {
    val direction = purchaseFocusDirectionForTab(key, eventType, isShiftPressed) ?: return false
    return moveFocus(direction)
}

@Composable
fun PurchaseEntryScreen(viewModel: PurchaseEntryViewModel = koinInject()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    var selectedTransactionId by remember(viewModel) { mutableStateOf<String?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.loadPurchaseEntry()
    }

    when (val current = state) {
        PurchaseEntryState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is PurchaseEntryState.Error -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(current.message, color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = { viewModel.loadPurchaseEntry(force = true) }) {
                Text("Retry")
            }
        }
        is PurchaseEntryState.Ready -> {
            val transactions = current.data.transactions.filter { !it.transactionId.isNullOrBlank() }
            val confirmedTransactionId = selectedTransactionId?.takeIf { id ->
                transactions.any { it.transactionId == id }
            }
            when {
                transactions.isEmpty() -> PurchaseTransactionUnavailable(
                    onRetry = { viewModel.loadPurchaseEntry(force = true) },
                )
                confirmedTransactionId == null -> PurchaseTransactionSelectionDialog(
                    transactions = transactions,
                    onTransactionSelected = { selectedTransactionId = it },
                )
                else -> PurchaseEntryContent(
                    data = current.data,
                    saveState = saveState,
                    viewModel = viewModel,
                    initialTransactionId = confirmedTransactionId,
                )
            }
        }
    }
}

@Composable
private fun PurchaseTransactionSelectionDialog(
    transactions: List<InvTransactionResponse>,
    onTransactionSelected: (String) -> Unit,
) {
    var selectedTransactionId by remember(transactions) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = {},
        title = {
            Text(
                "Select Transaction for Item Purchase",
                color = PurchaseNavy,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Choose a transaction to continue to purchase entry.", color = PurchaseMuted, fontSize = 12.sp)
                LazyColumn(
                    Modifier.fillMaxWidth().heightIn(max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(transactions, key = { it.transactionId.orEmpty() }) { transaction ->
                        val id = transaction.transactionId.orEmpty()
                        val selected = selectedTransactionId == id
                        val title = transaction.transactionName?.takeIf { it.isNotBlank() }
                            ?: transaction.fullname?.takeIf { it.isNotBlank() }
                            ?: transaction.narration1?.takeIf { it.isNotBlank() }
                            ?: "Purchase transaction"
                        val details = listOfNotNull(
                            transaction.categoryGroup?.takeIf { it.isNotBlank() },
                            transaction.transactionGroup?.voucher_type?.takeIf { it.isNotBlank() },
                        ).joinToString(" · ").ifBlank { id }

                        Surface(
                            onClick = { selectedTransactionId = id },
                            modifier = Modifier.fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (selected) PurchaseBlue else PurchaseBorder,
                                    RoundedCornerShape(6.dp),
                                ),
                            color = if (selected) PurchaseBlueSoft else Color.White,
                            shape = RoundedCornerShape(6.dp),
                        ) {
                            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                Text(title, color = PurchaseText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(details, color = PurchaseMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onTransactionSelected(selectedTransactionId) },
                enabled = selectedTransactionId.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = PurchaseBlue),
            ) {
                Text("Continue to Purchase Entry")
            }
        },
    )
}

@Composable
private fun PurchaseTransactionUnavailable(onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "No active purchase transactions are available. Configure an Item Purchase transaction and try again.",
            color = PurchaseMuted,
        )
        OutlinedButton(onClick = onRetry) { Text("Retry") }
    }
}

@Composable
private fun PurchaseEntryContent(
    data: PurchaseEntryData,
    saveState: PurchaseEntrySaveState,
    viewModel: PurchaseEntryViewModel,
    initialTransactionId: String,
) {
    var invoiceNumber by remember { mutableStateOf("") }
    var purchaseDate by remember { mutableStateOf(currentLocalDate().toString()) }
    var purchaseTime by remember { mutableStateOf(currentPurchaseTime()) }
    var selectedSupplierId by remember(data.suppliers) {
        val defaultSupplier = data.suppliers.firstOrNull { supplier ->
            supplier.ledger_name.equals("Cash", ignoreCase = true) ||
                supplier.ledger_fullname.equals("Cash", ignoreCase = true)
        } ?: data.suppliers.firstOrNull()
        mutableStateOf(defaultSupplier?.ledger_id.orEmpty())
    }
    var selectedTransactionId by remember(data.transactions, initialTransactionId) {
        mutableStateOf(initialTransactionId)
    }
    var lines by remember { mutableStateOf(emptyList<PurchaseEntryLineInput>()) }
    var itemCodeInput by remember { mutableStateOf("") }
    var itemPickerQuery by remember { mutableStateOf("") }
    var isItemPickerOpen by remember { mutableStateOf(false) }
    var selectedItemForDetails by remember { mutableStateOf<TblMenuItemResponse?>(null) }

    val wide = currentScreenWidthDp() >= Breakpoints.Compact
    val selectedSupplier = data.suppliers.firstOrNull { it.ledger_id == selectedSupplierId }
    val selectedTransaction = data.transactions.firstOrNull { it.transactionId == selectedTransactionId }
    val transactionTitle = selectedTransaction?.transactionName?.takeIf { it.isNotBlank() }
        ?: selectedTransaction?.fullname?.takeIf { it.isNotBlank() }
        ?: "Item Purchase (D)"
    val purchaseNumber = selectedTransaction?.transactionGroup?.let {
        it.voucher_prefix + it.starting_no
    }.orEmpty()
    val lineAmounts = remember(lines, data, selectedSupplierId) {
        val interState = selectedSupplier?.igst_status.equals("YES", ignoreCase = true)
        lines.map { line -> purchaseLineAmounts(line, data, interState) }
    }
    val subtotal = lineAmounts.filterNotNull().sumOf { it.grossAmount }
    val discount = lineAmounts.filterNotNull().sumOf { it.discountAmount }
    val taxTotal = lineAmounts.filterNotNull().sumOf { it.taxAmount }
    val netTotal = lineAmounts.filterNotNull().sumOf { it.total }
    val taxableTotal = lineAmounts.filterNotNull().sumOf { it.taxableAmount }
    val cgstTotal = lineAmounts.filterNotNull().sumOf { it.cgst }
    val sgstTotal = lineAmounts.filterNotNull().sumOf { it.sgst }
    val igstTotal = lineAmounts.filterNotNull().sumOf { it.igst }
    val totalQuantity = lines.sumOf { it.quantity.toDoubleOrNull() ?: 0.0 }
    val isSaving = saveState is PurchaseEntrySaveState.Saving
    val wasSaved = saveState is PurchaseEntrySaveState.Saved
    val focusManager = LocalFocusManager.current

    Column(
        Modifier.fillMaxSize()
            .background(Color(0xFFEDF4FD))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .onPreviewKeyEvent { event ->
                handlePurchaseTabKey(event.key, event.type, event.isShiftPressed, focusManager::moveFocus)
            },
        verticalArrangement = Arrangement.spacedBy(if (wide) 12.dp else 9.dp),
    ) {
        PurchaseWorkspaceHeader(
            transactionTitle = transactionTitle,
            purchaseNumber = purchaseNumber,
            purchaseDate = purchaseDate,
            purchaseTime = purchaseTime,
        )
        PurchaseEntryHeader(
            ledgers = data.suppliers,
            selectedLedgerId = selectedSupplierId,
            supplier = selectedSupplier,
            purchaseDate = purchaseDate,
            purchaseTime = purchaseTime,
            wide = wide,
            onLedgerSelected = {
                selectedSupplierId = it.ledger_id
                viewModel.resetSaveState()
            },
            onLedgerCleared = {
                selectedSupplierId = ""
                viewModel.resetSaveState()
            },
            onPurchaseDateChanged = {
                purchaseDate = it
                viewModel.resetSaveState()
            },
        )

//        PurchaseMetadataCard(
//            data = data,
//            supplier = selectedSupplier,
//            supplierId = selectedSupplierId,
//            transactionId = selectedTransactionId,
//            invoiceNumber = invoiceNumber,
//            wide = wide,
//            onTransactionSelected = {
//                selectedTransactionId = it.transactionId.orEmpty()
//                viewModel.resetSaveState()
//            },
//            onInvoiceNumberChanged = {
//                invoiceNumber = it
//                viewModel.resetSaveState()
//            },
//        )

        PurchaseGridCard(
            lines = lines,
            lineAmounts = lineAmounts,
            batchEnabled = data.batchEnabled,
            wide = wide,
            itemCodeInput = itemCodeInput,
            onItemCodeChanged = { itemCodeInput = it },
            onOpenItemPicker = { query ->
                itemPickerQuery = query
                isItemPickerOpen = true
            },
            onLineChanged = { index, updated ->
                lines = lines.mapIndexed { currentIndex, line ->
                    if (index == currentIndex) updated else line
                }
                viewModel.resetSaveState()
            },
            onRemoveLine = { index ->
                lines = lines.filterIndexed { currentIndex, _ -> currentIndex != index }
                viewModel.resetSaveState()
            },
        )

        PurchaseSummaryAndActions(
            itemCount = lines.size,
            totalQuantity = totalQuantity,
            subtotal = subtotal,
            discount = discount,
            taxTotal = taxTotal,
            taxableTotal = taxableTotal,
            cgstTotal = cgstTotal,
            sgstTotal = sgstTotal,
            igstTotal = igstTotal,
            netTotal = netTotal,
            invoiceNumber = invoiceNumber,
            invoiceDate = purchaseDate.toDisplayPurchaseDate(),
            supplierName = selectedSupplier?.ledger_name.orEmpty(),
            onInvoiceNumberChanged = {
                invoiceNumber = it
                viewModel.resetSaveState()
            },
            taxIncluded = data.taxIncluded,
            saveState = saveState,
            wide = wide,
            canClear = lines.isNotEmpty() || invoiceNumber.isNotBlank(),
            saving = isSaving,
            saved = wasSaved,
            onClear = {
                lines = emptyList()
                invoiceNumber = ""
                purchaseDate = currentLocalDate().toString()
                itemCodeInput = ""
                viewModel.resetSaveState()
            },
            onSave = {
                viewModel.savePurchase(
                    invoiceNumber = invoiceNumber,
                    purchaseDate = purchaseDate,
                    supplierId = selectedSupplierId,
                    transactionId = selectedTransactionId,
                    lines = lines,
                )
            },
        )
    }

    if (isItemPickerOpen) {
        PurchaseItemPickerDialog(
            items = data.items,
            initialQuery = itemPickerQuery,
            onDismiss = { isItemPickerOpen = false },
            onItemSelected = { item ->
                isItemPickerOpen = false
                selectedItemForDetails = item
            },
        )
    }

    selectedItemForDetails?.let { item ->
        PurchaseItemSelectionDialog(
            item = item,
            batchEnabled = data.batchEnabled,
            onDismiss = { selectedItemForDetails = null },
            onAdd = { line ->
                lines = lines + line
                itemCodeInput = ""
                selectedItemForDetails = null
                viewModel.resetSaveState()
            },
        )
    }
}

@Composable
private fun PurchaseWorkspaceHeader(
    transactionTitle: String,
    purchaseNumber: String,
    purchaseDate: String,
    purchaseTime: String,
) {
    Card(
        Modifier.fillMaxWidth().border(1.dp, PurchaseGridBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FBFF)),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Surface(
                    modifier = Modifier.size(62.dp),
                    shape = RoundedCornerShape(50),
                    color = PurchaseBlue,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Column {
                    Text(
                        "$transactionTitle No. ${purchaseNumber.ifBlank { "—" }}",
                        color = PurchaseNavy,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text("Purchase Entry with GST", color = PurchaseBlue, fontSize = 14.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = PurchaseBlue,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    "${purchaseDate.toDisplayPurchaseDate()}  $purchaseTime",
                    color = PurchaseText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun PurchaseEntryHeader(
    ledgers: List<TblLedgerDetails>,
    selectedLedgerId: String,
    supplier: TblLedgerDetails?,
    purchaseDate: String,
    purchaseTime: String,
    wide: Boolean,
    onLedgerSelected: (TblLedgerDetails) -> Unit,
    onLedgerCleared: () -> Unit,
    onPurchaseDateChanged: (String) -> Unit,
) {
    Card(
        Modifier.fillMaxWidth().border(1.dp, PurchaseGridBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        if (wide) {
            Row(
                Modifier.fillMaxWidth().padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(2.1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Account Name", color = PurchaseText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("*", color = PurchaseRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    AccountLedgerSelector(
                        ledgers = ledgers,
                        selectedLedgerId = selectedLedgerId,
                        onLedgerSelected = onLedgerSelected,
                        onSelectionCleared = onLedgerCleared,
                        modifier = Modifier.fillMaxWidth(),
                        showLabel = false,
                        singleLine = false,
                        focusBorderColor = PurchaseBlue,
                        requestInitialFocus = true,
                    )
                }
                Column(Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    PurchaseHeaderLabel("Enter Date")
                    PurchaseHeaderDateTimeField(
                        value = purchaseDate.toDisplayPurchaseDate(),
                        onValueChange = { onPurchaseDateChanged(it.toStoredPurchaseDate()) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Column(Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    PurchaseHeaderLabel("Enter Time")
                    PurchaseHeaderDateTimeField(
                        value = purchaseTime,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                    )
                }
                SupplierInformationCard(supplier, Modifier.weight(2.1f))
            }
        } else {
            Column(
                Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PurchaseHeaderLabel("Account Name")
                    AccountLedgerSelector(
                        ledgers = ledgers,
                        selectedLedgerId = selectedLedgerId,
                        onLedgerSelected = onLedgerSelected,
                        onSelectionCleared = onLedgerCleared,
                        modifier = Modifier.fillMaxWidth(),
                        showLabel = false,
                        singleLine = false,
                        focusBorderColor = PurchaseBlue,
                        requestInitialFocus = true,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        PurchaseHeaderLabel("Enter Date")
                        PurchaseHeaderDateTimeField(
                            value = purchaseDate.toDisplayPurchaseDate(),
                            onValueChange = { onPurchaseDateChanged(it.toStoredPurchaseDate()) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        PurchaseHeaderLabel("Enter Time")
                        PurchaseHeaderDateTimeField(
                            value = purchaseTime,
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                        )
                    }
                }
                SupplierInformationCard(supplier, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun PurchaseHeaderLabel(label: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = PurchaseText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("*", color = PurchaseRed, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun SupplierInformationCard(supplier: TblLedgerDetails?, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = PurchaseBlueSoft,
        shape = RoundedCornerShape(10.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("🤝", color = PurchaseBlue, fontSize = 27.sp)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Supplier Information", color = PurchaseNavy, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("GST No     :  ${supplier?.gst_no?.ifBlank { "—" } ?: "Select an account"}", color = PurchaseText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Mobile     :  ${supplier?.contact_no?.ifBlank { "—" } ?: "—"}", color = PurchaseText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val address = listOf(supplier?.address, supplier?.address1, supplier?.place)
                    .filterNotNull().filter { it.isNotBlank() }.distinct().joinToString(", ").ifBlank { "—" }
                Text("Address    :  $address", color = PurchaseText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun PurchaseHeaderDateTimeField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        singleLine = true,
        modifier = modifier.fillMaxWidth().height(46.dp),
        textStyle = MaterialTheme.typography.bodySmall.copy(color = PurchaseText, fontWeight = FontWeight.Medium),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = PurchaseBlue,
            unfocusedBorderColor = PurchaseGridBorder,
            cursorColor = PurchaseBlue,
        ),
    )
}

@Composable
private fun PurchaseMetadataCardLegacy(
    data: PurchaseEntryData,
    supplier: TblLedgerDetails?,
    supplierId: String,
    transactionId: String,
    invoiceNumber: String,
    wide: Boolean,
    onTransactionSelected: (com.resb.agencyonline.data.models.InvTransactionResponse) -> Unit,
    onInvoiceNumberChanged: (String) -> Unit,
) {
    Card(
        Modifier.fillMaxWidth().border(1.dp, PurchaseGridBorder, RoundedCornerShape(0.dp)),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = PurchaseCyan),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PurchaseField("Purchase Bill No.", invoiceNumber, Modifier.weight(1f), onInvoiceNumberChanged)
                    PurchaseSelector(
                        label = "Purchase Transaction",
                        value = data.transactions.firstOrNull { it.transactionId == transactionId }
                            ?.let { it.transactionName ?: it.fullname }.orEmpty(),
                        options = data.transactions,
                        optionLabel = { it.transactionName ?: it.fullname ?: "Purchase transaction" },
                        onSelected = onTransactionSelected,
                        modifier = Modifier.weight(1.5f),
                    )
                    PurchaseReadOnlyField(
                        label = "Supplier GSTIN",
                        value = supplier?.gst_no?.ifBlank { "Not available" } ?: "Select an account",
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                PurchaseField("Purchase Bill No.", invoiceNumber, Modifier.fillMaxWidth(), onInvoiceNumberChanged)
                PurchaseSelector(
                    label = "Purchase Transaction",
                    value = data.transactions.firstOrNull { it.transactionId == transactionId }
                        ?.let { it.transactionName ?: it.fullname }.orEmpty(),
                    options = data.transactions,
                    optionLabel = { it.transactionName ?: it.fullname ?: "Purchase transaction" },
                    onSelected = onTransactionSelected,
                    modifier = Modifier.fillMaxWidth(),
                )
                PurchaseReadOnlyField(
                    label = "Supplier GSTIN",
                    value = supplier?.gst_no?.ifBlank { "Not available" } ?: "Select an account",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (supplierId.isBlank() || data.suppliers.isEmpty() || data.transactions.isEmpty()) {
                Text(
                    "Select an available account and purchase transaction before saving.",
                    color = PurchaseMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun PurchaseHeaderDateTimeFieldLegacy(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = readOnly,
        singleLine = true,
        modifier = modifier.fillMaxWidth().height(46.dp),
        textStyle = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF07111D), fontWeight = FontWeight.Medium),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PurchaseCyan,
            unfocusedContainerColor = PurchaseCyan,
            focusedBorderColor = PurchaseGridBorder,
            unfocusedBorderColor = PurchaseGridBorder,
        ),
    )
}

@Composable
private fun PurchaseMetadataCardLegacyDuplicate(
    data: PurchaseEntryData,
    supplier: TblLedgerDetails?,
    supplierId: String,
    transactionId: String,
    invoiceNumber: String,
    wide: Boolean,
    onTransactionSelected: (com.resb.agencyonline.data.models.InvTransactionResponse) -> Unit,
    onInvoiceNumberChanged: (String) -> Unit,
) {
    Card(
        Modifier.fillMaxWidth().border(1.dp, PurchaseGridBorder, RoundedCornerShape(0.dp)),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = PurchaseCyan),
    ) {
        Column(
            Modifier.fillMaxWidth().padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PurchaseField("Purchase Bill No.", invoiceNumber, Modifier.weight(1f), onInvoiceNumberChanged)
                    PurchaseSelector(
                        label = "Purchase Transaction",
                        value = data.transactions.firstOrNull { it.transactionId == transactionId }
                            ?.let { it.transactionName ?: it.fullname }.orEmpty(),
                        options = data.transactions,
                        optionLabel = { it.transactionName ?: it.fullname ?: "Purchase transaction" },
                        onSelected = onTransactionSelected,
                        modifier = Modifier.weight(1.5f),
                    )
                    PurchaseReadOnlyField(
                        label = "Supplier GSTIN",
                        value = supplier?.gst_no?.ifBlank { "Not available" } ?: "Select an account",
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                PurchaseField("Purchase Bill No.", invoiceNumber, Modifier.fillMaxWidth(), onInvoiceNumberChanged)
                PurchaseSelector(
                    label = "Purchase Transaction",
                    value = data.transactions.firstOrNull { it.transactionId == transactionId }
                        ?.let { it.transactionName ?: it.fullname }.orEmpty(),
                    options = data.transactions,
                    optionLabel = { it.transactionName ?: it.fullname ?: "Purchase transaction" },
                    onSelected = onTransactionSelected,
                    modifier = Modifier.fillMaxWidth(),
                )
                PurchaseReadOnlyField(
                    label = "Supplier GSTIN",
                    value = supplier?.gst_no?.ifBlank { "Not available" } ?: "Select an account",
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (supplierId.isBlank() || data.suppliers.isEmpty() || data.transactions.isEmpty()) {
                Text(
                    "Select an available account and purchase transaction before saving.",
                    color = PurchaseMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun PurchaseField(
    label: String,
    value: String,
    modifier: Modifier,
    onValueChange: (String) -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = PurchaseText, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().height(42.dp),
            textStyle = MaterialTheme.typography.bodySmall,
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PurchaseCyan,
                unfocusedContainerColor = PurchaseCyan,
                focusedBorderColor = PurchaseGridBorder,
                unfocusedBorderColor = PurchaseGridBorder,
            ),
        )
    }
}

@Composable
private fun PurchaseReadOnlyField(label: String, value: String, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = PurchaseText, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Surface(
            Modifier.fillMaxWidth().height(42.dp),
            color = PurchaseCyan,
            shape = RoundedCornerShape(0.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, PurchaseGridBorder),
        ) {
            Box(Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.CenterStart) {
                Text(value, color = PurchaseText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun <T> PurchaseSelector(
    label: String,
    value: String,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = PurchaseText, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                enabled = options.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(42.dp),
                shape = RoundedCornerShape(0.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = PurchaseCyan, contentColor = PurchaseText),
                border = androidx.compose.foundation.BorderStroke(1.dp, PurchaseGridBorder),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
            ) {
                Text(
                    value.ifBlank { "Select $label" },
                    modifier = Modifier.weight(1f),
                    color = PurchaseText,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("▾", color = PurchaseMuted)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 300.dp),
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(optionLabel(option)) },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PurchaseGridCard(
    lines: List<PurchaseEntryLineInput>,
    lineAmounts: List<PurchaseLineAmounts?>,
    batchEnabled: Boolean,
    wide: Boolean,
    itemCodeInput: String,
    onItemCodeChanged: (String) -> Unit,
    onOpenItemPicker: (String) -> Unit,
    onLineChanged: (Int, PurchaseEntryLineInput) -> Unit,
    onRemoveLine: (Int) -> Unit,
) {
    val horizontalScroll = rememberScrollState()
    val headers = listOf(
        "S.No" to 56.dp,
        "Item Code" to 105.dp,
        "Item Name" to 220.dp,
        "Unit" to 78.dp,
        "MRP" to 82.dp,
        "Rate" to 82.dp,
        "Cost" to 82.dp,
        "Profit" to 82.dp,
        "Qty" to 78.dp,
        "Discount" to 88.dp,
        "GST %" to 78.dp,
        "Amount" to 115.dp,
        "" to 48.dp,
    )

    Card(
        Modifier.fillMaxWidth().border(1.dp, PurchaseGridBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { onOpenItemPicker("") },
                    colors = ButtonDefaults.buttonColors(containerColor = PurchaseBlue),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text("＋  Add Item", fontSize = 12.sp)
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { onOpenItemPicker(itemCodeInput.trim()) },
                    colors = ButtonDefaults.buttonColors(containerColor = PurchaseBlue),
                    shape = RoundedCornerShape(6.dp),
                ) {
                    Text("▥  Scan Barcode", fontSize = 12.sp)
                }
            }
            Column(
                Modifier.fillMaxWidth().height(if (wide) 230.dp else 250.dp).horizontalScroll(horizontalScroll),
            ) {
                Row(Modifier.background(PurchaseBlue)) {
                    headers.forEach { (label, width) ->
                        Box(
                            Modifier.width(width).height(42.dp).border(0.5.dp, PurchaseGridBorder).padding(horizontal = 7.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                label,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                LazyColumn(Modifier.weight(1f)) {
                    itemsIndexed(lines, key = { index, line -> "${line.item.menu_item_id}-$index" }) { index, line ->
                        PurchaseLineRow(
                            index = index,
                            line = line,
                            amounts = lineAmounts.getOrNull(index),
                            onLineChanged = { onLineChanged(index, it) },
                            onRemove = { onRemoveLine(index) },
                        )
                    }
                }
                Row(Modifier.background(Color.White), verticalAlignment = Alignment.CenterVertically) {
                    PurchaseCell("${lines.size + 1}", 56.dp)
                    OutlinedTextField(
                        value = itemCodeInput,
                        onValueChange = onItemCodeChanged,
                        singleLine = true,
                        modifier = Modifier.width(105.dp).height(42.dp).border(0.5.dp, PurchaseGridBorder),
                        textStyle = MaterialTheme.typography.labelSmall,
                        placeholder = { Text("Code", fontSize = 10.sp, maxLines = 1) },
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = PurchaseGridBorder,
                            unfocusedBorderColor = PurchaseGridBorder,
                        ),
                    )
                    TextButton(
                        onClick = { onOpenItemPicker(itemCodeInput.trim()) },
                        modifier = Modifier.width(220.dp).height(42.dp).border(0.5.dp, PurchaseGridBorder),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp),
                    ) {
                        Text("Select Item…  ▾", color = PurchaseMuted, fontSize = 11.sp)
                    }
                    PurchaseCell("", 78.dp)
                    PurchaseCell("", 82.dp)
                    PurchaseCell("", 82.dp)
                    PurchaseCell("", 82.dp)
                    PurchaseCell("", 82.dp)
                    PurchaseCell("1", 78.dp)
                    PurchaseCell("0.00", 88.dp)
                    PurchaseCell("—", 78.dp)
                    PurchaseCell("", 115.dp)
                    PurchaseCell("", 48.dp)
                }
            }
            if (batchEnabled) {
                Text(
                    "Batch tracking is enabled; batch details are collected when an item is selected.",
                    Modifier.padding(start = 4.dp),
                    color = PurchaseMuted,
                    fontSize = 9.sp,
                )
            }
        }
    }
}

@Composable
private fun PurchaseLineRow(
    index: Int,
    line: PurchaseEntryLineInput,
    amounts: PurchaseLineAmounts?,
    onLineChanged: (PurchaseEntryLineInput) -> Unit,
    onRemove: () -> Unit,
) {
    val item = line.item
    Row(
        Modifier.fillMaxWidth().background(Color.White),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PurchaseCell("${index + 1}", 56.dp)
        PurchaseCell(item.menu_item_code, 105.dp)
        Column(
            Modifier.width(220.dp).height(42.dp).border(0.5.dp, PurchaseGridBorder).padding(horizontal = 6.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(item.menu_item_name, color = PurchaseText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (line.batchNumber.isNotBlank()) {
                Text("Batch: ${line.batchNumber}", color = PurchaseMuted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        PurchaseCell(item.unit_name, 78.dp)
        PurchaseEditCell(line.mrp, "MRP", 82.dp) { onLineChanged(line.copy(mrp = it)) }
        PurchaseEditCell(line.rate, "Rate", 82.dp) { onLineChanged(line.copy(rate = it)) }
        PurchaseCell(item.food_cost.toPurchaseMoney(), 82.dp)
        PurchaseCell("0.00", 82.dp)
        PurchaseEditCell(line.quantity, "Qty", 78.dp) { onLineChanged(line.copy(quantity = it)) }
        PurchaseEditCell(line.discountPercent, "Discount", 88.dp) { onLineChanged(line.copy(discountPercent = it)) }
        PurchaseCell("${item.tax_percentage}%", 78.dp)
        PurchaseCell(amounts?.grossAmount?.toPurchaseMoney() ?: "—", 115.dp, bold = true)
        Box(
            Modifier.width(48.dp).height(42.dp).border(0.5.dp, PurchaseGridBorder),
            contentAlignment = Alignment.Center,
        ) {
            TextButton(onClick = onRemove, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                Text("×", color = PurchaseRed, fontSize = 17.sp)
            }
        }
    }
}

@Composable
private fun PurchaseCell(text: String, width: Dp, bold: Boolean = false) {
    Box(
        Modifier.width(width).height(42.dp).border(0.5.dp, PurchaseGridBorder).padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text,
            color = PurchaseText,
            fontSize = 11.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PurchaseEditCell(value: String, label: String, width: Dp, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        modifier = Modifier.width(width).height(42.dp).border(0.5.dp, PurchaseGridBorder),
        textStyle = MaterialTheme.typography.labelSmall,
        placeholder = { Text(label, fontSize = 9.sp) },
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PurchaseCyan,
            unfocusedContainerColor = PurchaseCyan,
            focusedBorderColor = PurchaseGridBorder,
            unfocusedBorderColor = PurchaseGridBorder,
        ),
    )
}

@Composable
private fun PurchaseSummaryAndActions(
    itemCount: Int,
    totalQuantity: Double,
    subtotal: Double,
    discount: Double,
    taxTotal: Double,
    taxableTotal: Double,
    cgstTotal: Double,
    sgstTotal: Double,
    igstTotal: Double,
    netTotal: Double,
    invoiceNumber: String,
    invoiceDate: String,
    supplierName: String,
    onInvoiceNumberChanged: (String) -> Unit,
    taxIncluded: Boolean,
    saveState: PurchaseEntrySaveState,
    wide: Boolean,
    canClear: Boolean,
    saving: Boolean,
    saved: Boolean,
    onClear: () -> Unit,
    onSave: () -> Unit,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val detailsCard: @Composable (Modifier) -> Unit = { modifier ->
            Card(
                modifier.border(1.dp, PurchaseGridBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = PurchaseBlue, shape = RoundedCornerShape(50)) {
                            Text("▦", Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color.White, fontSize = 16.sp)
                        }
                        Text("Purchase Details", color = PurchaseNavy, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            PurchaseDetailRow("Purchase", subtotal.toPurchaseMoney())
                            PurchaseDetailRow("Tax Purchase", taxableTotal.toPurchaseMoney())
                            PurchaseDetailRow("Discount Received", discount.toPurchaseMoney())
                            PurchaseDetailRow("CGST", cgstTotal.toPurchaseMoney())
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            PurchaseDetailRow("SGST", sgstTotal.toPurchaseMoney())
                            PurchaseDetailRow("IGST", igstTotal.toPurchaseMoney())
                            PurchaseDetailRow("CST %", "0.00")
                            PurchaseDetailRow("Purchase Discount", discount.toPurchaseMoney())
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            PurchaseDetailRow("Other Charges", "0.00")
                            PurchaseDetailRow("Invoice No", invoiceNumber.ifBlank { "—" })
                            PurchaseDetailRow("Invoice Date", invoiceDate)
                            PurchaseDetailRow("Supplier", supplierName.ifBlank { "—" })
                        }
                    }
                    Text(
                        if (taxIncluded) "GST included in the entered purchase rate" else "GST calculated in addition to the entered purchase rate",
                        color = PurchaseMuted,
                        fontSize = 10.sp,
                    )
                }
            }
        }
        val payableCard: @Composable (Modifier) -> Unit = { modifier ->
            Card(
                modifier.border(1.dp, PurchaseGridBorder, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Box(
                        Modifier.fillMaxWidth().background(PurchaseNavy).padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Total Amount", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    Column(
                        Modifier.fillMaxWidth().background(Color(0xFFF7FAFE)).padding(horizontal = 12.dp, vertical = 15.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(netTotal.toPurchaseMoney(), color = PurchaseBlue, fontWeight = FontWeight.ExtraBold, fontSize = if (wide) 29.sp else 24.sp)
                        Box(Modifier.fillMaxWidth().height(1.dp).background(PurchaseGridBorder))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Boxes: 0", color = PurchaseNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text("Nos: ${totalQuantity.toPurchaseQuantity()}", color = PurchaseNavy, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text("$itemCount item${if (itemCount == 1) "" else "s"}", color = PurchaseMuted, fontSize = 11.sp)
                    }
                }
            }
        }

        if (wide) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                detailsCard(Modifier.weight(3f))
                payableCard(Modifier.weight(0.95f))
            }
        } else {
            detailsCard(Modifier.fillMaxWidth())
            payableCard(Modifier.fillMaxWidth())
        }

        PurchaseReferenceActionBar(
            saving = saving,
            saved = saved,
            canClear = canClear,
            onClear = onClear,
            onSave = onSave,
        )

        when (saveState) {
            PurchaseEntrySaveState.Idle,
            PurchaseEntrySaveState.Saving -> Unit
            is PurchaseEntrySaveState.Error -> Text(
                saveState.message,
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
            )
            is PurchaseEntrySaveState.Saved -> Text(
                "Purchase ${saveState.purchaseMasterId} saved successfully.",
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                color = PurchaseNavy,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun PurchaseDetailRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().height(27.dp).padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = PurchaseText, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, color = PurchaseText, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PurchaseSummaryEditableRow(label: String, value: String, onChange: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(38.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = PurchaseText, fontSize = 11.sp, maxLines = 1)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            modifier = Modifier.width(110.dp).height(38.dp),
            textStyle = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            placeholder = { Text("Enter no.", fontSize = 9.sp) },
            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = PurchaseGridBorder,
                unfocusedBorderColor = PurchaseGridBorder,
            ),
        )
    }
}

@Composable
private fun PurchaseReferenceActionBar(
    saving: Boolean,
    saved: Boolean,
    canClear: Boolean,
    onClear: () -> Unit,
    onSave: () -> Unit,
) {
    val actionScroll = rememberScrollState()
    Card(
        Modifier.fillMaxWidth().border(1.dp, PurchaseGridBorder, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(actionScroll).padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PurchaseFooterButton("New", Color.White, PurchaseBlue, onClear, enabled = canClear && !saving && !saved, icon = Icons.Default.Add)
            PurchaseFooterButton(
                "Save",
                PurchaseBlue,
                Color.White,
                onSave,
                enabled = !saving && !saved,
                saving = saving,
                saved = saved,
                icon = Icons.Default.Save,
            )
            PurchaseFooterButton("Modify", PurchaseBlue, Color.White, null, icon = Icons.Default.Edit)
            PurchaseFooterButton("Delete", Color(0xFFE11D2A), Color.White, null, icon = Icons.Default.Delete)
            PurchaseFooterButton("Find", Color.White, PurchaseBlue, null, icon = Icons.Default.Search)
            PurchaseFooterButton("Print", Color.White, PurchaseBlue, null, icon = Icons.Default.Print)
            PurchaseFooterButton("Excel", Color(0xFF107C41), Color.White, null, icon = Icons.Default.TableChart)
            PurchaseFooterButton("PDF", Color(0xFFE11D2A), Color.White, null, icon = Icons.Default.PictureAsPdf)
        }
    }
}

@Composable
private fun PurchaseFooterButton(
    label: String,
    background: Color,
    content: Color,
    onClick: (() -> Unit)?,
    enabled: Boolean = true,
    saving: Boolean = false,
    saved: Boolean = false,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    val buttonModifier = Modifier.height(44.dp).border(1.dp, if (background == Color.White) PurchaseGridBorder else Color.Transparent, RoundedCornerShape(8.dp))
    Button(
        onClick = { onClick?.invoke() },
        enabled = enabled && onClick != null,
        modifier = buttonModifier,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = background,
            contentColor = content,
            disabledContainerColor = background.copy(alpha = 0.6f),
            disabledContentColor = content.copy(alpha = 0.6f),
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
    ) {
        if (label == "Save" && saving) {
            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = content)
            Spacer(Modifier.width(8.dp))
        } else if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = content)
            Spacer(Modifier.width(8.dp))
        }
        Text(if (label == "Save" && saved) "Saved" else label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun PurchaseSummaryPair(label1: String, value1: String, label2: String, value2: String) {
    Row(Modifier.fillMaxWidth()) {
        Row(
            Modifier.weight(1f).height(26.dp).border(0.5.dp, PurchaseGridBorder).padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label1, color = PurchaseText, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value1, color = PurchaseText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
        Row(
            Modifier.weight(1f).height(26.dp).border(0.5.dp, PurchaseGridBorder).padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label2, color = PurchaseText, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value2, color = PurchaseText, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun PurchaseActionButtons(
    saving: Boolean,
    saved: Boolean,
    canClear: Boolean,
    onClear: () -> Unit,
    onSave: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = onClear,
            enabled = canClear && !saving && !saved,
            shape = RoundedCornerShape(0.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = PurchaseCyan, contentColor = PurchaseText),
            border = androidx.compose.foundation.BorderStroke(1.dp, PurchaseGridBorder),
        ) {
            Text("Cancel", color = PurchaseText, fontSize = 12.sp)
        }
        Spacer(Modifier.width(8.dp))
        Button(
            onClick = onSave,
            enabled = !saving && !saved,
            colors = ButtonDefaults.buttonColors(containerColor = PurchaseBlue),
            shape = RoundedCornerShape(0.dp),
        ) {
            if (saving) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                Spacer(Modifier.width(8.dp))
            }
            Text(if (saved) "Saved" else "Save & Submit Purchase", fontSize = 12.sp)
        }
    }
}

@Composable
private fun PurchaseItemPickerDialog(
    items: List<TblMenuItemResponse>,
    initialQuery: String,
    onDismiss: () -> Unit,
    onItemSelected: (TblMenuItemResponse) -> Unit,
) {
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    val filteredItems = remember(items, query) {
        val search = query.trim()
        items.filter { item ->
            search.isBlank() ||
                item.menu_item_name.contains(search, ignoreCase = true) ||
                item.menu_item_code.contains(search, ignoreCase = true) ||
                item.item_cat_name.contains(search, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Purchase Item", color = PurchaseNavy, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search item code or name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (filteredItems.isEmpty()) {
                    Text("No matching active items found.", color = PurchaseMuted, modifier = Modifier.padding(8.dp))
                } else {
                    LazyColumn(Modifier.fillMaxWidth().heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(filteredItems, key = { it.menu_item_id }) { item ->
                            Surface(
                                onClick = { onItemSelected(item) },
                                modifier = Modifier.fillMaxWidth(),
                                color = PurchaseBlueSoft,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Text(item.menu_item_name, color = PurchaseText, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                    Text(
                                        "${item.menu_item_code} · ${item.unit_name} · GST ${item.tax_percentage}%",
                                        color = PurchaseMuted,
                                        fontSize = 10.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

@Composable
private fun PurchaseItemSelectionDialog(
    item: TblMenuItemResponse,
    batchEnabled: Boolean,
    onDismiss: () -> Unit,
    onAdd: (PurchaseEntryLineInput) -> Unit,
) {
    val defaultRate = item.purchase_rate.takeIf { it > 0.0 } ?: item.rate
    var batchNumber by remember(item.menu_item_id) { mutableStateOf("") }
    var expiryDate by remember(item.menu_item_id) { mutableStateOf("") }
    var mrp by remember(item.menu_item_id) {
        mutableStateOf((item.mrp_rate.takeIf { it > 0.0 } ?: defaultRate).toString())
    }
    var rate by remember(item.menu_item_id) { mutableStateOf(defaultRate.toString()) }
    var quantity by remember(item.menu_item_id) { mutableStateOf("1") }
    var discountPercent by remember(item.menu_item_id) { mutableStateOf("0") }
    val valid = (quantity.toDoubleOrNull() ?: 0.0) > 0.0 &&
        (rate.toDoubleOrNull() ?: -1.0) >= 0.0 &&
        (mrp.toDoubleOrNull() ?: -1.0) >= 0.0 &&
        (discountPercent.toDoubleOrNull() ?: -1.0) in 0.0..100.0 &&
        (!batchEnabled || batchNumber.isNotBlank())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Purchase Item", color = PurchaseNavy, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(item.menu_item_name, color = PurchaseText, fontWeight = FontWeight.SemiBold)
                Text("${item.menu_item_code} · ${item.unit_name} · GST ${item.tax_percentage}%", color = PurchaseMuted, fontSize = 11.sp)
                if (batchEnabled) {
                    PurchaseField("Batch Number", batchNumber, Modifier.fillMaxWidth()) { batchNumber = it }
                    PurchaseField("Expiry Date (YYYY-MM-DD)", expiryDate, Modifier.fillMaxWidth()) { expiryDate = it }
                }
                PurchaseField("MRP", mrp, Modifier.fillMaxWidth()) { mrp = it }
                PurchaseField("Purchase Rate", rate, Modifier.fillMaxWidth()) { rate = it }
                PurchaseField("Quantity / Pcs", quantity, Modifier.fillMaxWidth()) { quantity = it }
                PurchaseField("Discount %", discountPercent, Modifier.fillMaxWidth()) { discountPercent = it }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(
                        PurchaseEntryLineInput(
                            item = item,
                            batchNumber = batchNumber.trim(),
                            expiryDate = expiryDate.trim(),
                            mrp = mrp,
                            rate = rate,
                            quantity = quantity,
                            discountPercent = discountPercent,
                        ),
                    )
                },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = PurchaseBlue),
            ) {
                Text("Add Item")
            }
        },
    )
}

private data class PurchaseLineAmounts(
    val grossAmount: Double,
    val discountAmount: Double,
    val taxableAmount: Double,
    val taxAmount: Double,
    val cgst: Double,
    val sgst: Double,
    val igst: Double,
    val total: Double,
)

private fun purchaseLineAmounts(
    line: PurchaseEntryLineInput,
    data: PurchaseEntryData,
    interState: Boolean,
): PurchaseLineAmounts? {
    val tax = data.taxes.firstOrNull { it.tax_id == line.item.tax_id } ?: return null
    val quantity = line.quantity.toDoubleOrNull() ?: return null
    val rate = line.rate.toDoubleOrNull() ?: return null
    val discount = line.discountPercent.toDoubleOrNull() ?: return null
    val amounts = runCatching {
        calculateSalesEntryLineAmounts(
            quantity = quantity,
            rate = rate,
            discountPercent = discount,
            tax = tax,
            isTaxIncluded = data.taxIncluded,
        )
    }.getOrNull() ?: return null
    return PurchaseLineAmounts(
        grossAmount = amounts.grossAmount,
        discountAmount = amounts.discountAmount,
        taxableAmount = amounts.gst.basePrice,
        taxAmount = amounts.gst.gstAmount,
        cgst = if (interState) 0.0 else amounts.gst.cgst,
        sgst = if (interState) 0.0 else amounts.gst.sgst,
        igst = if (interState) amounts.gst.gstAmount else 0.0,
        total = amounts.gst.totalPrice,
    )
}

private fun Double.toPurchaseMoney(): String {
    val cents = (this * 100.0).roundToLong()
    val whole = (abs(cents) / 100).toString()
    val grouped = whole.reversed().chunked(3).joinToString(",").reversed()
    val fraction = (abs(cents) % 100).toString().padStart(2, '0')
    val sign = if (cents < 0) "-" else ""
    return "$sign₹$grouped.$fraction"
}

private fun String.toDisplayPurchaseDate(): String {
    val parts = split('-')
    return if (parts.size == 3) "${parts[2]}/${parts[1]}/${parts[0]}" else this
}

private fun String.toStoredPurchaseDate(): String {
    val parts = trim().split('/')
    return if (parts.size == 3 && parts.all(String::isNotBlank)) {
        "${parts[2]}-${parts[1].padStart(2, '0')}-${parts[0].padStart(2, '0')}"
    } else {
        this
    }
}

private fun currentPurchaseTime(): String {
    val time = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time
    val hour = ((time.hour + 11) % 12) + 1
    val period = if (time.hour < 12) "AM" else "PM"
    return "${hour.toString().padStart(2, '0')}:${time.minute.toString().padStart(2, '0')} $period"
}

private fun Double.toPurchaseQuantity(): String =
    (kotlin.math.round(this * 100.0) / 100.0).toString()