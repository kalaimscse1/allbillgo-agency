package com.resb.agencyonline.data.repository

import com.resb.agencyonline.data.api.ApiService
import com.resb.agencyonline.data.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// Repository interface for API operations
interface ApiRepository {
    // Auth
    suspend fun login(request: LoginRequest): Result<LoginResponse>
    suspend fun changePassword(staffId: Long, request: ChangePasswordRequest): Result<Boolean>
    suspend fun logout(): Result<Unit>
    suspend fun refreshToken(): Result<LoginResponse>

    // User/Staff
    suspend fun getCurrentUser(): Result<TblStaff>
    suspend fun updateProfile(request: StaffRequest): Result<TblStaff>
    suspend fun getStaffList(page: Int, size: Int, search: String?): Result<PaginatedResponse<TblStaff>>
    suspend fun createStaff(request: StaffRequest): Result<TblStaff>
    suspend fun updateStaff(id: String, request: StaffRequest): Result<TblStaff>
    suspend fun updateStaff(id: Long, request: StaffRequest): Result<TblStaff> =
        updateStaff(id.toString(), request)
    suspend fun deleteStaff(id: String): Result<Boolean>
    suspend fun deleteStaff(id: Long): Result<Boolean> = deleteStaff(id.toString())
    suspend fun checkStaffExists(staffName: String): Result<Boolean>

    // Company/Branch
    suspend fun getBranches(): Result<List<BranchResponse>>
    suspend fun getBranch(id: Long): Result<BranchResponse>
    suspend fun createBranch(request: BranchRequest): Result<BranchResponse>
    suspend fun updateBranch(id: Long, request: BranchRequest): Result<BranchResponse>
    suspend fun deleteBranch(id: Long): Result<Boolean>
    suspend fun getCompanyProfile(): Result<RestaurantProfile>
    suspend fun updateCompanyProfile(request: RestaurantProfile): Result<RestaurantProfile>
    suspend fun checkCompanyCode(code: String): Result<Boolean>
    suspend fun checkCompanyEmail(email: String): Result<TblCompanyMaster?>

    // Inventory - Transactions
    suspend fun getTransactions(
        page: Int,
        size: Int,
        type: String?,
        branchId: Long?,
        fromDate: String?,
        toDate: String?,
        status: String?
    ): Result<PaginatedResponse<InvTransactionResponse>>

    suspend fun getTransaction(id: Long): Result<InvTransactionResponse>
    suspend fun createTransaction(request: InvTransactionRequest): Result<InvTransactionResponse>
    suspend fun updateTransaction(id: Long, request: InvTransactionRequest): Result<InvTransactionResponse>
    suspend fun deleteTransaction(id: Long): Result<Boolean>
    suspend fun checkTransactionExists(name: String): Result<Boolean>

    // Transaction Details
    suspend fun getTransactionDetails(transactionId: Long): Result<List<InvTransactionDetailsResponse>>
    suspend fun addTransactionDetail(request: InvTransactionDetailsRequest): Result<InvTransactionDetailsResponse>
    suspend fun bulkAddTransactionDetails(requests: List<InvTransactionDetailsRequest>): Result<List<InvTransactionDetailsResponse>>
    suspend fun updateTransactionDetail(id: Long, request: InvTransactionDetailsRequest): Result<InvTransactionDetailsResponse>
    suspend fun deleteTransactionDetail(id: Long): Result<Boolean>
    suspend fun getTransactionSettings(transactionId: String): Result<List<InvTransactionSettingsResponse>>

    // Physical Stock
    suspend fun getPhysicalStocks(
        page: Int,
        size: Int,
        branchId: Long?,
        fromDate: String?,
        toDate: String?,
        status: String?
    ): Result<PaginatedResponse<InvPhysicalStockResponse>>

    suspend fun getPhysicalStock(id: Long): Result<InvPhysicalStockResponse>
    suspend fun createPhysicalStock(request: InvPhysicalStockRequest): Result<InvPhysicalStockResponse>
    suspend fun updatePhysicalStock(id: Long, request: InvPhysicalStockRequest): Result<InvPhysicalStockResponse>
    suspend fun deletePhysicalStock(id: Long): Result<Boolean>
    suspend fun checkPhysicalStockByBill(bill: String): Result<Boolean>

