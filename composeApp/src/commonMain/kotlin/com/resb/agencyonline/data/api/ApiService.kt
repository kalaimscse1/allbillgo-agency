package com.resb.agencyonline.data.api

import com.resb.agencyonline.data.models.*

interface ApiService {
    // Base URL is configured in the client

    // Auth
    suspend fun login(request: LoginRequest): ApiResponse<LoginResponse>
    suspend fun changePassword(staffId: Long, request: ChangePasswordRequest): ApiResponse<Boolean>
    suspend fun logout(): ApiResponse<Unit>
    suspend fun refreshToken(): ApiResponse<LoginResponse>

    // User/Staff
    suspend fun getCurrentUser(): ApiResponse<TblStaff>
    suspend fun updateProfile(request: StaffRequest): ApiResponse<TblStaff>
    suspend fun getStaffList(page: Int = 0, size: Int = 20, search: String? = null): ApiResponse<PaginatedResponse<TblStaff>>
    suspend fun createStaff(request: StaffRequest): ApiResponse<TblStaff>
    suspend fun updateStaff(id: String, request: StaffRequest): ApiResponse<TblStaff>
    suspend fun updateStaff(id: Long, request: StaffRequest): ApiResponse<TblStaff> =
        updateStaff(id.toString(), request)
    suspend fun deleteStaff(id: String): ApiResponse<Boolean>
    suspend fun deleteStaff(id: Long): ApiResponse<Boolean> = deleteStaff(id.toString())
    suspend fun checkStaffExists(staffName: String): ApiResponse<Boolean>

    // Company/Branch
    suspend fun getBranches(): ApiResponse<List<BranchResponse>>
    suspend fun getBranch(id: Long): ApiResponse<BranchResponse>
    suspend fun createBranch(request: BranchRequest): ApiResponse<BranchResponse>
    suspend fun updateBranch(id: Long, request: BranchRequest): ApiResponse<BranchResponse>
    suspend fun deleteBranch(id: Long): ApiResponse<Boolean>

    suspend fun getCompanyProfile(): ApiResponse<RestaurantProfile>
    suspend fun updateCompanyProfile(request: RestaurantProfile): ApiResponse<RestaurantProfile>
    suspend fun checkCompanyCode(code: String): ApiResponse<Boolean>
    suspend fun checkCompanyEmail(email: String): ApiResponse<TblCompanyMaster?>

    // Inventory - Transactions
    suspend fun getTransactions(
        page: Int = 0,
        size: Int = 20,
        type: String? = null,
        branchId: Long? = null,
        fromDate: String? = null,
        toDate: String? = null,
        status: String? = null
    ): ApiResponse<PaginatedResponse<InvTransactionResponse>>

    suspend fun getTransaction(id: Long): ApiResponse<InvTransactionResponse>
    suspend fun createTransaction(request: InvTransactionRequest): ApiResponse<InvTransactionResponse>
    suspend fun updateTransaction(id: Long, request: InvTransactionRequest): ApiResponse<InvTransactionResponse>
    suspend fun deleteTransaction(id: Long): ApiResponse<Boolean>
    suspend fun checkTransactionExists(name: String): ApiResponse<Boolean>

    // Transaction Details
    suspend fun getTransactionDetails(transactionId: Long): ApiResponse<List<InvTransactionDetailsResponse>>
    suspend fun addTransactionDetail(request: InvTransactionDetailsRequest): ApiResponse<InvTransactionDetailsResponse>
    suspend fun bulkAddTransactionDetails(requests: List<InvTransactionDetailsRequest>): ApiResponse<List<InvTransactionDetailsResponse>>
    suspend fun updateTransactionDetail(id: Long, request: InvTransactionDetailsRequest): ApiResponse<InvTransactionDetailsResponse>
    suspend fun deleteTransactionDetail(id: Long): ApiResponse<Boolean>
    suspend fun getTransactionSettings(transactionId: String): ApiResponse<List<InvTransactionSettingsResponse>>

