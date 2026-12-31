package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LedgerViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    // UI State for ledger entries
    sealed interface ListState {
        data class Loading(val message: String = "Loading ledger entries...") : ListState
        data class Success(
            val entries: List<TblLedgerDetailsIdResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    // Form state for adding ledger entry
    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val entry: TblLedgerDetailsIdResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    // Filters
    var currentPage = 0
    private val pageSize = 20
    var ledgerFilter: Long? = null
    var fromDateFilter: String? = null
    var toDateFilter: String? = null

    // Form fields
    var ledgerId: Long = 0
    var transactionId: Long = 0
    var transactionType: String = "SALE"
    var debitAmount: Double = 0.0
    var creditAmount: Double = 0.0
    var narration: String = ""

    // Reference data
    private val _ledgers = MutableStateFlow<List<CustomerResponse>>(emptyList())
    val ledgers = _ledgers.asStateFlow()

    init {
        loadReferenceData()
        loadLedgerEntries()
    }

    fun loadLedgerEntries(append: Boolean = false) {
        if (!append) {
            currentPage = 0
        }

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<TblLedgerDetailsIdResponse> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.entries
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(
                    entries = newData,
                    hasMore = !response.last,
                    currentPage = response.pageNumber
                )
                currentPage = response.pageNumber + 1
            },
            onError = { message ->
                _listState.value = ListState.Error(message)
            }
        ) {
            apiRepository.getLedgerEntries(
                page = currentPage,
                size = pageSize,
                ledgerId = ledgerFilter,
                fromDate = fromDateFilter,
                toDate = toDateFilter
            )
        }
    }

    fun loadMoreEntries() {
        val currentState = _listState.value
        if (currentState is ListState.Success && currentState.hasMore) {
            loadLedgerEntries(append = true)
        }
    }

    fun addLedgerEntry() {
        val errors = validateForm()
        if (errors.isNotEmpty()) {
            _formState.value = FormState.Invalid(errors)
            return
        }

        _formState.value = FormState.Submitting()

        val request = TblLedgerDetailIdRequest(
            ledger_details_id = 0,
            id = "",
            bill_no = "",
            date = "",
            time = "",
            party_member = "",
            party_id = ledgerId.toString(),
            member = "",
            member_id = "",
            purpose = transactionType,
            amount_in = debitAmount,
            amount_out = creditAmount,
            is_active = true
        )

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: TblLedgerDetailsIdResponse ->
                _formState.value = FormState.Success(response)
                // Add to top of list
                val currentState = _listState.value
                if (currentState is ListState.Success) {
                    _listState.value = ListState.Success(
                        entries = listOf(response) + currentState.entries,
                        hasMore = currentState.hasMore,
                        currentPage = currentState.currentPage
                    )
                }
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.addLedgerEntry(request)
        }
    }

    private fun loadReferenceData() {
        // Load customers as ledgers
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<CustomerResponse> ->
                _ledgers.value = response.content
            },
            onError = { _ -> }
        ) {
            apiRepository.getCustomers(0, 100, null, null, null)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (ledgerId <= 0) errors["ledgerId"] = "Ledger is required"
        if (transactionId <= 0) errors["transactionId"] = "Transaction is required"
        if (debitAmount <= 0 && creditAmount <= 0) {
            errors["amount"] = "Either debit or credit amount is required"
        }
        return errors
    }

    fun clearForm() {
        ledgerId = 0
        transactionId = 0
        transactionType = "SALE"
        debitAmount = 0.0
        creditAmount = 0.0
        narration = ""
        _formState.value = FormState.Valid()
    }

    fun clearFilters() {
        ledgerFilter = null
        fromDateFilter = null
        toDateFilter = null
        loadLedgerEntries()
    }
}