    // Physical Stock Products
    suspend fun getPhysicalStockProducts(physicalStockId: Long): Result<List<InvPhysicalStockProductResponse>>
    suspend fun addPhysicalStockProduct(request: InvPhysicalStockProductRequest): Result<InvPhysicalStockProductResponse>
    suspend fun bulkAddPhysicalStockProducts(requests: List<InvPhysicalStockProductRequest>): Result<List<InvPhysicalStockProductResponse>>
    suspend fun bulkUpdatePhysicalStockProducts(requests: List<InvPhysicalStockProductRequest>): Result<List<InvPhysicalStockProductResponse>>
    suspend fun deletePhysicalStockProduct(id: Long): Result<Boolean>
    suspend fun checkPhysicalStockProductByBillNo(billNo: String): Result<Boolean>

    // Products
    suspend fun getProducts(
        page: Int,
        size: Int,
        categoryId: Long?,
        groupId: Long?,
        search: String?,
        isActive: Boolean?
    ): Result<PaginatedResponse<InvProductMasterResponse>>

    suspend fun getProduct(id: Long): Result<InvProductMasterResponse>
    suspend fun createProduct(request: InvProductMasterRequest): Result<InvProductMasterResponse>
    suspend fun updateProduct(id: Long, request: InvProductMasterRequest): Result<InvProductMasterResponse>
    suspend fun deleteProduct(id: Long): Result<Boolean>
    suspend fun checkProductExists(id: Long): Result<Boolean>
    suspend fun bulkUpdateProducts(requests: List<InvProductMasterRequest>): Result<List<InvProductMasterResponse>>

    // Product Details
    suspend fun getProductDetails(productId: Long): Result<List<InvProductDetailsResponse>>
    suspend fun createProductDetail(request: InvProductDetailsRequest): Result<InvProductDetailsResponse>
    suspend fun bulkUpdateProductDetails(requests: List<InvProductDetailsRequest>): Result<List<InvProductDetailsResponse>>

    // Godowns
    suspend fun getGodowns(branchId: Long?): Result<List<TblGodown>>
    suspend fun getGodown(id: String): Result<TblGodown>
    suspend fun getGodown(id: Long): Result<TblGodown> = getGodown(id.toString())
    suspend fun createGodown(request: TblGodown): Result<TblGodown>
    suspend fun updateGodown(id: String, request: TblGodown): Result<TblGodown>
    suspend fun updateGodown(id: Long, request: TblGodown): Result<TblGodown> =
        updateGodown(id.toString(), request)
    suspend fun deleteGodown(id: String): Result<Boolean>
    suspend fun deleteGodown(id: Long): Result<Boolean> = deleteGodown(id.toString())
    suspend fun checkGodownExists(name: String): Result<Boolean>

    // Ledger
    suspend fun getLedgerEntries(
        page: Int,
        size: Int,
        ledgerId: Long?,
        fromDate: String?,
        toDate: String?
    ): Result<PaginatedResponse<TblLedgerDetailsIdResponse>>

    suspend fun addLedgerEntry(request: TblLedgerDetailIdRequest): Result<TblLedgerDetailsIdResponse>
    suspend fun checkLedgerExists(name: String): Result<Boolean>
    suspend fun getMasterLedgers(): Result<List<TblLedgerDetails>>
    suspend fun createMasterLedger(request: TblLedgerRequest): Result<TblLedgerDetails>
    suspend fun updateMasterLedger(id: String, request: TblLedgerRequest): Result<Boolean>
    suspend fun deleteMasterLedger(id: String): Result<Boolean>
    suspend fun getNextMasterLedgerCode(): Result<Map<String, String>>
    suspend fun getMasterLedgerOrder(): Result<Map<String, Long>>
    suspend fun createMasterLedgerBalance(request: TblInvLedgerBalance): Result<TblInvLedgerBalance>
    suspend fun updateMasterLedgerBalance(id: String, request: TblInvLedgerBalance): Result<Int>
    suspend fun getMasterBankDetails(ledgerName: String): Result<TblBankDetails>
    suspend fun createMasterBankDetails(request: TblBankDetails): Result<TblBankDetails>
    suspend fun updateMasterBankDetails(id: String, request: TblBankDetails): Result<Int>
    suspend fun getMasterGroups(): Result<List<TblGroupDetails>>
    suspend fun createMasterGroup(request: TblGroupRequest): Result<TblGroupDetails>
    suspend fun updateMasterGroup(id: String, request: TblGroupRequest): Result<Boolean>
    suspend fun deleteMasterGroup(id: String): Result<Boolean>
    suspend fun checkMasterGroupExists(name: String): Result<Boolean>
    suspend fun getMasterGroupNatures(): Result<List<TblGroupNature>>
    suspend fun getNextMasterGroupCode(): Result<Map<String, String>>
    suspend fun getMasterGroupOrder(): Result<Map<String, Long>>

