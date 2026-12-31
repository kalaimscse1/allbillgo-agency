package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.minus

class ReportViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    // Report types
    enum class ReportType(val title: String, val iconName: String) {
        SALES("Sales Report", "analytics"),
        STOCK("Stock Report", "inventory"),
        OUTSTANDING("Outstanding Report", "account_balance"),
        DAY_BOOK("Day Book", "calendar_today"),
        TRIAL_BALANCE("Trial Balance", "balance"),
        PROFIT_LOSS("Profit & Loss", "trending_up"),
        GST_REPORT("GST Report", "receipt"),
        PURCHASE_REPORT("Purchase Report", "shopping_cart"),
        COLLECTION_REPORT("Collection Report", "payments"),
        EXPENSE_REPORT("Expense Report", "credit_card"),
    }

    // UI State for reports
    sealed interface ReportState<T> {
        data class Loading<T>(val message: String = "Generating report...") : ReportState<T>
        data class Success<T>(val data: T) : ReportState<T>
        data class Error<T>(val message: String) : ReportState<T>
    }

    private val _salesReportState = MutableStateFlow<ReportState<List<SalesDetailsReportResponse>>>(ReportState.Loading())
    val salesReportState = _salesReportState.asStateFlow()

    private val _stockReportState = MutableStateFlow<ReportState<List<StockReportItem>>>(ReportState.Loading())
    val stockReportState = _stockReportState.asStateFlow()

    private val _outstandingReportState = MutableStateFlow<ReportState<List<OutstandingReportItem>>>(ReportState.Loading())
    val outstandingReportState = _outstandingReportState.asStateFlow()

    // Filters
    var salesFromDate: String = com.resb.agencyonline.core.time.currentLocalDate().minus(kotlinx.datetime.DatePeriod(days = 30)).toString()
    var salesToDate: String = com.resb.agencyonline.core.time.currentLocalDate().toString()
    var salesBranchFilter: Long? = null

    var stockBranchFilter: Long? = null
    var stockGodownFilter: Long? = null

    // Reference data
    private val _branches = MutableStateFlow<List<BranchResponse>>(emptyList())
    val branches = _branches.asStateFlow()

    private val _godowns = MutableStateFlow<List<TblGodown>>(emptyList())
    val godowns = _godowns.asStateFlow()

    init {
        loadReferenceData()
    }

    fun loadSalesReport() {
        executeRequest(
            onLoading = { _salesReportState.value = if (it) ReportState.Loading() else ReportState.Loading() },
            onSuccess = { report: List<SalesDetailsReportResponse> ->
                _salesReportState.value = ReportState.Success(report)
            },
            onError = { message ->
                _salesReportState.value = ReportState.Error(message)
            }
        ) {
            apiRepository.getSalesReport(salesFromDate, salesToDate, salesBranchFilter)
        }
    }

    fun loadStockReport() {
        executeRequest(
            onLoading = { _stockReportState.value = if (it) ReportState.Loading() else ReportState.Loading() },
            onSuccess = { report: List<StockReportItem> ->
                _stockReportState.value = ReportState.Success(report)
            },
            onError = { message ->
                _stockReportState.value = ReportState.Error(message)
            }
        ) {
            apiRepository.getStockReport(stockBranchFilter, stockGodownFilter)
        }
    }

    fun loadOutstandingReport() {
        executeRequest(
            onLoading = { _outstandingReportState.value = if (it) ReportState.Loading() else ReportState.Loading() },
            onSuccess = { report: List<OutstandingReportItem> ->
                _outstandingReportState.value = ReportState.Success(report)
            },
            onError = { message ->
                _outstandingReportState.value = ReportState.Error(message)
            }
        ) {
            apiRepository.getOutstandingReport()
        }
    }

    private fun loadReferenceData() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { branchesList: List<BranchResponse> ->
                _branches.value = branchesList
            },
            onError = { _ -> }
        ) {
            apiRepository.getBranches()
        }

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { godownsList: List<TblGodown> ->
                _godowns.value = godownsList
            },
            onError = { _ -> }
        ) {
            apiRepository.getGodowns(null)
        }
    }

    // Export functionality
    fun exportToCsv(reportType: ReportType, data: List<Any>): String {
        return when (reportType) {
            ReportType.SALES -> exportSalesToCsv(data as List<SalesDetailsReportResponse>)
            ReportType.STOCK -> exportStockToCsv(data as List<StockReportItem>)
            ReportType.OUTSTANDING -> exportOutstandingToCsv(data as List<OutstandingReportItem>)
            else -> ""
        }
    }

    private fun exportSalesToCsv(data: List<SalesDetailsReportResponse>): String {
        val header = "Menu Item,Quantity,Amount,Discount,Tax,Total\n"
        val rows = data.joinToString("\n") { item ->
            "${item.menu_item_name},${item.qty},${item.amount},${item.discount},${item.tax},${item.total}"
        }
        return header + rows
    }

    private fun exportStockToCsv(data: List<StockReportItem>): String {
        val header = "Product ID,Product Name,Category,Current Stock,Min Stock,Max Stock,Valuation,Godown\n"
        val rows = data.joinToString("\n") { item ->
            "${item.productId},${item.productName},${item.categoryName ?: ""},${item.currentStock},${item.minStock},${item.maxStock},${item.valuation},${item.godownName ?: ""}"
        }
        return header + rows
    }

    private fun exportOutstandingToCsv(data: List<OutstandingReportItem>): String {
        val header = "Party ID,Party Name,Party Type,Outstanding Amount,Credit Limit,Credit Days,Last Transaction Date\n"
        val rows = data.joinToString("\n") { item ->
            "${item.partyId},${item.partyName},${item.partyType},${item.outstandingAmount},${item.creditLimit},${item.creditDays},${item.lastTransactionDate ?: ""}"
        }
        return header + rows
    }

    fun printReport(csvContent: String, filename: String) {
        // In web, we'll create a blob and trigger download
        // This will be implemented in the UI layer using platform-specific code
    }
}