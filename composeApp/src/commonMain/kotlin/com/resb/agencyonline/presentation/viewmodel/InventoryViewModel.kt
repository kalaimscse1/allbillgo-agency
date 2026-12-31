package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class InventoryViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    // UI State for transactions
    sealed interface TransactionState {
        data class Loading(val message: String = "Loading transactions...") : TransactionState
        data class Success(
            val transactions: List<InvTransactionResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : TransactionState
        data class Error(val message: String) : TransactionState
    }

    private val _transactionState = MutableStateFlow<TransactionState>(TransactionState.Loading())
    val transactionState = _transactionState.asStateFlow()

    // UI State for physical stocks
    sealed interface PhysicalStockState {
        data class Loading(val message: String = "Loading physical stocks...") : PhysicalStockState
        data class Success(
            val stocks: List<InvPhysicalStockResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : PhysicalStockState
        data class Error(val message: String) : PhysicalStockState
    }

    private val _physicalStockState = MutableStateFlow<PhysicalStockState>(PhysicalStockState.Loading())
    val physicalStockState = _physicalStockState.asStateFlow()

    // UI State for products
    sealed interface ProductState {
        data class Loading(val message: String = "Loading products...") : ProductState
        data class Success(
            val products: List<InvProductMasterResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ProductState
        data class Error(val message: String) : ProductState
    }

    private val _productState = MutableStateFlow<ProductState>(ProductState.Loading())
    val productState = _productState.asStateFlow()

    // UI State for godowns
    private val _godowns = MutableStateFlow<List<TblGodown>>(emptyList())
    val godowns = _godowns.asStateFlow()

    // Filters
    var currentTransactionPage = 0
    var currentPhysicalStockPage = 0
    var currentProductPage = 0
    private val pageSize = 20

    var transactionTypeFilter: String? = null
    var transactionBranchFilter: Long? = null
    var transactionFromDate: String? = null
    var transactionToDate: String? = null
    var transactionStatusFilter: String? = null

    var productCategoryFilter: Long? = null
    var productGroupFilter: Long? = null
    var productSearchQuery: String? = null
    var productActiveFilter: Boolean? = null

    init {
        loadGodowns()
    }

    // Transactions
    fun loadTransactions(append: Boolean = false) {
        if (!append) {
            currentTransactionPage = 0
        }

        executeRequest(
            onLoading = { loading ->
                if (!append) _transactionState.value = if (loading) TransactionState.Loading() else TransactionState.Loading()
            },
            onSuccess = { response: PaginatedResponse<InvTransactionResponse> ->
                val currentData = when (val state = _transactionState.value) {
                    is TransactionState.Success -> state.transactions
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _transactionState.value = TransactionState.Success(
                    transactions = newData,
                    hasMore = !response.last,
                    currentPage = response.pageNumber
                )
                currentTransactionPage = response.pageNumber + 1
            },
            onError = { message ->
                _transactionState.value = TransactionState.Error(message)
            }
        ) {
            apiRepository.getTransactions(
                page = currentTransactionPage,
                size = pageSize,
                type = transactionTypeFilter,
                branchId = transactionBranchFilter,
                fromDate = transactionFromDate,
                toDate = transactionToDate,
                status = transactionStatusFilter
            )
        }
    }

    fun loadMoreTransactions() {
        val currentState = _transactionState.value
        if (currentState is TransactionState.Success && currentState.hasMore) {
            loadTransactions(append = true)
        }
    }

    fun createTransaction(request: InvTransactionRequest) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: InvTransactionResponse ->
                // Add to top of list
                val currentState = _transactionState.value
                if (currentState is TransactionState.Success) {
                    _transactionState.value = TransactionState.Success(
                        transactions = listOf(response) + currentState.transactions,
                        hasMore = currentState.hasMore,
                        currentPage = currentState.currentPage
                    )
                }
            },
            onError = { message -> }
        ) {
            apiRepository.createTransaction(request)
        }
    }

    // Physical Stocks
    fun loadPhysicalStocks(append: Boolean = false) {
        if (!append) {
            currentPhysicalStockPage = 0
        }

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<InvPhysicalStockResponse> ->
                val currentData = when (val state = _physicalStockState.value) {
                    is PhysicalStockState.Success -> state.stocks
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _physicalStockState.value = PhysicalStockState.Success(
                    stocks = newData,
                    hasMore = !response.last,
                    currentPage = response.pageNumber
                )
                currentPhysicalStockPage = response.pageNumber + 1
            },
            onError = { message ->
                _physicalStockState.value = PhysicalStockState.Error(message)
            }
        ) {
            apiRepository.getPhysicalStocks(
                page = currentPhysicalStockPage,
                size = pageSize,
                branchId = null,
                fromDate = null,
                toDate = null,
                status = null
            )
        }
    }

    fun loadMorePhysicalStocks() {
        val currentState = _physicalStockState.value
        if (currentState is PhysicalStockState.Success && currentState.hasMore) {
            loadPhysicalStocks(append = true)
        }
    }

    // Products
    fun loadProducts(append: Boolean = false) {
        if (!append) {
            currentProductPage = 0
        }

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<InvProductMasterResponse> ->
                val currentData = when (val state = _productState.value) {
                    is ProductState.Success -> state.products
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _productState.value = ProductState.Success(
                    products = newData,
                    hasMore = !response.last,
                    currentPage = response.pageNumber
                )
                currentProductPage = response.pageNumber + 1
            },
            onError = { message ->
                _productState.value = ProductState.Error(message)
            }
        ) {
            apiRepository.getProducts(
                page = currentProductPage,
                size = pageSize,
                categoryId = productCategoryFilter,
                groupId = productGroupFilter,
                search = productSearchQuery,
                isActive = productActiveFilter
            )
        }
    }

    fun loadMoreProducts() {
        val currentState = _productState.value
        if (currentState is ProductState.Success && currentState.hasMore) {
            loadProducts(append = true)
        }
    }

    // Godowns
    fun loadGodowns() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { godownList: List<TblGodown> ->
                _godowns.value = godownList
                localRepository.saveCachedGodowns(godownList)
            },
            onError = { _ ->
                // Load from cache
                _godowns.value = localRepository.getCachedGodowns() ?: emptyList()
            }
        ) {
            apiRepository.getGodowns(null)
        }
    }

    fun refreshAll() {
        loadTransactions()
        loadPhysicalStocks()
        loadProducts()
        loadGodowns()
    }

    fun clearTransactionFilters() {
        transactionTypeFilter = null
        transactionBranchFilter = null
        transactionFromDate = null
        transactionToDate = null
        transactionStatusFilter = null
        loadTransactions()
    }

    fun clearProductFilters() {
        productCategoryFilter = null
        productGroupFilter = null
        productSearchQuery = null
        productActiveFilter = null
        loadProducts()
    }
}