    // Physical Stock
    suspend fun getPhysicalStocks(
        page: Int = 0,
        size: Int = 20,
        branchId: Long? = null,
        fromDate: String? = null,
        toDate: String? = null,
        status: String? = null
    ): ApiResponse<PaginatedResponse<InvPhysicalStockResponse>>

    suspend fun getPhysicalStock(id: Long): ApiResponse<InvPhysicalStockResponse>
    suspend fun createPhysicalStock(request: InvPhysicalStockRequest): ApiResponse<InvPhysicalStockResponse>
    suspend fun updatePhysicalStock(id: Long, request: InvPhysicalStockRequest): ApiResponse<InvPhysicalStockResponse>
    suspend fun deletePhysicalStock(id: Long): ApiResponse<Boolean>
    suspend fun checkPhysicalStockByBill(bill: String): ApiResponse<Boolean>

    // Physical Stock Products
    suspend fun getPhysicalStockProducts(physicalStockId: Long): ApiResponse<List<InvPhysicalStockProductResponse>>
    suspend fun addPhysicalStockProduct(request: InvPhysicalStockProductRequest): ApiResponse<InvPhysicalStockProductResponse>
    suspend fun bulkAddPhysicalStockProducts(requests: List<InvPhysicalStockProductRequest>): ApiResponse<List<InvPhysicalStockProductResponse>>
    suspend fun bulkUpdatePhysicalStockProducts(requests: List<InvPhysicalStockProductRequest>): ApiResponse<List<InvPhysicalStockProductResponse>>
    suspend fun deletePhysicalStockProduct(id: Long): ApiResponse<Boolean>
    suspend fun checkPhysicalStockProductByBillNo(billNo: String): ApiResponse<Boolean>

    // Products
    suspend fun getProducts(
        page: Int = 0,
        size: Int = 20,
        categoryId: Long? = null,
        groupId: Long? = null,
        search: String? = null,
        isActive: Boolean? = null
    ): ApiResponse<PaginatedResponse<InvProductMasterResponse>>

    suspend fun getProduct(id: Long): ApiResponse<InvProductMasterResponse>
    suspend fun createProduct(request: InvProductMasterRequest): ApiResponse<InvProductMasterResponse>
    suspend fun updateProduct(id: Long, request: InvProductMasterRequest): ApiResponse<InvProductMasterResponse>
    suspend fun deleteProduct(id: Long): ApiResponse<Boolean>
    suspend fun checkProductExists(id: Long): ApiResponse<Boolean>
    suspend fun bulkUpdateProducts(requests: List<InvProductMasterRequest>): ApiResponse<List<InvProductMasterResponse>>

    // Product Details
    suspend fun getProductDetails(productId: Long): ApiResponse<List<InvProductDetailsResponse>>
    suspend fun createProductDetail(request: InvProductDetailsRequest): ApiResponse<InvProductDetailsResponse>
    suspend fun bulkUpdateProductDetails(requests: List<InvProductDetailsRequest>): ApiResponse<List<InvProductDetailsResponse>>

    // Godowns
    suspend fun getGodowns(branchId: Long? = null): ApiResponse<List<TblGodown>>
    suspend fun getGodown(id: String): ApiResponse<TblGodown>
    suspend fun getGodown(id: Long): ApiResponse<TblGodown> = getGodown(id.toString())
    suspend fun createGodown(request: TblGodown): ApiResponse<TblGodown>
    suspend fun updateGodown(id: String, request: TblGodown): ApiResponse<TblGodown>
    suspend fun updateGodown(id: Long, request: TblGodown): ApiResponse<TblGodown> =
        updateGodown(id.toString(), request)
    suspend fun deleteGodown(id: String): ApiResponse<Boolean>
    suspend fun deleteGodown(id: Long): ApiResponse<Boolean> = deleteGodown(id.toString())
    suspend fun checkGodownExists(name: String): ApiResponse<Boolean>

    // Ledger
    suspend fun getLedgerEntries(
        page: Int = 0,
        size: Int = 20,
        ledgerId: Long? = null,
        fromDate: String? = null,
        toDate: String? = null
    ): ApiResponse<PaginatedResponse<TblLedgerDetailsIdResponse>>

