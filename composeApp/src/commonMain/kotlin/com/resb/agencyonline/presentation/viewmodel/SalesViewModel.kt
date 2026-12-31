package com.resb.agencyonline.presentation.viewmodel

import com.resb.agencyonline.data.models.SalesDetailsResponse
import com.resb.agencyonline.data.models.SalesMasterResponse
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.core.time.currentLocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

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
}

internal fun isWithinSalesDateRange(salesDate: String, fromDate: String, toDate: String): Boolean {
    if (fromDate > toDate) return false
    val date = salesDate.take(10)
    return date.length == 10 && date >= fromDate && date <= toDate
}
