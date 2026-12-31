package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GodownViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading godowns...") : ListState
        data class Success(val godowns: List<TblGodown>) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val godown: TblGodown) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    var branchFilter: Long? = null

    var godownName: String = ""
    var godownCode: String = ""
    var address: String = ""
    var branchId: Long = 0
    var isActive: Boolean = true
    var editingGodownId: String? = null

    private val _branches = MutableStateFlow<List<BranchResponse>>(emptyList())
    val branches = _branches.asStateFlow()

    init {
        loadBranches()
        loadGodowns()
    }

    fun loadGodowns() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: List<TblGodown> ->
                _listState.value = ListState.Success(response)
                localRepository.saveCachedGodowns(response)
            },
            onError = { message ->
                val cached = localRepository.getCachedGodowns()
                _listState.value = if (cached != null) ListState.Success(cached) else ListState.Error(message)
            }
        ) {
            apiRepository.getGodowns(branchFilter)
        }
    }

    private fun loadBranches() {
        executeRequest(onLoading = { _ -> }, onSuccess = { r: List<BranchResponse> -> _branches.value = r }, onError = { _ -> }) {
            apiRepository.getBranches()
        }
    }

    fun createGodown() {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = TblGodown(
            godown_id = "",
            godown_name = godownName,
            full_name = godownCode,
            order_by = 0,
            tamil_text = address,
            under_by = branchId.toString(),
            is_active = isActive
        )
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: TblGodown ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = ListState.Success(godowns = listOf(response) + state.godowns)
                }
            },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.createGodown(request)
        }
    }

    fun updateGodown(id: String) {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = TblGodown(
            godown_id = id,
            godown_name = godownName,
            full_name = godownCode,
            order_by = 0,
            tamil_text = address,
            under_by = branchId.toString(),
            is_active = isActive
        )
        executeRequest(onLoading = { _ -> }, onSuccess = { response: TblGodown -> _formState.value = FormState.Success(response) }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.updateGodown(id, request)
        }
    }

    fun deleteGodown(id: String, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.deleteGodown(id)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (godownName.isBlank()) errors["godownName"] = "Godown name required"
        if (branchId <= 0) errors["branchId"] = "Branch required"
        return errors
    }

    fun populateFromGodown(godown: TblGodown) {
        editingGodownId = godown.godown_id
        godownName = godown.godown_name
        godownCode = godown.full_name
        address = godown.tamil_text
        branchId = godown.under_by.toLongOrNull() ?: 0
        isActive = godown.is_active
    }

    fun clearForm() {
        godownName = ""; godownCode = ""; address = ""; branchId = 0; isActive = true
        editingGodownId = null
        _formState.value = FormState.Valid()
    }

    fun clearFilters() { branchFilter = null; loadGodowns() }
}