package com.resb.agencyonline.data.models

import com.resb.agencyonline.core.network.backendJson
import com.resb.agencyonline.core.storage.SessionManager
import com.resb.agencyonline.core.storage.browserLocalStorageGet
import com.resb.agencyonline.core.storage.browserLocalStorageSet
import com.resb.agencyonline.data.repository.LocalRepositoryImpl
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LoginSerializationTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun loginRequestCanBeSerialized() {
        val request = LoginRequest(
            companyCode = "TEST",
            user_name = "test-staff",
            password = "test-password",
        )

        assertEquals(request, json.decodeFromString(json.encodeToString(request)))
    }

    @Test
    fun requestSerializationPreservesAndroidGsonFieldNames() {
        val request = LoginRequest(
            companyCode = "TEST",
            user_name = "test-staff",
            password = "test-password",
            deviceId = "browser",
        )

        val fields = backendJson.parseToJsonElement(backendJson.encodeToString(request)).jsonObject

        assertTrue("companyCode" in fields)
        assertFalse("company_code" in fields)
        assertTrue("user_name" in fields)
        assertTrue("deviceId" in fields)
        assertFalse("device_id" in fields)
    }

    @Test
    fun transactionSettingsSerializationPreservesMixedAndroidGsonFieldNames() {
        val request = InvTransactionSettingsRequest(
            transactionId = "SALE",
            name = null,
            tableName = "sales_master",
            percentage = 2.5,
            dataType = "credit",
            accounts = "account-1",
            locked = "false",
            row = "1",
            col_name = "service_charge",
            displayName = "Service Charge",
            defaultValue = "0",
            isActive = true,
        )

        val fields = backendJson.parseToJsonElement(backendJson.encodeToString(request)).jsonObject

        assertEquals(
            setOf(
                "transactionId", "tableName", "percentage", "dataType", "accounts",
                "locked", "row", "col_name", "displayName", "defaultValue", "isActive",
            ),
            fields.keys,
        )

        val decoded = backendJson.decodeFromString<InvTransactionSettingsRequest>(
            """{"transactionId":"SALE"}"""
        )
        assertEquals("SALE", decoded.transactionId)
        assertEquals(null, decoded.name)
    }

    @Test
    fun loginResponseEnvelopeCanBeRoundTripped() {
        val response = ApiResponse(
            success = true,
            message = null,
            data = LoginResponse(
                token = "test-token",
                staff = testStaff(password = ""),
            ),
        )

        val encoded = json.encodeToString<ApiResponse<LoginResponse>>(response)
        assertEquals(response, json.decodeFromString<ApiResponse<LoginResponse>>(encoded))
    }

    @Test
    fun companyMasterCodeIsRetainedSeparatelyFromSelectedCompanyCode() {
        val sessionManager = TestSessionManager()
        val repository = LocalRepositoryImpl(sessionManager)

        repository.saveCompanyMasterCode("MASTER")
        repository.saveCompanyCode("BRANCH")

        assertEquals("MASTER", repository.getCompanyMasterCode())
        assertEquals("BRANCH", repository.getCompanyCode())
        repository.clearSession()
        assertEquals(null, repository.getCompanyMasterCode())
    }

    @Test
    fun persistedStaffDoesNotRetainPassword() {
        val userKey = "user"
        browserLocalStorageSet(userKey, json.encodeToString(testStaff(password = "legacy-password")))

        val repository = LocalRepositoryImpl(TestSessionManager())
        val user = repository.getUser()

        assertEquals("", user?.password)
        val storedUser = browserLocalStorageGet(userKey) ?: error("Staff record was not persisted")
        assertFalse(storedUser.contains("legacy-password"))
        repository.saveUser(testStaff(password = "submitted-password"))
        val savedUser = browserLocalStorageGet(userKey) ?: error("Staff record was not persisted")
        assertFalse(savedUser.contains("submitted-password"))
        assertEquals("", json.decodeFromString<TblStaff>(savedUser).password)

        repository.clearSession()
    }

    private fun testStaff(password: String) = TblStaff(
        staff_id = "1",
        staff_name = "Test User",
        contact_no = "",
        address = "",
        user_name = "test-staff",
        password = password,
        role_id = "1",
        role = "Admin",
        last_login = "",
        is_block = false,
        counter_id = "",
        counter_name = "",
        area_id = 0,
        area_name = "",
        commission = 0.0,
        godown = TblGodown(
            godown_id = "1",
            godown_name = "Test Godown",
            full_name = "Test Godown",
            order_by = 1,
            tamil_text = "",
            under_by = "",
        ),
        is_active = 1,
    )

    private class TestSessionManager : SessionManager {
        private var token: String? = null
        private var companyCode: String? = null
        private var companyMasterCode: String? = null
        private var loggedIn = false

        override fun getAuthToken(): String? = token
        override fun saveAuthToken(token: String) {
            this.token = token
        }
        override fun getCompanyCode(): String? = companyCode
        override fun saveCompanyCode(code: String) {
            companyCode = code
        }
        override fun getCompanyMasterCode(): String? = companyMasterCode
        override fun saveCompanyMasterCode(code: String) {
            companyMasterCode = code
        }
        override fun getUserLogin(): Boolean = loggedIn
        override fun saveUserLogin(login: Boolean) {
            loggedIn = login
        }
        override fun clearSession() {
            token = null
            companyCode = null
            companyMasterCode = null
            loggedIn = false
        }
        override fun isLoggedIn(): Boolean = loggedIn && !token.isNullOrBlank()
    }
}
