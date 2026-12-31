package com.resb.agencyonline.data.repository

import com.resb.agencyonline.core.storage.SessionManager
import com.resb.agencyonline.core.storage.browserLocalStorageGet
import com.resb.agencyonline.core.storage.browserLocalStorageRemove
import com.resb.agencyonline.core.storage.browserLocalStorageSet
import com.resb.agencyonline.data.models.BranchResponse
import com.resb.agencyonline.data.models.CategoryResponse
import com.resb.agencyonline.data.models.CounterResponse
import com.resb.agencyonline.data.models.GeneralSettings
import com.resb.agencyonline.data.models.InventorySettings
import com.resb.agencyonline.data.models.RestaurantProfile
import com.resb.agencyonline.data.models.RoleResponse
import com.resb.agencyonline.data.models.TaxResponse
import com.resb.agencyonline.data.models.TblGodown
import com.resb.agencyonline.data.models.TblStaff
import com.resb.agencyonline.data.models.UnitResponse
import com.resb.agencyonline.data.models.VehicleResponse
import com.resb.agencyonline.data.models.VoucherResponse
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

actual class LocalRepositoryImpl actual constructor(
    sessionManager: SessionManager,
) : LocalRepository {

    private val sessionManager = sessionManager
    private val json = Json { ignoreUnknownKeys = true }
    private fun getItem(key: String): String? = browserLocalStorageGet(key)
    private fun setItem(key: String, value: String) {
        browserLocalStorageSet(key, value)
    }
    private fun removeItem(key: String) {
        browserLocalStorageRemove(key)
    }

    // Storage keys
    private val THEME_MODE_KEY = "theme_mode"
    private val LANGUAGE_KEY = "language"
    private val COMPACT_MODE_KEY = "compact_mode"
    private val CACHED_BRANCHES_KEY = "cached_branches"
    private val CACHED_GODOWNS_KEY = "cached_godowns"
    private val CACHED_CATEGORIES_KEY = "cached_categories"
    private val CACHED_UNITS_KEY = "cached_units"
    private val CACHED_TAXES_KEY = "cached_taxes"
    private val CACHED_VOUCHERS_KEY = "cached_vouchers"
    private val CACHED_VEHICLES_KEY = "cached_vehicles"
    private val CACHED_ROLES_KEY = "cached_roles"
    private val CACHED_COUNTERS_KEY = "cached_counters"
    private val OFFLINE_QUEUE_KEY = "offline_queue"
    private val LAST_SYNC_PREFIX = "last_sync_"
    private val LEGACY_REFRESH_TOKEN_KEY = "refresh_token"
    private val USER_KEY = "user"
    private val GENERAL_SETTING_KEY = "general_setting"
    private val INVENTORY_SETTING_KEY = "inventory_setting"
    private val DECIMAL_PLACES_KEY = "decimal_places"
    private val RESTAURANT_PROFILE_KEY = "restaurant_profile"

    init {
        removeItem(LEGACY_REFRESH_TOKEN_KEY)
    }

    // Session management - delegate to session manager
    override fun getAuthToken(): String? = sessionManager.getAuthToken()
    override fun saveAuthToken(token: String) = sessionManager.saveAuthToken(token)
    override fun getCompanyCode(): String? = sessionManager.getCompanyCode()
    override fun saveCompanyCode(code: String) = sessionManager.saveCompanyCode(code)
    override fun getCompanyMasterCode(): String? = sessionManager.getCompanyMasterCode()
    override fun saveCompanyMasterCode(code: String) = sessionManager.saveCompanyMasterCode(code)
    override fun getUserLogin(): Boolean = sessionManager.getUserLogin()
    override fun saveUserLogin(login: Boolean) = sessionManager.saveUserLogin(login)
    override fun saveUser(user: TblStaff) {
        setItem(USER_KEY, json.encodeToString(user.copy(password = "")))
    }
    override fun getUser(): TblStaff? = getItem(USER_KEY)?.let { storedUser ->
        val user = json.decodeFromString<TblStaff>(storedUser)
        if (user.password.isNotEmpty()) {
            user.copy(password = "").also { setItem(USER_KEY, json.encodeToString(it)) }
        } else {
            user
        }
    }

    override fun saveGeneralSetting(setting: GeneralSettings) {
        setItem(GENERAL_SETTING_KEY, json.encodeToString(setting))
    }
    override fun saveInventorySetting(setting: InventorySettings) {
        setItem(INVENTORY_SETTING_KEY, json.encodeToString(setting))
    }
    override fun saveDecimalPlaces(decimalPlaces: Long) {
        setItem(DECIMAL_PLACES_KEY, decimalPlaces.toString())
    }
    override fun saveRestaurantProfile(profile: RestaurantProfile) {
        setItem(RESTAURANT_PROFILE_KEY, json.encodeToString(profile))
    }
    override fun clearSession() {
        sessionManager.clearSession()
        removeItem(USER_KEY)
        removeItem(LEGACY_REFRESH_TOKEN_KEY)
    }
    override fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    // Theme preferences
    override fun getThemeMode(): Int {
        val value: String? = getItem(THEME_MODE_KEY)
        return value?.toIntOrNull() ?: 0
    }

    override fun saveThemeMode(mode: Int) {
        setItem(THEME_MODE_KEY, mode.toString())
    }

    // Language preferences
    override fun getLanguage(): String {
        val value: String? = getItem(LANGUAGE_KEY)
        return value ?: "en"
    }

    override fun saveLanguage(language: String) {
        setItem(LANGUAGE_KEY, language)
    }

    // UI preferences
    override fun getCompactMode(): Boolean {
        val value: String? = getItem(COMPACT_MODE_KEY)
        return value?.toBoolean() ?: false
    }

    override fun saveCompactMode(compact: Boolean) {
        setItem(COMPACT_MODE_KEY, compact.toString())
    }

    // Cache - Branches
    override fun getCachedBranches(): List<BranchResponse>? {
        val data: String? = getItem(CACHED_BRANCHES_KEY)
        return data?.let { json.decodeFromString<List<BranchResponse>>(it) }
    }

    override fun saveCachedBranches(branches: List<BranchResponse>) {
        setItem(CACHED_BRANCHES_KEY, json.encodeToString(branches))
    }

    // Cache - Godowns
    override fun getCachedGodowns(): List<TblGodown>? {
        val data: String? = getItem(CACHED_GODOWNS_KEY)
        return data?.let { json.decodeFromString<List<TblGodown>>(it) }
    }

    override fun saveCachedGodowns(godowns: List<TblGodown>) {
        setItem(CACHED_GODOWNS_KEY, json.encodeToString(godowns))
    }

    // Cache - Categories
    override fun getCachedCategories(): List<CategoryResponse>? {
        val data: String? = getItem(CACHED_CATEGORIES_KEY)
        return data?.let { json.decodeFromString<List<CategoryResponse>>(it) }
    }

    override fun saveCachedCategories(categories: List<CategoryResponse>) {
        setItem(CACHED_CATEGORIES_KEY, json.encodeToString(categories))
    }

    // Cache - Units
    override fun getCachedUnits(): List<UnitResponse>? {
        val data: String? = getItem(CACHED_UNITS_KEY)
        return data?.let { json.decodeFromString<List<UnitResponse>>(it) }
    }

    override fun saveCachedUnits(units: List<UnitResponse>) {
        setItem(CACHED_UNITS_KEY, json.encodeToString(units))
    }

    // Cache - Taxes
    override fun getCachedTaxes(): List<TaxResponse>? {
        val data: String? = getItem(CACHED_TAXES_KEY)
        return data?.let { json.decodeFromString<List<TaxResponse>>(it) }
    }

    override fun saveCachedTaxes(taxes: List<TaxResponse>) {
        setItem(CACHED_TAXES_KEY, json.encodeToString(taxes))
    }

    // Cache - Vouchers
    override fun getCachedVouchers(): List<VoucherResponse>? {
        val data: String? = getItem(CACHED_VOUCHERS_KEY)
        return data?.let { json.decodeFromString<List<VoucherResponse>>(it) }
    }

    override fun saveCachedVouchers(vouchers: List<VoucherResponse>) {
        setItem(CACHED_VOUCHERS_KEY, json.encodeToString(vouchers))
    }

    // Cache - Vehicles
    override fun getCachedVehicles(): List<VehicleResponse>? {
        val data: String? = getItem(CACHED_VEHICLES_KEY)
        return data?.let { json.decodeFromString<List<VehicleResponse>>(it) }
    }

    override fun saveCachedVehicles(vehicles: List<VehicleResponse>) {
        setItem(CACHED_VEHICLES_KEY, json.encodeToString(vehicles))
    }

    // Cache - Roles
    override fun getCachedRoles(): List<RoleResponse>? {
        val data: String? = getItem(CACHED_ROLES_KEY)
        return data?.let { json.decodeFromString<List<RoleResponse>>(it) }
    }

    override fun saveCachedRoles(roles: List<RoleResponse>) {
        setItem(CACHED_ROLES_KEY, json.encodeToString(roles))
    }

    // Cache - Counters
    override fun getCachedCounters(): List<CounterResponse>? {
        val data: String? = getItem(CACHED_COUNTERS_KEY)
        return data?.let { json.decodeFromString<List<CounterResponse>>(it) }
    }

    override fun saveCachedCounters(counters: List<CounterResponse>) {
        setItem(CACHED_COUNTERS_KEY, json.encodeToString(counters))
    }

    // Offline queue
    override suspend fun addToOfflineQueue(operation: OfflineOperation) {
        val queue = getOfflineQueueSync()
        queue.add(operation)
        saveOfflineQueueSync(queue)
    }

    override suspend fun getOfflineQueue(): List<OfflineOperation> {
        return getOfflineQueueSync()
    }

    override suspend fun removeFromOfflineQueue(operationId: String) {
        val queue = getOfflineQueueSync()
        queue.removeAll { it.id == operationId }
        saveOfflineQueueSync(queue)
    }

    override suspend fun clearOfflineQueue() {
        removeItem(OFFLINE_QUEUE_KEY)
    }

    private fun getOfflineQueueSync(): MutableList<OfflineOperation> {
        val data: String? = getItem(OFFLINE_QUEUE_KEY)
        return data?.let { json.decodeFromString<List<OfflineOperation>>(it).toMutableList() }
            ?: mutableListOf()
    }

    private fun saveOfflineQueueSync(queue: List<OfflineOperation>) {
        setItem(OFFLINE_QUEUE_KEY, json.encodeToString(queue))
    }

    // Last sync timestamps
    override fun getLastSyncTimestamp(entity: String): Long {
        val value: String? = getItem("$LAST_SYNC_PREFIX$entity")
        return value?.toLongOrNull() ?: 0
    }

    override fun saveLastSyncTimestamp(entity: String, timestamp: Long) {
        setItem("$LAST_SYNC_PREFIX$entity", timestamp.toString())
    }
}
