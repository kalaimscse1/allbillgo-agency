package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DayCloseViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading day closes...") : ListState
        data class Success(
            val dayCloses: List<DayCloseResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    sealed interface DetailState {
        data class Loading(val message: String = "Loading day close...") : DetailState
        data class Success(val dayClose: DayCloseResponse) : DetailState
        data class Error(val message: String) : DetailState
    }

    private val _detailState = MutableStateFlow<DetailState>(DetailState.Loading())
    val detailState = _detailState.asStateFlow()

    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val dayClose: DayCloseResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    var currentPage = 0
    private val pageSize = 20
    var staffFilter: Long? = null
    var branchFilter: Long? = null
    var fromDateFilter: String? = null
    var toDateFilter: String? = null

    // Form fields for creating day close
    var staffId: String = ""

    private val _staffList = MutableStateFlow<List<TblStaff>>(emptyList())
    val staffList = _staffList.asStateFlow()

    init {
        loadStaff()
        loadDayCloses()
    }

    fun loadDayCloses(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<DayCloseResponse> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.dayCloses
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(dayCloses = newData, hasMore = !response.last, currentPage = response.pageNumber)
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _listState.value = ListState.Error(message) }
        ) {
            apiRepository.getDayCloses(currentPage, pageSize, staffFilter, branchFilter, fromDateFilter, toDateFilter)
        }
    }

    fun loadMoreDayCloses() {
        val state = _listState.value
        if (state is ListState.Success && state.hasMore) loadDayCloses(append = true)
    }

    fun loadDayClose(id: Long) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: DayCloseResponse ->
                _detailState.value = DetailState.Success(response)
            },
            onError = { message -> _detailState.value = DetailState.Error(message) }
        ) {
            apiRepository.getDayClose(id)
        }
    }

    private fun loadStaff() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<TblStaff> ->
                _staffList.value = response.content
            },
            onError = { _ -> }
        ) {
            apiRepository.getStaffList(0, 100, null)
        }
    }

    fun createDayClose() {
        val selectedStaffId = staffId.toLongOrNull()
        if (selectedStaffId == null || selectedStaffId <= 0) {
            _formState.value = FormState.Invalid(mapOf("staffId" to "Staff is required"))
            return
        }
        _formState.value = FormState.Submitting()
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: DayCloseResponse ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = ListState.Success(dayCloses = listOf(response) + state.dayCloses, hasMore = state.hasMore, currentPage = state.currentPage)
                }
            },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.createDayClose(selectedStaffId)
        }
    }

    fun clearForm() {
        staffId = ""
        _formState.value = FormState.Valid()
    }

    fun clearFilters() {
        staffFilter = null
        branchFilter = null
        fromDateFilter = null
        toDateFilter = null
        loadDayCloses()
    }
}