package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class CustomerViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface UiState {
        data object Loading : UiState { operator fun invoke() = this }
        data class Success(
            val data: List<CustomerResponse>,
            val currentPage: Int,
            val totalPages: Int,
            val hasMore: Boolean,
        ) : UiState
        data class Error(val message: String) : UiState
    }

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState = _uiState.asStateFlow()

    data class FilterState(
        val selectedArea: AreaResponse? = null,
        val selectedGroup: CustomerResponse? = null,
        val statusFilter: String? = null,
    )

    private val _filterState = MutableStateFlow(FilterState())
    val filterState = _filterState.asStateFlow()

    var selectedCustomers: List<Long> = emptyList()
    var editingCustomer: CustomerResponse? by mutableStateOf(null)
        private set

    // UI State for customer list
    sealed interface ListState {
        data class Loading(val message: String = "Loading customers...") : ListState
        data class Success(
            val customers: List<CustomerResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    // UI State for customer detail
    sealed interface DetailState {
        data class Loading(val message: String = "Loading customer...") : DetailState
        data class Success(val customer: CustomerResponse) : DetailState
        data class Error(val message: String) : DetailState
    }

    private val _detailState = MutableStateFlow<DetailState>(DetailState.Loading())
    val detailState = _detailState.asStateFlow()

    // Form state
    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val customer: CustomerResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    // Filters
    var currentPage = 0
    private val pageSize = 20
    var areaFilter: Long? = null
    var groupFilter: Long? = null
    var searchQuery: String = ""

    // Form fields
    var customerName: String = ""
    var contactNo: String = ""
    var email: String = ""
    var address: String = ""
    var areaId: Long? = null
    var customerGroupId: Long? = null
    var gstNumber: String = ""
    var creditLimit: Double = 0.0
    var creditDays: Int = 0
    var isActive: Boolean = true

    // Reference data
    private val _areas = MutableStateFlow<List<AreaResponse>>(emptyList())
    val areas = _areas.asStateFlow()

    private val _customerGroups = MutableStateFlow<List<CustomerResponse>>(emptyList())
    val customerGroups = _customerGroups.asStateFlow()

    init {
        loadReferenceData()
        loadCustomers()
    }

    fun setAreaFilter(area: AreaResponse?) {
        areaFilter = area?.id
        _filterState.value = _filterState.value.copy(selectedArea = area)
        loadCustomers()
    }

    fun setGroupFilter(group: CustomerResponse?) {
        groupFilter = group?.customerGroupId
        _filterState.value = _filterState.value.copy(selectedGroup = group)
        loadCustomers()
    }

    fun setStatusFilter(status: String?) {
        _filterState.value = _filterState.value.copy(statusFilter = status)
    }

    fun loadCustomers(page: Int = 0, append: Boolean = false) {
        if (!append) currentPage = page

        executeRequest(
            onLoading = { loading -> if (loading) _uiState.value = UiState.Loading },
            onSuccess = { response: PaginatedResponse<CustomerResponse> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.customers
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(
                    customers = newData,
                    hasMore = !response.last,
                    currentPage = response.pageNumber
                )
                _uiState.value = UiState.Success(
                    data = newData,
                    currentPage = response.pageNumber,
                    totalPages = response.totalPages,
                    hasMore = !response.last,
                )
                currentPage = response.pageNumber + 1
            },
            onError = { message ->
                _listState.value = ListState.Error(message)
                _uiState.value = UiState.Error(message)
            }
        ) {
            apiRepository.getCustomers(
                page = currentPage,
                size = pageSize,
                areaId = areaFilter,
                groupId = groupFilter,
                search = searchQuery.takeIf(String::isNotBlank)
            )
        }
    }

    fun loadMoreCustomers() {
        val currentState = _listState.value
        if (currentState is ListState.Success && currentState.hasMore) {
            loadCustomers(page = currentPage, append = true)
        }
    }

    fun loadCustomer(id: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { customer: CustomerResponse ->
                _detailState.value = DetailState.Success(customer)
            },
            onError = { message ->
                _detailState.value = DetailState.Error(message)
            }
        ) {
            apiRepository.getCustomer(id)
        }
    }

    fun viewCustomerDetail(id: Long) = loadCustomer(id)

    fun editCustomer(id: Long) {
        _formState.value = FormState.Submitting()
        executeRequest(
            onSuccess = { customer: CustomerResponse ->
                populateFromCustomer(customer)
                editingCustomer = customer
            },
            onError = { message -> _formState.value = FormState.Error(message) },
        ) {
            apiRepository.getCustomer(id)
        }
    }

    fun clearEditingCustomer() {
        editingCustomer = null
        clearForm()
    }

    fun viewCustomerLedger(id: Long) = loadCustomer(id)

    fun importCustomers() {
        _formState.value = FormState.Error("Customer import is not supported by the configured API.")
    }

    fun exportCustomers() {
        _formState.value = FormState.Error("Customer export is not supported by the configured API.")
    }

    fun createCustomer() {
        val errors = validateForm()
        if (errors.isNotEmpty()) {
            _formState.value = FormState.Invalid(errors)
            return
        }

        _formState.value = FormState.Submitting()

        val request = CustomerRequest(
            customer_id = "", customer_name = customerName, contact_no = contactNo,
            address = address, email_address = email, gst_no = gstNumber,
            igst_status = false, is_active = isActive, place = "",
            order = 0, tamiltext = "", customer_group_id = customerGroupId?.toString().orEmpty()
        )

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: CustomerResponse ->
                _formState.value = FormState.Success(response)
                val currentState = _listState.value
                if (currentState is ListState.Success) {
                    val updated = listOf(response) + currentState.customers
                    _listState.value = ListState.Success(
                        customers = updated,
                        hasMore = currentState.hasMore,
                        currentPage = currentState.currentPage
                    )
                    _uiState.value = UiState.Success(
                        data = updated,
                        currentPage = currentState.currentPage,
                        totalPages = (uiState.value as? UiState.Success)?.totalPages ?: 1,
                        hasMore = currentState.hasMore,
                    )
                }
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.createCustomer(request)
        }
    }

    fun updateCustomer(id: Long) {
        val errors = validateForm()
        if (errors.isNotEmpty()) {
            _formState.value = FormState.Invalid(errors)
            return
        }

        _formState.value = FormState.Submitting()

        val request = CustomerRequest(
            customer_id = id.toString(), customer_name = customerName, contact_no = contactNo,
            address = address, email_address = email, gst_no = gstNumber,
            igst_status = false, is_active = isActive, place = "",
            order = 0, tamiltext = "", customer_group_id = customerGroupId?.toString().orEmpty()
        )

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: CustomerResponse ->
                _formState.value = FormState.Success(response)
                val currentState = _listState.value
                if (currentState is ListState.Success) {
                    val updated = currentState.customers.map { if (it.id == response.id) response else it }
                    _listState.value = currentState.copy(customers = updated)
                    val currentUiState = _uiState.value as? UiState.Success
                    if (currentUiState != null) {
                        _uiState.value = currentUiState.copy(data = updated)
                    }
                }
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.updateCustomer(id, request)
        }
    }

    fun updateCustomer() {
        val id = editingCustomer?.id
        if (id == null) {
            _formState.value = FormState.Error("No customer is selected for editing.")
        } else {
            updateCustomer(id)
        }
    }

    fun deleteCustomer(id: Long, onSuccess: () -> Unit = {}) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { _: Boolean ->
                val currentState = _listState.value
                if (currentState is ListState.Success) {
                    val updated = currentState.customers.filterNot { it.id == id }
                    _listState.value = currentState.copy(customers = updated)
                    val currentUiState = _uiState.value as? UiState.Success
                    if (currentUiState != null) {
                        _uiState.value = currentUiState.copy(data = updated)
                    }
                }
                onSuccess()
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.deleteCustomer(id)
        }
    }

    private fun loadReferenceData() {
        // Areas
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<AreaResponse> ->
                _areas.value = response.content
            },
            onError = { _ -> }
        ) {
            apiRepository.getAreas(0, 100, null)
        }

        // Customer groups
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<CustomerResponse> ->
                _customerGroups.value = response.content
            },
            onError = { _ -> }
        ) {
            apiRepository.getCustomers(0, 100, null, null, null)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (customerName.isBlank()) errors["customerName"] = "Customer name is required"
        if (contactNo.isBlank()) errors["contactNo"] = "Contact number is required"
        if (contactNo.length < 10) errors["contactNo"] = "Invalid contact number"
        return errors
    }

    fun populateFromCustomer(customer: CustomerResponse) {
        customerName = customer.customerName
        contactNo = customer.contactNo
        email = customer.email ?: ""
        address = customer.address ?: ""
        areaId = customer.areaId
        customerGroupId = customer.customerGroupId
        gstNumber = customer.gstNumber ?: ""
        creditLimit = customer.creditLimit
        creditDays = customer.creditDays
        isActive = customer.isActive
    }

    fun clearForm() {
        customerName = ""
        contactNo = ""
        email = ""
        address = ""
        areaId = null
        customerGroupId = null
        gstNumber = ""
        creditLimit = 0.0
        creditDays = 0
        isActive = true
        _formState.value = FormState.Valid()
    }

    fun clearFilters() {
        areaFilter = null
        groupFilter = null
        searchQuery = ""
        _filterState.value = FilterState()
        loadCustomers()
    }
}