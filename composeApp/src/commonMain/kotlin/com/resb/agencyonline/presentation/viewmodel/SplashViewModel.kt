package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.isSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SplashViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    private companion object {
        const val PROFILE_CHECK_TIMEOUT_MILLIS = 8_000L
    }

    // Navigation events
    sealed interface NavigationEvent {
        data object GoToLogin : NavigationEvent { operator fun invoke() = this }
        data object GoToDashboard : NavigationEvent { operator fun invoke() = this }
        data class ShowError(val message: String) : NavigationEvent
    }

    private val _navigationEvent = MutableStateFlow<NavigationEvent?>(null)
    val navigationEvent = _navigationEvent.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    init {
        initializeApp()
    }

    private fun initializeApp() {
        viewModelScope.launch {
            try {
                // Simulate initialization delay for splash screen
                delay(1500)

                // Check if staff is logged in
                val isLoggedIn = localRepository.isLoggedIn()
                val authToken = localRepository.getAuthToken()

                if (isLoggedIn && authToken != null) {
                    // Try to refresh token and get staff profile
                    val result = withTimeout(PROFILE_CHECK_TIMEOUT_MILLIS) {
                        apiRepository.getStaffList(page = 0, size = 1, search = null)
                    }
                    if (result.isSuccess()) {
                        _navigationEvent.value = NavigationEvent.GoToDashboard()
                    } else {
                        // Token expired or invalid
                        localRepository.clearSession()
                        _navigationEvent.value = NavigationEvent.GoToLogin()
                    }
                } else {
                    _navigationEvent.value = NavigationEvent.GoToLogin()
                }
            } catch (e: TimeoutCancellationException) {
                localRepository.clearSession()
                _navigationEvent.value = NavigationEvent.GoToLogin()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _navigationEvent.value = NavigationEvent.GoToLogin()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun consumeNavigationEvent() {
        _navigationEvent.value = null
    }
}