    suspend fun addLedgerEntry(request: TblLedgerDetailIdRequest): ApiResponse<TblLedgerDetailsIdResponse>
    suspend fun checkLedgerExists(name: String): ApiResponse<Boolean>
    suspend fun getMasterLedgers(): ApiResponse<List<TblLedgerDetails>>
    suspend fun createMasterLedger(request: TblLedgerRequest): ApiResponse<TblLedgerDetails>
    suspend fun updateMasterLedger(id: String, request: TblLedgerRequest): ApiResponse<Boolean>
    suspend fun deleteMasterLedger(id: String): ApiResponse<Boolean>
    suspend fun getNextMasterLedgerCode(): ApiResponse<Map<String, String>>
    suspend fun getMasterLedgerOrder(): ApiResponse<Map<String, Long>>
    suspend fun createMasterLedgerBalance(request: TblInvLedgerBalance): ApiResponse<TblInvLedgerBalance>
    suspend fun updateMasterLedgerBalance(id: String, request: TblInvLedgerBalance): ApiResponse<Int>
    suspend fun getMasterBankDetails(ledgerName: String): ApiResponse<TblBankDetails>
    suspend fun createMasterBankDetails(request: TblBankDetails): ApiResponse<TblBankDetails>
    suspend fun updateMasterBankDetails(id: String, request: TblBankDetails): ApiResponse<Int>
    suspend fun getMasterGroups(): ApiResponse<List<TblGroupDetails>>
    suspend fun createMasterGroup(request: TblGroupRequest): ApiResponse<TblGroupDetails>
    suspend fun updateMasterGroup(id: String, request: TblGroupRequest): ApiResponse<Boolean>
    suspend fun deleteMasterGroup(id: String): ApiResponse<Boolean>
    suspend fun checkMasterGroupExists(name: String): ApiResponse<Boolean>
    suspend fun getMasterGroupNatures(): ApiResponse<List<TblGroupNature>>
    suspend fun getNextMasterGroupCode(): ApiResponse<Map<String, String>>
    suspend fun getMasterGroupOrder(): ApiResponse<Map<String, Long>>

    // Schemes
    suspend fun getSchemes(page: Int = 0, size: Int = 20): ApiResponse<PaginatedResponse<Scheme>>
    suspend fun getScheme(id: Long): ApiResponse<Scheme>
    suspend fun createScheme(request: Scheme): ApiResponse<Scheme>
    suspend fun updateScheme(id: Long, request: Scheme): ApiResponse<Scheme>
    suspend fun deleteScheme(id: Long): ApiResponse<Boolean>
    suspend fun checkSchemeExists(name: String): ApiResponse<Boolean>

    // Scheme Details
    suspend fun getSchemeDetails(schemeId: Long): ApiResponse<List<SchemeDetailsResponse>>
    suspend fun addSchemeDetail(request: SchemeDetailsRequest): ApiResponse<SchemeDetailsResponse>
    suspend fun checkSchemeDetailExists(schemeId: Long, itemId: Long): ApiResponse<Boolean>

    // Customers
    suspend fun getCustomers(
        page: Int = 0,
        size: Int = 20,
        areaId: Long? = null,
        groupId: Long? = null,
        search: String? = null
    ): ApiResponse<PaginatedResponse<CustomerResponse>>

    suspend fun getCustomer(id: Long): ApiResponse<CustomerResponse>
    suspend fun createCustomer(request: CustomerRequest): ApiResponse<CustomerResponse>
    suspend fun updateCustomer(id: Long, request: CustomerRequest): ApiResponse<CustomerResponse>
    suspend fun deleteCustomer(id: Long): ApiResponse<Boolean>
    suspend fun checkCustomerExists(contactNo: String): ApiResponse<Boolean>
    suspend fun checkCustomerGroupExists(groupName: String): ApiResponse<Boolean>

    // Day Close
    suspend fun getDayCloses(
        page: Int = 0,
        size: Int = 20,
        staffId: Long? = null,
        branchId: Long? = null,
        fromDate: String? = null,
        toDate: String? = null
    ): ApiResponse<PaginatedResponse<DayCloseResponse>>

