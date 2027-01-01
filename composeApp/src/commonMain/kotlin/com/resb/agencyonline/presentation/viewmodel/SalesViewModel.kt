package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.ApiResult
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.models.calculateSalesEntryLineAmounts
import com.resb.agencyonline.data.models.calculateSalesExtraCharges
import com.resb.agencyonline.data.models.SalesTransactionChargeSetting
import com.resb.agencyonline.core.time.currentLocalDate
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.round

data class SalesEntryData(
    val items: List<TblMenuItemResponse>,
    val ledgers: List<TblLedgerDetails>,
    val transactions: List<InvTransactionResponse>,
    val taxes: List<Tax>,
    val isTaxIncluded: Boolean,
    val inventorySettings: InventorySettings,
    val godownId: String,
    val usedBillNumbers: Set<String>,
)

data class SalesEntryCartLine(
    val item: TblMenuItemResponse,
    val quantity: String = "1",
    val rate: String = item.rate.toString(),
    val discountPercent: String = "0",
    val batches: List<TblBatchResponse> = emptyList(),
    val selectedBatchId: String = "",
    val batchesLoading: Boolean = false,
    val batchError: String? = null,
)

data class SalesEntryTotals(
    val sales: Double = 0.0,
    val tax: Double = 0.0,
    val cgst: Double = 0.0,
    val sgst: Double = 0.0,
    val igst: Double = 0.0,
    val lineDiscount: Double = 0.0,
    val extraCharges: Double = 0.0,
    val billDiscount: Double = 0.0,
    val netAmount: Double = 0.0,
)

sealed interface SalesEntryState {
    data object Idle : SalesEntryState
    data object Loading : SalesEntryState
    data class Ready(val data: SalesEntryData) : SalesEntryState
    data class Error(val message: String) : SalesEntryState
}

data class SalesEntryFeedback(val message: String, val isError: Boolean)

class SalesViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface HistoryState {
        data object Loading : HistoryState
        data class Success(val sales: List<SalesMasterResponse>) : HistoryState
        data class Error(val message: String) : HistoryState
    }

    sealed interface DetailsState {
        data object Idle : DetailsState
        data object Loading : DetailsState
        data class Success(val details: List<SalesDetailsResponse>) : DetailsState
        data class Error(val message: String) : DetailsState
    }

    private val _historyState = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val historyState = _historyState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val today = currentLocalDate().toString()
    private val _fromDate = MutableStateFlow(today)
    val fromDate = _fromDate.asStateFlow()

    private val _toDate = MutableStateFlow(today)
    val toDate = _toDate.asStateFlow()

    private val _selectedSale = MutableStateFlow<SalesMasterResponse?>(null)
    val selectedSale = _selectedSale.asStateFlow()

    private val _detailsState = MutableStateFlow<DetailsState>(DetailsState.Idle)
    val detailsState = _detailsState.asStateFlow()

    private val _salesEntryState = MutableStateFlow<SalesEntryState>(SalesEntryState.Idle)
    val salesEntryState = _salesEntryState.asStateFlow()

    private val _salesCart = MutableStateFlow<List<SalesEntryCartLine>>(emptyList())
    val salesCart = _salesCart.asStateFlow()

    private val _selectedEntryTransaction = MutableStateFlow<InvTransactionResponse?>(null)
    val selectedEntryTransaction = _selectedEntryTransaction.asStateFlow()

    private val _selectedEntryLedgerId = MutableStateFlow("")
    val selectedEntryLedgerId = _selectedEntryLedgerId.asStateFlow()

    private val _entryDate = MutableStateFlow(currentLocalDate().toString())
    val entryDate = _entryDate.asStateFlow()

    private val _entryTime = MutableStateFlow(currentTime())
    val entryTime = _entryTime.asStateFlow()

    private val _entrySearch = MutableStateFlow("")
    val entrySearch = _entrySearch.asStateFlow()

    private val _billDiscount = MutableStateFlow("0")
    val billDiscount = _billDiscount.asStateFlow()

    private val _transactionSettings = MutableStateFlow<List<InvTransactionSettingsResponse>>(emptyList())
    val transactionSettings = _transactionSettings.asStateFlow()

    private val _selectedTransactionSettingRows = MutableStateFlow<Set<String>>(emptySet())
    val selectedTransactionSettingRows = _selectedTransactionSettingRows.asStateFlow()

    private val _transactionSettingValues = MutableStateFlow<Map<String, String>>(emptyMap())
    val transactionSettingValues = _transactionSettingValues.asStateFlow()

    private val _isSavingEntry = MutableStateFlow(false)
    val isSavingEntry = _isSavingEntry.asStateFlow()

    private val _entryFeedback = MutableStateFlow<SalesEntryFeedback?>(null)
    val entryFeedback = _entryFeedback.asStateFlow()

    private var entryRequestVersion = 0
    private var historyRequestVersion = 0
    private var detailsRequestVersion = 0

    init {
        loadSales()
    }

    fun loadSales() {
        val requestVersion = ++historyRequestVersion
        _historyState.value = HistoryState.Loading
        executeRequest(
            onSuccess = { sales ->
                if (requestVersion == historyRequestVersion) {
                    _historyState.value = HistoryState.Success(sales)
                }
            },
            onError = { message ->
                if (requestVersion == historyRequestVersion) {
                    _historyState.value = HistoryState.Error(message)
                }
            },
        ) {
            apiRepository.getSalesMasters()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateDateRange(from: String = _fromDate.value, to: String = _toDate.value) {
        _fromDate.value = from
        _toDate.value = to
    }

    fun selectSale(sale: SalesMasterResponse) {
        _selectedSale.value = sale
        val requestVersion = ++detailsRequestVersion
        _detailsState.value = DetailsState.Loading
        executeRequest(
            onSuccess = { details ->
                if (requestVersion == detailsRequestVersion) {
                    _detailsState.value = DetailsState.Success(details)
                }
            },
            onError = { message ->
                if (requestVersion == detailsRequestVersion) {
                    _detailsState.value = DetailsState.Error(message)
                }
            },
        ) {
            apiRepository.getSalesDetailsByMasterId(sale.sales_master_id)
        }
    }

    fun retrySelectedSaleDetails() {
        _selectedSale.value?.let(::selectSale)
    }

    fun closeSaleDetails() {
        detailsRequestVersion++
        _selectedSale.value = null
        _detailsState.value = DetailsState.Idle
    }

    fun loadSalesEntry(force: Boolean = false) {
        if (!force && _salesEntryState.value is SalesEntryState.Ready) return

        val requestVersion = ++entryRequestVersion
        val preferredTransactionId = _selectedEntryTransaction.value?.transactionId
        val preferredLedgerId = _selectedEntryLedgerId.value
        _salesEntryState.value = SalesEntryState.Loading
        viewModelScope.launch {
            try {
                val items = apiRepository.getMasterMenuItems()
                    .requireData("Products")
                    .filter { it.is_active == 1L }
                val ledgers = apiRepository.getMasterLedgers()
                    .requireData("Customer accounts")
                    .filter { it.is_active }
                val transactions = apiRepository.getTransactions(
                    page = 0,
                    size = 500,
                    type = null,
                    branchId = null,
                    fromDate = null,
                    toDate = null,
                    status = null,
                ).requireData("Sales transactions").content.filter { transaction ->
                    transaction.status == true &&
                        transaction.isActive == true &&
                        transaction.transactionGroup?.voucher_type
                            ?.equals("ITEM SALES", ignoreCase = true) == true
                }
                val taxes = apiRepository.getTaxes(page = 0, size = 500)
                    .requireData("Tax rates").content
                val generalSettings = apiRepository.getGeneralSettings()
                    .requireData("General settings").firstOrNull()
                    ?: error("General settings are not configured")
                val inventorySettings = apiRepository.getInventorySettings()
                    .requireData("Inventory settings").firstOrNull()
                    ?: error("Inventory settings are not configured")
                val user = localRepository.getUser()
                    ?: error("Signed-in staff details are unavailable; sign in again")
                val godownId = user.godown.godown_id
                if (godownId.isBlank()) error("The signed-in staff member has no assigned godown")
                if (transactions.isEmpty()) {
                    error("No active Item Sales transaction is configured")
                }
                val usedBillNumbers = apiRepository.getSalesMasters()
                    .requireData("Existing sales").mapTo(mutableSetOf()) { it.sales_master_id }

                if (requestVersion != entryRequestVersion) return@launch
                val data = SalesEntryData(
                    items = items,
                    ledgers = ledgers,
                    transactions = transactions,
                    taxes = taxes,
                    isTaxIncluded = generalSettings.is_tax_included,
                    inventorySettings = inventorySettings,
                    godownId = godownId,
                    usedBillNumbers = usedBillNumbers,
                )
                _salesEntryState.value = SalesEntryState.Ready(data)
                _entryDate.value = currentLocalDate().toString()
                _entryTime.value = currentTime()
                _selectedEntryTransaction.value =
                    transactions.firstOrNull { it.transactionId == preferredTransactionId }
                        ?: transactions.first()
                _selectedEntryLedgerId.value =
                    ledgers.firstOrNull { it.ledger_id == preferredLedgerId }?.ledger_id
                        ?: ledgers.firstOrNull { it.is_default }?.ledger_id.orEmpty()
                if (force) {
                    _salesCart.value = emptyList()
                    _billDiscount.value = "0"
                }
                loadTransactionSettings(_selectedEntryTransaction.value!!, requestVersion)
            } catch (error: Exception) {
                if (requestVersion == entryRequestVersion) {
                    _salesEntryState.value = SalesEntryState.Error(
                        error.message ?: "Unable to load sales-entry data",
                    )
                }
            }
        }
    }

    fun selectEntryTransaction(transactionId: String) {
        val data = (_salesEntryState.value as? SalesEntryState.Ready)?.data ?: return
        val transaction = data.transactions.firstOrNull { it.transactionId == transactionId } ?: return
        _selectedEntryTransaction.value = transaction
        _selectedTransactionSettingRows.value = emptySet()
        _transactionSettingValues.value = emptyMap()
        val requestVersion = ++entryRequestVersion
        viewModelScope.launch {
            try {
                loadTransactionSettings(transaction, requestVersion)
            } catch (error: Exception) {
                if (requestVersion == entryRequestVersion) {
                    _salesEntryState.value = SalesEntryState.Error(
                        error.message ?: "Unable to load transaction settings",
                    )
                }
            }
        }
    }

    private suspend fun loadTransactionSettings(
        transaction: InvTransactionResponse,
        requestVersion: Int,
    ) {
        val transactionId = transaction.transactionId
            ?: error("The selected Item Sales transaction has no ID")
        val settings = apiRepository.getTransactionSettings(transactionId)
            .requireData("Transaction settings")
            .filter { setting ->
                setting.isActive == true &&
                    !setting.row.isNullOrBlank() &&
                    setting.locked?.trim()?.uppercase() !in setOf("H", "HIDE") &&
                    setting.dataType?.trim()?.uppercase() != "CALCULATION" &&
                    !isReservedSalesSetting(setting)
            }
        if (requestVersion == entryRequestVersion) {
            _transactionSettings.value = settings
            _transactionSettingValues.value = settings.mapNotNull { setting ->
                setting.row?.let { row -> row to (setting.defaultValue ?: "0") }
            }.toMap()
        }
    }

    fun selectEntryLedger(ledgerId: String) {
        _selectedEntryLedgerId.value = ledgerId
        _entryFeedback.value = null
    }

    fun updateEntryDate(value: String) {
        _entryDate.value = value
    }

    fun updateEntryTime(value: String) {
        _entryTime.value = value
    }

    fun updateEntrySearch(value: String) {
        _entrySearch.value = value
    }

    fun updateBillDiscount(value: String) {
        _billDiscount.value = value
        _entryFeedback.value = null
    }

    fun clearSalesEntryDraft() {
        _salesCart.value = emptyList()
        _billDiscount.value = "0"
        _selectedTransactionSettingRows.value = emptySet()
        _transactionSettingValues.value = _transactionSettings.value.mapNotNull { setting ->
            setting.row?.let { row -> row to (setting.defaultValue ?: "0") }
        }.toMap()
        _entryFeedback.value = null
    }

    fun addItemToSalesCart(item: TblMenuItemResponse) {
        val data = (_salesEntryState.value as? SalesEntryState.Ready)?.data ?: return
        val itemId = item.menu_item_id
        val alreadyInCart = _salesCart.value.any { it.item.menu_item_id == itemId }
        _salesCart.value = if (alreadyInCart) {
            _salesCart.value.map { line ->
                if (line.item.menu_item_id == itemId) {
                    line.copy(quantity = ((line.quantity.toDoubleOrNull() ?: 0.0) + 1.0).toString())
                } else {
                    line
                }
            }
        } else {
            _salesCart.value + SalesEntryCartLine(
                item = item,
                batchesLoading = data.inventorySettings.batch,
            )
        }
        _entryFeedback.value = null
        if (!alreadyInCart && data.inventorySettings.batch) {
            viewModelScope.launch {
                try {
                    val batches = apiRepository.getSalesBatches(itemId)
                        .requireData("Batches for ${item.menu_item_name}")
                        .filter { it.is_active && it.stock_qty > 0.0 }
                    _salesCart.value = _salesCart.value.map { line ->
                        if (line.item.menu_item_id == itemId) {
                            line.copy(
                                batches = batches,
                                batchesLoading = false,
                                batchError = if (batches.isEmpty()) "No available batches" else null,
                            )
                        } else {
                            line
                        }
                    }
                    if (batches.isEmpty()) {
                        _entryFeedback.value = SalesEntryFeedback(
                            "No available batches for ${item.menu_item_name}",
                            isError = true,
                        )
                    }
                } catch (error: Exception) {
                    _salesCart.value = _salesCart.value.map { line ->
                        if (line.item.menu_item_id == itemId) {
                            line.copy(
                                batchesLoading = false,
                                batchError = error.message ?: "Unable to load batches",
                            )
                        } else {
                            line
                        }
                    }
                    _entryFeedback.value = SalesEntryFeedback(
                        error.message ?: "Unable to load batches for ${item.menu_item_name}",
                        isError = true,
                    )
                }
            }
        }
    }

    fun updateSalesCartLine(
        itemId: String,
        quantity: String? = null,
        rate: String? = null,
        discountPercent: String? = null,
    ) {
        _salesCart.value = _salesCart.value.map { line ->
            if (line.item.menu_item_id != itemId) line else line.copy(
                quantity = quantity ?: line.quantity,
                rate = rate ?: line.rate,
                discountPercent = discountPercent ?: line.discountPercent,
            )
        }
        _entryFeedback.value = null
    }

    fun removeSalesCartLine(itemId: String) {
        _salesCart.value = _salesCart.value.filterNot { it.item.menu_item_id == itemId }
        _entryFeedback.value = null
    }

    fun selectSalesCartBatch(itemId: String, batchId: String) {
        _salesCart.value = _salesCart.value.map { line ->
            if (line.item.menu_item_id == itemId) line.copy(selectedBatchId = batchId) else line
        }
        _entryFeedback.value = null
    }

    fun updateTransactionSettingSelected(row: String, selected: Boolean) {
        _selectedTransactionSettingRows.value = _selectedTransactionSettingRows.value.let { current ->
            if (selected) current + row else current - row
        }
        _entryFeedback.value = null
    }

    fun updateTransactionSettingValue(row: String, value: String) {
        _transactionSettingValues.value = _transactionSettingValues.value + (row to value)
        _entryFeedback.value = null
    }

    fun amountTransactionSettings(): List<InvTransactionSettingsResponse> =
        _transactionSettings.value.filter(::isAmountTransactionSetting)

    fun lineAmounts(line: SalesEntryCartLine): SalesEntryLineAmounts? {
        val data = (_salesEntryState.value as? SalesEntryState.Ready)?.data ?: return null
        val tax = data.taxes.firstOrNull { it.tax_id == line.item.tax_id } ?: return null
        val quantity = line.quantity.toDoubleOrNull() ?: return null
        val rate = line.rate.toDoubleOrNull() ?: return null
        val discountPercent = line.discountPercent.toDoubleOrNull() ?: return null
        return runCatching {
            calculateSalesEntryLineAmounts(
                quantity = quantity,
                rate = rate,
                discountPercent = discountPercent,
                tax = tax,
                isTaxIncluded = data.isTaxIncluded,
            )
        }.getOrNull()
    }

    fun salesEntryTotals(): SalesEntryTotals {
        val data = (_salesEntryState.value as? SalesEntryState.Ready)?.data
            ?: return SalesEntryTotals()
        val lineAmounts = _salesCart.value.mapNotNull(::lineAmounts)
        val sales = lineAmounts.sumOf { it.gst.basePrice }
        val tax = lineAmounts.sumOf { it.gst.gstAmount }
        val selectedLedger = data.ledgers.firstOrNull { it.ledger_id == _selectedEntryLedgerId.value }
        val interState = selectedLedger?.igst_status?.equals("YES", ignoreCase = true) == true
        val extraCharges = calculateSalesExtraCharges(
            settings = _transactionSettings.value.map { setting ->
                SalesTransactionChargeSetting(
                    row = setting.row,
                    tableName = setting.tableName,
                    dataType = setting.dataType,
                    defaultValue = setting.defaultValue,
                    accounts = setting.accounts,
                )
            },
            selectedRows = _selectedTransactionSettingRows.value,
            values = _transactionSettingValues.value,
            baseAmount = sales,
        )
        val billDiscountValue = _billDiscount.value.toDoubleOrNull() ?: 0.0
        return SalesEntryTotals(
            sales = sales,
            tax = tax,
            cgst = if (interState) 0.0 else lineAmounts.sumOf { it.gst.cgst },
            sgst = if (interState) 0.0 else lineAmounts.sumOf { it.gst.sgst },
            igst = if (interState) tax else 0.0,
            lineDiscount = lineAmounts.sumOf { it.discountAmount },
            extraCharges = extraCharges,
            billDiscount = billDiscountValue,
            netAmount = sales + tax + extraCharges - billDiscountValue,
        )
    }

    fun saveSalesEntry() {
        val data = (_salesEntryState.value as? SalesEntryState.Ready)?.data ?: return
        val transaction = _selectedEntryTransaction.value
        val ledger = data.ledgers.firstOrNull { it.ledger_id == _selectedEntryLedgerId.value }
        val billNumber = transaction?.transactionGroup?.let {
            it.voucher_prefix + it.starting_no
        }.orEmpty()
        val validationError = validateSalesEntry(data, transaction, ledger, billNumber)
        if (validationError != null) {
            _entryFeedback.value = SalesEntryFeedback(validationError, isError = true)
            return
        }

        val selectedTransaction = transaction!!
        val selectedLedger = ledger!!
        val totals = salesEntryTotals()
        val interState = selectedLedger.igst_status.equals("YES", ignoreCase = true)
        val details = _salesCart.value.map { line ->
            val tax = data.taxes.first { it.tax_id == line.item.tax_id }
            val amounts = lineAmounts(line) ?: error("Invalid values for ${line.item.menu_item_name}")
            SalesDetailsRequest(
                sales_master_id = billNumber,
                menu_item_id = line.item.menu_item_id,
                unit_id = line.item.unit_id,
                qty = line.quantity.toDouble(),
                box = 0.0,
                rate = line.rate.toDouble(),
                amount = amounts.gst.basePrice,
                discount = amounts.discountAmount,
                tax_id = tax.tax_id,
                tax_amount = amounts.gst.gstAmount,
                cgst_per = if (interState) 0.0 else tax.cgst_per,
                cgst_amt = if (interState) 0.0 else amounts.gst.cgst,
                sgst_per = if (interState) 0.0 else tax.sgst_per,
                sgst_amt = if (interState) 0.0 else amounts.gst.sgst,
                igst_per = if (interState) tax.tax_per else 0.0,
                igst_amt = if (interState) amounts.gst.gstAmount else 0.0,
                profit_per = 0.0,
                profit_amt = 0.0,
                total = amounts.gst.totalPrice,
                is_active = true,
                free_qty = 0.0,
                batch_id = line.selectedBatchId.ifBlank { "B1" },
                batchNumber = line.batches.firstOrNull { it.batch_id == line.selectedBatchId }
                    ?.batch_number.orEmpty(),
                total_qty = line.quantity.toDouble(),
            )
        }
        val master = SalesMasterRequest(
            sales_master_id = billNumber,
            sales_date = _entryDate.value,
            sales_time = _entryTime.value,
            ledger_id = selectedLedger.ledger_id,
            total_box = 0.0,
            total_qty = _salesCart.value.sumOf { it.quantity.toDouble() },
            total_amount = totals.sales + totals.extraCharges,
            total_tax = totals.tax,
            discount = totals.billDiscount,
            net_amount = totals.netAmount,
            remarks = "",
            godown_id = data.godownId,
            is_active = true,
            transaction_id = selectedTransaction.transactionId.orEmpty(),
            voucher_id = selectedTransaction.transactionGroup?.voucher_id.orEmpty(),
            member_id = selectedTransaction.transactionGroup?.starting_no.orEmpty(),
            member = selectedTransaction.transactionGroup?.voucher_id.orEmpty(),
        )

        _isSavingEntry.value = true
        _entryFeedback.value = null
        viewModelScope.launch {
            try {
                apiRepository.createSalesMaster(master).requireData("Sales bill $billNumber")
                details.forEachIndexed { index, detail ->
                    val result = apiRepository.createSalesDetails(detail)
                    if (result is ApiResult.Failure) {
                        throw IllegalStateException(
                            "Sales bill $billNumber was created, but the line for " +
                                "${_salesCart.value[index].item.menu_item_name} was not saved: " +
                                "${result.message}. The partial bill was not rolled back; reconcile it before retrying.",
                        )
                    }
                    result.requireData("Sales line for ${_salesCart.value[index].item.menu_item_name}")
                    val stockResult = apiRepository.updateSalesItemStock(
                        itemId = detail.menu_item_id,
                        quantity = detail.qty,
                    )
                    if (stockResult is ApiResult.Failure) {
                        throw IllegalStateException(
                            "Sales bill $billNumber and its item line were saved, but stock was not updated for " +
                                "${_salesCart.value[index].item.menu_item_name}: ${stockResult.message}. " +
                                "The partial bill was not rolled back; reconcile it before retrying.",
                        )
                    }
                    stockResult.requireData("Stock update for ${_salesCart.value[index].item.menu_item_name}")
                    val selectedBatch = _salesCart.value[index].batches.firstOrNull {
                        it.batch_id == detail.batch_id
                    }
                    if (selectedBatch != null) {
                        val newStock = selectedBatch.stock_qty - detail.qty
                        val batchResult = apiRepository.updateSalesBatchStock(
                            batchNumber = selectedBatch.batch_number,
                            stockQuantity = newStock,
                        )
                        if (batchResult is ApiResult.Failure) {
                            throw IllegalStateException(
                                "Sales bill $billNumber and item stock were saved, but batch stock was not updated " +
                                    "for ${selectedBatch.batch_number}: ${batchResult.message}. " +
                                    "The partial bill was not rolled back; reconcile it before retrying.",
                            )
                        }
                        batchResult.requireData("Batch stock update for ${selectedBatch.batch_number}")
                    }
                }
                val itemMovements = details.mapIndexed { index, detail ->
                    TblItemDetailsRequest(
                        item_id = detail.menu_item_id,
                        godown_id = data.godownId,
                        party_member = selectedTransaction.transactionGroup?.voucher_id.orEmpty(),
                        party_id = selectedLedger.ledger_id,
                        bill_no = billNumber,
                        date = _entryDate.value,
                        member = selectedLedger.ledger_id,
                        member_id = selectedTransaction.transactionGroup?.starting_no.orEmpty(),
                        bag_per_amt = detail.rate,
                        bag_in = 0.0,
                        bag_out = detail.qty,
                        weight_in = 0.0,
                        weight_out = 0.0,
                        amount_in = detail.total,
                        amount_out = 0.0,
                        transaction_id = selectedTransaction.transactionId.orEmpty(),
                    )
                }
                val movementResult = apiRepository.createSalesItemMovements(itemMovements)
                if (movementResult is ApiResult.Failure) {
                    throw IllegalStateException(
                        "Sales bill $billNumber, item lines, and stock quantities were saved, but inventory movement " +
                            "records were not: ${movementResult.message}. The partial bill was not rolled back; " +
                            "reconcile it before retrying.",
                    )
                }
                movementResult.requireData("Inventory movements for bill $billNumber")
                val transactionDetails = selectedTransactionSettings()
                if (transactionDetails.isNotEmpty()) {
                    val result = apiRepository.bulkAddTransactionDetails(transactionDetails)
                    if (result is ApiResult.Failure) {
                        throw IllegalStateException(
                            "Sales bill $billNumber and its item lines were saved, but transaction charges were not: " +
                                "${result.message}. The partial bill was not rolled back; reconcile it before retrying.",
                        )
                    }
                    result.requireData("Transaction charges for bill $billNumber")
                }
                _salesCart.value = emptyList()
                _billDiscount.value = "0"
                _entryFeedback.value = SalesEntryFeedback(
                    "Sales bill $billNumber and its ${details.size} item lines were saved.",
                    isError = false,
                )
                loadSales()
                loadSalesEntry(force = true)
            } catch (error: Exception) {
                _entryFeedback.value = SalesEntryFeedback(
                    error.message ?: "Unable to save the sales bill",
                    isError = true,
                )
            } finally {
                _isSavingEntry.value = false
            }
        }
    }

    private fun validateSalesEntry(
        data: SalesEntryData,
        transaction: InvTransactionResponse?,
        ledger: TblLedgerDetails?,
        billNumber: String,
    ): String? {
        if (transaction == null) return "Select an Item Sales transaction"
        if (ledger == null) return "Select a customer account"
        if (billNumber.isBlank()) return "The selected transaction has no bill number"
        if (billNumber in data.usedBillNumbers) {
            return "Bill number $billNumber already exists. The transaction's voucher number must be advanced before saving another sale."
        }
        if (_salesCart.value.isEmpty()) return "Add at least one item to the sale"
        if (data.inventorySettings.product && _salesCart.value.any { it.item.show_product }) {
            return "This sale contains serialized items. Serial/IMEI selection must be completed before saving."
        }
        if (data.inventorySettings.batch && _salesCart.value.any { line ->
                line.batchesLoading ||
                    line.batchError != null ||
                    line.batches.none { batch -> batch.batch_id == line.selectedBatchId } ||
                    line.batches.firstOrNull { batch -> batch.batch_id == line.selectedBatchId }
                        ?.stock_qty?.let { available -> (line.quantity.toDoubleOrNull() ?: 0.0) > available } == true
            }
        ) {
            return "Select an available batch with enough stock for every item"
        }
        if (data.taxes.isEmpty()) return "No tax rates are available"
        if (runCatching { LocalDate.parse(_entryDate.value) }.isFailure) {
            return "Enter a valid sale date in YYYY-MM-DD format"
        }
        if (runCatching { LocalTime.parse(_entryTime.value) }.isFailure) {
            return "Enter a valid sale time"
        }
        if (_salesCart.value.any { line -> data.taxes.none { it.tax_id == line.item.tax_id } }) {
            return "A tax rate is missing for one or more items"
        }
        if (_salesCart.value.any { line -> lineAmounts(line) == null }) {
            return "Check item quantity, rate, discount, and tax values"
        }
        if (_transactionSettingValues.value.any { (row, value) ->
                row in _selectedTransactionSettingRows.value &&
                    isAmountTransactionSetting(_transactionSettings.value.firstOrNull { it.row == row }) &&
                    value.toDoubleOrNull()?.isFinite() != true
            }
        ) {
            return "Enter a valid amount for every selected transaction charge"
        }
        val totals = salesEntryTotals()
        if (!totals.billDiscount.isFinite() || totals.billDiscount < 0.0) {
            return "Bill discount must be a non-negative number"
        }
        if (totals.billDiscount > totals.sales + totals.tax + totals.extraCharges) {
            return "Bill discount cannot exceed the sale total"
        }
        if (round(totals.netAmount * 100.0) <= 0.0) return "Sale total must be greater than zero"
        return null
    }

    private fun isAmountTransactionSetting(setting: InvTransactionSettingsResponse?): Boolean {
        if (setting == null) return false
        val tableName = setting.tableName.orEmpty()
            .lowercase()
            .replace("_", "")
            .replace("-", "")
        if (tableName in NON_AMOUNT_TRANSACTION_TABLES) return false
        val dataType = setting.dataType.orEmpty().trim().uppercase()
        return dataType in AMOUNT_TRANSACTION_DATA_TYPES || dataType.isBlank()
    }

    private fun isReservedSalesSetting(setting: InvTransactionSettingsResponse): Boolean {
        val name = setting.name?.trim()?.uppercase()
        val tableName = setting.tableName.orEmpty().trim().lowercase()
        return name in RESERVED_SALES_SETTING_NAMES &&
            !(name == "-" && tableName == "ledger")
    }

    private fun selectedTransactionSettings(): List<InvTransactionDetailsRequest> {
        val transaction = _selectedEntryTransaction.value ?: return emptyList()
        val transactionId = transaction.transactionId ?: return emptyList()
        val voucher = transaction.transactionGroup ?: return emptyList()
        return _transactionSettings.value.mapNotNull { setting ->
            val row = setting.row ?: return@mapNotNull null
            if (row !in _selectedTransactionSettingRows.value || !isAmountTransactionSetting(setting)) {
                return@mapNotNull null
            }
            InvTransactionDetailsRequest(
                transactionId = transactionId,
                transactionDate = _entryDate.value,
                member = voucher.voucher_id,
                memberId = voucher.starting_no,
                billNo = voucher.voucher_prefix + voucher.starting_no,
                name = setting.name,
                percentage = setting.percentage,
                amount = _transactionSettingValues.value[row] ?: setting.defaultValue ?: "0",
                dataType = setting.dataType,
                locked = setting.locked,
                tableName = setting.tableName,
                accounts = setting.accounts,
                col_name = setting.col_name,
                isActive = true,
            )
        }
    }

    private fun <T> ApiResult<T>.requireData(label: String): T =
        when (this) {
            is ApiResult.Success -> data
            is ApiResult.Failure -> throw IllegalStateException("$label: $message", exception)
        }

    private companion object {
        val NON_AMOUNT_TRANSACTION_TABLES = setOf(
            "customer", "customerid", "empid", "billnoid", "billnoid1",
            "ledgerid", "vehicleid", "quotationid",
        )
        val AMOUNT_TRANSACTION_DATA_TYPES = setOf(
            "N", "NUMBER", "NUMERIC", "AMOUNT", "DECIMAL", "DOUBLE", "FLOAT",
            "P", "PCT", "PERCENT", "PERCENTAGE",
        )
        val RESERVED_SALES_SETTING_NAMES = setOf(
            "PURCHASE", "PURCHASE RETURN", "TAX PURCHASE", "TAX SALES", "SALES",
            "SALES RETURN", "BILL", "BILL NO", "TAX", "GST", "DISCOUNT",
            "DISCOUNT RECEIVED", "DISCOUNT PAID", "IGST", "SGST", "CGST",
            "-", "SUB TOTAL", "SUBTOTAL", "TOTAL",
        )

        fun currentTime(): String =
            Clock.System.now()
                .toLocalDateTime(TimeZone.currentSystemDefault())
                .time
                .toString()
                .take(8)
    }
}

internal fun isWithinSalesDateRange(salesDate: String, fromDate: String, toDate: String): Boolean {
    if (fromDate > toDate) return false
    val date = salesDate.take(10)
    return date.length == 10 && date >= fromDate && date <= toDate
}
