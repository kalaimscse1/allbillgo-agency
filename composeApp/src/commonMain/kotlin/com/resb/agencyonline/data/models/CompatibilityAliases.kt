package com.resb.agencyonline.data.models

import kotlinx.serialization.Serializable

@Serializable
data class PaginatedResponse<T>(
    val content: List<T> = emptyList(),
    val pageNumber: Int = 0,
    val pageSize: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0,
    val first: Boolean = true,
    val last: Boolean = true,
    val empty: Boolean = true
)

@Serializable
data class DashboardStats(
    val totalSales: Double = 0.0,
    val totalOrders: Int = 0,
    val totalExpenses: Double = 0.0,
    val cashSales: Double = 0.0,
    val creditSales: Double = 0.0,
    val cardSales: Double = 0.0,
    val upiSales: Double = 0.0,
    val totalPurchases: Double = 0.0,
    val totalReceivable: Double = 0.0,
    val totalOutstanding: Double = 0.0,
    val todaySales: Double = 0.0,
    val todayCollections: Double = 0.0,
    val totalCustomers: Int = 0,
    val lowStockItems: Int = 0
)

@Serializable
data class WeeklySalesData(
    val date: String = "",
    val totalSales: Double = 0.0,
    val cashSales: Double = 0.0,
    val creditSales: Double = 0.0,
    val cardSales: Double = 0.0,
    val upiSales: Double = 0.0
)

@Serializable
data class SalesReportItem(
    val invoiceNo: String = "",
    val invoiceDate: String = "",
    val customerName: String = "",
    val amount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val discountAmount: Double = 0.0,
    val netAmount: Double = 0.0,
    val date: String = "",
    val totalSales: Double = 0.0,
    val totalTransactions: Int = 0,
    val cashSales: Double = 0.0,
    val creditSales: Double = 0.0,
    val cardSales: Double = 0.0,
    val upiSales: Double = 0.0
)

@Serializable
data class StockReportItem(
    val productId: String = "",
    val productName: String = "",
    val godownId: String = "",
    val godownName: String = "",
    val currentStock: Double = 0.0,
    val minStockLevel: Double = 0.0,
    val maxStockLevel: Double = 0.0
)

@Serializable
data class OutstandingReportItem(
    val partyId: String = "",
    val partyName: String = "",
    val partyType: String = "",
    val outstandingAmount: Double = 0.0,
    val creditLimit: Double = 0.0,
    val creditDays: Long = 0
)

typealias TransactionResponse = InvTransactionResponse
typealias PhysicalStockResponse = InvPhysicalStockResponse
typealias LedgerEntryResponse = TblLedgerDetailsIdResponse
typealias VoucherTypeResponse = VoucherResponse
typealias StaffRequest = TblStaffRequest
typealias BranchRequest = TblBranchRequest
typealias CustomerResponse = TblCustomer
typealias CustomerRequest = TblCustomer
typealias TaxResponse = Tax
typealias TaxRequest = Tax
typealias UnitResponse = TblUnit
typealias UnitRequest = TblUnit
typealias CategoryResponse = TblGroupDetails
typealias CategoryRequest = TblGroupRequest
typealias AreaResponse = TblInvAreaResponse
typealias AreaRequest = TblInvAreaRequest
typealias VoucherResponse = TblVoucherResponse
typealias VoucherRequest = TblVoucherRequest
typealias CounterResponse = TblCounter
typealias CounterRequest = TblCounter
typealias RoleResponse = Role
typealias RoleRequest = Role
typealias MenuResponse = Menu
typealias MenuRequest = Menu
typealias MenuItemResponse = TblMenuItemResponse
typealias MenuItemRequest = TblMenuItemRequest

val TblCustomer.id: Long get() = customer_id.toLongOrNull() ?: 0L
val TblCustomer.customerName: String get() = customer_name
val TblCustomer.email: String get() = email_address
val TblCustomer.areaName: String? get() = place.ifBlank { null }
val TblCustomer.customerGroupName: String? get() = customer_group_id.ifBlank { null }
val TblCustomer.customerGroupId: Long get() = customer_group_id.toLongOrNull() ?: 0L
val TblCustomer.creditLimit: Double get() = 0.0
val TblCustomer.creditDays: Int get() = 0
val TblCustomer.outstandingAmount: Double get() = 0.0
val TblCustomer.contactNo: String get() = contact_no
val TblCustomer.address: String get() = address
val TblCustomer.gstNumber: String get() = gst_no
val TblCustomer.areaId: Long get() = 0L
val TblCustomer.isActive: Boolean get() = is_active

