package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    data class DrawerProfile(
        val companyName: String? = null,
        val staffName: String? = null,
        val roleName: String? = null,
        val companyLoading: Boolean = true,
        val staffLoading: Boolean = true,
        val companyError: String? = null,
        val staffError: String? = null,
    )

    private val _drawerProfile = MutableStateFlow(DrawerProfile())
    val drawerProfile = _drawerProfile.asStateFlow()

    // UI State
    sealed interface State {
        data class Loading(val message: String = "Loading dashboard...") : State
        data class Success(val stats: DashboardStats) : State
        data class Error(val message: String) : State
        data object Idle : State { operator fun invoke() = this }
    }

    private val _state = MutableStateFlow<State>(State.Idle())
    val state = _state.asStateFlow()
    val uiState = state

    sealed interface WeeklySalesState {
        data object Loading : WeeklySalesState
        data class Success(val items: List<WeeklySalesData>) : WeeklySalesState
        data class Error(val message: String) : WeeklySalesState
        data object Idle : WeeklySalesState
    }

    private val _weeklySalesState = MutableStateFlow<WeeklySalesState>(WeeklySalesState.Idle)
    val weeklySalesState = _weeklySalesState.asStateFlow()

    sealed interface PaymentModesState {
        data object Loading : PaymentModesState
        data class Success(val items: List<PaymentModeData>) : PaymentModesState
        data class Error(val message: String) : PaymentModesState
        data object Idle : PaymentModesState
    }

    private val _paymentModesState = MutableStateFlow<PaymentModesState>(PaymentModesState.Idle)
    val paymentModesState = _paymentModesState.asStateFlow()

    // Quick actions data
    private val _quickActions = MutableStateFlow<List<QuickAction>>(getDefaultQuickActions())
    val quickActions = _quickActions.asStateFlow()

    // Notifications count
    private val _unreadNotifications = MutableStateFlow<Int>(0)
    val unreadNotifications = _unreadNotifications.asStateFlow()

    private val _recentNotifications = MutableStateFlow<List<NotificationResponse>>(emptyList())
    val recentNotifications = _recentNotifications.asStateFlow()

    private val _notificationError = MutableStateFlow<String?>(null)
    val notificationError = _notificationError.asStateFlow()

    init {
        loadDrawerProfile()
        loadDashboardStats()
        loadWeeklySales()
        loadPaymentModes()
        loadUnreadNotifications()
    }

    fun loadDrawerProfile() {
        val staff = localRepository.getUser()
        _drawerProfile.value = _drawerProfile.value.copy(
            staffName = staff?.staff_name?.takeIf(String::isNotBlank),
            roleName = staff?.role?.takeIf(String::isNotBlank),
            staffLoading = false,
            staffError = if (staff == null) {
                "The API does not provide a current-staff profile endpoint"
            } else {
                null
            },
        )

        executeRequest(
            onLoading = { loading ->
                if (loading) _drawerProfile.value = _drawerProfile.value.copy(
                    companyLoading = true,
                    companyError = null,
                )
            },
            onSuccess = { profile: RestaurantProfile ->
                _drawerProfile.value = _drawerProfile.value.copy(
                    companyName = profile.companyName,
                    companyLoading = false,
                    companyError = null,
                )
            },
            onError = { message ->
                _drawerProfile.value = _drawerProfile.value.copy(
                    companyLoading = false,
                    companyError = message,
                )
            },
        ) {
            apiRepository.getCompanyProfile()
        }
    }

    fun loadDashboardStats() {
        executeRequest(
            onLoading = { _state.value = if (it) State.Loading() else State.Idle() },
            onSuccess = { stats: DashboardStats ->
                _state.value = State.Success(stats)
            },
            onError = { message ->
                _state.value = State.Error(message)
            }
        ) {
            apiRepository.getDashboardStats()
        }
    }

    fun loadUnreadNotifications() {
        executeRequest(
            onLoading = { loading ->
                if (loading) _notificationError.value = null
            },
            onSuccess = { response: com.resb.agencyonline.data.models.PaginatedResponse<NotificationResponse> ->
                val unreadCount = response.content.count { !it.isRead }
                _unreadNotifications.value = unreadCount
                _recentNotifications.value = response.content
            },
            onError = { message ->
                _notificationError.value = message
            }
        ) {
            apiRepository.getNotifications(0, 50)
        }
    }

    fun refreshDashboard() {
        loadDashboardStats()
        loadWeeklySales()
        loadPaymentModes()
        loadUnreadNotifications()
    }

    fun loadWeeklySales() {
        executeRequest(
            onLoading = { loading ->
                if (loading) _weeklySalesState.value = WeeklySalesState.Loading
            },
            onSuccess = { items: List<WeeklySalesData> ->
                _weeklySalesState.value = WeeklySalesState.Success(items)
            },
            onError = { message ->
                _weeklySalesState.value = WeeklySalesState.Error(message)
            }
        ) {
            apiRepository.getWeeklySales()
        }
    }

    fun loadPaymentModes() {
        executeRequest(
            onLoading = { loading ->
                if (loading) _paymentModesState.value = PaymentModesState.Loading
            },
            onSuccess = { items: List<PaymentModeData> ->
                _paymentModesState.value = PaymentModesState.Success(items)
            },
            onError = { message ->
                _paymentModesState.value = PaymentModesState.Error(message)
            }
        ) {
            apiRepository.getPayModeAmountApp()
        }
    }

    fun formatCurrency(value: Double): String = value.toLong().toString()

    private fun getDefaultQuickActions(): List<QuickAction> {
        return listOf(
            QuickAction("New Sale", "shopping_cart", "CREATE_SALE", "#00A873"),
            QuickAction("New Purchase", "inventory", "CREATE_PURCHASE", "#2196F3"),
            QuickAction("Physical Stock", "store", "PHYSICAL_STOCK", "#FF9800"),
            QuickAction("Day Close", "point_of_sale", "DAY_CLOSE", "#9C27B0"),
            QuickAction("Customers", "people", "CUSTOMERS", "#3F51B5"),
            QuickAction("Products", "inventory_2", "PRODUCTS", "#00BCD4"),
            QuickAction("Reports", "analytics", "REPORTS", "#795548"),
            QuickAction("Settings", "settings", "SETTINGS", "#607D8B"),
        )
    }

    data class QuickAction(
        val title: String,
        val icon: String,
        val action: String,
        val color: String
    )
}