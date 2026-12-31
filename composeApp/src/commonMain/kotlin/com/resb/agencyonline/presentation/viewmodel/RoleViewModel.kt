package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoleViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading roles...") : ListState
        data class Success(
            val roles: List<RoleResponse>,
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
        data class Success(val role: RoleResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    var currentPage = 0
    private val pageSize = 20

    var roleName: String = ""
    var description: String = ""
    var permissions: List<String> = emptyList()
    var isActive: Boolean = true
    var editingRoleId: Long? = null

    private val _allPermissions = MutableStateFlow<List<String>>(listOf(
        "VIEW_DASHBOARD", "MANAGE_INVENTORY", "MANAGE_PRODUCTS", "MANAGE_TRANSACTIONS",
        "MANAGE_CUSTOMERS", "MANAGE_SUPPLIERS", "MANAGE_LEDGER", "MANAGE_SCHEMES",
        "MANAGE_STAFF", "MANAGE_ROLES", "MANAGE_SETTINGS", "VIEW_REPORTS",
        "EXPORT_REPORTS", "MANAGE_BACKUP", "DAY_CLOSE", "APPROVE_TRANSACTIONS"
    ))
    val allPermissions = _allPermissions.asStateFlow()

    init {
        loadRoles()
    }

    fun loadRoles(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<RoleResponse> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.roles
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(roles = newData, hasMore = !response.last, currentPage = response.pageNumber)
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _listState.value = ListState.Error(message) }
        ) {
            apiRepository.getRoles(currentPage, pageSize)
        }
    }

    fun loadMoreRoles() {
        val state = _listState.value
        if (state is ListState.Success && state.hasMore) loadRoles(append = true)
    }

    fun createRole() {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = RoleRequest(role_id = "", role = roleName, is_active = isActive)
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: RoleResponse ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = ListState.Success(roles = listOf(response) + state.roles, hasMore = state.hasMore, currentPage = state.currentPage)
                }
            },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.createRole(request)
        }
    }

    fun updateRole(id: Long) {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = RoleRequest(role_id = id.toString(), role = roleName, is_active = isActive)
        executeRequest(onLoading = { _ -> }, onSuccess = { response: RoleResponse -> _formState.value = FormState.Success(response) }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.updateRole(id, request)
        }
    }

    fun deleteRole(id: Long, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.deleteRole(id)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (roleName.isBlank()) errors["roleName"] = "Role name required"
        return errors
    }

    fun populateFromRole(role: RoleResponse) {
        editingRoleId = role.id.toLongOrNull()
        roleName = role.roleName
        description = role.description ?: ""
        permissions = role.permissions
        isActive = role.isActive
    }

    fun clearForm() {
        roleName = ""; description = ""; permissions = emptyList(); isActive = true
        editingRoleId = null
        _formState.value = FormState.Valid()
    }

    fun togglePermission(permission: String) {
        if (permissions.contains(permission)) {
            permissions = permissions.filter { it != permission }
        } else {
            permissions = permissions + permission
        }
    }
}