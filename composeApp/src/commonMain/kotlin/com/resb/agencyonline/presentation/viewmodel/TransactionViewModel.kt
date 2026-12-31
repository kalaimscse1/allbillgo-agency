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

class TransactionViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data object Loading : ListState
        data class Success(
            val transactions: List<InvTransactionResponse>,
            val hasMore: Boolean,
            val currentPage: Int,
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading)
    val listState = _listState.asStateFlow()
    private var currentPage = 0
    private val pageSize = 20

    fun loadTransactions(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<InvTransactionResponse> ->
                val existing = (_listState.value as? ListState.Success)?.transactions.orEmpty()
                _listState.value = ListState.Success(
                    transactions = if (append) existing + response.content else response.content,
                    hasMore = !response.last,
                    currentPage = response.pageNumber,
                )
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _listState.value = ListState.Error(message) },
        ) {
            apiRepository.getTransactions(currentPage, pageSize, null, null, null, null, null)
        }
    }

    fun loadMoreTransactions() {
        if ((_listState.value as? ListState.Success)?.hasMore == true) loadTransactions(append = true)
    }

    // UI State for transaction detail
    sealed interface DetailState {
        data class Loading(val message: String = "Loading transaction...") : DetailState
        data class Success(
            val transaction: InvTransactionResponse,
            val details: List<InvTransactionDetailsResponse>
        ) : DetailState
        data class Error(val message: String) : DetailState
    }

    private val _detailState = MutableStateFlow<DetailState>(DetailState.Loading())
    val detailState = _detailState.asStateFlow()

    // Form state for creating/editing
    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val transaction: InvTransactionResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    // Form fields
    var transactionName: String by mutableStateOf("")
    var transactionCode: String by mutableStateOf("")
    var transactionType: String by mutableStateOf("SALE")
    var branchId: Long? by mutableStateOf(null)
    var godownId: Long? by mutableStateOf(null)
    var partyId: Long? by mutableStateOf(null)
    var transactionDate: String by mutableStateOf(com.resb.agencyonline.core.time.currentLocalDate().toString())
    var narration: String by mutableStateOf("")
    var totalAmount: Double by mutableStateOf(0.0)
    var taxAmount: Double by mutableStateOf(0.0)
    var discountAmount: Double by mutableStateOf(0.0)
    var roundOff: Double by mutableStateOf(0.0)
    var netAmount: Double by mutableStateOf(0.0)
    var status: String by mutableStateOf("PENDING")

    // Details
    private val _details = MutableStateFlow<List<InvTransactionDetailsResponse>>(emptyList())
    val details = _details.asStateFlow()

    // Available data for dropdowns
    private val _transactionTypes = MutableStateFlow(listOf("PURCHASE", "SALE", "TRANSFER", "RETURN", "ADJUSTMENT"))
    val transactionTypes = _transactionTypes.asStateFlow()

    fun loadTransaction(id: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { transaction: InvTransactionResponse ->
                _detailState.value = DetailState.Success(transaction, emptyList())
                loadTransactionDetails(id)
            },
            onError = { message ->
                _detailState.value = DetailState.Error(message)
            }
        ) {
            apiRepository.getTransaction(id)
        }
    }

    fun loadTransactionDetails(transactionId: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { detailsList: List<InvTransactionDetailsResponse> ->
                _details.value = detailsList
                val transaction = (_detailState.value as? DetailState.Success)?.transaction
                if (transaction != null) {
                    _detailState.value = DetailState.Success(transaction, detailsList)
                }
            },
            onError = { message ->
                _detailState.value = DetailState.Error(message)
            }
        ) {
            apiRepository.getTransactionDetails(transactionId)
        }
    }

    fun createTransaction() {
        val errors = validateForm()
        if (errors.isNotEmpty()) {
            _formState.value = FormState.Invalid(errors)
            return
        }

        _formState.value = FormState.Submitting()

        val request = InvTransactionRequest(
            transactionId = null, transactionName = transactionName, fullname = null,
            narration1 = narration, narration2 = null, narration3 = null, displayOrder = null,
            printType = null, tax = null, vatInclude = null, categoryGroup = transactionType,
            status = status != "CANCELLED", transactionGroupId = (godownId ?: partyId)?.toString(), isActive = true
        )

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: InvTransactionResponse ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = state.copy(transactions = listOf(response) + state.transactions)
                }
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.createTransaction(request)
        }
    }

    fun updateTransaction(id: Long) {
        val errors = validateForm()
        if (errors.isNotEmpty()) {
            _formState.value = FormState.Invalid(errors)
            return
        }

        _formState.value = FormState.Submitting()

        val request = InvTransactionRequest(
            transactionId = id.toString(), transactionName = transactionName, fullname = null,
            narration1 = narration, narration2 = null, narration3 = null, displayOrder = null,
            printType = null, tax = null, vatInclude = null, categoryGroup = transactionType,
            status = status != "CANCELLED", transactionGroupId = (godownId ?: partyId)?.toString(), isActive = true
        )

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: InvTransactionResponse ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = state.copy(
                        transactions = state.transactions.map { if (it.id == id.toString()) response else it },
                    )
                }
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.updateTransaction(id, request)
        }
    }

    fun deleteTransaction(id: Long, onSuccess: () -> Unit) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { _: Boolean ->
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = state.copy(transactions = state.transactions.filterNot { it.id == id.toString() })
                }
                onSuccess()
            },
            onError = { message ->
                _formState.value = FormState.Error(message)
            }
        ) {
            apiRepository.deleteTransaction(id)
        }
    }

    fun addDetail(detail: InvTransactionDetailsRequest) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: InvTransactionDetailsResponse ->
                _details.value = _details.value + response
                recalculateTotals()
                val transaction = (_detailState.value as? DetailState.Success)?.transaction
                if (transaction != null) {
                    _detailState.value = DetailState.Success(transaction, _details.value)
                }
            },
            onError = { message -> }
        ) {
            apiRepository.addTransactionDetail(detail)
        }
    }

    fun updateDetail(id: Long, detail: InvTransactionDetailsRequest) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: InvTransactionDetailsResponse ->
                _details.value = _details.value.map { if (it.id == id) response else it }
                recalculateTotals()
            },
            onError = { message -> }
        ) {
            apiRepository.updateTransactionDetail(id, detail)
        }
    }

    fun deleteDetail(id: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { _: Boolean ->
                _details.value = _details.value.filter { it.id != id }
                recalculateTotals()
            },
            onError = { message -> }
        ) {
            apiRepository.deleteTransactionDetail(id)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (transactionName.isBlank()) errors["transactionName"] = "Transaction name is required"
        if (transactionCode.isBlank()) errors["transactionCode"] = "Transaction code is required"
        if (branchId == null) errors["branchId"] = "Branch is required"
        if (transactionDate.isBlank()) errors["transactionDate"] = "Date is required"
        return errors
    }

    private fun recalculateTotals() {
        totalAmount = _details.value.sumOf { it.amount?.toDoubleOrNull() ?: 0.0 }
        taxAmount = _details.value.sumOf { it.taxAmount }
        discountAmount = _details.value.sumOf { it.discountAmount }
        netAmount = totalAmount + taxAmount - discountAmount + roundOff
    }

    fun populateFromTransaction(transaction: InvTransactionResponse) {
        transactionName = transaction.transactionName ?: ""
        transactionCode = transaction.transactionCode
        transactionType = transaction.transactionType
        branchId = transaction.branchId
        godownId = transaction.godownId
        partyId = transaction.partyId
        transactionDate = transaction.transactionDate
        narration = transaction.narration
        totalAmount = transaction.totalAmount
        taxAmount = transaction.taxAmount
        discountAmount = transaction.discountAmount
        roundOff = transaction.roundOff
        netAmount = transaction.netAmount
        status = if (transaction.status == true) "Active" else "Inactive"
    }

    fun clearForm() {
        transactionName = ""
        transactionCode = ""
        transactionType = "SALE"
        branchId = null
        godownId = null
        partyId = null
        transactionDate = com.resb.agencyonline.core.time.currentLocalDate().toString()
        narration = ""
        totalAmount = 0.0
        taxAmount = 0.0
        discountAmount = 0.0
        roundOff = 0.0
        netAmount = 0.0
        status = "PENDING"
        _details.value = emptyList()
        _formState.value = FormState.Valid()
    }
}