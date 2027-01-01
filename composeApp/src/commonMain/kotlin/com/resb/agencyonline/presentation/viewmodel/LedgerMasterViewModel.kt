package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.TblBankDetails
import com.resb.agencyonline.data.models.TblGroupDetails
import com.resb.agencyonline.data.models.TblGroupNature
import com.resb.agencyonline.data.models.TblGroupRequest
import com.resb.agencyonline.data.models.TblInvLedgerBalance
import com.resb.agencyonline.data.models.TblLedgerDetails
import com.resb.agencyonline.data.models.TblLedgerRequest
import com.resb.agencyonline.data.repository.ApiResult
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import com.resb.agencyonline.data.repository.apiFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LedgerMasterViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {
    private val _groups = MutableStateFlow(MasterListState<TblGroupDetails>())
    val groups = _groups.asStateFlow()

    private val _ledgers = MutableStateFlow(MasterListState<TblLedgerDetails>())
    val ledgers = _ledgers.asStateFlow()

    private val _groupNatures = MutableStateFlow<List<TblGroupNature>>(emptyList())
    val groupNatures = _groupNatures.asStateFlow()

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    private val _bankDetails = MutableStateFlow<TblBankDetails?>(null)
    val bankDetails = _bankDetails.asStateFlow()

    private var nextLedgerOrder = 1
    private var nextGroupOrder = 1

    fun loadGroups() {
        executeRequest(
            onLoading = { _groups.value = _groups.value.copy(loading = true, error = null) },
            onSuccess = { rows ->
                _groups.value = MasterListState(
                    loading = false,
                    items = rows.sortedBy { it.group_name },
                )
                nextGroupOrder = (rows.maxOfOrNull { it.group_order } ?: 0) + 1
            },
            onError = { _groups.value = _groups.value.copy(loading = false, error = it) },
            block = { apiRepository.getMasterGroups() },
        )
        executeRequest(
            onSuccess = { order ->
                nextGroupOrder = (order["order_by"] ?: order["maxOrderBy"] ?: 0L).toInt() + 1
            },
            block = { apiRepository.getMasterGroupOrder() },
        )
    }

    fun loadLedgers() {
        executeRequest(
            onLoading = { _ledgers.value = _ledgers.value.copy(loading = true, error = null) },
            onSuccess = { rows ->
                _ledgers.value = MasterListState(
                    loading = false,
                    items = rows.sortedBy { it.ledger_name },
                )
                nextLedgerOrder = (rows.maxOfOrNull { it.order_by } ?: 0) + 1
            },
            onError = { _ledgers.value = _ledgers.value.copy(loading = false, error = it) },
            block = { apiRepository.getMasterLedgers() },
        )
        executeRequest(
            onSuccess = { order ->
                nextLedgerOrder = (order["order_by"] ?: order["maxOrderBy"] ?: 0L).toInt() + 1
            },
            block = { apiRepository.getMasterLedgerOrder() },
        )
    }

    fun loadGroupNatures() {
        executeRequest(
            onSuccess = { _groupNatures.value = it },
            onError = { _formState.value = FormState.Error(it) },
            block = { apiRepository.getMasterGroupNatures() },
        )
    }

    fun loadBankDetails(ledgerName: String) {
        _bankDetails.value = null
        executeRequest(
            onSuccess = { _bankDetails.value = it },
            onError = { _bankDetails.value = null },
            block = { apiRepository.getMasterBankDetails(ledgerName) },
        )
    }

    fun clearBankDetails() {
        _bankDetails.value = null
    }

    fun nextLedgerOrder(): Int = nextLedgerOrder
    fun nextGroupOrder(): Int = nextGroupOrder

    fun resetFormState() {
        _formState.value = FormState.Valid()
    }

    fun saveGroup(group: TblGroupRequest, editing: Boolean) {
        val name = group.group_name.trim()
        if (name.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("name" to "Group name is required"))
            return
        }
        if (group.group_nature.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("nature" to "Select a group nature"))
            return
        }
        if (group.group_by.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("parent" to "Select a parent group"))
            return
        }
        _formState.value = FormState.Submitting()
        viewModelScope.launch {
            val oldName = _groups.value.items.firstOrNull {
                it.group_id == group.group_id
            }?.group_name
            val operation: Result<*> = if (editing && oldName == name) {
                apiRepository.updateMasterGroup(group.group_id, group.copy(group_name = name))
            } else {
                when (val available = apiRepository.checkMasterGroupExists(name)) {
                    is ApiResult.Success -> {
                        if (!available.data) {
                            apiFailure(IllegalArgumentException("Group name already exists"), "Group name already exists")
                        } else if (editing) {
                            apiRepository.updateMasterGroup(group.group_id, group.copy(group_name = name))
                        } else {
                            createGroupWithNextCode(group.copy(group_name = name))
                        }
                    }
                    is ApiResult.Failure -> available
                }
            }
            finishForm(operation) { loadGroups() }
        }
    }

    private suspend fun createGroupWithNextCode(group: TblGroupRequest): Result<TblGroupDetails> =
        when (val response = apiRepository.getNextMasterGroupCode()) {
            is ApiResult.Success -> {
                val code = response.data["nextCode"] ?: response.data["group_id"]
                if (code.isNullOrBlank()) {
                    apiFailure(IllegalStateException("The server did not return a group code"), "Unable to generate a group code")
                } else {
                    apiRepository.createMasterGroup(group.copy(group_id = code, group_order = group.group_order.takeIf { it > 0 } ?: nextGroupOrder))
                }
            }
            is ApiResult.Failure -> response
        }

    fun deleteGroup(group: TblGroupDetails) {
        if (group.is_default) {
            _formState.value = FormState.Error("Default groups cannot be deleted")
            return
        }
        submit(
            block = { apiRepository.deleteMasterGroup(group.group_id) },
            onSuccess = { loadGroups() },
        )
    }

    fun saveLedger(
        request: TblLedgerRequest,
        editing: Boolean,
        bank: TblBankDetails?,
        bankIsExisting: Boolean,
    ) {
        if (request.ledger_name.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("name" to "Ledger name is required"))
            return
        }
        if (request.group_id.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("group" to "Select a ledger group"))
            return
        }
        _formState.value = FormState.Submitting()
        viewModelScope.launch {
            val oldName = _ledgers.value.items.firstOrNull {
                it.ledger_id == request.ledger_id
            }?.ledger_name
            val result: Result<*> = when {
                editing && oldName == request.ledger_name -> updateLedgerAndRelatedData(request, bank, bankIsExisting)
                else -> when (val available = apiRepository.checkLedgerExists(request.ledger_name)) {
                    is ApiResult.Success -> {
                        if (!available.data) {
                            apiFailure(IllegalArgumentException("Ledger name already exists"), "Ledger name already exists")
                        } else if (editing) {
                            updateLedgerAndRelatedData(request, bank, bankIsExisting)
                        } else {
                            createLedgerAndRelatedData(request, bank)
                        }
                    }
                    is ApiResult.Failure -> available
                }
            }
            finishForm(result) { loadLedgers() }
        }
    }

    private suspend fun updateLedgerAndRelatedData(
        request: TblLedgerRequest,
        bank: TblBankDetails?,
        bankIsExisting: Boolean,
    ): Result<Boolean> {
        return when (val updated = apiRepository.updateMasterLedger(request.ledger_id, request)) {
            is ApiResult.Failure -> updated
            is ApiResult.Success -> {
                when (val balance = apiRepository.updateMasterLedgerBalance(
                    request.ledger_id,
                    ledgerBalance(request.ledger_id, request.opening_balance),
                )) {
                    is ApiResult.Failure -> balance
                    is ApiResult.Success -> saveBankDetails(
                        request.ledger_id,
                        bankDetails = bank,
                        isNew = !bankIsExisting,
                        result = updated.data,
                    )
                }
            }
        }
    }

    private suspend fun createLedgerAndRelatedData(
        request: TblLedgerRequest,
        bank: TblBankDetails?,
    ): Result<TblLedgerDetails> =
        when (val codeResult = apiRepository.getNextMasterLedgerCode()) {
            is ApiResult.Failure -> codeResult
            is ApiResult.Success -> {
                val code = codeResult.data["nextCode"] ?: codeResult.data["ledger_id"]
                if (code.isNullOrBlank()) {
                    apiFailure(IllegalStateException("The server did not return a ledger code"), "Unable to generate a ledger code")
                } else {
                    val codedRequest = request.copy(
                        ledger_id = code,
                        order_by = request.order_by.takeIf { it > 0 } ?: nextLedgerOrder,
                    )
                    when (val created = apiRepository.createMasterLedger(codedRequest)) {
                        is ApiResult.Failure -> created
                        is ApiResult.Success -> {
                            when (val balance = apiRepository.createMasterLedgerBalance(
                                ledgerBalance(created.data.ledger_id, request.opening_balance),
                            )) {
                                is ApiResult.Failure -> apiFailure(
                                    balance.exception,
                                    "Ledger saved, but opening balance could not be saved: ${balance.message}",
                                )
                                is ApiResult.Success -> saveBankDetails(
                                    created.data.ledger_id,
                                    bank,
                                    isNew = true,
                                    result = created.data,
                                )
                            }
                        }
                    }
                }
            }
        }

    private fun ledgerBalance(id: String, openingBalance: String) = TblInvLedgerBalance(
        ledger_id = id,
        balance = openingBalance.toDoubleOrNull() ?: 0.0,
    )

    private suspend fun <T> saveBankDetails(
        ledgerId: String,
        bankDetails: TblBankDetails?,
        isNew: Boolean,
        result: T,
    ): Result<T> {
        if (bankDetails == null || listOf(
                bankDetails.bank_name,
                bankDetails.account_no,
                bankDetails.ifsc_code,
                bankDetails.upi_id,
            ).all(String::isBlank)
        ) {
            return ApiResult.Success(result)
        }
        val details = bankDetails.copy(ledger_id = ledgerId)
        val saved = if (isNew) {
            apiRepository.createMasterBankDetails(details)
        } else {
            apiRepository.updateMasterBankDetails(ledgerId, details).mapToUnitSuccess(details)
        }
        return when (saved) {
            is ApiResult.Success -> ApiResult.Success(result)
            is ApiResult.Failure -> apiFailure(
                saved.exception,
                "Ledger saved, but bank details could not be saved: ${saved.message}",
            )
        }
    }

    fun deleteLedger(ledger: TblLedgerDetails) {
        if (ledger.is_default) {
            _formState.value = FormState.Error("Default ledgers cannot be deleted")
            return
        }
        submit(
            block = { apiRepository.deleteMasterLedger(ledger.ledger_id) },
            onSuccess = { loadLedgers() },
        )
    }

    private fun submit(block: suspend () -> Result<*>, onSuccess: () -> Unit) {
        _formState.value = FormState.Submitting()
        viewModelScope.launch { finishForm(block()) { onSuccess() } }
    }

    private fun finishForm(result: Result<*>, onSuccess: () -> Unit) {
        when (result) {
            is ApiResult.Success<*> -> {
                _formState.value = FormState.Submitted()
                onSuccess()
            }
            is ApiResult.Failure -> _formState.value = FormState.Error(result.message)
        }
    }

    private fun Result<Int>.mapToUnitSuccess(value: TblBankDetails): Result<TblBankDetails> =
        when (this) {
            is ApiResult.Success -> ApiResult.Success(value)
            is ApiResult.Failure -> this
        }
}
