package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.ApiResult
import com.resb.agencyonline.data.repository.LocalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlin.random.Random

class LoginViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    // UI State
    sealed interface State {
        data class Loading(val message: String = "Signing in...") : State
        data class Success(val user: TblStaff, val company: TblCompanyMaster?) : State
        data class Error(val message: String) : State
        data object Idle : State { operator fun invoke() = this }
    }

    private val _state = MutableStateFlow<State>(State.Idle())
    val state = _state.asStateFlow()

    // Form fields
    var email: String = ""
    var username: String = ""
    var password: String = ""
    var rememberMe: Boolean = false

    // Validation
    fun validateForm(): Boolean {
        return email.isNotBlank() && username.isNotBlank() && password.isNotBlank()
    }

    fun getFormErrors(): Map<String, String> {
        val errors = mutableMapOf<String, String>()
        if (email.isBlank()) errors["email"] = "Email is required"
        if (username.isBlank()) errors["username"] = "Username is required"
        if (password.isBlank()) errors["password"] = "Password is required"
        return errors
    }

    fun login() {
        if (!validateForm()) {
            _state.value = State.Error(getFormErrors().values.first())
            return
        }

        val enteredEmail = email.trim()
        val enteredUsername = username.trim()
        val enteredPassword = password

        viewModelScope.launch {
            _state.value = State.Loading()
            try {
                val company = apiRepository.checkCompanyEmail(enteredEmail)
                    .requireData()
                    ?: throw IllegalStateException("Company was not found")
                val tenantId = company.company_master_code.trim()
                if (tenantId.isBlank()) {
                    throw IllegalStateException("Company master code is missing")
                }

                localRepository.saveCompanyCode(tenantId)
                localRepository.saveCompanyMasterCode(tenantId)

                val generalSetting = apiRepository.getGeneralSettings()
                    .requireData()
                    .getOrNull(0)
                    ?: throw IllegalStateException("General settings not found")
                val profile = apiRepository.getCompanyProfile().requireData()
                val inventorySetting = apiRepository.getInventorySettings()
                    .requireData()
                    .getOrNull(0)

                val response = apiRepository.login(
                    LoginRequest(
                        companyCode = tenantId,
                        user_name = enteredUsername,
                        password = enteredPassword,
                        last_login = Clock.System.now().toString(),
                        deviceId = "multiplatform-${Random.nextLong().toString(16)}",
                        fcmToken = null
                    )
                ).requireData()

                localRepository.saveAuthToken(response.token)
                response.staff.password = ""
                localRepository.saveUser(response.staff)
                localRepository.saveUserLogin(true)
                localRepository.saveGeneralSetting(generalSetting)
                if (generalSetting.is_inventory) {
                    localRepository.saveInventorySetting(
                        inventorySetting
                            ?: throw IllegalStateException("Inventory settings not found")
                    )
                }
                localRepository.saveDecimalPlaces(profile.decimal_point)
                localRepository.saveRestaurantProfile(profile)
                _state.value = State.Success(response.staff, company)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = State.Error(e.message ?: "Login failed")
            }
        }
    }

    private fun <T> ApiResult<T>.requireData(): T = when (this) {
        is ApiResult.Success -> data
        is ApiResult.Failure -> throw IllegalStateException(message, exception)
    }

    fun clearError() {
        if (_state.value is State.Error) {
            _state.value = State.Idle()
        }
    }
}