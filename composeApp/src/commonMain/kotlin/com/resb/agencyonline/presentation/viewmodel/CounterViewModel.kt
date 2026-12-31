package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CounterViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading counters...") : ListState
        data class Success(val counters: List<CounterResponse>) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val counter: CounterResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    var branchFilter: Long? = null

    var counterName: String = ""
    var branchId: Long = 0
    var isActive: Boolean = true

    private val _branches = MutableStateFlow<List<BranchResponse>>(emptyList())
    val branches = _branches.asStateFlow()

    init {
        loadBranches()
        loadCounters()
    }

    fun loadCounters() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: List<CounterResponse> ->
                _listState.value = ListState.Success(response)
            },
            onError = { message -> _listState.value = ListState.Error(message) }
        ) {
            apiRepository.getCounters(branchFilter)
        }
    }

    private fun loadBranches() {
        executeRequest(onLoading = { _ -> }, onSuccess = { r: List<BranchResponse> -> _branches.value = r }, onError = { _ -> }) {
            apiRepository.getBranches()
        }
    }

    fun createCounter() {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = CounterRequest(counter_id = "", counter_name = counterName, ip_address = "", is_active = isActive)
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: CounterResponse ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = ListState.Success(counters = listOf(response) + state.counters)
                }
            },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.createCounter(request)
        }
    }

    fun updateCounter(id: Long) {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = CounterRequest(counter_id = id.toString(), counter_name = counterName, ip_address = "", is_active = isActive)
        executeRequest(onLoading = { _ -> }, onSuccess = { response: CounterResponse -> _formState.value = FormState.Success(response) }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.updateCounter(id, request)
        }
    }

    fun deleteCounter(id: Long, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.deleteCounter(id)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (counterName.isBlank()) errors["counterName"] = "Counter name required"
        if (branchId <= 0) errors["branchId"] = "Branch required"
        return errors
    }

    fun populateFromCounter(counter: CounterResponse) {
        counterName = counter.counterName
        branchId = counter.branchId
        isActive = counter.isActive
    }

    fun clearForm() {
        counterName = ""; branchId = 0; isActive = true
        _formState.value = FormState.Valid()
    }

    fun clearFilters() { branchFilter = null; loadCounters() }
}