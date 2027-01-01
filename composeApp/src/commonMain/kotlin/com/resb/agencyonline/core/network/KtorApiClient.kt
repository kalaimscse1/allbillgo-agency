package com.resb.agencyonline.core.network

import com.resb.agencyonline.data.api.ApiService
import com.resb.agencyonline.core.storage.SessionManager
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.models.ApiResponse
import com.resb.agencyonline.data.models.InvPhysicalStockResponse
import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.*

// Platform-specific implementations will be provided in wasmJsMain
expect class PlatformHttpClientBuilder() {
    fun build(): HttpClient
}

class KtorApiClient(
    private val baseUrl: String = "http://72.61.172.248:5080/api/",
    private val sessionManager: SessionManager,
) : ApiService {

    private companion object {
        const val TENANT_HEADER = "X-Tenant-ID"
        const val COMPANY_MASTER_TENANT_ID = "KTS-COMPANY_MASTER"
    }

    private val client: HttpClient by lazy { createClient() }
    private val wireJson = backendJson

    private fun createClient(): HttpClient = PlatformHttpClientBuilder().build().config {
        install(ContentNegotiation) {
            json(wireJson)
        }
    }

    private fun HttpRequestBuilder.addAppHeaders(tenantId: String? = null) {
        val resolvedTenantId = tenantId?.takeIf(String::isNotBlank)
            ?: sessionManager.getCompanyCode()?.takeIf(String::isNotBlank)
        resolvedTenantId?.let { header(TENANT_HEADER, it) }
        header(HttpHeaders.Accept, ContentType.Application.Json)
        sessionManager.getAuthToken()?.let { header(HttpHeaders.Authorization, "Bearer $it") }
    }

    private suspend inline fun <reified T> get(
        path: String,
        query: Map<String, String> = emptyMap(),
        tenantId: String? = null
    ): ApiResponse<T> {
        val response = client.get {
            url { takeFrom(baseUrl); appendPathSegments(path.split('/')); query.forEach { (key, value) -> parameter(key, value) } }
            addAppHeaders(tenantId)
        }.bodyAsText()
        return decodeApiResponse(response)
    }

    private inline fun <reified T> decodeApiResponse(response: String): ApiResponse<T> {
        if (response.isBlank()) return ApiResponse(success = true)
        val payload = wireJson.parseToJsonElement(response)
        val envelope = payload as? JsonObject
        if (envelope?.get("success") != null) {
            return wireJson.decodeFromJsonElement<ApiResponse<T>>(payload)
        }
        if (payload is JsonPrimitive) {
            val succeeded = payload.booleanOrNull ?: payload.longOrNull?.let { it != 0L }
                ?: payload.contentOrNull?.isNotEmpty()
                ?: false
            return ApiResponse(success = succeeded)
        }
        return ApiResponse(
            success = true,
            data = wireJson.decodeFromJsonElement<T>(payload)
        )
    }

    private fun <T> unsupportedEndpoint(endpoint: String): ApiResponse<T> =
        ApiResponse(
            success = false,
            message = "The Spring API does not provide the $endpoint endpoint"
        )

    private suspend inline fun <reified T : Any> getUnpaged(
        path: String,
        query: Map<String, String> = emptyMap(),
        tenantId: String? = null
    ): ApiResponse<PaginatedResponse<T>> {
        val response = client.get {
            url {
                takeFrom(baseUrl)
                appendPathSegments(path.split('/'))
                query.forEach { (key, value) -> parameter(key, value) }
            }
            addAppHeaders(tenantId)
        }.bodyAsText()
        val payload = wireJson.parseToJsonElement(response)
        val envelope = payload as? JsonObject
        val success = envelope?.get("success")?.jsonPrimitive?.booleanOrNull ?: true
        val message = envelope?.get("message")?.jsonPrimitive?.contentOrNull
        val errors = envelope?.get("errors")?.let {
            wireJson.decodeFromJsonElement<List<String>>(it)
        }
        if (!success) {
            return ApiResponse(success = false, message = message, errors = errors)
        }

        val dataElement = envelope?.get("data") ?: payload
        if (dataElement is JsonObject && dataElement["content"] != null) {
            return wireJson.decodeFromJsonElement<ApiResponse<PaginatedResponse<T>>>(payload)
        }
        val items = wireJson.decodeFromJsonElement<List<T>>(dataElement)
        val singlePage = PaginatedResponse(
            content = items,
            pageNumber = 0,
            pageSize = items.size,
            totalElements = items.size.toLong(),
            totalPages = if (items.isEmpty()) 0 else 1,
            first = true,
            last = true,
            empty = items.isEmpty()
        )
        return ApiResponse(
            success = true,
            message = message,
            data = singlePage,
            errors = errors
        )
    }

    private suspend inline fun <reified B : Any, reified R> post(
        path: String,
        body: B,
        query: Map<String, String> = emptyMap(),
        tenantId: String? = null
    ): ApiResponse<R> {
        val response = client.post {
            url { takeFrom(baseUrl); appendPathSegments(path.split('/')); query.forEach { (key, value) -> parameter(key, value) } }
            addAppHeaders(tenantId)
            contentType(ContentType.Application.Json)
            setBody(body)
        }.bodyAsText()
        return decodeApiResponse(response)
    }

    private suspend inline fun <reified B : Any, reified R> put(path: String, body: B, query: Map<String, String> = emptyMap()): ApiResponse<R> {
        val response = client.put {
            url { takeFrom(baseUrl); appendPathSegments(path.split('/')); query.forEach { (key, value) -> parameter(key, value) } }
            addAppHeaders()
            contentType(ContentType.Application.Json)
            setBody(body)
        }.bodyAsText()
        return decodeApiResponse(response)
    }

    private suspend inline fun <reified R> delete(path: String, query: Map<String, String> = emptyMap()): ApiResponse<R> {
        val response = client.delete {
            url { takeFrom(baseUrl); appendPathSegments(path.split('/')); query.forEach { (key, value) -> parameter(key, value) } }
            addAppHeaders()
        }.bodyAsText()
        return decodeApiResponse(response)
    }

    private suspend fun deleteSucceeded(path: String): ApiResponse<Boolean> {
        val response = client.delete {
            url { takeFrom(baseUrl); appendPathSegments(path.split('/')) }
            addAppHeaders()
        }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            return ApiResponse(success = false, message = body.ifBlank { response.status.description })
        }
        return ApiResponse(success = true, message = body.takeIf { it.isNotBlank() }, data = true)
    }

    private suspend inline fun <reified B : Any> putSucceeded(path: String, body: B): ApiResponse<Boolean> {
        val response = client.put {
            url { takeFrom(baseUrl); appendPathSegments(path.split('/')) }
            addAppHeaders()
            contentType(ContentType.Application.Json)
            setBody(body)
        }
        val message = response.bodyAsText()
        return if (response.status.isSuccess()) {
            ApiResponse(success = true, message = message.ifBlank { null }, data = true)
        } else {
            ApiResponse(success = false, message = message.ifBlank { response.status.description })
        }
    }

    // Auth
    override suspend fun login(request: LoginRequest): ApiResponse<LoginResponse> {
        return post("auth/staff", request, tenantId = request.companyCode)
    }

    override suspend fun changePassword(staffId: Long, request: ChangePasswordRequest): ApiResponse<Boolean> {
        return put("auth/changePassword/$staffId", request)
    }

    override suspend fun logout(): ApiResponse<Unit> {
        return unsupportedEndpoint("logout")
    }

    override suspend fun refreshToken(): ApiResponse<LoginResponse> {
        return unsupportedEndpoint("token refresh")
    }

    // User/Staff
    override suspend fun getCurrentUser(): ApiResponse<TblStaff> {
        return ApiResponse(
            success = false,
            message = "The API does not provide a current-staff profile endpoint"
        )
    }

    override suspend fun updateProfile(request: StaffRequest): ApiResponse<TblStaff> {
        return put("auth/updateStaff/${request.staff_id}", request)
    }

    override suspend fun getStaffList(page: Int, size: Int, search: String?): ApiResponse<PaginatedResponse<TblStaff>> {
        return getUnpaged("auth/getStaffByIsActive")
    }

    override suspend fun createStaff(request: StaffRequest): ApiResponse<TblStaff> {
        return post("auth/addStaff", request)
    }

    override suspend fun updateStaff(id: String, request: StaffRequest): ApiResponse<TblStaff> {
        return put("auth/updateStaff/$id", request)
    }

    override suspend fun deleteStaff(id: String): ApiResponse<Boolean> {
        return delete("auth/deleteStaffById/$id")
    }

    override suspend fun checkStaffExists(staffName: String): ApiResponse<Boolean> {
        return get("auth/checkExistsOrNot", mapOf("staff_name" to staffName))
    }

    // Company/Branch
    override suspend fun getBranches(): ApiResponse<List<BranchResponse>> {
        val companyCode = sessionManager.getCompanyMasterCode()
            ?.takeIf(String::isNotBlank)
            ?: sessionManager.getCompanyCode()?.takeIf(String::isNotBlank)
            ?: return ApiResponse(
                success = false,
                message = "Company code is required to load branches"
            )
        return get(
            path = "branches/getByCompanyMasterCode/$companyCode",
            tenantId = COMPANY_MASTER_TENANT_ID,
        )
    }

    override suspend fun getBranch(id: Long): ApiResponse<BranchResponse> {
        return get("branches/getByBranchCode/$id")
    }

    override suspend fun createBranch(request: BranchRequest): ApiResponse<BranchResponse> {
        return post("branches/create", request)
    }

    override suspend fun updateBranch(id: Long, request: BranchRequest): ApiResponse<BranchResponse> {
        return put("branches/update/$id", request)
    }

    override suspend fun deleteBranch(id: Long): ApiResponse<Boolean> {
        return delete("branches/delete/$id")
    }

    override suspend fun getCompanyProfile(): ApiResponse<RestaurantProfile> {
        val companyCode = sessionManager.getCompanyCode()
            ?.takeIf(String::isNotBlank)
            ?: return ApiResponse(
                success = false,
                message = "Company code is required to load the restaurant profile"
            )
        return get("company/getCompany/$companyCode")
    }

    override suspend fun updateCompanyProfile(request: RestaurantProfile): ApiResponse<RestaurantProfile> {
        return put("company/updateCompany/${request.company_code}", request)
    }

    override suspend fun checkCompanyCode(code: String): ApiResponse<Boolean> {
        return get(
            "companyMaster/checkCompanyCode/$code",
            tenantId = COMPANY_MASTER_TENANT_ID
        )
    }

    override suspend fun checkCompanyEmail(email: String): ApiResponse<TblCompanyMaster?> {
        val response = get<JsonObject>(
            "companyMaster/checkExistsOrNotByMailId/$email",
            tenantId = COMPANY_MASTER_TENANT_ID
        )
        val fields = response.data
            ?: return ApiResponse(
                success = response.success,
                message = response.message,
                data = null,
                errors = response.errors
            )

        fun stringValue(vararg keys: String): String =
            keys.firstNotNullOfOrNull { key ->
                fields[key]?.jsonPrimitive?.contentOrNull
            }.orEmpty()

        fun longValue(vararg keys: String): Long =
            keys.firstNotNullOfOrNull { key ->
                fields[key]?.jsonPrimitive?.longOrNull
                    ?: fields[key]?.jsonPrimitive?.contentOrNull?.toLongOrNull()
            } ?: 0L

        fun booleanValue(default: Boolean, vararg keys: String): Boolean =
            keys.firstNotNullOfOrNull { key ->
                fields[key]?.jsonPrimitive?.booleanOrNull
                    ?: fields[key]?.jsonPrimitive?.contentOrNull?.toBooleanStrictOrNull()
            } ?: default

        val company = TblCompanyMaster(
            id = longValue("id"),
            company_master_code = stringValue("company_master_code", "companyMasterCode"),
            company_name = stringValue("company_name", "companyName"),
            owner_name = stringValue("owner_name", "ownerName"),
            address1 = stringValue("address1"),
            address2 = stringValue("address2"),
            place = stringValue("place"),
            pincode = stringValue("pincode"),
            contact_no = stringValue("contact_no", "contactNo"),
            mail_id = stringValue("mail_id", "mailId"),
            country = stringValue("country"),
            state = stringValue("state"),
            year = stringValue("year"),
            database_name = stringValue("database_name", "databaseName"),
            order_plan = stringValue("order_plan", "orderPlan"),
            install_date = stringValue("install_date", "installDate"),
            subscription_days = longValue("subscription_days", "subscriptionDays"),
            expiry_date = stringValue("expiry_date", "expiryDate"),
            is_block = booleanValue(false, "is_block", "isBlock"),
            is_active = booleanValue(true, "is_active", "isActive")
        )

        return ApiResponse(
            success = response.success,
            message = response.message,
            data = company,
            errors = response.errors
        )
    }

    // Inventory - Transactions
    override suspend fun getTransactions(
        page: Int,
        size: Int,
        type: String?,
        branchId: Long?,
        fromDate: String?,
        toDate: String?,
        status: String?
    ): ApiResponse<PaginatedResponse<InvTransactionResponse>> {
        return getUnpaged("inv-transactions/getAll")
    }

    override suspend fun getTransaction(id: Long): ApiResponse<InvTransactionResponse> {
        return get("inv-transactions/getById/$id")
    }

    override suspend fun createTransaction(request: InvTransactionRequest): ApiResponse<InvTransactionResponse> {
        return post("inv-transactions/add", request)
    }

    override suspend fun updateTransaction(id: Long, request: InvTransactionRequest): ApiResponse<InvTransactionResponse> {
        return put("inv-transactions/update/$id", request)
    }

    override suspend fun deleteTransaction(id: Long): ApiResponse<Boolean> {
        return delete("inv-transactions/delete/$id")
    }

    override suspend fun checkTransactionExists(name: String): ApiResponse<Boolean> {
        return get("inv-transactions/checkExistsByName", mapOf("name" to name))
    }

    // Transaction Details
    override suspend fun getTransactionDetails(transactionId: Long): ApiResponse<List<InvTransactionDetailsResponse>> {
        val response = get<List<InvTransactionDetailsResponse>>("inv-transaction-details/getAll")
        return response.copy(
            data = response.data?.filter { it.transactionId?.transactionId == transactionId.toString() }
        )
    }

    override suspend fun addTransactionDetail(request: InvTransactionDetailsRequest): ApiResponse<InvTransactionDetailsResponse> {
        return post("inv-transaction-details/add", request)
    }

    override suspend fun bulkAddTransactionDetails(requests: List<InvTransactionDetailsRequest>): ApiResponse<List<InvTransactionDetailsResponse>> {
        return post("inv-transaction-details/addAll", requests)
    }

    override suspend fun updateTransactionDetail(id: Long, request: InvTransactionDetailsRequest): ApiResponse<InvTransactionDetailsResponse> {
        return put("inv-transaction-details/$id", request)
    }

    override suspend fun deleteTransactionDetail(id: Long): ApiResponse<Boolean> {
        return delete("inv-transaction-details/$id")
    }

    override suspend fun getTransactionSettings(
        transactionId: String
    ): ApiResponse<List<InvTransactionSettingsResponse>> {
        return get("inv-transaction-settings/getByTransactionId/$transactionId")
    }

    // Physical Stock
    override suspend fun getPhysicalStocks(
        page: Int,
        size: Int,
        branchId: Long?,
        fromDate: String?,
        toDate: String?,
        status: String?
    ): ApiResponse<PaginatedResponse<InvPhysicalStockResponse>> {
        return getUnpaged("inv-physical-stock/getAll")
    }

    override suspend fun getPhysicalStock(id: Long): ApiResponse<InvPhysicalStockResponse> {
        return get("inv-physical-stock/getById/$id")
    }

    override suspend fun createPhysicalStock(request: InvPhysicalStockRequest): ApiResponse<InvPhysicalStockResponse> {
        return post("inv-physical-stock/add", request)
    }

    override suspend fun updatePhysicalStock(id: Long, request: InvPhysicalStockRequest): ApiResponse<InvPhysicalStockResponse> {
        return put("inv-physical-stock/update/$id", request)
    }

    override suspend fun deletePhysicalStock(id: Long): ApiResponse<Boolean> {
        return delete("inv-physical-stock/delete/$id")
    }

    override suspend fun checkPhysicalStockByBill(bill: String): ApiResponse<Boolean> {
        return get("inv-physical-stock/checkExistsByBill/$bill")
    }

    // Physical Stock Products
    override suspend fun getPhysicalStockProducts(physicalStockId: Long): ApiResponse<List<InvPhysicalStockProductResponse>> {
        return unsupportedEndpoint("physical-stock products by stock ID")
    }

    override suspend fun addPhysicalStockProduct(request: InvPhysicalStockProductRequest): ApiResponse<InvPhysicalStockProductResponse> {
        return post("inv-physical-stock-product/add", request)
    }

    override suspend fun bulkAddPhysicalStockProducts(requests: List<InvPhysicalStockProductRequest>): ApiResponse<List<InvPhysicalStockProductResponse>> {
        return unsupportedEndpoint("bulk physical-stock product creation")
    }

    override suspend fun bulkUpdatePhysicalStockProducts(requests: List<InvPhysicalStockProductRequest>): ApiResponse<List<InvPhysicalStockProductResponse>> {
        return put("inv-physical-stock-product/bulkUpdateInvPhysicalStockProducts", requests)
    }

    override suspend fun deletePhysicalStockProduct(id: Long): ApiResponse<Boolean> {
        return delete("inv-physical-stock-product/delete/$id")
    }

    override suspend fun checkPhysicalStockProductByBillNo(billNo: String): ApiResponse<Boolean> {
        return get("inv-physical-stock-product/checkExistsByBillNo/$billNo")
    }

    // Products
    override suspend fun getProducts(
        page: Int,
        size: Int,
        categoryId: Long?,
        groupId: Long?,
        search: String?,
        isActive: Boolean?
    ): ApiResponse<PaginatedResponse<InvProductMasterResponse>> {
        return getUnpaged("products/product-master/getAllInvProductMasters")
    }

    override suspend fun getProduct(id: Long): ApiResponse<InvProductMasterResponse> {
        return get("products/product-master/getInvProductMasterById", mapOf("id" to id.toString()))
    }

    override suspend fun createProduct(request: InvProductMasterRequest): ApiResponse<InvProductMasterResponse> {
        return post("products/product-master/createInvProductMaster", request)
    }

    override suspend fun updateProduct(id: Long, request: InvProductMasterRequest): ApiResponse<InvProductMasterResponse> {
        return put("products/product-master/updateInvProductMaster", request, mapOf("id" to id.toString()))
    }

    override suspend fun deleteProduct(id: Long): ApiResponse<Boolean> {
        return delete("products/product-master/deleteInvProductMaster", mapOf("id" to id.toString()))
    }

    override suspend fun checkProductExists(id: Long): ApiResponse<Boolean> {
        return get("itemMaster/checkItemExistsOrNot/$id")
    }

    override suspend fun bulkUpdateProducts(requests: List<InvProductMasterRequest>): ApiResponse<List<InvProductMasterResponse>> {
        return post("products/product-master/bulkUpdateInvProductMasters", requests)
    }

    // Product Details
    override suspend fun getProductDetails(productId: Long): ApiResponse<List<InvProductDetailsResponse>> {
        val response = get<InvProductDetailsResponse>(
            "products/product-details/getInvProductDetailsByProductMasterId",
            mapOf("productMasterId" to productId.toString())
        )
        return ApiResponse(
            success = response.success,
            message = response.message,
            data = response.data?.let(::listOf),
            errors = response.errors
        )
    }

    override suspend fun createProductDetail(request: InvProductDetailsRequest): ApiResponse<InvProductDetailsResponse> {
        return post("products/product-details/createInvProductDetails", request)
    }

    override suspend fun bulkUpdateProductDetails(requests: List<InvProductDetailsRequest>): ApiResponse<List<InvProductDetailsResponse>> {
        return post("products/product-details/bulkUpdateInvProductDetails", requests)
    }

    // Godowns
    override suspend fun getGodowns(branchId: Long?): ApiResponse<List<TblGodown>> {
        return get("godowns/getAll")
    }

    override suspend fun getGodown(id: String): ApiResponse<TblGodown> {
        return get("godowns/getById/$id")
    }

    override suspend fun createGodown(request: TblGodown): ApiResponse<TblGodown> {
        return post("godowns/add", request)
    }

    override suspend fun updateGodown(id: String, request: TblGodown): ApiResponse<TblGodown> {
        return put("godowns/update/$id", request)
    }

    override suspend fun deleteGodown(id: String): ApiResponse<Boolean> {
        return delete("godowns/delete/$id")
    }

    override suspend fun checkGodownExists(name: String): ApiResponse<Boolean> {
        return get("godowns/checkExistsByName", mapOf("goDownName" to name))
    }

    // Ledger
    override suspend fun getLedgerEntries(
        page: Int,
        size: Int,
        ledgerId: Long?,
        fromDate: String?,
        toDate: String?
    ): ApiResponse<PaginatedResponse<TblLedgerDetailsIdResponse>> {
        if (fromDate == null || toDate == null) {
            return unsupportedEndpoint("ledger entries without a date range")
        }
        val params = mutableMapOf<String, String>()
        fromDate?.let { params["fromDate"] = it }
        toDate?.let { params["toDate"] = it }
        val path = ledgerId?.let { "ledger/transaction/findById/$it" }
            ?: "ledger/transaction/getLedgerDetailsId"
        return getUnpaged(path, params)
    }

    override suspend fun addLedgerEntry(request: TblLedgerDetailIdRequest): ApiResponse<TblLedgerDetailsIdResponse> {
        return post("ledger/transaction/addLedgerDetailsId", request)
    }

    override suspend fun checkLedgerExists(name: String): ApiResponse<Boolean> {
        return get("master/ledger/checkExistsOrNot", mapOf("ledgerName" to name))
    }

    override suspend fun getMasterLedgers(): ApiResponse<List<TblLedgerDetails>> =
        get("master/ledger/getLedgersByIsActive")

    override suspend fun createMasterLedger(request: TblLedgerRequest): ApiResponse<TblLedgerDetails> =
        post("master/ledger/addLedger", request)

    override suspend fun updateMasterLedger(id: String, request: TblLedgerRequest): ApiResponse<Boolean> =
        putSucceeded("master/ledger/updateLedger/$id", request)

    override suspend fun deleteMasterLedger(id: String): ApiResponse<Boolean> =
        deleteSucceeded("master/ledger/deleteLedger/$id")

    override suspend fun getNextMasterLedgerCode(): ApiResponse<Map<String, String>> =
        get("master/ledger/getNextLedgerCode")

    override suspend fun getMasterLedgerOrder(): ApiResponse<Map<String, Long>> =
        get("master/ledger/getMaxOrderBy")

    override suspend fun createMasterLedgerBalance(
        request: TblInvLedgerBalance
    ): ApiResponse<TblInvLedgerBalance> =
        post("inv-ledger-balance/createLedgerBalance", request)

    override suspend fun updateMasterLedgerBalance(
        id: String,
        request: TblInvLedgerBalance
    ): ApiResponse<Int> {
        val result: ApiResponse<Int> = put("inv-ledger-balance/updateLedgerBalance/$id", request)
        return if (result.success && result.data == null) result.copy(data = 1) else result
    }

    override suspend fun getMasterBankDetails(ledgerName: String): ApiResponse<TblBankDetails> =
        get("master/bankDetails/getBankDetailsByLedgerId/$ledgerName")

    override suspend fun createMasterBankDetails(
        request: TblBankDetails
    ): ApiResponse<TblBankDetails> =
        post("master/bankDetails/addBankDetails", request)

    override suspend fun updateMasterBankDetails(
        id: String,
        request: TblBankDetails
    ): ApiResponse<Int> {
        val result: ApiResponse<Int> = put("master/bankDetails/updateBankDetails/$id", request)
        return if (result.success && result.data == null) result.copy(data = 1) else result
    }

    override suspend fun getMasterGroups(): ApiResponse<List<TblGroupDetails>> =
        get("master/group/getAllGroups")

    override suspend fun createMasterGroup(request: TblGroupRequest): ApiResponse<TblGroupDetails> =
        post("master/group/addGroup", request)

    override suspend fun updateMasterGroup(id: String, request: TblGroupRequest): ApiResponse<Boolean> =
        putSucceeded("master/group/updateGroup/$id", request)

    override suspend fun deleteMasterGroup(id: String): ApiResponse<Boolean> =
        deleteSucceeded("master/group/deleteGroupById/$id")

    override suspend fun checkMasterGroupExists(name: String): ApiResponse<Boolean> =
        get("master/group/checkExistsOrNot", mapOf("groupName" to name))

    override suspend fun getMasterGroupNatures(): ApiResponse<List<TblGroupNature>> =
        get("master/group/getGroupNatureByIsActive")

    override suspend fun getNextMasterGroupCode(): ApiResponse<Map<String, String>> =
        get("master/group/getNextGroupCode")

    override suspend fun getMasterGroupOrder(): ApiResponse<Map<String, Long>> =
        get("master/group/getMaxOrderBy")

    // Schemes
    override suspend fun getSchemes(page: Int, size: Int): ApiResponse<PaginatedResponse<Scheme>> {
        return getUnpaged("schemes/getByIsActive")
    }

    override suspend fun getScheme(id: Long): ApiResponse<Scheme> {
        return get("schemes/getById/$id")
    }

    override suspend fun createScheme(request: Scheme): ApiResponse<Scheme> {
        return post("schemes/add", request)
    }

    override suspend fun updateScheme(id: Long, request: Scheme): ApiResponse<Scheme> {
        return put("schemes/update/$id", request)
    }

    override suspend fun deleteScheme(id: Long): ApiResponse<Boolean> {
        return delete("schemes/delete/$id")
    }

    override suspend fun checkSchemeExists(name: String): ApiResponse<Boolean> {
        return get("schemes/checkExistByName", mapOf("schemeName" to name))
    }

    // Scheme Details
    override suspend fun getSchemeDetails(schemeId: Long): ApiResponse<List<SchemeDetailsResponse>> {
        return get("scheme-details/getBySchemeId/$schemeId")
    }

    override suspend fun addSchemeDetail(request: SchemeDetailsRequest): ApiResponse<SchemeDetailsResponse> {
        return post("scheme-details/add", request)
    }

    override suspend fun checkSchemeDetailExists(schemeId: Long, itemId: Long): ApiResponse<Boolean> {
        return get("scheme-details/checkExistBySchemeIdAndItemId", mapOf("schemeId" to schemeId.toString(), "itemId" to itemId.toString()))
    }

    // Customers
    override suspend fun getCustomers(
        page: Int,
        size: Int,
        areaId: Long?,
        groupId: Long?,
        search: String?
    ): ApiResponse<PaginatedResponse<CustomerResponse>> {
        return getUnpaged("customer/getCustomerByIsActive")
    }

    override suspend fun getCustomer(id: Long): ApiResponse<CustomerResponse> {
        return get("customer/getCustomer/$id")
    }

    override suspend fun createCustomer(request: CustomerRequest): ApiResponse<CustomerResponse> {
        return post("customer/addCustomer", request)
    }

    override suspend fun updateCustomer(id: Long, request: CustomerRequest): ApiResponse<CustomerResponse> {
        return put("customer/updateCustomer/$id", request)
    }

    override suspend fun deleteCustomer(id: Long): ApiResponse<Boolean> {
        return delete("customer/deleteCustomerById/$id")
    }

    override suspend fun checkCustomerExists(contactNo: String): ApiResponse<Boolean> {
        return get("customer/checkExistsOrNot/$contactNo")
    }

    override suspend fun checkCustomerGroupExists(groupName: String): ApiResponse<Boolean> {
        return get("customer-groups/checkExistsOrNot", mapOf("group_name" to groupName))
    }

    // Day Close
    override suspend fun getDayCloses(
        page: Int,
        size: Int,
        staffId: Long?,
        branchId: Long?,
        fromDate: String?,
        toDate: String?
    ): ApiResponse<PaginatedResponse<DayCloseResponse>> {
        return unsupportedEndpoint("day-close history")
    }

    override suspend fun createDayClose(staffId: Long): ApiResponse<DayCloseResponse> {
        return post("dayClose/create", Unit, mapOf("staff_id" to staffId.toString()))
    }

    override suspend fun getDayClose(id: Long): ApiResponse<DayCloseResponse> {
        return unsupportedEndpoint("day-close lookup")
    }

    // Sales
    override suspend fun getSalesMasters(): ApiResponse<List<SalesMasterResponse>> {
        return get("sales-masters/getAll")
    }

    override suspend fun getSalesMastersByLedgerId(ledgerId: String): ApiResponse<List<SalesMasterResponse>> {
        return get("sales-masters/findByLedgerId/$ledgerId")
    }

    override suspend fun createSalesMaster(request: SalesMasterRequest): ApiResponse<SalesMasterResponse> {
        return post("sales-masters/add", request)
    }

    override suspend fun updateSalesMaster(
        id: String,
        request: SalesMasterRequest
    ): ApiResponse<SalesMasterResponse> {
        return put("sales-masters/update", request, mapOf("id" to id))
    }

    override suspend fun getSalesDetails(): ApiResponse<List<SalesDetailsResponse>> {
        return get("sales-details/getAll")
    }

    override suspend fun getSalesDetailsByMasterId(masterId: String): ApiResponse<List<SalesDetailsResponse>> {
        return get("sales-details/getOrderDetailsBySalesMasterId", mapOf("salesMasterId" to masterId))
    }

    override suspend fun createSalesDetails(request: SalesDetailsRequest): ApiResponse<SalesDetailsResponse> {
        return post("sales-details/add", request)
    }

    override suspend fun updateSalesDetails(
        id: Long,
        request: SalesDetailsRequest
    ): ApiResponse<SalesDetailsResponse> {
        return put("sales-details/update/$id", request)
    }

    override suspend fun deleteSalesDetails(id: Long): ApiResponse<Boolean> {
        return delete("sales-details/delete/$id")
    }

    override suspend fun getSalesBatches(itemId: String): ApiResponse<List<TblBatchResponse>> =
        get("batches/getBatchByItemId/$itemId")

    override suspend fun updateSalesItemStock(itemId: String, quantity: Double): ApiResponse<Int> =
        put("itemMaster/updateStockMinus/$itemId/$quantity", Unit)

    override suspend fun updateSalesBatchStock(
        batchNumber: String,
        stockQuantity: Double,
    ): ApiResponse<Int> =
        get(
            "batches/updateStockQtyByBatchNumber",
            mapOf(
                "batchNumber" to batchNumber,
                "stockQty" to stockQuantity.toString(),
            ),
        )

    override suspend fun createSalesItemMovements(
        requests: List<TblItemDetailsRequest>,
    ): ApiResponse<List<TblItemDetailsResponse>> =
        post("itemDetails/createBulkItemDetails", requests)

    override suspend fun savePurchaseWithDetails(
        request: PurchaseWithDetailsRequest,
    ): ApiResponse<PurchaseMasterResponse> =
        post("purchases/saveWithDetails", request)

    // Settings
    override suspend fun getGeneralSettings(): ApiResponse<List<GeneralSettings>> {
        val response = client.get {
            url {
                takeFrom(baseUrl)
                appendPathSegments("settings/generalSetting/getAllGeneralSetting".split('/'))
            }
            addAppHeaders()
        }.bodyAsText()
        return ApiResponse(
            success = true,
            message = null,
            data = wireJson.decodeFromString<List<GeneralSettings>>(response)
        )
    }

    override suspend fun updateGeneralSettings(request: GeneralSettings): ApiResponse<GeneralSettings> {
        return put("settings/generalSetting/updateSetting/${request.id}", request)
    }

    override suspend fun getInventorySettings(): ApiResponse<List<InventorySettings>> {
        val response = client.get {
            url {
                takeFrom(baseUrl)
                appendPathSegments("settings/inventorySetting/getAllInventorySetting".split('/'))
            }
            addAppHeaders()
        }.bodyAsText()
        return ApiResponse(
            success = true,
            message = null,
            data = wireJson.decodeFromString<List<InventorySettings>>(response)
        )
    }

    override suspend fun updateInventorySettings(request: InventorySettings): ApiResponse<InventorySettings> {
        return put("settings/inventorySetting/updateInventorySetting/${request.id}", request)
    }

    // Tax
    override suspend fun getTaxes(page: Int, size: Int): ApiResponse<PaginatedResponse<TaxResponse>> {
        return getUnpaged("settings/tax/getTaxByIsActive")
    }

    override suspend fun createTax(request: TaxRequest): ApiResponse<TaxResponse> {
        return post("settings/tax/addTax", request)
    }

    override suspend fun updateTax(id: Long, request: TaxRequest): ApiResponse<TaxResponse> {
        return put("settings/tax/updateTax/$id", request)
    }

    override suspend fun deleteTax(id: Long): ApiResponse<Boolean> {
        return delete("settings/tax/deleteTaxById/$id")
    }

    override suspend fun checkTaxExists(name: String): ApiResponse<Boolean> {
        return get("settings/tax/checkExistsOrNot", mapOf("tax_name" to name))
    }

    // Unit
    override suspend fun getUnits(page: Int, size: Int): ApiResponse<PaginatedResponse<UnitResponse>> {
        return getUnpaged("settings/unit/getUnitsByIsActive")
    }

    override suspend fun createUnit(request: UnitRequest): ApiResponse<UnitResponse> {
        return post("settings/unit/addUnit", request)
    }

    override suspend fun updateUnit(id: Long, request: UnitRequest): ApiResponse<UnitResponse> {
        return put("settings/unit/updateUnits/$id", request)
    }

    override suspend fun deleteUnit(id: Long): ApiResponse<Boolean> {
        return delete("settings/unit/deleteUnitById/$id")
    }

    override suspend fun checkUnitExists(name: String): ApiResponse<Boolean> {
        return get("settings/unit/checkExistsOrNot", mapOf("unit_name" to name))
    }

    // Category/Group
    override suspend fun getCategories(page: Int, size: Int): ApiResponse<PaginatedResponse<CategoryResponse>> {
        return getUnpaged("master/group/getAllGroups")
    }

    override suspend fun createCategory(request: CategoryRequest): ApiResponse<CategoryResponse> {
        return post("master/group/addGroup", request)
    }

    override suspend fun updateCategory(id: Long, request: CategoryRequest): ApiResponse<CategoryResponse> {
        return put("master/group/updateGroup/$id", request)
    }

    override suspend fun deleteCategory(id: Long): ApiResponse<Boolean> {
        return delete("master/group/deleteGroupById/$id")
    }

    override suspend fun checkCategoryExists(name: String): ApiResponse<Boolean> {
        return get("master/group/checkExistsOrNot", mapOf("groupName" to name))
    }

    // Area
    override suspend fun getAreas(page: Int, size: Int, groupId: Long?): ApiResponse<PaginatedResponse<AreaResponse>> {
        return getUnpaged("master/invArea/getAllInvArea")
    }

    override suspend fun getAreaGroups(): ApiResponse<List<AreaResponse>> {
        return get("master/invAreaGroup/getAllInvAreaGroup")
    }

    override suspend fun createArea(request: AreaRequest): ApiResponse<AreaResponse> {
        return post("master/invArea/createInvArea", request)
    }

    override suspend fun updateArea(id: Long, request: AreaRequest): ApiResponse<AreaResponse> {
        return put("master/invArea/updateInvArea/$id", request)
    }

    override suspend fun deleteArea(id: Long): ApiResponse<Boolean> {
        return delete("master/invArea/deleteInvArea/$id")
    }

    override suspend fun checkAreaExists(name: String, groupId: Long?): ApiResponse<Boolean> {
        val params = mutableMapOf("areaName" to name)
        groupId?.let { params["areaGroupId"] = it.toString() }
        return get("master/invArea/checkExistingAreaName", params)
    }

    override suspend fun checkAreaGroupExists(name: String): ApiResponse<Boolean> {
        return get("master/invAreaGroup/checkExistingAreaGroupName", mapOf("areaGroupName" to name))
    }

    // Voucher
    override suspend fun getVouchers(page: Int, size: Int): ApiResponse<PaginatedResponse<VoucherResponse>> {
        return getUnpaged("settings/voucher/getVoucherByIsActive")
    }

    override suspend fun createVoucher(request: VoucherRequest): ApiResponse<VoucherResponse> {
        return post("settings/voucher/addVoucher", request)
    }

    override suspend fun updateVoucher(id: Long, request: VoucherRequest): ApiResponse<VoucherResponse> {
        return put("settings/voucher/updateVoucher/$id", request)
    }

    override suspend fun deleteVoucher(id: Long): ApiResponse<Boolean> {
        return delete("settings/voucher/deleteVoucherById/$id")
    }

    override suspend fun checkVoucherExists(name: String, counterId: Long, type: String): ApiResponse<Boolean> {
        return get("settings/voucher/checkExistsOrNot", mapOf(
            "voucher_name" to name,
            "counter_id" to counterId.toString(),
            "voucher_type" to type
        ))
    }

    // Vehicle
    override suspend fun getVehicles(page: Int, size: Int, groupId: Long?): ApiResponse<PaginatedResponse<VehicleResponse>> {
        return getUnpaged("vehicles/getAll")
    }

    override suspend fun getVehicleGroups(): ApiResponse<List<VehicleResponse>> {
        return get("vehicle-groups/getAll")
    }

    override suspend fun createVehicle(request: VehicleRequest): ApiResponse<VehicleResponse> {
        return post("vehicles/add", request)
    }

    override suspend fun updateVehicle(id: Long, request: VehicleRequest): ApiResponse<VehicleResponse> {
        return put("vehicles/update/$id", request)
    }

    override suspend fun deleteVehicle(id: Long): ApiResponse<Boolean> {
        return delete("vehicles/delete/$id")
    }

    override suspend fun checkVehicleExists(name: String, groupId: Long?): ApiResponse<Boolean> {
        val params = mutableMapOf("vehicle_name" to name)
        groupId?.let { params["vehicle_group_id"] = it.toString() }
        return get("vehicles/checkexists", params)
    }

    override suspend fun checkVehicleGroupExists(name: String): ApiResponse<Boolean> {
        return get("vehicle-groups/checkexists", mapOf("group_name" to name))
    }

    // Role
    override suspend fun getRoles(page: Int, size: Int): ApiResponse<PaginatedResponse<RoleResponse>> {
        return getUnpaged("role/getRoleByIsActive")
    }

    override suspend fun createRole(request: RoleRequest): ApiResponse<RoleResponse> {
        return post("role/addRole", request)
    }

    override suspend fun updateRole(id: Long, request: RoleRequest): ApiResponse<RoleResponse> {
        return put("role/updateRole/$id", request)
    }

    override suspend fun deleteRole(id: Long): ApiResponse<Boolean> {
        return delete("role/deleteRoleById/$id")
    }

    override suspend fun checkRoleExists(name: String): ApiResponse<Boolean> {
        return get("role/checkExistsOrNot/$name")
    }

    // Menu
    override suspend fun getMenus(page: Int, size: Int): ApiResponse<PaginatedResponse<MenuResponse>> {
        return getUnpaged("menu/getMenusByIsActive")
    }

    override suspend fun createMenu(request: MenuRequest): ApiResponse<MenuResponse> {
        return post("menu/addMenu", request)
    }

    override suspend fun updateMenu(id: Long, request: MenuRequest): ApiResponse<MenuResponse> {
        return put("menu/updateMenus/$id", request)
    }

    override suspend fun deleteMenu(id: Long): ApiResponse<Boolean> {
        return delete("menu/deleteMenuById/$id")
    }

    override suspend fun checkMenuExists(name: String): ApiResponse<Boolean> {
        return get("menu/checkExistsOrNot", mapOf("menu_name" to name))
    }

    // Menu Items
    override suspend fun getMenuItems(menuId: Long, page: Int, size: Int): ApiResponse<PaginatedResponse<MenuItemResponse>> {
        return getUnpaged("menu/menuItem/getMenuItemsByIsActive")
    }

    override suspend fun getMenuItem(id: String): ApiResponse<MenuItemResponse> {
        return get("menu/menuItem/getMenuItem/$id")
    }

    override suspend fun createMenuItem(request: MenuItemRequest): ApiResponse<MenuItemResponse> {
        return post("menu/menuItem/addMenuItem", request)
    }

    override suspend fun updateMenuItem(id: Long, request: MenuItemRequest): ApiResponse<MenuItemResponse> {
        return put("menu/menuItem/updateMenuItems/$id", request)
    }

    override suspend fun deleteMenuItem(id: Long): ApiResponse<Boolean> {
        return delete("menu/menuItem/deleteMenuItemById/$id")
    }

    override suspend fun checkMenuItemExists(name: String): ApiResponse<Boolean> {
        return get("menu/menuItem/checkExistsOrNot", mapOf("menu_item_name" to name))
    }

    override suspend fun checkCategoryExists(groupId: Long, name: String): ApiResponse<Boolean> {
        return get("menu/itemCategory/checkExistsOrNot", mapOf(
            "item_cat_group_id" to groupId.toString(),
            "item_cat_name" to name
        ))
    }

    override suspend fun checkCategoryGroupExists(name: String): ApiResponse<Boolean> {
        return get("menu/itemCategoryGroup/checkExistsOrNot", mapOf("item_cat_name" to name))
    }

    // Android-compatible menu master endpoints
    override suspend fun getMasterMenus(): ApiResponse<List<Menu>> =
        get("menu/getMenusByIsActive")

    override suspend fun createMasterMenu(request: Menu): ApiResponse<Menu> =
        post("menu/addMenu", request)

    override suspend fun updateMasterMenu(id: String, request: Menu): ApiResponse<Boolean> =
        putSucceeded("menu/updateMenus/$id", request)

    override suspend fun deleteMasterMenu(id: String): ApiResponse<Boolean> =
        deleteSucceeded("menu/deleteMenuById/$id")

    override suspend fun checkMasterMenuExists(name: String): ApiResponse<Boolean> =
        get("menu/checkExistsOrNot", mapOf("menu_name" to name))

    override suspend fun getNextMasterMenuCode(): ApiResponse<Map<String, String>> =
        get("menu/getNextMenuCode")

    override suspend fun getMasterMenuOrder(): ApiResponse<Map<String, Long>> =
        get("menu/getMaxOrderBy")

    override suspend fun getMasterMenuItems(): ApiResponse<List<TblMenuItemResponse>> =
        get("menu/menuItem/getMenuItemsByIsActive")

    override suspend fun createMasterMenuItem(request: TblMenuItemRequest): ApiResponse<TblMenuItemResponse> =
        post("menu/menuItem/addMenuItem", request)

    override suspend fun updateMasterMenuItem(id: String, request: TblMenuItemRequest): ApiResponse<Boolean> =
        putSucceeded("menu/menuItem/updateMenuItems/$id", request)

    override suspend fun deleteMasterMenuItem(id: String): ApiResponse<Boolean> =
        deleteSucceeded("menu/menuItem/deleteMenuItemById/$id")

    override suspend fun deleteMasterMenuItemForBatch(id: String): ApiResponse<Boolean> =
        deleteSucceeded("menu/menuItem/delete/$id")

    override suspend fun checkMasterMenuItemExists(name: String): ApiResponse<Boolean> =
        get("menu/menuItem/checkExistsOrNot", mapOf("menu_item_name" to name))

    override suspend fun getNextMasterMenuItemCode(): ApiResponse<Map<String, String>> =
        get("menu/menuItem/getNextMenuItemCode")

    override suspend fun getMasterMenuItemOrder(): ApiResponse<Map<String, Long>> =
        get("menu/menuItem/getMaxOrderBy")

    override suspend fun importMasterMenuItems(fileName: String, bytes: ByteArray): ApiResponse<String> {
        val safeFileName = fileName.replace(Regex("[\\r\\n\"]"), "_")
        val httpResponse = client.post {
            url { takeFrom(baseUrl); appendPathSegments("menu/menuItem/import".split('/')) }
            addAppHeaders()
            setBody(
                MultiPartFormDataContent(
                    formData {
                        append(
                            "file",
                            bytes,
                            Headers.build {
                                append(HttpHeaders.ContentDisposition, "filename=\"$safeFileName\"")
                                append(HttpHeaders.ContentType, "application/octet-stream")
                            },
                        )
                    },
                ),
            )
        }
        val body = httpResponse.bodyAsText()
        if (!httpResponse.status.isSuccess()) {
            return ApiResponse(success = false, message = body.ifBlank { httpResponse.status.description })
        }
        return try {
            decodeApiResponse(body)
        } catch (_: kotlinx.serialization.SerializationException) {
            ApiResponse(success = true, message = body, data = body)
        }
    }

    override suspend fun getMasterMenuCategories(): ApiResponse<List<MenuCategoryResponse>> =
        get("menu/itemCategory/getItemCategoryByIsActive")

    override suspend fun createMasterMenuCategory(request: MenuCategoryRequest): ApiResponse<MenuCategoryResponse> =
        post("menu/itemCategory/addItemCategory", request)

    override suspend fun updateMasterMenuCategory(id: String, request: MenuCategoryRequest): ApiResponse<Boolean> =
        putSucceeded("menu/itemCategory/updateItemCategory/$id", request)

    override suspend fun deleteMasterMenuCategory(id: String): ApiResponse<Boolean> =
        deleteSucceeded("menu/itemCategory/deleteItemCategoryById/$id")

    override suspend fun checkMasterMenuCategoryExists(groupId: String, name: String): ApiResponse<Boolean> =
        get("menu/itemCategory/checkExistsOrNot", mapOf("item_cat_group_id" to groupId, "item_cat_name" to name))

    override suspend fun getNextMasterMenuCategoryCode(): ApiResponse<Map<String, String>> =
        get("menu/itemCategory/getNextCategoryCode")

    override suspend fun getMasterMenuCategoryOrder(): ApiResponse<Map<String, Long>> =
        get("menu/itemCategory/getMaxOrderBy")

    override suspend fun getItemCategoryGroups(): ApiResponse<List<TblInvItemCategoryGroup>> =
        get("menu/itemCategoryGroup/getItemCategoryByIsActive")

    override suspend fun createItemCategoryGroup(request: TblInvItemCategoryGroup): ApiResponse<TblInvItemCategoryGroup> =
        post("menu/itemCategoryGroup/addItemCategoryGroup", request)

    override suspend fun updateItemCategoryGroup(id: String, request: TblInvItemCategoryGroup): ApiResponse<Boolean> =
        putSucceeded("menu/itemCategoryGroup/updateItemCategory/$id", request)

    override suspend fun deleteItemCategoryGroup(id: String): ApiResponse<Boolean> =
        deleteSucceeded("menu/itemCategoryGroup/deleteItemCategoryById/$id")

    override suspend fun checkItemCategoryGroupExists(name: String): ApiResponse<Boolean> =
        get("menu/itemCategoryGroup/checkExistsOrNot", mapOf("item_cat_name" to name))

    override suspend fun getNextItemCategoryGroupCode(): ApiResponse<Map<String, String>> =
        get("menu/itemCategoryGroup/getNextCategoryGroupCode")

    override suspend fun getItemCategoryGroupOrder(): ApiResponse<Map<String, Long>> =
        get("menu/itemCategoryGroup/getMaxOrderBy")

    override suspend fun getKitchenCategories(): ApiResponse<List<KitchenCategory>> =
        get("settings/kitchenCategory/getKitchenCategoryByIsActive")

    // Counter
    override suspend fun getCounters(branchId: Long?): ApiResponse<List<CounterResponse>> {
        return get("settings/counter/getCounterByIsActive")
    }

    override suspend fun createCounter(request: CounterRequest): ApiResponse<CounterResponse> {
        return post("settings/counter/addCounter", request)
    }

    override suspend fun updateCounter(id: Long, request: CounterRequest): ApiResponse<CounterResponse> {
        return put("settings/counter/updateCounter/$id", request)
    }

    override suspend fun deleteCounter(id: Long): ApiResponse<Boolean> {
        return delete("settings/counter/deleteCounterById/$id")
    }

    override suspend fun checkCounterExists(name: String): ApiResponse<Boolean> {
        return get("settings/counter/checkExistsOrNot", mapOf("counter_name" to name))
    }

    // Dashboard
    override suspend fun getDashboardStats(): ApiResponse<DashboardStats> {
        return get("invDashboard/metrics")
    }

    override suspend fun getSalesReport(fromDate: String, toDate: String, branchId: Long?): ApiResponse<List<SalesDetailsReportResponse>> {
        return get(
            "inventory-report/getSalesDetailsByDateRange",
            mapOf("fromDate" to fromDate, "toDate" to toDate)
        )
    }

    override suspend fun getWeeklySales(): ApiResponse<List<WeeklySalesData>> {
        return get("invDashboard/getWeeklySales")
    }

    override suspend fun getPayModeAmountApp(): ApiResponse<List<PaymentModeData>> {
        return get("invDashboard/getPayModeAmountApp")
    }

    override suspend fun getStockReport(branchId: Long?, godownId: Long?): ApiResponse<List<StockReportItem>> {
        return unsupportedEndpoint("stock report")
    }

    override suspend fun getOutstandingReport(): ApiResponse<List<OutstandingReportItem>> {
        return unsupportedEndpoint("outstanding report")
    }

    // Notifications
    override suspend fun getNotifications(page: Int, size: Int): ApiResponse<PaginatedResponse<NotificationResponse>> {
        return ApiResponse(
            success = false,
            message = "The API does not provide a notifications endpoint"
        )
    }

    override suspend fun markNotificationRead(id: Long): ApiResponse<Boolean> {
        return ApiResponse(
            success = false,
            message = "The API does not provide a notifications endpoint"
        )
    }

    override suspend fun markAllNotificationsRead(): ApiResponse<Boolean> {
        return ApiResponse(
            success = false,
            message = "The API does not provide a notifications endpoint"
        )
    }

    // Backup/Sync
    override suspend fun triggerBackup(): ApiResponse<BackupResponse> {
        val response = get<JsonObject>("customer/backup")
        val payload = response.data
            ?: return ApiResponse(
                success = false,
                message = response.message ?: "The backup API returned no response body",
                errors = response.errors
            )
        val tenantId = payload["tenantId"]?.jsonPrimitive?.contentOrNull
            ?: return ApiResponse(success = false, message = "The backup response omitted tenantId")
        val status = payload["status"]?.jsonPrimitive?.contentOrNull
            ?: return ApiResponse(success = false, message = "The backup response omitted status")

        return ApiResponse(
            success = status.equals("SUCCESS", ignoreCase = true),
            message = status,
            data = BackupResponse(
                backupId = tenantId,
                status = status,
                fileName = payload["backupFile"]?.jsonPrimitive?.contentOrNull,
                fileSize = null,
                downloadUrl = payload["downloadUrl"]?.jsonPrimitive?.contentOrNull
            )
        )
    }

    override suspend fun getBackupStatus(): ApiResponse<BackupStatusResponse> {
        return unsupportedEndpoint("backup status")
    }

    override suspend fun getLastSyncTimestamp(): ApiResponse<Long> {
        return unsupportedEndpoint("sync timestamp")
    }
}