val CustomerGroup.id: Long get() = customer_group_id.toLongOrNull() ?: 0L
val CustomerGroup.customerGroupId: Long get() = customer_group_id.toLongOrNull() ?: 0L
val CustomerGroup.customerGroupName: String get() = group_name

val TblInvAreaResponse.id: Long get() = area_id.toLongOrNull() ?: 0L
val TblInvAreaResponse.areaName: String get() = area_name
val TblInvAreaResponse.areaGroupId: Long get() = area_group.area_group_id.toLongOrNull() ?: 0L
val TblInvAreaResponse.isActive: Boolean get() = true
val TblInvAreaGroup.id: Long get() = area_group_id.toLongOrNull() ?: 0L
val TblInvAreaGroup.areaGroupName: String get() = area_group_name

val DayCloseResponse.closeDate: String get() = s_date
val DayCloseResponse.totalSales: Double get() = total_sales
val DayCloseResponse.staffName: String get() = staff.staff_name
val DayCloseResponse.branchName: String get() = ""
val DayCloseResponse.totalCollections: Double get() = cash_counted
val DayCloseResponse.totalExpenses: Double get() = 0.0
val DayCloseResponse.status: String get() = if (is_closed) "Closed" else "Open"
val DayCloseResponse.cashInHand: Double get() = cash_counted

val TblLedgerDetailsIdResponse.id: Long get() = ledger_details_id
val TblLedgerDetailsIdResponse.transactionDate: String get() = date
val TblLedgerDetailsIdResponse.ledgerName: String get() = ledger.ledger_name
val TblLedgerDetailsIdResponse.customerName: String get() = party.ledger_name
val TblLedgerDetailsIdResponse.transactionType: String get() = purpose
val TblLedgerDetailsIdResponse.debitAmount: Double get() = amount_in
val TblLedgerDetailsIdResponse.creditAmount: Double get() = amount_out
val TblLedgerDetailsIdResponse.balance: Double get() = amount_in - amount_out
val TblLedgerDetailsIdResponse.narration: String get() = member

val Scheme.id: Long get() = scheme_id.toLongOrNull() ?: 0L
val Scheme.schemeName: String get() = scheme_name
val Scheme.schemeCode: String get() = scheme_id
val Scheme.description: String get() = full_name
val Scheme.isActive: Boolean get() = is_active
val Scheme.startDate: String get() = ""
val Scheme.endDate: String get() = ""

val SchemeDetailsResponse.productName: String get() = item?.menu_item_name ?: ""
val SchemeDetailsResponse.discountPercent: Double get() = discount
val SchemeDetailsResponse.minQty: Double get() = freeQty

val TblCounter.id: Long get() = counter_id.toLongOrNull() ?: 0L
val TblCounter.counterName: String get() = counter_name
val TblCounter.branchName: String get() = ""
val TblCounter.branchId: Long get() = 0L
val TblCounter.isActive: Boolean get() = is_active

val Role.id: String get() = role_id
val Role.roleName: String get() = role
val Role.isActive: Boolean get() = is_active

val Menu.id: String get() = menu_id
val Menu.menuName: String get() = menu_name
val Menu.isActive: Boolean get() = is_active

val TblMenuItemResponse.id: String get() = menu_item_id
val TblMenuItemResponse.menuItemName: String get() = menu_item_name
val TblMenuItemResponse.categoryName: String get() = item_cat_name
val TblMenuItemResponse.price: Double get() = rate
val TblMenuItemResponse.isActive: Boolean get() = is_active != 0L
val TblMenuItemResponse.isVeg: Boolean get() = true
val TblMenuItemResponse.categoryId: String get() = item_cat_id
val TblMenuItemResponse.description: String? get() = item_specification.ifBlank { null }
val TblMenuItemResponse.imageUrl: String? get() = image.ifBlank { null }
val TblMenuItemResponse.sortOrder: Int get() = order_by.toInt()