    // Schemes
    suspend fun getSchemes(page: Int, size: Int): Result<PaginatedResponse<Scheme>>
    suspend fun getScheme(id: Long): Result<Scheme>
    suspend fun createScheme(request: Scheme): Result<Scheme>
    suspend fun updateScheme(id: Long, request: Scheme): Result<Scheme>
    suspend fun deleteScheme(id: Long): Result<Boolean>
    suspend fun checkSchemeExists(name: String): Result<Boolean>

    // Scheme Details
    suspend fun getSchemeDetails(schemeId: Long): Result<List<SchemeDetailsResponse>>
    suspend fun addSchemeDetail(request: SchemeDetailsRequest): Result<SchemeDetailsResponse>
    suspend fun checkSchemeDetailExists(schemeId: Long, itemId: Long): Result<Boolean>

    // Customers
    suspend fun getCustomers(
        page: Int,
        size: Int,
        areaId: Long?,
        groupId: Long?,
        search: String?
    ): Result<PaginatedResponse<CustomerResponse>>

    suspend fun getCustomer(id: Long): Result<CustomerResponse>
    suspend fun createCustomer(request: CustomerRequest): Result<CustomerResponse>
    suspend fun updateCustomer(id: Long, request: CustomerRequest): Result<CustomerResponse>
    suspend fun deleteCustomer(id: Long): Result<Boolean>
    suspend fun checkCustomerExists(contactNo: String): Result<Boolean>
    suspend fun checkCustomerGroupExists(groupName: String): Result<Boolean>

    // Day Close
    suspend fun getDayCloses(
        page: Int,
        size: Int,
        staffId: Long?,
        branchId: Long?,
        fromDate: String?,
        toDate: String?
    ): Result<PaginatedResponse<DayCloseResponse>>

    suspend fun createDayClose(staffId: Long): Result<DayCloseResponse>
    suspend fun getDayClose(id: Long): Result<DayCloseResponse>

    // Sales
    suspend fun getSalesMasters(): Result<List<SalesMasterResponse>>
    suspend fun getSalesMastersByLedgerId(ledgerId: String): Result<List<SalesMasterResponse>>
    suspend fun createSalesMaster(request: SalesMasterRequest): Result<SalesMasterResponse>
    suspend fun updateSalesMaster(id: String, request: SalesMasterRequest): Result<SalesMasterResponse>
    suspend fun getSalesDetails(): Result<List<SalesDetailsResponse>>
    suspend fun getSalesDetailsByMasterId(masterId: String): Result<List<SalesDetailsResponse>>
    suspend fun createSalesDetails(request: SalesDetailsRequest): Result<SalesDetailsResponse>
    suspend fun updateSalesDetails(id: Long, request: SalesDetailsRequest): Result<SalesDetailsResponse>
    suspend fun deleteSalesDetails(id: Long): Result<Boolean>
    suspend fun getSalesBatches(itemId: String): Result<List<TblBatchResponse>>
    suspend fun updateSalesItemStock(itemId: String, quantity: Double): Result<Int>
    suspend fun updateSalesBatchStock(batchNumber: String, stockQuantity: Double): Result<Int>
    suspend fun createSalesItemMovements(
        requests: List<TblItemDetailsRequest>
    ): Result<List<TblItemDetailsResponse>>
    suspend fun savePurchaseWithDetails(request: PurchaseWithDetailsRequest): Result<PurchaseMasterResponse>

    // Settings
    suspend fun getGeneralSettings(): Result<List<GeneralSettings>>
    suspend fun updateGeneralSettings(request: GeneralSettings): Result<GeneralSettings>
    suspend fun getInventorySettings(): Result<List<InventorySettings>>
    suspend fun updateInventorySettings(request: InventorySettings): Result<InventorySettings>

