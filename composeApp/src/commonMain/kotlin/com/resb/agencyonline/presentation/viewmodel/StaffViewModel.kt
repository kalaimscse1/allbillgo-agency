package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StaffViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading staff...") : ListState
        data class Success(
            val staff: List<TblStaff>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : ListState
        data class Error(val message: String) : ListState
    }

    private val _listState = MutableStateFlow<ListState>(ListState.Loading())
    val listState = _listState.asStateFlow()

    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val staff: TblStaff) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    var currentPage = 0
    private val pageSize = 20
    var searchQuery: String? = null

    var staffName: String = ""
    var email: String = ""
    var mobile: String = ""
    var password: String = ""
    var roleId: Long = 0
    var branchId: Long? = null
    var isActive: Boolean = true
    var editingStaffId: String? = null
    var editingStaff: TblStaff? = null
    var selectedStaff: List<Long> = emptyList()

    private val _roles = MutableStateFlow<List<RoleResponse>>(emptyList())
    val roles = _roles.asStateFlow()

    private val _branches = MutableStateFlow<List<BranchResponse>>(emptyList())
    val branches = _branches.asStateFlow()

    init {
        loadReferenceData()
        loadStaff()
    }

    fun loadStaff(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<TblStaff> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.staff
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(
                    staff = newData,
                    hasMore = !response.last,
                    currentPage = response.pageNumber
                )
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _listState.value = ListState.Error(message) }
        ) {
            apiRepository.getStaffList(currentPage, pageSize, searchQuery)
        }
    }

    fun loadMoreStaff() {
        val state = _listState.value
        if (state is ListState.Success && state.hasMore) loadStaff(append = true)
    }

    fun createStaff() {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = StaffRequest(staff_id = "", staff_name = staffName, contact_no = mobile,
            address = "", user_name = email, password = password, role_id = roleId?.toString().orEmpty(),
            last_login = "", is_block = false, commission = 0.0,
            counter_id = "", area_id = 0, godown_id = branchId?.toString().orEmpty(), is_active = if (isActive) 1 else 0)
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: TblStaff ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = ListState.Success(staff = listOf(response) + state.staff, hasMore = state.hasMore, currentPage = state.currentPage)
                }
            },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.createStaff(request)
        }
    }

    fun updateStaff(id: String) {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = StaffRequest(staff_id = id, staff_name = staffName, contact_no = mobile,
            address = "", user_name = email, password = password, role_id = roleId?.toString().orEmpty(),
            last_login = "", is_block = false, commission = 0.0,
            counter_id = "", area_id = 0, godown_id = branchId?.toString().orEmpty(), is_active = if (isActive) 1 else 0)
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: TblStaff -> _formState.value = FormState.Success(response) },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.updateStaff(id, request)
        }
    }

    fun deleteStaff(id: String, onSuccess: () -> Unit) {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { _: Boolean -> onSuccess() },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.deleteStaff(id)
        }
    }

    private fun loadReferenceData() {
        executeRequest(onLoading = { _ -> }, onSuccess = { r: PaginatedResponse<RoleResponse> -> _roles.value = r.content }, onError = { _ -> }) {
            apiRepository.getRoles(0, 100)
        }
        executeRequest(onLoading = { _ -> }, onSuccess = { r: List<BranchResponse> -> _branches.value = r }, onError = { _ -> }) {
            apiRepository.getBranches()
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (staffName.isBlank()) errors["staffName"] = "Staff name required"
        if (mobile.isBlank()) errors["mobile"] = "Mobile required"
        if (roleId <= 0) errors["roleId"] = "Role required"
        return errors
    }

    fun populateFromStaff(staff: TblStaff) {
        editingStaffId = staff.staff_id
        editingStaff = staff
        staffName = staff.staff_name
        email = staff.user_name
        mobile = staff.contact_no
        password = ""
        roleId = staff.role_id.toLongOrNull() ?: 0
        branchId = null
        isActive = staff.is_active != 0L
    }

    fun clearForm() {
        staffName = ""; email = ""; mobile = ""; password = ""; roleId = 0; branchId = null; isActive = true
        editingStaffId = null
        editingStaff = null
        _formState.value = FormState.Valid()
    }

    fun editStaff(id: String) {
        val staff = (_listState.value as? ListState.Success)?.staff.orEmpty().firstOrNull { it.staff_id == id }
        staff?.let(::populateFromStaff)
    }

    fun clearEditingStaff() = clearForm()

    fun clearFilters() { searchQuery = null; loadStaff() }
}