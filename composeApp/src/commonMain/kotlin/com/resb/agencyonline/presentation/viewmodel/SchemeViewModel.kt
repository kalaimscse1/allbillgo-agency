package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.plus

class SchemeViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading schemes...") : ListState
        data class Success(
            val schemes: List<Scheme>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    sealed interface DetailState {
        data class Loading(val message: String = "Loading scheme details...") : DetailState
        data class Success(
            val scheme: Scheme,
            val details: List<SchemeDetailsResponse>
        ) : DetailState
        data class Error(val message: String) : DetailState
    }

    private val _detailState = MutableStateFlow<DetailState>(DetailState.Loading())
    val detailState = _detailState.asStateFlow()

    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val scheme: Scheme) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    var currentPage = 0
    private val pageSize = 20

    // Form fields
    var schemeName: String = ""
    var schemeCode: String = ""
    var description: String = ""
    var startDate: String = com.resb.agencyonline.core.time.currentLocalDate().toString()
    var endDate: String = com.resb.agencyonline.core.time.currentLocalDate().plus(kotlinx.datetime.DatePeriod(months = 1)).toString()
    var isActive: Boolean = true
    var editingSchemeId: Long? = null

    // Details
    private val _details = MutableStateFlow<List<SchemeDetailsResponse>>(emptyList())
    val details = _details.asStateFlow()

    private val _products = MutableStateFlow<List<InvProductMasterResponse>>(emptyList())
    val products = _products.asStateFlow()

    init {
        loadSchemes()
        loadProducts()
    }

    fun loadSchemes(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<Scheme> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.schemes
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(schemes = newData, hasMore = !response.last, currentPage = response.pageNumber)
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _listState.value = ListState.Error(message) }
        ) {
            apiRepository.getSchemes(currentPage, pageSize)
        }
    }

    fun loadMoreSchemes() {
        val state = _listState.value
        if (state is ListState.Success && state.hasMore) loadSchemes(append = true)
    }

    fun loadScheme(id: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { scheme: Scheme ->
                _detailState.value = DetailState.Loading("Loading details...")
                loadSchemeDetails(id)
            },
            onError = { message -> _detailState.value = DetailState.Error(message) }
        ) {
            apiRepository.getScheme(id)
        }
    }

    fun loadSchemeDetails(schemeId: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { detailsList: List<SchemeDetailsResponse> ->
                _details.value = detailsList
                val scheme = (_detailState.value as? DetailState.Loading)?.let { _detailState.value as? DetailState.Success }?.scheme
                if (scheme != null) {
                    _detailState.value = DetailState.Success(scheme, detailsList)
                }
            },
            onError = { message -> _detailState.value = DetailState.Error(message) }
        ) {
            apiRepository.getSchemeDetails(schemeId)
        }
    }

    private fun loadProducts() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<InvProductMasterResponse> ->
                _products.value = response.content
            },
            onError = { _ -> }
        ) {
            apiRepository.getProducts(0, 100, null, null, null, true)
        }
    }

    fun createScheme() {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = Scheme(
            scheme_id = "",
            scheme_name = schemeName,
            full_name = schemeName,
            profit = 0.0,
            tamil_text = "",
            display_order = 0,
            is_active = isActive
        )
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: Scheme ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = ListState.Success(schemes = listOf(response) + state.schemes, hasMore = state.hasMore, currentPage = state.currentPage)
                }
            },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.createScheme(request)
        }
    }

    fun updateScheme(id: Long) {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = Scheme(
            scheme_id = id.toString(),
            scheme_name = schemeName,
            full_name = schemeName,
            profit = 0.0,
            tamil_text = "",
            display_order = 0,
            is_active = isActive
        )
        executeRequest(onLoading = { _ -> }, onSuccess = { response: Scheme -> _formState.value = FormState.Success(response) }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.updateScheme(id, request)
        }
    }

    fun deleteScheme(id: Long, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.deleteScheme(id)
        }
    }

    fun addSchemeDetail(productId: Long, productName: String, discountPercent: Double, freeQty: Double, minQty: Double) {
        val request = SchemeDetailsRequest(
            id = 0,
            schemeId = "",
            itemId = productId.toString(),
            boxRate = 0.0,
            itemRate = discountPercent,
            discount = discountPercent,
            freeQty = freeQty,
            freeId = "",
            costPercent = 0.0,
            mrpPercent = 0.0,
            isActive = true
        )
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: SchemeDetailsResponse ->
                _details.value = _details.value + response
            },
            onError = { _ -> }
        ) {
            apiRepository.addSchemeDetail(request)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (schemeName.isBlank()) errors["schemeName"] = "Scheme name required"
        if (startDate.isBlank()) errors["startDate"] = "Start date required"
        if (endDate.isBlank()) errors["endDate"] = "End date required"
        return errors
    }

    fun populateFromScheme(scheme: Scheme) {
        editingSchemeId = scheme.scheme_id.toLongOrNull()
        schemeName = scheme.scheme_name
        schemeCode = scheme.scheme_id
        description = scheme.full_name
        startDate = scheme.startDate
        endDate = scheme.endDate
        isActive = scheme.isActive
    }

    fun clearForm() {
        schemeName = ""; schemeCode = ""; description = ""
        editingSchemeId = null
        startDate = com.resb.agencyonline.core.time.currentLocalDate().toString()
        endDate = com.resb.agencyonline.core.time.currentLocalDate().plus(kotlinx.datetime.DatePeriod(months = 1)).toString()
        isActive = true
        _details.value = emptyList()
        _formState.value = FormState.Valid()
    }
}