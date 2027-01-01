package com.resb.agencyonline.data.repository

import com.resb.agencyonline.data.api.ApiService
import com.resb.agencyonline.data.models.*

class ApiRepositoryImpl(
    private val apiService: ApiService,
) : ApiRepository {

    // Helper to wrap API calls with error handling
    private suspend fun <T> safeCall(block: suspend () -> ApiResponse<T>): Result<T> {
        return try {
            val response = block()
            if (response.success) {
                response.data?.let { apiSuccess(it) }
                    ?: apiFailure(Exception("No data in response"), response.message ?: "Empty response")
            } else {
                apiFailure(
                    Exception(response.message ?: "API Error"),
                    response.message ?: "API Error"
                )
            }
        } catch (e: Exception) {
            apiFailure(e, e.message ?: "Network error")
        }
    }

    // Auth
    override suspend fun login(request: LoginRequest): Result<LoginResponse> = safeCall { apiService.login(request) }
    override suspend fun changePassword(staffId: Long, request: ChangePasswordRequest): Result<Boolean> = safeCall { apiService.changePassword(staffId, request) }
    override suspend fun logout(): Result<Unit> = safeCall { apiService.logout() }
    override suspend fun refreshToken(): Result<LoginResponse> = safeCall { apiService.refreshToken() }

    // User/Staff
    override suspend fun getCurrentUser(): Result<TblStaff> = safeCall { apiService.getCurrentUser() }
    override suspend fun updateProfile(request: StaffRequest): Result<TblStaff> = safeCall { apiService.updateProfile(request) }
    override suspend fun getStaffList(page: Int, size: Int, search: String?): Result<PaginatedResponse<TblStaff>> = safeCall { apiService.getStaffList(page, size, search) }
    override suspend fun createStaff(request: StaffRequest): Result<TblStaff> = safeCall { apiService.createStaff(request) }
    override suspend fun updateStaff(id: String, request: StaffRequest): Result<TblStaff> = safeCall { apiService.updateStaff(id, request) }
    override suspend fun deleteStaff(id: String): Result<Boolean> = safeCall { apiService.deleteStaff(id) }
    override suspend fun checkStaffExists(staffName: String): Result<Boolean> = safeCall { apiService.checkStaffExists(staffName) }

    // Company/Branch
    override suspend fun getBranches(): Result<List<BranchResponse>> = safeCall { apiService.getBranches() }
    override suspend fun getBranch(id: Long): Result<BranchResponse> = safeCall { apiService.getBranch(id) }
    override suspend fun createBranch(request: BranchRequest): Result<BranchResponse> = safeCall { apiService.createBranch(request) }
    override suspend fun updateBranch(id: Long, request: BranchRequest): Result<BranchResponse> = safeCall { apiService.updateBranch(id, request) }
    override suspend fun deleteBranch(id: Long): Result<Boolean> = safeCall { apiService.deleteBranch(id) }
    override suspend fun getCompanyProfile(): Result<RestaurantProfile> = safeCall { apiService.getCompanyProfile() }
    override suspend fun updateCompanyProfile(request: RestaurantProfile): Result<RestaurantProfile> = safeCall { apiService.updateCompanyProfile(request) }
    override suspend fun checkCompanyCode(code: String): Result<Boolean> = safeCall { apiService.checkCompanyCode(code) }
    override suspend fun checkCompanyEmail(email: String): Result<TblCompanyMaster?> = safeCall { apiService.checkCompanyEmail(email) }

    // Inventory - Transactions
    override suspend fun getTransactions(
        page: Int,
        size: Int,
        type: String?,
        branchId: Long?,
        fromDate: String?,
        toDate: String?,
        status: String?
    ): Result<PaginatedResponse<InvTransactionResponse>> = safeCall {
        apiService.getTransactions(page, size, type, branchId, fromDate, toDate, status)
    }

    override suspend fun getTransaction(id: Long): Result<InvTransactionResponse> = safeCall { apiService.getTransaction(id) }
    override suspend fun createTransaction(request: InvTransactionRequest): Result<InvTransactionResponse> = safeCall { apiService.createTransaction(request) }
    override suspend fun updateTransaction(id: Long, request: InvTransactionRequest): Result<InvTransactionResponse> = safeCall { apiService.updateTransaction(id, request) }
    override suspend fun deleteTransaction(id: Long): Result<Boolean> = safeCall { apiService.deleteTransaction(id) }
    override suspend fun checkTransactionExists(name: String): Result<Boolean> = safeCall { apiService.checkTransactionExists(name) }

    // Transaction Details
    override suspend fun getTransactionDetails(transactionId: Long): Result<List<InvTransactionDetailsResponse>> = safeCall { apiService.getTransactionDetails(transactionId) }
    override suspend fun addTransactionDetail(request: InvTransactionDetailsRequest): Result<InvTransactionDetailsResponse> = safeCall { apiService.addTransactionDetail(request) }
    override suspend fun bulkAddTransactionDetails(requests: List<InvTransactionDetailsRequest>): Result<List<InvTransactionDetailsResponse>> = safeCall { apiService.bulkAddTransactionDetails(requests) }
    override suspend fun updateTransactionDetail(id: Long, request: InvTransactionDetailsRequest): Result<InvTransactionDetailsResponse> = safeCall { apiService.updateTransactionDetail(id, request) }
    override suspend fun deleteTransactionDetail(id: Long): Result<Boolean> = safeCall { apiService.deleteTransactionDetail(id) }
    override suspend fun getTransactionSettings(transactionId: String): Result<List<InvTransactionSettingsResponse>> = safeCall { apiService.getTransactionSettings(transactionId) }

    // Physical Stock
    override suspend fun getPhysicalStocks(
        page: Int,
        size: Int,
        branchId: Long?,
        fromDate: String?,
        toDate: String?,
        status: String?
    ): Result<PaginatedResponse<InvPhysicalStockResponse>> = safeCall {
        apiService.getPhysicalStocks(page, size, branchId, fromDate, toDate, status)
    }

    override suspend fun getPhysicalStock(id: Long): Result<InvPhysicalStockResponse> = safeCall { apiService.getPhysicalStock(id) }
    override suspend fun createPhysicalStock(request: InvPhysicalStockRequest): Result<InvPhysicalStockResponse> = safeCall { apiService.createPhysicalStock(request) }
    override suspend fun updatePhysicalStock(id: Long, request: InvPhysicalStockRequest): Result<InvPhysicalStockResponse> = safeCall { apiService.updatePhysicalStock(id, request) }
    override suspend fun deletePhysicalStock(id: Long): Result<Boolean> = safeCall { apiService.deletePhysicalStock(id) }
    override suspend fun checkPhysicalStockByBill(bill: String): Result<Boolean> = safeCall { apiService.checkPhysicalStockByBill(bill) }

    // Physical Stock Products
    override suspend fun getPhysicalStockProducts(physicalStockId: Long): Result<List<InvPhysicalStockProductResponse>> = safeCall { apiService.getPhysicalStockProducts(physicalStockId) }
    override suspend fun addPhysicalStockProduct(request: InvPhysicalStockProductRequest): Result<InvPhysicalStockProductResponse> = safeCall { apiService.addPhysicalStockProduct(request) }
    override suspend fun bulkAddPhysicalStockProducts(requests: List<InvPhysicalStockProductRequest>): Result<List<InvPhysicalStockProductResponse>> = safeCall { apiService.bulkAddPhysicalStockProducts(requests) }
    override suspend fun bulkUpdatePhysicalStockProducts(requests: List<InvPhysicalStockProductRequest>): Result<List<InvPhysicalStockProductResponse>> = safeCall { apiService.bulkUpdatePhysicalStockProducts(requests) }
    override suspend fun deletePhysicalStockProduct(id: Long): Result<Boolean> = safeCall { apiService.deletePhysicalStockProduct(id) }
    override suspend fun checkPhysicalStockProductByBillNo(billNo: String): Result<Boolean> = safeCall { apiService.checkPhysicalStockProductByBillNo(billNo) }

    // Products
    override suspend fun getProducts(
        page: Int,
        size: Int,
        categoryId: Long?,
        groupId: Long?,
        search: String?,
        isActive: Boolean?
    ): Result<PaginatedResponse<InvProductMasterResponse>> = safeCall {
        apiService.getProducts(page, size, categoryId, groupId, search, isActive)
    }

    override suspend fun getProduct(id: Long): Result<InvProductMasterResponse> = safeCall { apiService.getProduct(id) }
    override suspend fun createProduct(request: InvProductMasterRequest): Result<InvProductMasterResponse> = safeCall { apiService.createProduct(request) }
    override suspend fun updateProduct(id: Long, request: InvProductMasterRequest): Result<InvProductMasterResponse> = safeCall { apiService.updateProduct(id, request) }
    override suspend fun deleteProduct(id: Long): Result<Boolean> = safeCall { apiService.deleteProduct(id) }
    override suspend fun checkProductExists(id: Long): Result<Boolean> = safeCall { apiService.checkProductExists(id) }
    override suspend fun bulkUpdateProducts(requests: List<InvProductMasterRequest>): Result<List<InvProductMasterResponse>> = safeCall { apiService.bulkUpdateProducts(requests) }

    // Product Details
    override suspend fun getProductDetails(productId: Long): Result<List<InvProductDetailsResponse>> = safeCall { apiService.getProductDetails(productId) }
    override suspend fun createProductDetail(request: InvProductDetailsRequest): Result<InvProductDetailsResponse> = safeCall { apiService.createProductDetail(request) }
    override suspend fun bulkUpdateProductDetails(requests: List<InvProductDetailsRequest>): Result<List<InvProductDetailsResponse>> = safeCall { apiService.bulkUpdateProductDetails(requests) }

    // Godowns
    override suspend fun getGodowns(branchId: Long?): Result<List<TblGodown>> = safeCall { apiService.getGodowns(branchId) }
    override suspend fun getGodown(id: String): Result<TblGodown> = safeCall { apiService.getGodown(id) }
    override suspend fun createGodown(request: TblGodown): Result<TblGodown> = safeCall { apiService.createGodown(request) }
    override suspend fun updateGodown(id: String, request: TblGodown): Result<TblGodown> = safeCall { apiService.updateGodown(id, request) }
    override suspend fun deleteGodown(id: String): Result<Boolean> = safeCall { apiService.deleteGodown(id) }
    override suspend fun checkGodownExists(name: String): Result<Boolean> = safeCall { apiService.checkGodownExists(name) }

    // Ledger
    override suspend fun getLedgerEntries(
        page: Int,
        size: Int,
        ledgerId: Long?,
        fromDate: String?,
        toDate: String?
    ): Result<PaginatedResponse<TblLedgerDetailsIdResponse>> = safeCall {
        apiService.getLedgerEntries(page, size, ledgerId, fromDate, toDate)
    }

    override suspend fun addLedgerEntry(request: TblLedgerDetailIdRequest): Result<TblLedgerDetailsIdResponse> = safeCall { apiService.addLedgerEntry(request) }
    override suspend fun checkLedgerExists(name: String): Result<Boolean> = safeCall { apiService.checkLedgerExists(name) }
    override suspend fun getMasterLedgers(): Result<List<TblLedgerDetails>> = safeCall { apiService.getMasterLedgers() }
    override suspend fun createMasterLedger(request: TblLedgerRequest): Result<TblLedgerDetails> = safeCall { apiService.createMasterLedger(request) }
    override suspend fun updateMasterLedger(id: String, request: TblLedgerRequest): Result<Boolean> = safeCall { apiService.updateMasterLedger(id, request) }
    override suspend fun deleteMasterLedger(id: String): Result<Boolean> = safeCall { apiService.deleteMasterLedger(id) }
    override suspend fun getNextMasterLedgerCode(): Result<Map<String, String>> = safeCall { apiService.getNextMasterLedgerCode() }
    override suspend fun getMasterLedgerOrder(): Result<Map<String, Long>> = safeCall { apiService.getMasterLedgerOrder() }
    override suspend fun createMasterLedgerBalance(request: TblInvLedgerBalance): Result<TblInvLedgerBalance> = safeCall { apiService.createMasterLedgerBalance(request) }
    override suspend fun updateMasterLedgerBalance(id: String, request: TblInvLedgerBalance): Result<Int> = safeCall { apiService.updateMasterLedgerBalance(id, request) }
    override suspend fun getMasterBankDetails(ledgerName: String): Result<TblBankDetails> = safeCall { apiService.getMasterBankDetails(ledgerName) }
    override suspend fun createMasterBankDetails(request: TblBankDetails): Result<TblBankDetails> = safeCall { apiService.createMasterBankDetails(request) }
    override suspend fun updateMasterBankDetails(id: String, request: TblBankDetails): Result<Int> = safeCall { apiService.updateMasterBankDetails(id, request) }
    override suspend fun getMasterGroups(): Result<List<TblGroupDetails>> = safeCall { apiService.getMasterGroups() }
    override suspend fun createMasterGroup(request: TblGroupRequest): Result<TblGroupDetails> = safeCall { apiService.createMasterGroup(request) }
    override suspend fun updateMasterGroup(id: String, request: TblGroupRequest): Result<Boolean> = safeCall { apiService.updateMasterGroup(id, request) }
    override suspend fun deleteMasterGroup(id: String): Result<Boolean> = safeCall { apiService.deleteMasterGroup(id) }
    override suspend fun checkMasterGroupExists(name: String): Result<Boolean> = safeCall { apiService.checkMasterGroupExists(name) }
    override suspend fun getMasterGroupNatures(): Result<List<TblGroupNature>> = safeCall { apiService.getMasterGroupNatures() }
    override suspend fun getNextMasterGroupCode(): Result<Map<String, String>> = safeCall { apiService.getNextMasterGroupCode() }
    override suspend fun getMasterGroupOrder(): Result<Map<String, Long>> = safeCall { apiService.getMasterGroupOrder() }

    // Schemes
    override suspend fun getSchemes(page: Int, size: Int): Result<PaginatedResponse<Scheme>> = safeCall { apiService.getSchemes(page, size) }
    override suspend fun getScheme(id: Long): Result<Scheme> = safeCall { apiService.getScheme(id) }
    override suspend fun createScheme(request: Scheme): Result<Scheme> = safeCall { apiService.createScheme(request) }
    override suspend fun updateScheme(id: Long, request: Scheme): Result<Scheme> = safeCall { apiService.updateScheme(id, request) }
    override suspend fun deleteScheme(id: Long): Result<Boolean> = safeCall { apiService.deleteScheme(id) }
    override suspend fun checkSchemeExists(name: String): Result<Boolean> = safeCall { apiService.checkSchemeExists(name) }

    // Scheme Details
    override suspend fun getSchemeDetails(schemeId: Long): Result<List<SchemeDetailsResponse>> = safeCall { apiService.getSchemeDetails(schemeId) }
    override suspend fun addSchemeDetail(request: SchemeDetailsRequest): Result<SchemeDetailsResponse> = safeCall { apiService.addSchemeDetail(request) }
    override suspend fun checkSchemeDetailExists(schemeId: Long, itemId: Long): Result<Boolean> = safeCall { apiService.checkSchemeDetailExists(schemeId, itemId) }

    // Customers
    override suspend fun getCustomers(
        page: Int,
        size: Int,
        areaId: Long?,
        groupId: Long?,
        search: String?
    ): Result<PaginatedResponse<CustomerResponse>> = safeCall {
        apiService.getCustomers(page, size, areaId, groupId, search)
    }

    override suspend fun getCustomer(id: Long): Result<CustomerResponse> = safeCall { apiService.getCustomer(id) }
    override suspend fun createCustomer(request: CustomerRequest): Result<CustomerResponse> = safeCall { apiService.createCustomer(request) }
    override suspend fun updateCustomer(id: Long, request: CustomerRequest): Result<CustomerResponse> = safeCall { apiService.updateCustomer(id, request) }
    override suspend fun deleteCustomer(id: Long): Result<Boolean> = safeCall { apiService.deleteCustomer(id) }
    override suspend fun checkCustomerExists(contactNo: String): Result<Boolean> = safeCall { apiService.checkCustomerExists(contactNo) }
    override suspend fun checkCustomerGroupExists(groupName: String): Result<Boolean> = safeCall { apiService.checkCustomerGroupExists(groupName) }

    // Day Close
    override suspend fun getDayCloses(
        page: Int,
        size: Int,
        staffId: Long?,
        branchId: Long?,
        fromDate: String?,
        toDate: String?
    ): Result<PaginatedResponse<DayCloseResponse>> = safeCall {
        apiService.getDayCloses(page, size, staffId, branchId, fromDate, toDate)
    }

    override suspend fun createDayClose(staffId: Long): Result<DayCloseResponse> = safeCall { apiService.createDayClose(staffId) }
    override suspend fun getDayClose(id: Long): Result<DayCloseResponse> = safeCall { apiService.getDayClose(id) }

    // Sales
    override suspend fun getSalesMasters(): Result<List<SalesMasterResponse>> = safeCall { apiService.getSalesMasters() }
    override suspend fun getSalesMastersByLedgerId(ledgerId: String): Result<List<SalesMasterResponse>> =
        safeCall { apiService.getSalesMastersByLedgerId(ledgerId) }
    override suspend fun createSalesMaster(request: SalesMasterRequest): Result<SalesMasterResponse> =
        safeCall { apiService.createSalesMaster(request) }
    override suspend fun updateSalesMaster(id: String, request: SalesMasterRequest): Result<SalesMasterResponse> =
        safeCall { apiService.updateSalesMaster(id, request) }
    override suspend fun getSalesDetails(): Result<List<SalesDetailsResponse>> = safeCall { apiService.getSalesDetails() }
    override suspend fun getSalesDetailsByMasterId(masterId: String): Result<List<SalesDetailsResponse>> =
        safeCall { apiService.getSalesDetailsByMasterId(masterId) }
    override suspend fun createSalesDetails(request: SalesDetailsRequest): Result<SalesDetailsResponse> =
        safeCall { apiService.createSalesDetails(request) }
    override suspend fun updateSalesDetails(id: Long, request: SalesDetailsRequest): Result<SalesDetailsResponse> =
        safeCall { apiService.updateSalesDetails(id, request) }
    override suspend fun deleteSalesDetails(id: Long): Result<Boolean> =
        safeCall { apiService.deleteSalesDetails(id) }
    override suspend fun getSalesBatches(itemId: String): Result<List<TblBatchResponse>> =
        safeCall { apiService.getSalesBatches(itemId) }
    override suspend fun updateSalesItemStock(itemId: String, quantity: Double): Result<Int> =
        safeCall { apiService.updateSalesItemStock(itemId, quantity) }
    override suspend fun updateSalesBatchStock(batchNumber: String, stockQuantity: Double): Result<Int> =
        safeCall { apiService.updateSalesBatchStock(batchNumber, stockQuantity) }
    override suspend fun createSalesItemMovements(
        requests: List<TblItemDetailsRequest>
    ): Result<List<TblItemDetailsResponse>> =
        safeCall { apiService.createSalesItemMovements(requests) }
    override suspend fun savePurchaseWithDetails(request: PurchaseWithDetailsRequest): Result<PurchaseMasterResponse> =
        safeCall { apiService.savePurchaseWithDetails(request) }

    // Settings
    override suspend fun getGeneralSettings(): Result<List<GeneralSettings>> = safeCall { apiService.getGeneralSettings() }
    override suspend fun updateGeneralSettings(request: GeneralSettings): Result<GeneralSettings> = safeCall { apiService.updateGeneralSettings(request) }
    override suspend fun getInventorySettings(): Result<List<InventorySettings>> = safeCall { apiService.getInventorySettings() }
    override suspend fun updateInventorySettings(request: InventorySettings): Result<InventorySettings> = safeCall { apiService.updateInventorySettings(request) }

    // Tax
    override suspend fun getTaxes(page: Int, size: Int): Result<PaginatedResponse<TaxResponse>> = safeCall { apiService.getTaxes(page, size) }
    override suspend fun createTax(request: TaxRequest): Result<TaxResponse> = safeCall { apiService.createTax(request) }
    override suspend fun updateTax(id: Long, request: TaxRequest): Result<TaxResponse> = safeCall { apiService.updateTax(id, request) }
    override suspend fun deleteTax(id: Long): Result<Boolean> = safeCall { apiService.deleteTax(id) }
    override suspend fun checkTaxExists(name: String): Result<Boolean> = safeCall { apiService.checkTaxExists(name) }

    // Unit
    override suspend fun getUnits(page: Int, size: Int): Result<PaginatedResponse<UnitResponse>> = safeCall { apiService.getUnits(page, size) }
    override suspend fun createUnit(request: UnitRequest): Result<UnitResponse> = safeCall { apiService.createUnit(request) }
    override suspend fun updateUnit(id: Long, request: UnitRequest): Result<UnitResponse> = safeCall { apiService.updateUnit(id, request) }
    override suspend fun deleteUnit(id: Long): Result<Boolean> = safeCall { apiService.deleteUnit(id) }
    override suspend fun checkUnitExists(name: String): Result<Boolean> = safeCall { apiService.checkUnitExists(name) }

    // Category/Group
    override suspend fun getCategories(page: Int, size: Int): Result<PaginatedResponse<CategoryResponse>> = safeCall { apiService.getCategories(page, size) }
    override suspend fun createCategory(request: CategoryRequest): Result<CategoryResponse> = safeCall { apiService.createCategory(request) }
    override suspend fun updateCategory(id: Long, request: CategoryRequest): Result<CategoryResponse> = safeCall { apiService.updateCategory(id, request) }
    override suspend fun deleteCategory(id: Long): Result<Boolean> = safeCall { apiService.deleteCategory(id) }
    override suspend fun checkCategoryExists(name: String): Result<Boolean> = safeCall { apiService.checkCategoryExists(name) }

    // Area
    override suspend fun getAreas(page: Int, size: Int, groupId: Long?): Result<PaginatedResponse<AreaResponse>> = safeCall { apiService.getAreas(page, size, groupId) }
    override suspend fun getAreaGroups(): Result<List<AreaResponse>> = safeCall { apiService.getAreaGroups() }
    override suspend fun createArea(request: AreaRequest): Result<AreaResponse> = safeCall { apiService.createArea(request) }
    override suspend fun updateArea(id: Long, request: AreaRequest): Result<AreaResponse> = safeCall { apiService.updateArea(id, request) }
    override suspend fun deleteArea(id: Long): Result<Boolean> = safeCall { apiService.deleteArea(id) }
    override suspend fun checkAreaExists(name: String, groupId: Long?): Result<Boolean> = safeCall { apiService.checkAreaExists(name, groupId) }
    override suspend fun checkAreaGroupExists(name: String): Result<Boolean> = safeCall { apiService.checkAreaGroupExists(name) }

    // Voucher
    override suspend fun getVouchers(page: Int, size: Int): Result<PaginatedResponse<VoucherResponse>> = safeCall { apiService.getVouchers(page, size) }
    override suspend fun createVoucher(request: VoucherRequest): Result<VoucherResponse> = safeCall { apiService.createVoucher(request) }
    override suspend fun updateVoucher(id: Long, request: VoucherRequest): Result<VoucherResponse> = safeCall { apiService.updateVoucher(id, request) }
    override suspend fun deleteVoucher(id: Long): Result<Boolean> = safeCall { apiService.deleteVoucher(id) }
    override suspend fun checkVoucherExists(name: String, counterId: Long, type: String): Result<Boolean> = safeCall { apiService.checkVoucherExists(name, counterId, type) }

    // Vehicle
    override suspend fun getVehicles(page: Int, size: Int, groupId: Long?): Result<PaginatedResponse<VehicleResponse>> = safeCall { apiService.getVehicles(page, size, groupId) }
    override suspend fun getVehicleGroups(): Result<List<VehicleResponse>> = safeCall { apiService.getVehicleGroups() }
    override suspend fun createVehicle(request: VehicleRequest): Result<VehicleResponse> = safeCall { apiService.createVehicle(request) }
    override suspend fun updateVehicle(id: Long, request: VehicleRequest): Result<VehicleResponse> = safeCall { apiService.updateVehicle(id, request) }
    override suspend fun deleteVehicle(id: Long): Result<Boolean> = safeCall { apiService.deleteVehicle(id) }
    override suspend fun checkVehicleExists(name: String, groupId: Long?): Result<Boolean> = safeCall { apiService.checkVehicleExists(name, groupId) }
    override suspend fun checkVehicleGroupExists(name: String): Result<Boolean> = safeCall { apiService.checkVehicleGroupExists(name) }

    // Role
    override suspend fun getRoles(page: Int, size: Int): Result<PaginatedResponse<RoleResponse>> = safeCall { apiService.getRoles(page, size) }
    override suspend fun createRole(request: RoleRequest): Result<RoleResponse> = safeCall { apiService.createRole(request) }
    override suspend fun updateRole(id: Long, request: RoleRequest): Result<RoleResponse> = safeCall { apiService.updateRole(id, request) }
    override suspend fun deleteRole(id: Long): Result<Boolean> = safeCall { apiService.deleteRole(id) }
    override suspend fun checkRoleExists(name: String): Result<Boolean> = safeCall { apiService.checkRoleExists(name) }

    // Menu
    override suspend fun getMenus(page: Int, size: Int): Result<PaginatedResponse<MenuResponse>> = safeCall { apiService.getMenus(page, size) }
    override suspend fun createMenu(request: MenuRequest): Result<MenuResponse> = safeCall { apiService.createMenu(request) }
    override suspend fun updateMenu(id: Long, request: MenuRequest): Result<MenuResponse> = safeCall { apiService.updateMenu(id, request) }
    override suspend fun deleteMenu(id: Long): Result<Boolean> = safeCall { apiService.deleteMenu(id) }
    override suspend fun checkMenuExists(name: String): Result<Boolean> = safeCall { apiService.checkMenuExists(name) }

    // Menu Items
    override suspend fun getMenuItems(menuId: Long, page: Int, size: Int): Result<PaginatedResponse<MenuItemResponse>> = safeCall { apiService.getMenuItems(menuId, page, size) }
    override suspend fun createMenuItem(request: MenuItemRequest): Result<MenuItemResponse> = safeCall { apiService.createMenuItem(request) }
    override suspend fun updateMenuItem(id: Long, request: MenuItemRequest): Result<MenuItemResponse> = safeCall { apiService.updateMenuItem(id, request) }
    override suspend fun deleteMenuItem(id: Long): Result<Boolean> = safeCall { apiService.deleteMenuItem(id) }
    override suspend fun checkMenuItemExists(name: String): Result<Boolean> = safeCall { apiService.checkMenuItemExists(name) }
    override suspend fun checkCategoryExists(groupId: Long, name: String): Result<Boolean> = safeCall { apiService.checkCategoryExists(groupId, name) }
    override suspend fun checkCategoryGroupExists(name: String): Result<Boolean> = safeCall { apiService.checkCategoryGroupExists(name) }

    // Restaurant menu masters
    override suspend fun getMasterMenus(): Result<List<Menu>> = safeCall { apiService.getMasterMenus() }
    override suspend fun createMasterMenu(request: Menu): Result<Menu> = safeCall { apiService.createMasterMenu(request) }
    override suspend fun updateMasterMenu(id: String, request: Menu): Result<Boolean> = safeCall { apiService.updateMasterMenu(id, request) }
    override suspend fun deleteMasterMenu(id: String): Result<Boolean> = safeCall { apiService.deleteMasterMenu(id) }
    override suspend fun checkMasterMenuExists(name: String): Result<Boolean> = safeCall { apiService.checkMasterMenuExists(name) }
    override suspend fun getNextMasterMenuCode(): Result<Map<String, String>> = safeCall { apiService.getNextMasterMenuCode() }
    override suspend fun getMasterMenuOrder(): Result<Map<String, Long>> = safeCall { apiService.getMasterMenuOrder() }

    override suspend fun getMasterMenuItems(): Result<List<TblMenuItemResponse>> = safeCall { apiService.getMasterMenuItems() }
    override suspend fun createMasterMenuItem(request: TblMenuItemRequest): Result<TblMenuItemResponse> = safeCall { apiService.createMasterMenuItem(request) }
    override suspend fun updateMasterMenuItem(id: String, request: TblMenuItemRequest): Result<Boolean> = safeCall { apiService.updateMasterMenuItem(id, request) }
    override suspend fun deleteMasterMenuItem(id: String): Result<Boolean> = safeCall { apiService.deleteMasterMenuItem(id) }
    override suspend fun deleteMasterMenuItemForBatch(id: String): Result<Boolean> = safeCall { apiService.deleteMasterMenuItemForBatch(id) }
    override suspend fun checkMasterMenuItemExists(name: String): Result<Boolean> = safeCall { apiService.checkMasterMenuItemExists(name) }
    override suspend fun getNextMasterMenuItemCode(): Result<Map<String, String>> = safeCall { apiService.getNextMasterMenuItemCode() }
    override suspend fun getMasterMenuItemOrder(): Result<Map<String, Long>> = safeCall { apiService.getMasterMenuItemOrder() }
    override suspend fun importMasterMenuItems(fileName: String, bytes: ByteArray): Result<String> = safeCall { apiService.importMasterMenuItems(fileName, bytes) }

    override suspend fun getMasterMenuCategories(): Result<List<MenuCategoryResponse>> = safeCall { apiService.getMasterMenuCategories() }
    override suspend fun createMasterMenuCategory(request: MenuCategoryRequest): Result<MenuCategoryResponse> = safeCall { apiService.createMasterMenuCategory(request) }
    override suspend fun updateMasterMenuCategory(id: String, request: MenuCategoryRequest): Result<Boolean> = safeCall { apiService.updateMasterMenuCategory(id, request) }
    override suspend fun deleteMasterMenuCategory(id: String): Result<Boolean> = safeCall { apiService.deleteMasterMenuCategory(id) }
    override suspend fun checkMasterMenuCategoryExists(groupId: String, name: String): Result<Boolean> = safeCall { apiService.checkMasterMenuCategoryExists(groupId, name) }
    override suspend fun getNextMasterMenuCategoryCode(): Result<Map<String, String>> = safeCall { apiService.getNextMasterMenuCategoryCode() }
    override suspend fun getMasterMenuCategoryOrder(): Result<Map<String, Long>> = safeCall { apiService.getMasterMenuCategoryOrder() }

    override suspend fun getItemCategoryGroups(): Result<List<TblInvItemCategoryGroup>> = safeCall { apiService.getItemCategoryGroups() }
    override suspend fun createItemCategoryGroup(request: TblInvItemCategoryGroup): Result<TblInvItemCategoryGroup> = safeCall { apiService.createItemCategoryGroup(request) }
    override suspend fun updateItemCategoryGroup(id: String, request: TblInvItemCategoryGroup): Result<Boolean> = safeCall { apiService.updateItemCategoryGroup(id, request) }
    override suspend fun deleteItemCategoryGroup(id: String): Result<Boolean> = safeCall { apiService.deleteItemCategoryGroup(id) }
    override suspend fun checkItemCategoryGroupExists(name: String): Result<Boolean> = safeCall { apiService.checkItemCategoryGroupExists(name) }
    override suspend fun getNextItemCategoryGroupCode(): Result<Map<String, String>> = safeCall { apiService.getNextItemCategoryGroupCode() }
    override suspend fun getItemCategoryGroupOrder(): Result<Map<String, Long>> = safeCall { apiService.getItemCategoryGroupOrder() }

    override suspend fun getKitchenCategories(): Result<List<KitchenCategory>> = safeCall { apiService.getKitchenCategories() }

    // Counter
    override suspend fun getCounters(branchId: Long?): Result<List<CounterResponse>> = safeCall { apiService.getCounters(branchId) }
    override suspend fun createCounter(request: CounterRequest): Result<CounterResponse> = safeCall { apiService.createCounter(request) }
    override suspend fun updateCounter(id: Long, request: CounterRequest): Result<CounterResponse> = safeCall { apiService.updateCounter(id, request) }
    override suspend fun deleteCounter(id: Long): Result<Boolean> = safeCall { apiService.deleteCounter(id) }
    override suspend fun checkCounterExists(name: String): Result<Boolean> = safeCall { apiService.checkCounterExists(name) }

    // Dashboard
    override suspend fun getDashboardStats(): Result<DashboardStats> = safeCall { apiService.getDashboardStats() }
    override suspend fun getSalesReport(fromDate: String, toDate: String, branchId: Long?): Result<List<SalesDetailsReportResponse>> = safeCall { apiService.getSalesReport(fromDate, toDate, branchId) }
    override suspend fun getWeeklySales(): Result<List<WeeklySalesData>> = safeCall { apiService.getWeeklySales() }
    override suspend fun getPayModeAmountApp(): Result<List<PaymentModeData>> = safeCall { apiService.getPayModeAmountApp() }
    override suspend fun getStockReport(branchId: Long?, godownId: Long?): Result<List<StockReportItem>> = safeCall { apiService.getStockReport(branchId, godownId) }
    override suspend fun getOutstandingReport(): Result<List<OutstandingReportItem>> = safeCall { apiService.getOutstandingReport() }

    // Notifications
    override suspend fun getNotifications(page: Int, size: Int): Result<PaginatedResponse<NotificationResponse>> = safeCall { apiService.getNotifications(page, size) }
    override suspend fun markNotificationRead(id: Long): Result<Boolean> = safeCall { apiService.markNotificationRead(id) }
    override suspend fun markAllNotificationsRead(): Result<Boolean> = safeCall { apiService.markAllNotificationsRead() }

    // Backup/Sync
    override suspend fun triggerBackup(): Result<BackupResponse> = safeCall { apiService.triggerBackup() }
    override suspend fun getBackupStatus(): Result<BackupStatusResponse> = safeCall { apiService.getBackupStatus() }
    override suspend fun getLastSyncTimestamp(): Result<Long> = safeCall { apiService.getLastSyncTimestamp() }
}