    suspend fun createDayClose(staffId: Long): ApiResponse<DayCloseResponse>
    suspend fun getDayClose(id: Long): ApiResponse<DayCloseResponse>

    // Sales
    suspend fun getSalesMasters(): ApiResponse<List<SalesMasterResponse>>
    suspend fun getSalesMastersByLedgerId(ledgerId: String): ApiResponse<List<SalesMasterResponse>>
    suspend fun createSalesMaster(request: SalesMasterRequest): ApiResponse<SalesMasterResponse>
    suspend fun updateSalesMaster(id: String, request: SalesMasterRequest): ApiResponse<SalesMasterResponse>
    suspend fun getSalesDetails(): ApiResponse<List<SalesDetailsResponse>>
    suspend fun getSalesDetailsByMasterId(masterId: String): ApiResponse<List<SalesDetailsResponse>>
    suspend fun createSalesDetails(request: SalesDetailsRequest): ApiResponse<SalesDetailsResponse>
    suspend fun updateSalesDetails(id: Long, request: SalesDetailsRequest): ApiResponse<SalesDetailsResponse>
    suspend fun deleteSalesDetails(id: Long): ApiResponse<Boolean>
    suspend fun getSalesBatches(itemId: String): ApiResponse<List<TblBatchResponse>>
    suspend fun updateSalesItemStock(itemId: String, quantity: Double): ApiResponse<Int>
    suspend fun updateSalesBatchStock(batchNumber: String, stockQuantity: Double): ApiResponse<Int>
    suspend fun createSalesItemMovements(
        requests: List<TblItemDetailsRequest>
    ): ApiResponse<List<TblItemDetailsResponse>>

    suspend fun savePurchaseWithDetails(request: PurchaseWithDetailsRequest): ApiResponse<PurchaseMasterResponse>

    // Settings
    suspend fun getGeneralSettings(): ApiResponse<List<GeneralSettings>>
    suspend fun updateGeneralSettings(request: GeneralSettings): ApiResponse<GeneralSettings>

    suspend fun getInventorySettings(): ApiResponse<List<InventorySettings>>
    suspend fun updateInventorySettings(request: InventorySettings): ApiResponse<InventorySettings>

    // Tax
    suspend fun getTaxes(page: Int = 0, size: Int = 20): ApiResponse<PaginatedResponse<TaxResponse>>
    suspend fun createTax(request: TaxRequest): ApiResponse<TaxResponse>
    suspend fun updateTax(id: Long, request: TaxRequest): ApiResponse<TaxResponse>
    suspend fun deleteTax(id: Long): ApiResponse<Boolean>
    suspend fun checkTaxExists(name: String): ApiResponse<Boolean>

    // Unit
    suspend fun getUnits(page: Int = 0, size: Int = 20): ApiResponse<PaginatedResponse<UnitResponse>>
    suspend fun createUnit(request: UnitRequest): ApiResponse<UnitResponse>
    suspend fun updateUnit(id: Long, request: UnitRequest): ApiResponse<UnitResponse>
    suspend fun deleteUnit(id: Long): ApiResponse<Boolean>
    suspend fun checkUnitExists(name: String): ApiResponse<Boolean>

    // Category/Group
    suspend fun getCategories(page: Int = 0, size: Int = 20): ApiResponse<PaginatedResponse<CategoryResponse>>
    suspend fun createCategory(request: CategoryRequest): ApiResponse<CategoryResponse>
    suspend fun updateCategory(id: Long, request: CategoryRequest): ApiResponse<CategoryResponse>
    suspend fun deleteCategory(id: Long): ApiResponse<Boolean>
    suspend fun checkCategoryExists(name: String): ApiResponse<Boolean>

    // Area
    suspend fun getAreas(page: Int = 0, size: Int = 20, groupId: Long? = null): ApiResponse<PaginatedResponse<AreaResponse>>
    suspend fun getAreaGroups(): ApiResponse<List<AreaResponse>>
    suspend fun createArea(request: AreaRequest): ApiResponse<AreaResponse>
    suspend fun updateArea(id: Long, request: AreaRequest): ApiResponse<AreaResponse>
    suspend fun deleteArea(id: Long): ApiResponse<Boolean>
    suspend fun checkAreaExists(name: String, groupId: Long?): ApiResponse<Boolean>
    suspend fun checkAreaGroupExists(name: String): ApiResponse<Boolean>