    // Tax
    suspend fun getTaxes(page: Int, size: Int): Result<PaginatedResponse<TaxResponse>>
    suspend fun createTax(request: TaxRequest): Result<TaxResponse>
    suspend fun updateTax(id: Long, request: TaxRequest): Result<TaxResponse>
    suspend fun deleteTax(id: Long): Result<Boolean>
    suspend fun checkTaxExists(name: String): Result<Boolean>

    // Unit
    suspend fun getUnits(page: Int, size: Int): Result<PaginatedResponse<UnitResponse>>
    suspend fun createUnit(request: UnitRequest): Result<UnitResponse>
    suspend fun updateUnit(id: Long, request: UnitRequest): Result<UnitResponse>
    suspend fun deleteUnit(id: Long): Result<Boolean>
    suspend fun checkUnitExists(name: String): Result<Boolean>

    // Category/Group
    suspend fun getCategories(page: Int, size: Int): Result<PaginatedResponse<CategoryResponse>>
    suspend fun createCategory(request: CategoryRequest): Result<CategoryResponse>
    suspend fun updateCategory(id: Long, request: CategoryRequest): Result<CategoryResponse>
    suspend fun deleteCategory(id: Long): Result<Boolean>
    suspend fun checkCategoryExists(name: String): Result<Boolean>

    // Area
    suspend fun getAreas(page: Int, size: Int, groupId: Long?): Result<PaginatedResponse<AreaResponse>>
    suspend fun getAreaGroups(): Result<List<AreaResponse>>
    suspend fun createArea(request: AreaRequest): Result<AreaResponse>
    suspend fun updateArea(id: Long, request: AreaRequest): Result<AreaResponse>
    suspend fun deleteArea(id: Long): Result<Boolean>
    suspend fun checkAreaExists(name: String, groupId: Long?): Result<Boolean>
    suspend fun checkAreaGroupExists(name: String): Result<Boolean>

    // Voucher
    suspend fun getVouchers(page: Int, size: Int): Result<PaginatedResponse<VoucherResponse>>
    suspend fun createVoucher(request: VoucherRequest): Result<VoucherResponse>
    suspend fun updateVoucher(id: Long, request: VoucherRequest): Result<VoucherResponse>
    suspend fun deleteVoucher(id: Long): Result<Boolean>
    suspend fun checkVoucherExists(name: String, counterId: Long, type: String): Result<Boolean>

    // Vehicle
    suspend fun getVehicles(page: Int, size: Int, groupId: Long?): Result<PaginatedResponse<VehicleResponse>>
    suspend fun getVehicleGroups(): Result<List<VehicleResponse>>
    suspend fun createVehicle(request: VehicleRequest): Result<VehicleResponse>
    suspend fun updateVehicle(id: Long, request: VehicleRequest): Result<VehicleResponse>
    suspend fun deleteVehicle(id: Long): Result<Boolean>
    suspend fun checkVehicleExists(name: String, groupId: Long?): Result<Boolean>
    suspend fun checkVehicleGroupExists(name: String): Result<Boolean>

    // Role
    suspend fun getRoles(page: Int, size: Int): Result<PaginatedResponse<RoleResponse>>
    suspend fun createRole(request: RoleRequest): Result<RoleResponse>
    suspend fun updateRole(id: Long, request: RoleRequest): Result<RoleResponse>
    suspend fun deleteRole(id: Long): Result<Boolean>
    suspend fun checkRoleExists(name: String): Result<Boolean>

    // Menu
    suspend fun getMenus(page: Int, size: Int): Result<PaginatedResponse<MenuResponse>>
    suspend fun createMenu(request: MenuRequest): Result<MenuResponse>
    suspend fun updateMenu(id: Long, request: MenuRequest): Result<MenuResponse>
    suspend fun deleteMenu(id: Long): Result<Boolean>
    suspend fun checkMenuExists(name: String): Result<Boolean>

    // Menu Items
    suspend fun getMenuItems(menuId: Long, page: Int, size: Int): Result<PaginatedResponse<MenuItemResponse>>
    suspend fun createMenuItem(request: MenuItemRequest): Result<MenuItemResponse>
    suspend fun updateMenuItem(id: Long, request: MenuItemRequest): Result<MenuItemResponse>
    suspend fun deleteMenuItem(id: Long): Result<Boolean>
    suspend fun checkMenuItemExists(name: String): Result<Boolean>
    suspend fun checkCategoryExists(groupId: Long, name: String): Result<Boolean>
    suspend fun checkCategoryGroupExists(name: String): Result<Boolean>

