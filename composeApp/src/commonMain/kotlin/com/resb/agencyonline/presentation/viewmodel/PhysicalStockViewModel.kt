package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PhysicalStockViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading physical stocks...") : ListState
        data class Success(
            val stocks: List<InvPhysicalStockResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    sealed interface DetailState {
        data class Loading(val message: String = "Loading physical stock...") : DetailState
        data class Success(
            val stock: InvPhysicalStockResponse,
            val products: List<InvPhysicalStockProductResponse>
        ) : DetailState
        data class Error(val message: String) : DetailState
    }

    private val _detailState = MutableStateFlow<DetailState>(DetailState.Loading())
    val detailState = _detailState.asStateFlow()

    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val stock: InvPhysicalStockResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    var currentPage = 0
    private val pageSize = 20
    var branchFilter: Long? = null
    var fromDateFilter: String? = null
    var toDateFilter: String? = null
    var statusFilter: String? = null

    // Form fields
    var physicalStockDate: String by mutableStateOf(com.resb.agencyonline.core.time.currentLocalDate().toString())
    var branchId: Long by mutableStateOf(0)
    var godownId: Long? by mutableStateOf(null)
    var narration: String by mutableStateOf("")
    var status: String by mutableStateOf("DRAFT")

    // Products
    private val _products = MutableStateFlow<List<InvPhysicalStockProductResponse>>(emptyList())
    val products = _products.asStateFlow()

    private val _godowns = MutableStateFlow<List<TblGodown>>(emptyList())
    val godowns = _godowns.asStateFlow()

    private val _branches = MutableStateFlow<List<BranchResponse>>(emptyList())
    val branches = _branches.asStateFlow()

    init {
        loadReferenceData()
    }

    fun loadPhysicalStocks(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<InvPhysicalStockResponse> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.stocks
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(stocks = newData, hasMore = !response.last, currentPage = response.pageNumber)
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _listState.value = ListState.Error(message) }
        ) {
            apiRepository.getPhysicalStocks(currentPage, pageSize, branchFilter, fromDateFilter, toDateFilter, statusFilter)
        }
    }

    fun loadMorePhysicalStocks() {
        val state = _listState.value
        if (state is ListState.Success && state.hasMore) loadPhysicalStocks(append = true)
    }

    fun loadPhysicalStock(id: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { stock: InvPhysicalStockResponse ->
                _detailState.value = DetailState.Success(stock, emptyList())
                loadPhysicalStockProducts(id)
            },
            onError = { message -> _detailState.value = DetailState.Error(message) }
        ) {
            apiRepository.getPhysicalStock(id)
        }
    }

    fun loadPhysicalStockProducts(physicalStockId: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { productsList: List<InvPhysicalStockProductResponse> ->
                _products.value = productsList
                val stock = (_detailState.value as? DetailState.Success)?.stock
                if (stock != null) {
                    _detailState.value = DetailState.Success(stock, productsList)
                }
            },
            onError = { message -> _detailState.value = DetailState.Error(message) }
        ) {
            apiRepository.getPhysicalStockProducts(physicalStockId)
        }
    }

    private fun loadReferenceData() {
        executeRequest(onLoading = { _ -> }, onSuccess = { r: List<BranchResponse> -> _branches.value = r }, onError = { _ -> }) {
            apiRepository.getBranches()
        }
        executeRequest(onLoading = { _ -> }, onSuccess = { r: List<TblGodown> -> _godowns.value = r }, onError = { _ -> }) {
            apiRepository.getGodowns(null)
        }
    }

    fun createPhysicalStock() {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = InvPhysicalStockRequest(
            physical_stock_id = 0, item_id = "", batch_id = "", godown_id = godownId?.toString().orEmpty(),
            party_id = branchId?.toString().orEmpty(), transaction_id = "", physical_date = physicalStockDate,
            member = "", member_id = "", bill = "", purpose = narration, rate = 0.0,
            stock = 0.0, actual = 0.0, sales = 0.0, stock_weight = 0.0,
            actual_weight = 0.0, sales_weight = 0.0, tax = 0.0, amount = 0.0,
            is_active = status == "Active"
        )
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: InvPhysicalStockResponse ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = ListState.Success(stocks = listOf(response) + state.stocks, hasMore = state.hasMore, currentPage = state.currentPage)
                }
            },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.createPhysicalStock(request)
        }
    }

    fun updatePhysicalStock(id: Long) {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = InvPhysicalStockRequest(
            physical_stock_id = id, item_id = "", batch_id = "", godown_id = godownId?.toString().orEmpty(),
            party_id = branchId?.toString().orEmpty(), transaction_id = "", physical_date = physicalStockDate,
            member = "", member_id = "", bill = "", purpose = narration, rate = 0.0,
            stock = 0.0, actual = 0.0, sales = 0.0, stock_weight = 0.0,
            actual_weight = 0.0, sales_weight = 0.0, tax = 0.0, amount = 0.0,
            is_active = status == "Active"
        )
        executeRequest(onLoading = { _ -> }, onSuccess = { response: InvPhysicalStockResponse -> _formState.value = FormState.Success(response) }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.updatePhysicalStock(id, request)
        }
    }

    fun deletePhysicalStock(id: Long, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.deletePhysicalStock(id)
        }
    }

    fun addProduct(product: InvPhysicalStockProductRequest) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: InvPhysicalStockProductResponse ->
                _products.value = _products.value + response
                val stock = (_detailState.value as? DetailState.Success)?.stock
                if (stock != null) {
                    _detailState.value = DetailState.Success(stock, _products.value)
                }
            },
            onError = { _ -> }
        ) {
            apiRepository.addPhysicalStockProduct(product)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (physicalStockDate.isBlank()) errors["physicalStockDate"] = "Date required"
        if (branchId <= 0) errors["branchId"] = "Branch required"
        return errors
    }

    fun populateFromStock(stock: InvPhysicalStockResponse) {
        physicalStockDate = stock.physicalStockDate
        branchId = stock.branchId
        godownId = stock.godownId
        narration = stock.narration ?: ""
        status = stock.status
    }

    fun clearForm() {
        physicalStockDate = com.resb.agencyonline.core.time.currentLocalDate().toString()
        branchId = 0
        godownId = null
        narration = ""
        status = "DRAFT"
        _products.value = emptyList()
        _formState.value = FormState.Valid()
    }

    fun clearFilters() {
        branchFilter = null; fromDateFilter = null; toDateFilter = null; statusFilter = null
        loadPhysicalStocks()
    }
}