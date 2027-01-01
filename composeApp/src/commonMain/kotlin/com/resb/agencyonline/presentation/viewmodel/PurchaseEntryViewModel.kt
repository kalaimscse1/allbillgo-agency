package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.InvTransactionResponse
import com.resb.agencyonline.data.models.PurchaseDetailsRequest
import com.resb.agencyonline.data.models.PurchaseMasterRequest
import com.resb.agencyonline.data.models.PurchaseWithDetailsRequest
import com.resb.agencyonline.data.models.Tax
import com.resb.agencyonline.data.models.TblLedgerDetails
import com.resb.agencyonline.data.models.TblMenuItemResponse
import com.resb.agencyonline.data.models.calculateSalesEntryLineAmounts
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.ApiResult
import com.resb.agencyonline.data.repository.LocalRepository
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PurchaseEntryData(
    val items: List<TblMenuItemResponse>,
    val suppliers: List<TblLedgerDetails>,
    val transactions: List<InvTransactionResponse>,
    val taxes: List<Tax>,
    val batchEnabled: Boolean,
    val taxIncluded: Boolean,
)

data class PurchaseEntryLineInput(
    val item: TblMenuItemResponse,
    val batchNumber: String,
    val expiryDate: String,
    val mrp: String,
    val rate: String,
    val quantity: String,
    val discountPercent: String,
)

sealed interface PurchaseEntrySaveState {
    data object Idle : PurchaseEntrySaveState
    data object Saving : PurchaseEntrySaveState
    data class Saved(val purchaseMasterId: String) : PurchaseEntrySaveState
    data class Error(val message: String) : PurchaseEntrySaveState
}

sealed interface PurchaseEntryState {
    data object Loading : PurchaseEntryState
    data class Ready(val data: PurchaseEntryData) : PurchaseEntryState
    data class Error(val message: String) : PurchaseEntryState
}

class PurchaseEntryViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {
    private val _state = MutableStateFlow<PurchaseEntryState>(PurchaseEntryState.Loading)
    val state = _state.asStateFlow()
    private val _saveState = MutableStateFlow<PurchaseEntrySaveState>(PurchaseEntrySaveState.Idle)
    val saveState = _saveState.asStateFlow()
    private var requestVersion = 0

    fun loadPurchaseEntry(force: Boolean = false) {
        if (!force && _state.value is PurchaseEntryState.Ready) return

        val version = ++requestVersion
        _state.value = PurchaseEntryState.Loading
        viewModelScope.launch {
            try {
                val items = apiRepository.getMasterMenuItems()
                    .requireData("Products")
                    .filter { it.is_active == 1L }
                val suppliers = apiRepository.getMasterLedgers()
                    .requireData("Accounts")
                    .filter { it.is_active }
                val transactions = apiRepository.getTransactions(
                    page = 0,
                    size = 500,
                    type = null,
                    branchId = null,
                    fromDate = null,
                    toDate = null,
                    status = null,
                ).requireData("Purchase transactions").content.filter { transaction ->
                    val groupName = transaction.transactionGroup?.voucher_type.orEmpty()
                    transaction.status == true && transaction.isActive == true &&
                        (groupName.contains("PURCHASE", ignoreCase = true) ||
                            transaction.categoryGroup.orEmpty().contains("PURCHASE", ignoreCase = true) ||
                            transaction.transactionName.orEmpty().contains("PURCHASE", ignoreCase = true))
                }
                val taxIncluded = when (val settings = apiRepository.getGeneralSettings()) {
                    is ApiResult.Success -> settings.data.firstOrNull()?.is_tax_included == true
                    is ApiResult.Failure -> false
                }
                val taxes = apiRepository.getTaxes(page = 0, size = 500)
                    .requireData("Tax rates").content
                val batchEnabled = when (val settings = apiRepository.getInventorySettings()) {
                    is ApiResult.Success -> settings.data.firstOrNull()?.batch == true
                    is ApiResult.Failure -> false
                }

                if (version == requestVersion) {
                    _state.value = PurchaseEntryState.Ready(
                        PurchaseEntryData(
                            items = items,
                            suppliers = suppliers,
                            transactions = transactions,
                            taxes = taxes,
                            batchEnabled = batchEnabled,
                            taxIncluded = taxIncluded,
                        ),
                    )
                }
            } catch (error: Exception) {
                if (version == requestVersion) {
                    _state.value = PurchaseEntryState.Error(
                        error.message ?: "Unable to load purchase-entry data",
                    )
                }
            }
        }
    }