val TblGroupDetails.id: String get() = group_id
val TblGroupDetails.groupName: String get() = group_name
val TblGroupDetails.categoryName: String get() = group_name
val TblGroupDetails.isActive: Boolean get() = is_active

val TblUnit.id: String get() = unit_id
val TblUnit.unitName: String get() = unit_name

val Tax.id: String get() = tax_id
val Tax.taxName: String get() = tax_name
val Tax.taxPercent: Double get() = tax_per
val Tax.isActive: Boolean get() = is_active

val TblGodown.id: String get() = godown_id
val TblGodown.godownName: String get() = godown_name
val TblGodown.isActive: Boolean get() = is_active

val TblVoucherResponse.id: String get() = voucher_id
val TblVoucherResponse.voucherName: String get() = voucher_name
val TblVoucherResponse.voucherCode: String get() = voucher_prefix
val TblVoucherResponse.prefix: String get() = voucher_prefix
val TblVoucherResponse.voucherType: String get() = voucher_type
val TblVoucherResponse.currentNumber: String get() = starting_no

val TblStaff.id: String get() = staff_id
val TblStaff.staffName: String get() = staff_name
val TblStaff.roleName: String get() = role
val TblStaff.isActive: Boolean get() = is_active != 0L

val VehicleResponse.id: String get() = vehicle_id
val VehicleResponse.vehicleName: String get() = vehicle_name
val VehicleResponse.vehicleGroupId: String get() = vehicle_group.vehicle_group_id

val TblLedgerDetailsResponse.id: String get() = ledger_id
val TblLedgerDetailsResponse.ledgerName: String get() = ledger_name
val TblLedgerDetailsResponse.contactNo: String get() = contact_no
val TblLedgerDetailsResponse.openingBalance: Double get() = opening_balance.toDoubleOrNull() ?: 0.0
val TblLedgerDetailsResponse.creditLimit: Double get() = 0.0
val TblLedgerDetailsResponse.creditDays: Int get() = 0
val TblLedgerDetailsResponse.outstandingAmount: Double get() = 0.0
val BranchResponse.id: Long get() = branch_code.toLongOrNull() ?: 0L
val BranchResponse.branchName: String get() = company_name

val InvPhysicalStockResponse.physicalStockId: Long get() = physical_stock_id
val InvPhysicalStockResponse.physicalStockDate: String get() = physical_date
val InvPhysicalStockResponse.branchName: String get() = ""
val InvPhysicalStockResponse.godownName: String get() = godown.godown_name
val InvPhysicalStockResponse.narration: String get() = purpose
val InvPhysicalStockResponse.status: String get() = if (is_active) "Active" else "Inactive"
val InvPhysicalStockResponse.branchId: Long get() = 0L
val InvPhysicalStockResponse.godownId: Long get() = godown.godown_id.toLongOrNull() ?: 0L
val InvPhysicalStockResponse.id: Long get() = physical_stock_id

val InvTransactionResponse.id: String get() = transactionId ?: ""
val InvTransactionResponse.transactionCode: String get() = transactionId ?: ""
val InvTransactionResponse.transactionType: String get() = categoryGroup ?: ""
val InvTransactionResponse.status: String get() = if (status == true) "Active" else "Inactive"
val InvTransactionResponse.branchName: String get() = ""
val InvTransactionResponse.godownId: Long? get() = null
val InvTransactionResponse.partyId: Long? get() = null
val InvTransactionResponse.branchId: Long? get() = null
val InvTransactionResponse.transactionDate: String get() = ""
val InvTransactionResponse.narration: String get() = narration1 ?: ""
val InvTransactionResponse.totalAmount: Double get() = 0.0
val InvTransactionResponse.taxAmount: Double get() = 0.0
val InvTransactionResponse.discountAmount: Double get() = 0.0
val InvTransactionResponse.roundOff: Double get() = 0.0
val InvTransactionResponse.netAmount: Double get() = 0.0