    // Voucher
    suspend fun getVouchers(page: Int = 0, size: Int = 20): ApiResponse<PaginatedResponse<VoucherResponse>>
    suspend fun createVoucher(request: VoucherRequest): ApiResponse<VoucherResponse>
    suspend fun updateVoucher(id: Long, request: VoucherRequest): ApiResponse<VoucherResponse>
    suspend fun deleteVoucher(id: Long): ApiResponse<Boolean>
    suspend fun checkVoucherExists(name: String, counterId: Long, type: String): ApiResponse<Boolean>

    // Vehicle
    suspend fun getVehicles(page: Int = 0, size: Int = 20, groupId: Long? = null): ApiResponse<PaginatedResponse<VehicleResponse>>
    suspend fun getVehicleGroups(): ApiResponse<List<VehicleResponse>>
    suspend fun createVehicle(request: VehicleRequest): ApiResponse<VehicleResponse>
    suspend fun updateVehicle(id: Long, request: VehicleRequest): ApiResponse<VehicleResponse>
    suspend fun deleteVehicle(id: Long): ApiResponse<Boolean>
    suspend fun checkVehicleExists(name: String, groupId: Long?): ApiResponse<Boolean>
    suspend fun checkVehicleGroupExists(name: String): ApiResponse<Boolean>

    // Role
    suspend fun getRoles(page: Int = 0, size: Int = 20): ApiResponse<PaginatedResponse<RoleResponse>>
    suspend fun createRole(request: RoleRequest): ApiResponse<RoleResponse>
    suspend fun updateRole(id: Long, request: RoleRequest): ApiResponse<RoleResponse>
    suspend fun deleteRole(id: Long): ApiResponse<Boolean>
    suspend fun checkRoleExists(name: String): ApiResponse<Boolean>

    // Menu
    suspend fun getMenus(page: Int = 0, size: Int = 20): ApiResponse<PaginatedResponse<MenuResponse>>
    suspend fun createMenu(request: MenuRequest): ApiResponse<MenuResponse>
    suspend fun updateMenu(id: Long, request: MenuRequest): ApiResponse<MenuResponse>
    suspend fun deleteMenu(id: Long): ApiResponse<Boolean>
    suspend fun checkMenuExists(name: String): ApiResponse<Boolean>

    // Menu Items
    suspend fun getMenuItems(menuId: Long, page: Int = 0, size: Int = 20): ApiResponse<PaginatedResponse<MenuItemResponse>>
    suspend fun getMenuItem(id: String): ApiResponse<MenuItemResponse>
    suspend fun createMenuItem(request: MenuItemRequest): ApiResponse<MenuItemResponse>
    suspend fun updateMenuItem(id: Long, request: MenuItemRequest): ApiResponse<MenuItemResponse>
    suspend fun deleteMenuItem(id: Long): ApiResponse<Boolean>
    suspend fun checkMenuItemExists(name: String): ApiResponse<Boolean>
    suspend fun checkCategoryExists(groupId: Long, name: String): ApiResponse<Boolean>
    suspend fun checkCategoryGroupExists(name: String): ApiResponse<Boolean>

    // Restaurant menu masters
    suspend fun getMasterMenus(): ApiResponse<List<Menu>>
    suspend fun createMasterMenu(request: Menu): ApiResponse<Menu>
    suspend fun updateMasterMenu(id: String, request: Menu): ApiResponse<Boolean>
    suspend fun deleteMasterMenu(id: String): ApiResponse<Boolean>
    suspend fun checkMasterMenuExists(name: String): ApiResponse<Boolean>
    suspend fun getNextMasterMenuCode(): ApiResponse<Map<String, String>>
    suspend fun getMasterMenuOrder(): ApiResponse<Map<String, Long>>

