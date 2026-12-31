package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AreaViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface AreaListState {
        data class Loading(val message: String = "Loading areas...") : AreaListState
        data class Success(
            val areas: List<AreaResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : AreaListState
        data class Error(val message: String) : AreaListState
    }

    private val _areaListState = MutableStateFlow<AreaListState>(AreaListState.Loading())
    val areaListState = _areaListState.asStateFlow()

    sealed interface GroupListState {
        data object Loading : GroupListState { operator fun invoke() = this }
        data class Success(val groups: List<AreaResponse>) : GroupListState
        data class Error(val message: String) : GroupListState
    }

    private val _groupListState = MutableStateFlow<GroupListState>(GroupListState.Loading())
    val groupListState = _groupListState.asStateFlow()

    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data class Success(val area: AreaResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _areaFormState = MutableStateFlow<FormState>(FormState.Valid())
    val areaFormState = _areaFormState.asStateFlow()

    private val _groupFormState = MutableStateFlow<FormState>(FormState.Valid())
    val groupFormState = _groupFormState.asStateFlow()

    var currentPage = 0
    private val pageSize = 20
    var groupFilter: Long? = null

    // Area form
    var areaName: String = ""
    var areaGroupId: Long? = null
    var isActive: Boolean = true
    var editingAreaId: Long? = null

    // Group form
    var groupName: String = ""
    var groupIsActive: Boolean = true

    init {
        loadAreaGroups()
        loadAreas()
    }

    fun loadAreas(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<AreaResponse> ->
                val currentData = when (val state = _areaListState.value) {
                    is AreaListState.Success -> state.areas
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _areaListState.value = AreaListState.Success(areas = newData, hasMore = !response.last, currentPage = response.pageNumber)
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _areaListState.value = AreaListState.Error(message) }
        ) {
            apiRepository.getAreas(currentPage, pageSize, groupFilter)
        }
    }

    fun loadMoreAreas() {
        val state = _areaListState.value
        if (state is AreaListState.Success && state.hasMore) loadAreas(append = true)
    }

    fun loadAreaGroups() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: List<AreaResponse> ->
                _groupListState.value = GroupListState.Success(response)
            },
            onError = { message -> _groupListState.value = GroupListState.Error(message) }
        ) {
            apiRepository.getAreaGroups()
        }
    }

    fun createArea() {
        val errors = validateAreaForm()
        if (errors.isNotEmpty()) { _areaFormState.value = FormState.Invalid(errors); return }
        _areaFormState.value = FormState.Submitting()
        val request = AreaRequest(area_id = "", area_name = areaName, fullname = "", order_by = 0,
            tamil_text = "", area_group_id = areaGroupId?.toString().orEmpty(), is_active = isActive)
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: AreaResponse ->
                _areaFormState.value = FormState.Success(response)
                val state = _areaListState.value
                if (state is AreaListState.Success) {
                    _areaListState.value = AreaListState.Success(areas = listOf(response) + state.areas, hasMore = state.hasMore, currentPage = state.currentPage)
                }
            },
            onError = { message -> _areaFormState.value = FormState.Error(message) }
        ) {
            apiRepository.createArea(request)
        }
    }

    fun createAreaGroup() {
        val errors = validateGroupForm()
        if (errors.isNotEmpty()) { _groupFormState.value = FormState.Invalid(errors); return }
        _groupFormState.value = FormState.Submitting()
        val request = AreaRequest(area_id = "", area_name = groupName, fullname = "", order_by = 0,
            tamil_text = "", area_group_id = "", is_active = groupIsActive)
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: AreaResponse ->
                _groupFormState.value = FormState.Success(response)
                val state = _groupListState.value
                if (state is GroupListState.Success) {
                    _groupListState.value = GroupListState.Success(groups = listOf(response) + state.groups)
                }
            },
            onError = { message -> _groupFormState.value = FormState.Error(message) }
        ) {
            apiRepository.createArea(request)
        }
    }

    fun updateArea(id: Long) {
        val errors = validateAreaForm()
        if (errors.isNotEmpty()) { _areaFormState.value = FormState.Invalid(errors); return }
        _areaFormState.value = FormState.Submitting()
        val request = AreaRequest(area_id = id.toString(), area_name = areaName, fullname = "", order_by = 0,
            tamil_text = "", area_group_id = areaGroupId?.toString().orEmpty(), is_active = isActive)
        executeRequest(onLoading = { _ -> }, onSuccess = { response: AreaResponse -> _areaFormState.value = FormState.Success(response) }, onError = { message -> _areaFormState.value = FormState.Error(message) }) {
            apiRepository.updateArea(id, request)
        }
    }

    fun deleteArea(id: Long, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { message -> _areaFormState.value = FormState.Error(message) }) {
            apiRepository.deleteArea(id)
        }
    }

    private fun validateAreaForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (areaName.isBlank()) errors["areaName"] = "Area name required"
        return errors
    }

    private fun validateGroupForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (groupName.isBlank()) errors["groupName"] = "Group name required"
        return errors
    }

    fun populateFromArea(area: AreaResponse) {
        editingAreaId = area.id
        areaName = area.areaName
        areaGroupId = area.areaGroupId
        isActive = area.isActive
    }

    fun populateFromGroup(group: AreaResponse) {
        groupName = group.areaName
        groupIsActive = group.isActive
    }

    fun clearAreaForm() {
        areaName = ""; areaGroupId = null; isActive = true
        editingAreaId = null
        _areaFormState.value = FormState.Valid()
    }

    fun clearGroupForm() {
        groupName = ""; groupIsActive = true
        _groupFormState.value = FormState.Valid()
    }

    fun clearFilters() { groupFilter = null; loadAreas() }
}