val TblStaffResponse.id: String get() = staff_id
val TblStaffResponse.staffName: String get() = staff_name
val TblStaffResponse.roleName: String get() = role
val TblStaffResponse.isActive: Boolean get() = is_active != 0L
val TblStaffResponse.email: String get() = user_name
val TblStaffResponse.phone: String get() = contact_no
val TblStaffResponse.roleId: String get() = role_id
val TblStaffResponse.counterId: String get() = counter_id
val TblStaffResponse.areaId: Long get() = area_id
val TblStaffResponse.godownId: String get() = godown_id

val Role.permissions: List<String> get() = emptyList()
val Role.description: String get() = ""

val TblVoucherResponse.counterId: Long get() = counter.counter_id.toLongOrNull() ?: 0L
val TblVoucherResponse.counterName: String get() = counter.counter_name
val TblVoucherResponse.isActive: Boolean get() = is_active
val TblVoucherResponse.voucherId: String get() = voucher_id
val TblVoucherResponse.startingNumber: String get() = starting_no

val VehicleResponse.vehicleNumber: String get() = vehicle_no
val VehicleResponse.vehicleGroupName: String get() = vehicle_group.group_name
val VehicleResponse.capacity: Double get() = 0.0
val VehicleResponse.driverName: String get() = ""
val VehicleResponse.driverContact: String get() = ""
val VehicleResponse.isActive: Boolean get() = is_active

val RestaurantProfile.companyName: String get() = company_name

val InvProductMasterResponse.id: String get() = product_master_id
val InvProductMasterResponse.productName: String get() = description
val InvProductMasterResponse.productCode: String? get() = product_no
val InvProductMasterResponse.categoryId: Long? get() = item.item_cat_id.toLongOrNull()
val InvProductMasterResponse.groupId: Long? get() = null
val InvProductMasterResponse.unitId: Long? get() = item.unit_id.toLongOrNull()
val InvProductMasterResponse.hsnCode: String? get() = item.hsn_code
val InvProductMasterResponse.gstPercent: Double get() = item.tax_percentage.toDoubleOrNull() ?: 0.0
val InvProductMasterResponse.isBatchWise: Boolean get() = false
val InvProductMasterResponse.isExpiryDate: Boolean get() = false
val InvProductMasterResponse.minStockLevel: Double get() = item.min_stock.toDouble()
val InvProductMasterResponse.maxStockLevel: Double get() = 0.0
val InvProductMasterResponse.reorderLevel: Double get() = 0.0
val InvProductMasterResponse.isActive: Boolean get() = is_active
val InvProductMasterResponse.categoryName: String get() = item.item_cat_name
val InvProductMasterResponse.groupName: String get() = ""
val InvProductMasterResponse.unitName: String get() = item.unit_name

val InvTransactionDetailsResponse.productId: String get() = ""
val InvTransactionDetailsResponse.productName: String? get() = name
val InvTransactionDetailsResponse.quantity: Double get() = percentage ?: 0.0
val InvTransactionDetailsResponse.rate: Double get() = percentage ?: 0.0
val InvTransactionDetailsResponse.taxAmount: Double get() = 0.0
val InvTransactionDetailsResponse.discountAmount: Double get() = 0.0

val InvProductDetailsResponse.saleRate: Double get() = 0.0
val InvProductDetailsResponse.purchaseRate: Double get() = 0.0
val InvProductDetailsResponse.currentStock: Double get() = bagin - bagout

val InvPhysicalStockProductResponse.productId: String get() = product.product_master_id
val InvPhysicalStockProductResponse.productName: String? get() = product.description.ifBlank { null }
val InvPhysicalStockProductResponse.systemQty: Double get() = bagin
val InvPhysicalStockProductResponse.physicalQty: Double get() = bagout
val InvPhysicalStockProductResponse.differenceQty: Double get() = bagout - bagin

val StockReportItem.id: String get() = productId
val StockReportItem.availableStock: Double get() = currentStock
val StockReportItem.valuation: Double get() = currentStock
val StockReportItem.minStock: Double get() = minStockLevel
val StockReportItem.maxStock: Double get() = maxStockLevel
val StockReportItem.categoryName: String get() = ""

val OutstandingReportItem.lastTransactionDate: String get() = ""
