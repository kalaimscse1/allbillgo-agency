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

class VoucherViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading vouchers...") : ListState
        data class Success(
            val vouchers: List<VoucherResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    sealed interface FormState {
        class Valid : FormState
        data class Invalid(val errors: Map<String, String>) : FormState
        class Submitting : FormState
        data class Success(val voucher: VoucherResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    var currentPage = 0
    private val pageSize = 20

    var voucherName: String by mutableStateOf("")
    var voucherCode: String by mutableStateOf("")
    var voucherType: String by mutableStateOf("RECEIPT")
    var counterId: Long by mutableStateOf(0)
    var prefix: String by mutableStateOf("")
    var startNumber: Int by mutableStateOf(1)
    var isActive: Boolean by mutableStateOf(true)

    private val _counters = MutableStateFlow<List<CounterResponse>>(emptyList())
    val counters = _counters.asStateFlow()

    private val _voucherTypes = MutableStateFlow(listOf("RECEIPT", "PAYMENT", "CONTRA", "JOURNAL"))
    val voucherTypes = _voucherTypes.asStateFlow()

    init {
        loadCounters()
    }

    fun loadVouchers(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<VoucherResponse> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.vouchers
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(vouchers = newData, hasMore = !response.last, currentPage = response.pageNumber)
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _listState.value = ListState.Error(message) }
        ) {
            apiRepository.getVouchers(currentPage, pageSize)
        }
    }

    fun loadMoreVouchers() {
        val state = _listState.value
        if (state is ListState.Success && state.hasMore) loadVouchers(append = true)
    }

    private fun loadCounters() {
        executeRequest(onLoading = { _ -> }, onSuccess = { r: List<CounterResponse> -> _counters.value = r }, onError = { _ -> }) {
            apiRepository.getCounters(null)
        }
    }

    fun createVoucher() {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = VoucherRequest(voucher_id = "", counter_id = counterId.toString(), voucher_type = voucherType,
            voucher_name = voucherName, voucher_prefix = prefix, voucher_suffix = "",
            starting_no = startNumber.toString(), barcode_prefix = "", barcode_starting_no = "",
            barcode_size = 0, is_active = isActive)
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: VoucherResponse ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = ListState.Success(vouchers = listOf(response) + state.vouchers, hasMore = state.hasMore, currentPage = state.currentPage)
                }
            },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.createVoucher(request)
        }
    }

    fun updateVoucher(id: Long) {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = VoucherRequest(voucher_id = id.toString(), counter_id = counterId.toString(), voucher_type = voucherType,
            voucher_name = voucherName, voucher_prefix = prefix, voucher_suffix = "",
            starting_no = startNumber.toString(), barcode_prefix = "", barcode_starting_no = "",
            barcode_size = 0, is_active = isActive)
        executeRequest(onLoading = { _ -> }, onSuccess = { response: VoucherResponse ->
            _formState.value = FormState.Success(response)
            val state = _listState.value
            if (state is ListState.Success) {
                _listState.value = state.copy(vouchers = state.vouchers.map { if (it.id == id.toString()) response else it })
            }
        }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.updateVoucher(id, request)
        }
    }

    fun deleteVoucher(id: Long, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.deleteVoucher(id)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (voucherName.isBlank()) errors["voucherName"] = "Voucher name required"
        if (voucherType.isBlank()) errors["voucherType"] = "Voucher type required"
        if (counterId <= 0) errors["counterId"] = "Counter required"
        return errors
    }

    fun populateFromVoucher(voucher: VoucherResponse) {
        voucherName = voucher.voucherName
        voucherCode = voucher.voucherCode ?: ""
        voucherType = voucher.voucherType
        counterId = voucher.counterId
        prefix = voucher.prefix ?: ""
        startNumber = voucher.currentNumber.toIntOrNull() ?: 1
        isActive = voucher.isActive
    }

    fun clearForm() {
        voucherName = ""; voucherCode = ""; voucherType = "RECEIPT"; counterId = 0; prefix = ""; startNumber = 1; isActive = true
        _formState.value = FormState.Valid()
    }
}