package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VehicleViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface ListState {
        data class Loading(val message: String = "Loading vehicles...") : ListState
        data class Success(
            val vehicles: List<VehicleResponse>,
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
        data class Success(val vehicle: VehicleResponse) : FormState
        data class Error(val message: String) : FormState
    }

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    var currentPage = 0
    private val pageSize = 20
    var groupFilter: Long? = null

    var vehicleName: String = ""
    var vehicleNumber: String = ""
    var vehicleGroupId: Long? = null
    var driverName: String = ""
    var driverContact: String = ""
    var capacity: Double = 0.0
    var isActive: Boolean = true
    var editingVehicleId: Long? = null

    private val _groups = MutableStateFlow<List<VehicleResponse>>(emptyList())
    val groups = _groups.asStateFlow()

    init {
        loadGroups()
        loadVehicles()
    }

    fun loadVehicles(append: Boolean = false) {
        if (!append) currentPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<VehicleResponse> ->
                val currentData = when (val state = _listState.value) {
                    is ListState.Success -> state.vehicles
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _listState.value = ListState.Success(vehicles = newData, hasMore = !response.last, currentPage = response.pageNumber)
                currentPage = response.pageNumber + 1
            },
            onError = { message -> _listState.value = ListState.Error(message) }
        ) {
            apiRepository.getVehicles(currentPage, pageSize, groupFilter)
        }
    }

    fun loadMoreVehicles() {
        val state = _listState.value
        if (state is ListState.Success && state.hasMore) loadVehicles(append = true)
    }

    private fun loadGroups() {
        executeRequest(onLoading = { _ -> }, onSuccess = { r: List<VehicleResponse> -> _groups.value = r }, onError = { _ -> }) {
            apiRepository.getVehicleGroups()
        }
    }

    fun createVehicle() {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = VehicleRequest(vehicle_id = "", vehicle_name = vehicleName, full_name = vehicleName,
            display_order = 0, vehicle_group_id = vehicleGroupId?.toString().orEmpty())
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: VehicleResponse ->
                _formState.value = FormState.Success(response)
                val state = _listState.value
                if (state is ListState.Success) {
                    _listState.value = ListState.Success(vehicles = listOf(response) + state.vehicles, hasMore = state.hasMore, currentPage = state.currentPage)
                }
            },
            onError = { message -> _formState.value = FormState.Error(message) }
        ) {
            apiRepository.createVehicle(request)
        }
    }

    fun updateVehicle(id: Long) {
        val errors = validateForm()
        if (errors.isNotEmpty()) { _formState.value = FormState.Invalid(errors); return }
        _formState.value = FormState.Submitting()
        val request = VehicleRequest(vehicle_id = id.toString(), vehicle_name = vehicleName, full_name = vehicleName,
            display_order = 0, vehicle_group_id = vehicleGroupId?.toString().orEmpty())
        executeRequest(onLoading = { _ -> }, onSuccess = { response: VehicleResponse -> _formState.value = FormState.Success(response) }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.updateVehicle(id, request)
        }
    }

    fun deleteVehicle(id: Long, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { message -> _formState.value = FormState.Error(message) }) {
            apiRepository.deleteVehicle(id)
        }
    }

    private fun validateForm(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (vehicleName.isBlank()) errors["vehicleName"] = "Vehicle name required"
        return errors
    }

    fun populateFromVehicle(vehicle: VehicleResponse) {
        editingVehicleId = vehicle.id.toLongOrNull()
        vehicleName = vehicle.vehicleName
        vehicleNumber = vehicle.vehicleNumber ?: ""
        vehicleGroupId = vehicle.vehicleGroupId.toLongOrNull()
        driverName = vehicle.driverName ?: ""
        driverContact = vehicle.driverContact ?: ""
        capacity = vehicle.capacity
        isActive = vehicle.isActive
    }

    fun clearForm() {
        vehicleName = ""; vehicleNumber = ""; vehicleGroupId = null; driverName = ""; driverContact = ""; capacity = 0.0; isActive = true
        editingVehicleId = null
        _formState.value = FormState.Valid()
    }

    fun clearFilters() { groupFilter = null; loadVehicles() }
}