    fun resetSaveState() {
        _saveState.value = PurchaseEntrySaveState.Idle
    }

    fun savePurchase(
        invoiceNumber: String,
        purchaseDate: String,
        supplierId: String,
        transactionId: String,
        lines: List<PurchaseEntryLineInput>,
    ) {
        if (_saveState.value is PurchaseEntrySaveState.Saving) return

        val data = (_state.value as? PurchaseEntryState.Ready)?.data
        val supplier = data?.suppliers?.firstOrNull { it.ledger_id == supplierId }
        val transaction = data?.transactions?.firstOrNull { it.transactionId == transactionId }
        val voucher = transaction?.transactionGroup
        val user = localRepository.getUser()
        val purchaseMasterId = voucher?.let { it.voucher_prefix + it.starting_no }.orEmpty()

        val validationError = when {
            data == null -> "Purchase-entry data is not ready"
            invoiceNumber.isBlank() -> "Enter the supplier invoice number"
            runCatching { LocalDate.parse(purchaseDate) }.isFailure -> "Enter a valid purchase date in YYYY-MM-DD format"
            supplier == null -> "Select a supplier or account"
            transaction == null -> "Select a purchase transaction"
            voucher == null || purchaseMasterId.isBlank() -> "The selected purchase transaction has no voucher number configured"
            transaction.transactionId.isNullOrBlank() -> "The selected purchase transaction has no ID"
            user == null -> "Signed-in staff details are unavailable; sign in again"
            user.counter_id.isBlank() -> "The signed-in staff member has no assigned counter"
            user.godown.godown_id.isBlank() -> "The signed-in staff member has no assigned godown"
            lines.isEmpty() -> "Add at least one item to the purchase"
            data.taxes.isEmpty() -> "No tax rates are available"
            else -> null
        }
        if (validationError != null) {
            _saveState.value = PurchaseEntrySaveState.Error(validationError)
            return
        }

        val selectedSupplier = supplier!!
        val selectedTransaction = transaction!!
        val selectedVoucher = voucher!!
        val selectedUser = user!!
        val selectedData = data!!
        val lineDetails = try {
            lines.map { line ->
                val tax = selectedData.taxes.firstOrNull { it.tax_id == line.item.tax_id }
                    ?: error("A tax rate is missing for ${line.item.menu_item_name}")
                val quantity = line.quantity.toDoubleOrNull()
                    ?: error("Enter a valid quantity for ${line.item.menu_item_name}")
                val rate = line.rate.toDoubleOrNull()
                    ?: error("Enter a valid purchase rate for ${line.item.menu_item_name}")
                val mrp = line.mrp.toDoubleOrNull()
                    ?: error("Enter a valid MRP for ${line.item.menu_item_name}")
                val discountPercent = line.discountPercent.toDoubleOrNull()
                    ?: error("Enter a valid discount for ${line.item.menu_item_name}")
                if (selectedData.batchEnabled && line.batchNumber.isBlank()) {
                    error("Enter a batch number for ${line.item.menu_item_name}")
                }

                val amounts = calculateSalesEntryLineAmounts(
                    quantity = quantity,
                    rate = rate,
                    discountPercent = discountPercent,
                    tax = tax,
                    isTaxIncluded = selectedData.taxIncluded,
                )
                val interState = selectedSupplier.igst_status.equals("YES", ignoreCase = true)
                val batchId = if (selectedData.batchEnabled) {
                    listOf(
                        line.item.menu_item_id,
                        selectedVoucher.starting_no,
                        selectedUser.counter_id,
                        line.batchNumber,
                    ).joinToString("-")
                } else {
                    "B1"
                }
                PurchaseDetailsRequest(
                    purchase_master_id = purchaseMasterId,
                    menu_item_id = line.item.menu_item_id,
                    unit_id = line.item.unit_id,
                    qty = quantity,
                    box = 0.0,
                    free_qty = 0.0,
                    mrp_rate = mrp,
                    rate = rate,
                    cost = rate,
                    sales_rate = line.item.rate,
                    amount = amounts.gst.basePrice,
                    discount = amounts.discountAmount,
                    batch_id = batchId,
                    tax_id = tax.tax_id,
                    tax_amount = amounts.gst.gstAmount,
                    cgst_per = if (interState) "0" else tax.cgst_per.toString(),
                    cgst_amt = if (interState) 0.0 else amounts.gst.cgst,
                    sgst_per = if (interState) "0" else tax.sgst_per.toString(),
                    sgst_amt = if (interState) 0.0 else amounts.gst.sgst,
                    igst_per = if (interState) tax.tax_per.toString() else "0",
                    igst_amt = if (interState) amounts.gst.gstAmount else 0.0,
                    profit_per = 0.0,
                    profit_amt = 0.0,
                    total = amounts.gst.totalPrice,
                    total_qty = quantity,
                    discount_per = line.discountPercent,
                    purchase_amount = amounts.gst.basePrice,
                    sales_amount = line.item.rate,
                )
            }
        } catch (error: Exception) {
            _saveState.value = PurchaseEntrySaveState.Error(
                error.message ?: "Check purchase item quantities, rates, discounts, and taxes",
            )
            return
        }

        val totalAmount = lineDetails.sumOf { it.amount }
        val totalTax = lineDetails.sumOf { it.tax_amount }
        val netAmount = lineDetails.sumOf { it.total }
        val master = PurchaseMasterRequest(
            purchase_master_id = purchaseMasterId,
            purchase_date = purchaseDate,
            purchase_time = currentTime(),
            ledger_id = selectedSupplier.ledger_id,
            invoice_no = invoiceNumber.trim(),
            invoice_date = purchaseDate,
            total_qty = lineDetails.sumOf { it.qty },
            total_amount = totalAmount,
            total_tax = totalTax,
            discount = 0.0,
            net_amount = netAmount,
            remarks = "",
            godown_id = selectedUser.godown.godown_id,
            transaction_id = selectedTransaction.transactionId.orEmpty(),
            total_box = 0.0,
            member_id = selectedVoucher.starting_no,
            member = selectedVoucher.voucher_id,
        )
        val request = PurchaseWithDetailsRequest(
            master = master,
            details = lineDetails,
            voucherType = selectedVoucher.voucher_type,
            counterId = selectedUser.counter_id,
        )

        _saveState.value = PurchaseEntrySaveState.Saving
        viewModelScope.launch {
            try {
                val saved = apiRepository.savePurchaseWithDetails(request)
                    .requireData("Purchase invoice $purchaseMasterId")
                _saveState.value = PurchaseEntrySaveState.Saved(saved.purchase_master_id)
            } catch (error: Exception) {
                _saveState.value = PurchaseEntrySaveState.Error(
                    error.message ?: "Unable to save the purchase invoice",
                )
            }
        }
    }

    private fun <T> ApiResult<T>.requireData(label: String): T = when (this) {
        is ApiResult.Success -> data
        is ApiResult.Failure -> throw IllegalStateException("$label: $message", exception)
    }

    private fun currentTime(): String =
        Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .time
            .toString()
            .take(8)
}