    // Restaurant menu masters
    suspend fun getMasterMenus(): Result<List<Menu>>
    suspend fun createMasterMenu(request: Menu): Result<Menu>
    suspend fun updateMasterMenu(id: String, request: Menu): Result<Boolean>
    suspend fun deleteMasterMenu(id: String): Result<Boolean>
    suspend fun checkMasterMenuExists(name: String): Result<Boolean>
    suspend fun getNextMasterMenuCode(): Result<Map<String, String>>
    suspend fun getMasterMenuOrder(): Result<Map<String, Long>>

    suspend fun getMasterMenuItems(): Result<List<TblMenuItemResponse>>
    suspend fun createMasterMenuItem(request: TblMenuItemRequest): Result<TblMenuItemResponse>
    suspend fun updateMasterMenuItem(id: String, request: TblMenuItemRequest): Result<Boolean>
    suspend fun deleteMasterMenuItem(id: String): Result<Boolean>
    suspend fun deleteMasterMenuItemForBatch(id: String): Result<Boolean>
    suspend fun checkMasterMenuItemExists(name: String): Result<Boolean>
    suspend fun getNextMasterMenuItemCode(): Result<Map<String, String>>
    suspend fun getMasterMenuItemOrder(): Result<Map<String, Long>>
    suspend fun importMasterMenuItems(fileName: String, bytes: ByteArray): Result<String>

    suspend fun getMasterMenuCategories(): Result<List<MenuCategoryResponse>>
    suspend fun createMasterMenuCategory(request: MenuCategoryRequest): Result<MenuCategoryResponse>
    suspend fun updateMasterMenuCategory(id: String, request: MenuCategoryRequest): Result<Boolean>
    suspend fun deleteMasterMenuCategory(id: String): Result<Boolean>
    suspend fun checkMasterMenuCategoryExists(groupId: String, name: String): Result<Boolean>
    suspend fun getNextMasterMenuCategoryCode(): Result<Map<String, String>>
    suspend fun getMasterMenuCategoryOrder(): Result<Map<String, Long>>

    suspend fun getItemCategoryGroups(): Result<List<TblInvItemCategoryGroup>>
    suspend fun createItemCategoryGroup(request: TblInvItemCategoryGroup): Result<TblInvItemCategoryGroup>
    suspend fun updateItemCategoryGroup(id: String, request: TblInvItemCategoryGroup): Result<Boolean>
    suspend fun deleteItemCategoryGroup(id: String): Result<Boolean>
    suspend fun checkItemCategoryGroupExists(name: String): Result<Boolean>
    suspend fun getNextItemCategoryGroupCode(): Result<Map<String, String>>
    suspend fun getItemCategoryGroupOrder(): Result<Map<String, Long>>

    suspend fun getKitchenCategories(): Result<List<KitchenCategory>>

    // Counter
    suspend fun getCounters(branchId: Long?): Result<List<CounterResponse>>
    suspend fun createCounter(request: CounterRequest): Result<CounterResponse>
    suspend fun updateCounter(id: Long, request: CounterRequest): Result<CounterResponse>
    suspend fun deleteCounter(id: Long): Result<Boolean>
    suspend fun checkCounterExists(name: String): Result<Boolean>

    // Dashboard
    suspend fun getDashboardStats(): Result<DashboardStats>
    suspend fun getSalesReport(fromDate: String, toDate: String, branchId: Long?): Result<List<SalesDetailsReportResponse>>
    suspend fun getWeeklySales(): Result<List<WeeklySalesData>>
    suspend fun getPayModeAmountApp(): Result<List<PaymentModeData>>
    suspend fun getStockReport(branchId: Long?, godownId: Long?): Result<List<StockReportItem>>
    suspend fun getOutstandingReport(): Result<List<OutstandingReportItem>>

    // Notifications
    suspend fun getNotifications(page: Int, size: Int): Result<PaginatedResponse<NotificationResponse>>
    suspend fun markNotificationRead(id: Long): Result<Boolean>
    suspend fun markAllNotificationsRead(): Result<Boolean>

    // Backup/Sync
    suspend fun triggerBackup(): Result<BackupResponse>
    suspend fun getBackupStatus(): Result<BackupStatusResponse>
    suspend fun getLastSyncTimestamp(): Result<Long>
}