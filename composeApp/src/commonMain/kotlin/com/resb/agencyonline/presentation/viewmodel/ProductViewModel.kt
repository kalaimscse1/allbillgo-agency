package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    // UI State for product list
    sealed interface ListState {
        data class Loading(val message: String = "Loading products...") : ListState
        data class Success(
            val products: List<InvProductMasterResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()
    val uiState = listState

    // UI State for product detail
    sealed interface DetailState {
        data class Loading(val message: String = "Loading product...") : DetailState
        data class Success(
            val product: InvProductMasterResponse,
            val details: List<InvProductDetailsResponse>
        ) : DetailState
        data class Error(val message: String) : DetailState
    }

    private val _detailState = MutableStateFlow<DetailState>(DetailState.Loading())
    val detailState = _detailState.asStateFlow()

    // Form state
    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val product: InvProductMasterResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    // Filters
    var currentPage = 0
    private val pageSize = 20
    var categoryFilter: Long? = null
    var groupFilter: Long? = null
    var searchQuery: String? = null
    var activeFilter: Boolean? = null
    var selectedProducts: List<Long> = emptyList()
    var editingProductId: Long? = null
    var editingProduct: InvProductMasterResponse? = null

    // Form fields
    var productName: String = ""
    var productCode: String = ""
    var categoryId: Long? = null
    var groupId: Long? = null
    var unitId: Long? = null
    var hsnCode: String = ""
    var gstPercent: Double = 0.0
    var isBatchWise: Boolean = false
    var isExpiryDate: Boolean = false
    var minStockLevel: Double = 0.0
    var maxStockLevel: Double = 0.0
    var reorderLevel: Double = 0.0
    var isActive: Boolean = true
    var saleRate: Double = 0.0
    var purchaseRate: Double = 0.0
    var currentStock: Double = 0.0

    val selectedCategory: CategoryResponse?
        get() = _categories.value.firstOrNull { it.id.toLongOrNull() == categoryFilter }
    val selectedGroup: CategoryResponse?
        get() = _groups.value.firstOrNull { it.id.toLongOrNull() == groupFilter }
    val selectedTax: TaxResponse?
        get() = _taxes.value.firstOrNull()

    // Details
    private val _details = MutableStateFlow<List<InvProductDetailsResponse>>(emptyList())
    val details = _details.asStateFlow()

    // Reference data
    private val _categories = MutableStateFlow<List<CategoryResponse>>(emptyList())
    val categories = _categories.asStateFlow()

    private val _groups = MutableStateFlow<List<CategoryResponse>>(emptyList())
    val groups = _groups.asStateFlow()

    private val _units = MutableStateFlow<List<UnitResponse>>(emptyList())
    val units = _units.asStateFlow()

    private val _taxes = MutableStateFlow<List<TaxResponse>>(emptyList())
    val taxes = _taxes.asStateFlow()

    init {
        loadReferenceData()
        loadProducts()
    }

    fun loadProducts(append: Boolean = false) {
        if (!append) {
            currentPage = 0
        }

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<InvProductMasterResponse> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.products
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(
                    products = newData,
                    hasMore = !response.last,
                    currentPage = response.pageNumber
                )
                currentPage = response.pageNumber + 1
            },
            onError = { message ->
                _listState.value = ListState.Error(message)
            }
        ) {
            apiRepository.getProducts(
                page = currentPage,
                size = pageSize,
                categoryId = categoryFilter,
                groupId = groupFilter,
                search = searchQuery,
                isActive = activeFilter
            )
        }
    }

    fun loadMoreProducts() {
        val currentState = _listState.value
        if (currentState is ListState.Success && currentState.hasMore) {
            loadProducts(append = true)
        }
    }

    fun loadProduct(id: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { product: InvProductMasterResponse ->
                _detailState.value = DetailState.Loading("Loading details...")
                loadProductDetails(id, product)
            },
            onError = { message ->
                _detailState.value = DetailState.Error(message)
            }
        ) {
            apiRepository.getProduct(id)
        }
    }

    fun loadProductDetails(productId: Long, product: InvProductMasterResponse? = null) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { detailsList: List<InvProductDetailsResponse> ->
                _details.value = detailsList
                val selectedProduct = product ?: editingProduct
                if (selectedProduct != null) {
                    _detailState.value = DetailState.Success(selectedProduct, detailsList)
                }
            },
            onError = { message ->
                _detailState.value = DetailState.Error(message)
            }
        ) {
            apiRepository.getProductDetails(productId)
        }
    }

    fun createProduct() {
        val errors = validateForm()
        if (errors.isNotEmpty()) {
            _formState.value = FormState.Invalid(errors)
            return
        }

        _formState.value = FormState.Submitting()

        val request = InvProductMasterRequest(
            product_master_id = "", product_no = productCode, model = "", color = "",
            description = productName, item_id = categoryId?.toString().orEmpty(), is_active = isActive
        )

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: InvProductMasterResponse ->
                _formState.value = FormState.Success(response)
                // Add to list
                val currentState = _listState.value
                if (currentState is ListState.Success) {
                    _listState.value = ListState.Success(
                        products = listOf(response) + currentState.products,
                        hasMore = currentState.hasMore,
                        currentPage = currentState.currentPage
                    )
                }
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.createProduct(request)
        }
    }

    fun updateProduct(id: Long) {
        val errors = validateForm()
        if (errors.isNotEmpty()) {
            _formState.value = FormState.Invalid(errors)
            return
        }

        _formState.value = FormState.Submitting()

        val request = InvProductMasterRequest(
            product_master_id = id.toString(), product_no = productCode, model = "", color = "",
            description = productName, item_id = categoryId?.toString().orEmpty(), is_active = isActive
        )

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: InvProductMasterResponse ->
                _formState.value = FormState.Success(response)
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.updateProduct(id, request)
        }
    }

    fun updateProduct() {
        val id = editingProductId
        if (id == null) {
            _formState.value = FormState.Error("Select a product to update")
            return
        }
        updateProduct(id)
    }

    fun editProduct(id: Long) {
        val products = (_listState.value as? ListState.Success)?.products.orEmpty()
        products.firstOrNull { it.id == id.toString() }?.let(::populateFromProduct)
    }

    fun viewProductDetail(id: Long) = loadProduct(id)

    fun viewProductStock(id: Long) = loadProductDetails(id)

    fun clearEditingProduct() = clearForm()

    fun importProducts() {
        _formState.value = FormState.Error("Product import is not supported by the configured API.")
    }

    fun exportProducts(): String {
        val products = (_listState.value as? ListState.Success)?.products.orEmpty()
        return buildString {
            appendLine("Product,Code,Category,Group,Unit,Min Stock,Max Stock")
            products.forEach { product ->
                appendLine(
                    listOf(
                        product.productName,
                        product.productCode.orEmpty(),
                        product.categoryName.orEmpty(),
                        product.groupName.orEmpty(),
                        product.unitName.orEmpty(),
                        product.minStockLevel,
                        product.maxStockLevel,
                    ).joinToString(","),
                )
            }
        }
    }

    fun deleteProduct(id: Long, onSuccess: () -> Unit) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { _: Boolean ->
                onSuccess()
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.deleteProduct(id)
        }
    }

    private fun loadReferenceData() {
        // Categories
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<CategoryResponse> ->
                _categories.value = response.content
            },
            onError = { _ -> }
        ) {
            apiRepository.getCategories(0, 100)
        }

        // Groups (same as categories for now)
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<CategoryResponse> ->
                _groups.value = response.content
            },
            onError = { _ -> }
        ) {
            apiRepository.getCategories(0, 100)
        }

        // Units
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<UnitResponse> ->
                _units.value = response.content
            },
            onError = { _ -> }
        ) {
            apiRepository.getUnits(0, 100)
        }

        // Taxes
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<TaxResponse> ->
                _taxes.value = response.content
            },
            onError = { _ -> }
        ) {
            apiRepository.getTaxes(0, 100)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (productName.isBlank()) errors["productName"] = "Product name is required"
        if (productCode.isBlank()) errors["productCode"] = "Product code is required"
        if (categoryId == null) errors["categoryId"] = "Category is required"
        if (unitId == null) errors["unitId"] = "Unit is required"
        return errors
    }

    fun populateFromProduct(product: InvProductMasterResponse) {
        editingProductId = product.id.toLongOrNull()
        editingProduct = product
        productName = product.productName
        productCode = product.productCode ?: ""
        categoryId = product.categoryId
        groupId = product.groupId
        unitId = product.unitId
        hsnCode = product.hsnCode ?: ""
        gstPercent = product.gstPercent
        isBatchWise = product.isBatchWise
        isExpiryDate = product.isExpiryDate
        minStockLevel = product.minStockLevel
        maxStockLevel = product.maxStockLevel
        reorderLevel = product.reorderLevel
        isActive = product.isActive
        val details = _details.value.firstOrNull()
        saleRate = details?.saleRate ?: 0.0
        purchaseRate = details?.purchaseRate ?: 0.0
        currentStock = details?.currentStock ?: 0.0
    }

    fun clearForm() {
        productName = ""
        productCode = ""
        categoryId = null
        groupId = null
        unitId = null
        hsnCode = ""
        gstPercent = 0.0
        isBatchWise = false
        isExpiryDate = false
        minStockLevel = 0.0
        maxStockLevel = 0.0
        reorderLevel = 0.0
        isActive = true
        saleRate = 0.0
        purchaseRate = 0.0
        currentStock = 0.0
        editingProductId = null
        editingProduct = null
        _details.value = emptyList()
        _formState.value = FormState.Valid()
    }

    fun clearFilters() {
        categoryFilter = null
        groupFilter = null
        searchQuery = null
        activeFilter = null
        loadProducts()
    }
}