    suspend fun getMasterMenuItems(): ApiResponse<List<TblMenuItemResponse>>
    suspend fun createMasterMenuItem(request: TblMenuItemRequest): ApiResponse<TblMenuItemResponse>
    suspend fun updateMasterMenuItem(id: String, request: TblMenuItemRequest): ApiResponse<Boolean>
    suspend fun deleteMasterMenuItem(id: String): ApiResponse<Boolean>
    suspend fun deleteMasterMenuItemForBatch(id: String): ApiResponse<Boolean>
    suspend fun checkMasterMenuItemExists(name: String): ApiResponse<Boolean>
    suspend fun getNextMasterMenuItemCode(): ApiResponse<Map<String, String>>
    suspend fun getMasterMenuItemOrder(): ApiResponse<Map<String, Long>>
    suspend fun importMasterMenuItems(fileName: String, bytes: ByteArray): ApiResponse<String>

    suspend fun getMasterMenuCategories(): ApiResponse<List<MenuCategoryResponse>>
    suspend fun createMasterMenuCategory(request: MenuCategoryRequest): ApiResponse<MenuCategoryResponse>
    suspend fun updateMasterMenuCategory(id: String, request: MenuCategoryRequest): ApiResponse<Boolean>
    suspend fun deleteMasterMenuCategory(id: String): ApiResponse<Boolean>
    suspend fun checkMasterMenuCategoryExists(groupId: String, name: String): ApiResponse<Boolean>
    suspend fun getNextMasterMenuCategoryCode(): ApiResponse<Map<String, String>>
    suspend fun getMasterMenuCategoryOrder(): ApiResponse<Map<String, Long>>

    suspend fun getItemCategoryGroups(): ApiResponse<List<TblInvItemCategoryGroup>>
    suspend fun createItemCategoryGroup(request: TblInvItemCategoryGroup): ApiResponse<TblInvItemCategoryGroup>
    suspend fun updateItemCategoryGroup(id: String, request: TblInvItemCategoryGroup): ApiResponse<Boolean>
    suspend fun deleteItemCategoryGroup(id: String): ApiResponse<Boolean>
    suspend fun checkItemCategoryGroupExists(name: String): ApiResponse<Boolean>
    suspend fun getNextItemCategoryGroupCode(): ApiResponse<Map<String, String>>
    suspend fun getItemCategoryGroupOrder(): ApiResponse<Map<String, Long>>

    suspend fun getKitchenCategories(): ApiResponse<List<KitchenCategory>>

    // Counter
    suspend fun getCounters(branchId: Long? = null): ApiResponse<List<CounterResponse>>
    suspend fun createCounter(request: CounterRequest): ApiResponse<CounterResponse>
    suspend fun updateCounter(id: Long, request: CounterRequest): ApiResponse<CounterResponse>
    suspend fun deleteCounter(id: Long): ApiResponse<Boolean>
    suspend fun checkCounterExists(name: String): ApiResponse<Boolean>

    // Dashboard
    suspend fun getDashboardStats(): ApiResponse<DashboardStats>
    suspend fun getSalesReport(fromDate: String, toDate: String, branchId: Long? = null): ApiResponse<List<SalesDetailsReportResponse>>
    suspend fun getWeeklySales(): ApiResponse<List<WeeklySalesData>>
    suspend fun getPayModeAmountApp(): ApiResponse<List<PaymentModeData>>
    suspend fun getStockReport(branchId: Long? = null, godownId: Long? = null): ApiResponse<List<StockReportItem>>
    suspend fun getOutstandingReport(): ApiResponse<List<OutstandingReportItem>>

    // Notifications
    suspend fun getNotifications(page: Int = 0, size: Int = 20): ApiResponse<PaginatedResponse<NotificationResponse>>
    suspend fun markNotificationRead(id: Long): ApiResponse<Boolean>
    suspend fun markAllNotificationsRead(): ApiResponse<Boolean>

    // Backup/Sync
    suspend fun triggerBackup(): ApiResponse<BackupResponse>
    suspend fun getBackupStatus(): ApiResponse<BackupStatusResponse>
    suspend fun getLastSyncTimestamp(): ApiResponse<Long>
}