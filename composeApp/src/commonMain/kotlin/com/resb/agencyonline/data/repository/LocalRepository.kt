package com.resb.agencyonline.data.repository

import com.resb.agencyonline.data.models.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import kotlinx.datetime.Clock
import kotlin.random.Random

// Repository interface for local storage operations
interface LocalRepository {
    // Session management
    fun getAuthToken(): String?
    fun saveAuthToken(token: String)
    fun getCompanyCode(): String?
    fun saveCompanyCode(code: String)
    fun getCompanyMasterCode(): String?
    fun saveCompanyMasterCode(code: String)
    fun getUserLogin(): Boolean
    fun saveUserLogin(login: Boolean)
    fun saveUser(user: TblStaff)
    fun getUser(): TblStaff?
    fun saveGeneralSetting(setting: GeneralSettings)
    fun saveInventorySetting(setting: InventorySettings)
    fun saveDecimalPlaces(decimalPlaces: Long)
    fun saveRestaurantProfile(profile: RestaurantProfile)
    fun clearSession()
    fun isLoggedIn(): Boolean

    // Theme preferences
    fun getThemeMode(): Int // 0 = system, 1 = light, 2 = dark
    fun saveThemeMode(mode: Int)

    // Language preferences
    fun getLanguage(): String
    fun saveLanguage(language: String)

    // UI preferences
    fun getCompactMode(): Boolean
    fun saveCompactMode(compact: Boolean)

    // Cache
    fun getCachedBranches(): List<BranchResponse>?
    fun saveCachedBranches(branches: List<BranchResponse>)

    fun getCachedGodowns(): List<TblGodown>?
    fun saveCachedGodowns(godowns: List<TblGodown>)

    fun getCachedCategories(): List<CategoryResponse>?
    fun saveCachedCategories(categories: List<CategoryResponse>)

    fun getCachedUnits(): List<UnitResponse>?
    fun saveCachedUnits(units: List<UnitResponse>)

    fun getCachedTaxes(): List<TaxResponse>?
    fun saveCachedTaxes(taxes: List<TaxResponse>)

    fun getCachedVouchers(): List<VoucherResponse>?
    fun saveCachedVouchers(vouchers: List<VoucherResponse>)

    fun getCachedVehicles(): List<VehicleResponse>?
    fun saveCachedVehicles(vehicles: List<VehicleResponse>)

    fun getCachedRoles(): List<RoleResponse>?
    fun saveCachedRoles(roles: List<RoleResponse>)

    fun getCachedCounters(): List<CounterResponse>?
    fun saveCachedCounters(counters: List<CounterResponse>)

    // Offline queue for pending operations
    suspend fun addToOfflineQueue(operation: OfflineOperation)
    suspend fun getOfflineQueue(): List<OfflineOperation>
    suspend fun removeFromOfflineQueue(operationId: String)
    suspend fun clearOfflineQueue()

    // Last sync timestamps
    fun getLastSyncTimestamp(entity: String): Long
    fun saveLastSyncTimestamp(entity: String, timestamp: Long)
}

// Offline operation model
@Serializable
data class OfflineOperation(
    val id: String = "${Clock.System.now().toEpochMilliseconds()}-${Random.nextLong()}",
    val entity: String,
    val operation: String, // CREATE, UPDATE, DELETE
    val data: String, // JSON serialized data
    val timestamp: Long = Clock.System.now().toEpochMilliseconds(),
    val retryCount: Int = 0,
)
