package com.resb.agencyonline.data.models

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull


// Base API Response wrapper
   
@Serializable
data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
    val errors: List<String>? = null
)

// Auth Models
   
@Serializable
data class LoginRequest(
    val companyCode: String,
    val user_name: String,
    val password: String,
    val last_login: String? = null,
    val deviceId: String? = null,
    val fcmToken: String? = null,
)

   
@Serializable
data class LoginResponse(
    val token: String,
    val staff: TblStaff,
)

@Serializable
data class TblAuditingRequest(
    var slno: Long=0,
    var id:String,
    var modify_date:String,
    var modify_time:String,
    var groups:String,
    var counter_id:String,
    var user_id:String,
    var created_date:String,
    var member:String,
    var member_id:String,
    var narration:String,
    var credit:Double,
    var debit:Double
)

@Serializable
data class TblAuditingResponse(
    var slno: Long=0,
    var id:String,
    var modify_date:String,
    var modify_time:String,
    var groups:String,
    var counter:TblCounter,
    var user:TblStaff,
    var created_date:String,
    var member:String,
    var member_id:String,
    var narration:String,
    var credit:Double,
    var debit:Double
)
@Serializable
data class TblBatchResponse(
    var batch_id: String,
    var item:MenuItem,
    var batch_number:String,
    var expiry_date:String,
    var mrp_rate:Double,
    var purchase_rate:Double,
    var cost_rate:Double,
    var sales_rate:Double,
    var purchase_tax:Double,
    var complement:String,
    var design:Double,
    var ledger:TblLedgerDetailsResponse,
    var stock_qty:Double,
    var is_active:Boolean
)

@Serializable
data class TblBatchRequest(
    var batch_id: String,
    var item_id: String,
    var batch_number:String,
    var expiry_date:String,
    var mrp_rate:Double,
    var purchase_rate:Double,
    var cost_rate:Double,
    var sales_rate:Double,
    var purchase_tax:Double,
    var complement:String,
    var design:Double,
    var ledger_id:String,
    var stock_qty:Double,
    var is_active:Boolean=true
)

@Serializable
data class TblBillnoid(
    var billnoid: String,
    var billno: String,
    var ledger_id: String,
    var bill_date: String,
    var member: String,
    var member_id: String,
    var due_days: Int,
    var amount: Double,
    var due_amount: Double
)

@Serializable
data class TblBillAmount(
    var billnoid: String = "",
    var ledger_id: Double = 0.0,
    var date: String = "",
    var member: String = "",
    var member_id: String = "",
    var bill_no: String = "",
    var amount_in: Double = 0.0,
    var amount_out: Double = 0.0
)
/**
 * Response model for branch information - simple version for branch switcher
 */
@Serializable
data class BranchResponse(
    val branch_code: String,

    val company_name: String
)

/**
 * Request model for creating a branch
 */
@Serializable
data class TblBranchRequest(
    var branch_code: String,
    var companyMasterCode: String,
    var company_name: String,
    var owner_name: String,
    var address1: String,
    var address2: String,
    var place: String,
    var pincode: String,
    var contact_no: String,
    var mail_id: String,
    var country: String,
    var state: String,
    var year: String,
    var database_name: String,
    var order_plan: String,
    var install_date: String,
    var subscription_days: Long,
    var expiry_date: String,
    var is_block: Boolean = false
)

/**
 * Response model for branch information - full version from API
 */
@Serializable
data class TblBranchResponse(
    var branch_code: String,
    var companyMaster: TblCompanyMaster,
    var company_name: String,
    var owner_name: String,
    var address1: String,
    var address2: String,
    var place: String,
    var pincode: String,
    var contact_no: String,
    var mail_id: String,
    var country: String,
    var state: String,
    var year: String,
    var database_name: String,
    var order_plan: String,
    var install_date: String,
    var subscription_days: Long,
    var expiry_date: String,
    var is_block: Boolean
)

@Serializable
data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String
)

@Serializable
data class Counters(
    val id: Long,
    val name: String,
    val code: String, // e.g., "C1", "C2"
    val description: String = "",
    val isActive: Boolean = true,
    val location: String = "",
    val staffAssigned: String = ""
)

@Serializable
data class CounterSession(
    val counterId: Long,
    val counterCode: String,
    val sessionId: String,
    val startTime: Long,
    val endTime: Long? = null,
    val totalOrders: Int = 0,
    val totalAmount: Double = 0.0,
    val isActive: Boolean = true
)

@Serializable
data class TblCounter(
    var counter_id: String,
    var counter_name: String,
    var ip_address: String,
    var is_active: Boolean
)


@Serializable
data class CountryResponse<T>(
    val error: Boolean,
    val msg: String,
    val data: List<T>
)
@Serializable
data class CountryRes(
    val error: Boolean,
    val msg: String,
    val data: Dial
)

@Serializable
data class Country(
    val name: String,
    val iso2: String,
    val iso3: String,
    val states: List<State>
)

@Serializable
data class State(
    val name: String,
    val state_code: String?
)

@Serializable
data class Dial(
    val name: String,
    val code: String,
    val dial_code: String
)

@Serializable
data class Countries(
    val country : String
)
@Serializable
data class Customer(
    val customer_id: Long,
    val customer_name: String,
    val customer_phone: String,
    val customer_email: String? = null,
    val customer_address: String? = null,
    val created_date: String,
    val is_active: Boolean = true
)

@Serializable
data class CustomerSearchResponse(
    val success: Boolean,
    val message: String,
    val data: List<Customer>
)

@Serializable
data class CreateCustomerRequest(
    val customer_name: String,
    val customer_phone: String,
    val customer_email: String? = null,
    val customer_address: String? = null
)

@Serializable
data class CreateCustomerResponse(
    val success: Boolean,
    val message: String,
    val data: Customer?
)


@Serializable
data class TblCustomer(
    var customer_id: String,
    var customer_name: String,
    var contact_no: String,
    var address: String,
    var email_address: String,
    var gst_no: String,
    var igst_status: Boolean,
    var is_active: Boolean,
    var place:String,
    var order:Int,
    var tamiltext: String,
    var customer_group_id: String
)

@Serializable
data class TblCustomerInfoResponse(
    var customer_info_id: Long = 0,
    var customer: TblCustomer,
    var address: String,
    var contact_no: String,
    var is_active: Boolean = true
)

@Serializable
data class TblCustomerInfoRequest(
    var customer_info_id: Long = 0,
    var customer_id: String,
    var address: String,
    var contact_no: String,
    var is_active: Boolean = true
)

@Serializable
data class CustomerGroup(
    var customer_group_id: String = "",
    var group_name: String = "",
    var fullname: String = "",
    var tamiltext: String = "",
    var order: Int = 0
)

@Serializable
data class CustomerDetails(
    var customer_id: String,
    var ledger_id: String,
    var date: String,
    var member: String,
    var member_id: String,
    var bill_no: String,
    var purpose: String,
    var amount_in: Double,
    var amount_out: Double
)
@Serializable
data class DayAnalysisReportResponse(
    val reportDate: String,
    val period: String,
    val executiveSummary: DayAnalysisExecutiveSummary,
    val salesAnalysis: DayAnalysisSalesAnalysis,
    val gstSummary: List<DayAnalysisGstRow>,
    val purchaseAnalysis: DayAnalysisPurchaseAnalysis,
    val receiptsAndPayments: DayAnalysisReceiptPayment,
    val expenseAnalysis: List<DayAnalysisAmountRow>,
    val itemCategoryPerformance: List<DayAnalysisCategoryRow>,
    val cashDrawerReconciliation: DayAnalysisCashDrawer,
    val userCounterAnalysis: List<DayAnalysisUserCounterRow>,
    val stockMovement: DayAnalysisStockMovement,
    val exceptionsAndAudit: List<DayAnalysisExceptionRow>,
    val dayClosingChecklist: List<DayAnalysisChecklistRow>,
    val recommendedKpis: DayAnalysisKpis
)

@Serializable
data class DayAnalysisExecutiveSummary(
    val totalSales: Double,
    val salesBills: Int,
    val salesReturn: Double,
    val returnVouchers: Int,
    val netSales: Double,
    val netBillCount: Int,
    val purchase: Double,
    val purchaseBills: Int,
    val receipts: Double,
    val payments: Double,
    val cashClosing: Double,
    val upiClosing: Double
)

@Serializable
data class DayAnalysisPaymentModeRow(
    val paymentMode: String,
    val amount: Double,
    val share: Double
)

@Serializable
data class DayAnalysisSalesAnalysis(
    val grossTaxableValue: Double,
    val cgst: Double,
    val sgst: Double,
    val grossInvoiceTotal: Double,
    val otherChargesOrRounding: Double,
    val totalSales: Double,
    val salesReturn: Double,
    val netSales: Double,
    val paymentModes: List<DayAnalysisPaymentModeRow>
)

@Serializable
data class DayAnalysisGstRow(
    val gstSlab: String,
    val taxableValue: Double,
    val cgst: Double,
    val sgst: Double,
    val totalTax: Double
)

@Serializable
data class DayAnalysisPurchaseAnalysis(
    val purchaseInvoices: Int,
    val purchaseValueInclTax: Double,
    val purchaseReturns: Double,
    val netPurchase: Double,
    val supplierPaymentsMadeToday: Double,
    val outstandingSupplierBalanceMovement: Double
)

@Serializable
data class DayAnalysisReceiptPayment(
    val receipts: List<DayAnalysisAmountRow>,
    val payments: List<DayAnalysisAmountRow>,
    val totalReceipts: Double,
    val totalPayments: Double
)

@Serializable
data class DayAnalysisAmountRow(
    val particular: String,
    val amount: Double
)

@Serializable
data class DayAnalysisCategoryRow(
    val category: String,
    val qtySold: Double,
    val salesValue: Double,
    val grossMargin: Double
)

@Serializable
data class DayAnalysisCashDrawer(
    val openingCash: Double,
    val cashSales: Double,
    val cashReceivedAgainstOldDues: Double,
    val cashExpensesOrPayouts: Double,
    val cashDepositedToBank: Double,
    val expectedClosingCash: Double,
    val countedClosingCash: Double,
    val variance: Double
)

@Serializable
data class DayAnalysisUserCounterRow(
    val userOrCounter: String,
    val bills: Int,
    val sales: Double,
    val returns: Double,
    val voids: Int
)

@Serializable
data class DayAnalysisStockMovement(
    val itemsSold: Double,
    val purchaseInward: Double,
    val salesReturnInward: Double,
    val lowStockItems: Int,
    val outOfStockItems: Int,
    val nearExpiryBatches: Int,
    val negativeStockItems: Int
)

@Serializable
data class DayAnalysisExceptionRow(
    val checkName: String,
    val result: String,
    val suggestedAction: String
)

@Serializable
data class DayAnalysisChecklistRow(
    val task: String,
    val status: String
)

@Serializable
data class DayAnalysisKpis(
    val netSales: Double,
    val billCount: Int,
    val averageBillValue: Double,
    val grossProfit: Double,
    val discountPercent: Double,
    val salesReturnPercent: Double,
    val receivablesCollected: Double,
    val payablesPaid: Double,
    val expensePercent: Double,
    val cashVariance: Double,
    val voidCount: Int,
    val lowStockItemCount: Int,
    val negativeStockItemCount: Int
)

@Serializable
data class DayCloseResponse(
    var slno: Long=0,
    var s_date:String,
    var is_closed:Boolean=false,
    var login_time :String="",
    var staff:TblStaff,
    var opening_float:Double=0.0,
    var total_sales:Double=0.0,
    var discount_total:Double=0.0,
    var taxable_amt:Double=0.0,
    var service_charge:Double=0.0,
    var net_sales:Double=0.0,
    var cash_excepted:Double=0.0,
    var cash_counted:Double=0.0,
    var created_by:String="",
    var created_at: String=""
)


@Serializable
data class DebtorRequest(
    var debtor_id: Long = 0,
    var ledger_id: String,
    var area_id: String,
    var scheme_id: String,
    var is_active: Boolean = true
)

@Serializable
data class DebtorResponse(
    var debtor_id: Long = 0,
    var ledger: TblLedgerDetailsResponse,
    var area: TblInvAreaResponse,
    var scheme: Scheme,
    var is_active: Boolean = true
)

@Serializable
data class TblInvAreaResponse(
    var area_id: String,
    var area_name: String,
    var fullname: String,
    var order_by: Long,
    var tamil_text: String,
    var area_group: TblInvAreaGroup,
    var is_active: Boolean = true
)

@Serializable
data class TblInvAreaRequest(
    var area_id: String,
    var area_name: String,
    var fullname: String,
    var order_by: Long,
    var tamil_text: String,
    var area_group_id: String,
    var is_active: Boolean = true
)

@Serializable
data class TblInvAreaGroup(
    var area_group_id: String,
    var area_group_name: String,
    var fullname: String,
    var order_by: Long,
    var tamil_text: String,
    var type: String,
    var is_active: Boolean = true
)


@Serializable
data class EmpId(
    var emp_id: String,
    var emp_name: String,
    var fullname: String,
    var order: Int,
    var posting: String
)

@Serializable
data class EmpDetails(
    var emp_id: String,
    var ledger_id: String,
    var date: String,
    var member: String,
    var member_id: String,
    var bill_no: String,
    var purpose: String,
    var amount_in: Double,
    var amount_out: Double
)


@Serializable
data class TblConfiguration(
    val config_id: Long = 0,
    val formname: String,
    val caption: String,
    val order: Long,
    val ans: Boolean
)
@Serializable
data class FormSettings(
    val form_settings_id: Long? = null,
    val form_name: String,
    val heading: String,
    val order_by: Int,
    val width: Int,
    val alignment: String
)

@Serializable
data class GeneralSettings(
    var id: Int = 1,
    var company_name_font: Int,
    var address_font: Int,
    var is_tax: Boolean,
    var is_tax_included: Boolean,
    var is_round_off: Boolean,
    var is_allowed_disc: Boolean,
    var disc_by: Int,
    var disc_amt: Double,
    var is_tendered: Boolean,
    var is_gst_summary: Boolean,
    var is_receipt: Boolean,
    var is_kot: Boolean,
    var is_logo: Boolean,
    var logo_path: String,
    var is_cess: Boolean,
    var is_delivery_charge: Boolean,
    var is_table_allowed: Boolean,
    var is_waiter_allowed: Boolean,
    var menu_show_in_time: Boolean,
    var tamil_receipt_print: Boolean,
    var logo_size: Long,
    var is_split_gst: Boolean,
    var bill_footer: String,
    var is_company_show: Boolean,
    var is_qr_show: Boolean,
    var remark1: String,
    var remark2: String,
    var business_date: String,
    var is_accounts: Boolean,
    var is_inventory: Boolean,
    var is_draft_bill: Boolean,
    var is_online: Boolean,
    var is_yearly:Boolean,
    var is_otp:Boolean,
    var secret_key:String,
    var account_key: String,
    var recipient_no:String,
    var staff_incentive_production:Boolean,

    var is_resb: Boolean
)

@Serializable
data class TblGroupNature(
    val g_nature_id: String,
    val g_nature_name: String,
    val is_active: Boolean
)

@Serializable
data class TblBankDetails(
    val ledger_id: String,
    val bank_name: String,
    val account_no: String,
    val ifsc_code: String,
    val upi_id: String
)

@Serializable
data class TblLedgerDetails(
    val ledger_id: String,
    val ledger_name: String,
    val ledger_fullname: String,
    val order_by: Int,
    val group: TblGroupDetails,
    val address: String,
    val address1: String,
    val place: String,
    val pincode: Int,
    val country: String,
    val contact_no: String,
    val email: String,
    val gst_no: String,
    val pan_no: String,
    val state_code: String,
    val state_name: String,
    val sac_code: String,
    val igst_status: String,
    val opening_balance: String,
    val due_date: String,
    val bank_details: String,
    val tamil_text: String,
    val distance: Double,
    val is_default: Boolean,
    val secondary_contact:String,
    val credit_limit: String,
    val credit_days: Long,
    val scheme :String,
    val is_active: Boolean,
    val transaction_type: String
)

@Serializable
data class TblLedgerRequest(
    val ledger_id: String,
    val ledger_name: String,
    val ledger_fullname: String,
    val order_by: Int,
    val group_id: String,
    val address: String,
    val address1: String,
    val place: String,
    val pincode: Int,
    val country: String,
    val contact_no: String,
    val email: String,
    val gst_no: String,
    val pan_no: String,
    val state_code: String,
    val state_name: String,
    val sac_code: String,
    val igst_status: String,
    val opening_balance: String,
    val due_date: String,
    val bank_details: String,
    val tamil_text: String,
    val distance: Double,
    val is_default: Boolean,
    val secondary_contact:String,
    val credit_limit:String,
    val credit_days :Long,
    val scheme: String,
    val is_active: Boolean=true,
    val transaction_type: String
)

@Serializable
data class TblGroupDetails(
    val group_id: String,
    val group_name: String,
    val group_fullname: String,
    val group_order: Int,
    val sub_group: String,
    val group_nature: String,
    val gross_profit: String,
    val tamil_text: String,
    val is_default: Boolean,
    val is_active: Boolean,
    val group_by: String
)

@Serializable
data class TblGroupRequest(
    val group_id: String,
    val group_name: String,
    val group_fullname: String,
    val group_order: Int,
    val sub_group: String,
    val group_nature: String,
    val gross_profit: String,
    val tamil_text: String,
    val is_default: Boolean,
    val is_active: Boolean,
    val group_by: String
)
@Serializable
data class GstDetails(
    var gst_id: String,
    var gst_type_id: String,
    var ledger_id: String,
    var date: String,
    var member: String,
    var member_id: String,
    var bill_no: String,
    var amount: Double,
    var cgst_per: Double,
    var cgst_amount: Double,
    var sgst_per: Double,
    var sgst_amount: Double,
    var igst_per: Double,
    var igst_amount: Double,
    var gst_per: Double,
    var gst_amount: Double,
    var narration: String
)


@Serializable
data class HsnReport(
    val hsn_code: String,
    val item_cat_name: String,
    val unit_name: String,
    val qty: Int,
    val total: Double,
    val tax_percentage: Double,
    val taxable_value: Double,
    val igst: Double,
    val cgst: Double,
    val sgst: Double
)


@Serializable
data class GSTRDOCS(
    val description: String,
    val billFrom: String,
    val billTo: String,
    val nos: Int,
    val cancelled: Int,
)

@Serializable
data class ReportGSTResponse(
    val menu_item_id: String,
    val menu_item_name: String,
    val qty: Int,
    val total: Double,
    val tax_percentage: Double,
    val tax_amount: Double,
    val sgst: Double,
    val cgst: Double,
    val igst: Double,
    val grand_total: Double,
)


@Serializable
data class TblLedgerDetailsIdResponse(
    var ledger_details_id: Long,
    var ledger:TblLedgerDetailsResponse,
    var bill_no:String,
    var date:String,
    var time:String,
    var party_member:String,
    var party:TblLedgerDetailsResponse,
    var member:String,
    var member_id:String,
    var purpose:String,
    var amount_in:Double,
    var amount_out:Double,
    var is_active:Boolean
)
@Serializable
data class TblLedgerDetailsResponse(
    val ledger_id: String,
    val ledger_name: String,
    val ledger_fullname: String,
    val order_by: Int,
    val group: TblGroupDetails,
    val address: String,
    val address1: String,
    val place: String,
    val pincode: Int,
    val country: String,
    val contact_no: String,
    val email: String,
    val gst_no: String,
    val pan_no: String,
    val state_code: String,
    val state_name: String,
    val sac_code: String,
    val igst_status: String,
    val opening_balance: String,
    val due_date: String,
    val bank_details: String,
    val tamil_text: String,
    val distance: Double,
    val is_default: Boolean,
    val secondary_contact:String,
    val credit_limits:String,
    val credit_days :Long,
    val scheme: String,
    val is_active: Boolean
)

@Serializable
data class TblLedgerDetailIdRequest(
    var ledger_details_id: Long=0,
    var id:String,
    var bill_no:String,
    var date:String,
    var time:String,
    var party_member:String,
    var party_id:String,
    var member:String,
    var member_id:String,
    var purpose: String,
    var amount_in:Double,
    var amount_out:Double,
    var is_active:Boolean=true
)

@Serializable
data class TblInvLedgerBalance(
    val id: Long = 0,
    val ledger_id: String,
    val balance: Double,
    var is_active:Boolean=true
)

@Serializable
data class TblBankDetailsResponse(
    val ledger_name: String,
    val bank_name: String,
    val account_no: String,
    val ifsc_code: String,
    val upi_id: String
)

@Serializable
data class TblBankDetailsRequest(
    val ledger_name: String,
    val bank_name: String,
    val account_no: String,
    val ifsc_code: String,
    val upi_id: String
)

@Serializable
data class MenuItem(
    val menu_item_id: String,
    val menu_item_name: String,
    val menu_item_name_tamil: String,
    val item_cat_id: String,
    val item_cat_name: String,
    val rate: Double,
    val ac_rate: Double,
    val parcel_rate: Double,
    val parcel_charge: Double,
    val tax_id: String,
    val tax_name: String,
    @Serializable(with = StringOrNumberSerializer::class)
    val tax_percentage: String,
    val cess_per: String,
    val cess_specific: Double,
    val kitchen_cat_id: Long,
    val kitchen_cat_name: String,
    val stock_maintain: String,
    val rate_lock: String,
    val unit_id: String,
    val unit_name: String,
    val min_stock: Long,
    val hsn_code: String,
    val order_by: Long,
    val is_inventory: Long,
    val is_raw: String,
    val is_available: String,
    val is_favourite: Boolean,
    val image: String = "",
    var qty: Int = 0,
    var actual_rate: Double = 0.0,
    val purchase_rate: Double,
    val discount :String,
    val location : String,
    var show_product: Boolean
) 

/**
 * MenuCategory model for grouping menu items
 * Updated to use Int for id to match backend
 */
@Serializable
data class MenuCategoryRequest(
    val item_cat_id: String,
    val item_cat_name: String,
    val order_by: String,
    val fullname: String,
    val tamil_text: String,
    val item_cat_group_id: String,
    val is_active: Boolean
)

@Serializable
data class TblInvItemCategoryGroup(
    var item_cat_group_id: String,
    var item_cat_group_name:String,
    var order_by:Long,
    var fullname:String,
    var tamil_text:String,
    var is_active:Boolean=true
)

@Serializable
data class MenuCategoryResponse(
    val item_cat_id: String,
    val item_cat_name: String,
    @Serializable(with = StringOrNumberSerializer::class)
    val order_by: String,
    val fullname: String,
    val tamil_text: String,
    val item_cat_group: TblInvItemCategoryGroup,
    val is_active: Boolean
)

@Serializable
data class TblMenuItemRequest(
    var menu_item_id: String,
    var menu_item_code:String,
    var menu_item_name:String,
    var item_specification:String,
    var weight:Double,
    var menu_item_name_tamil:String,
    var menu_id:String,
    var item_cat_id:String,
    var image:String,
    var rate:Double,
    var ac_rate:Double,
    var parcel_rate:Double,
    var food_cost:Double,
    var parcel_charge:Double,
    var tax_id:String,
    var kitchen_cat_id:Long,
    var is_available:String,
    var preparation_time:Long,
    var is_favourite:Boolean,
    var stock_maintain:String,
    var rate_lock:String,
    var unit_id:String,
    var min_stock:Long,
    var hsn_code:String,
    var order_by:Long,
    var is_inventory:Long,
    var is_raw:String,
    var cess_specific:Double,
    var expiry_lock:Boolean,
    var mrp_rate:Double,
    var show_product:Boolean,
    val purchase_rate: Double,
    val discount :String,
    val location : String,
    var is_active:Long
)

@Serializable
data class TblMenuItemResponse(
    var menu_item_id: String,
    var menu_item_code: String,
    var item_specification: String,
    var food_cost: Double,
    var weight: Double,
    var menu_item_name: String,
    var menu_item_name_tamil: String,
    var menu_id: String,
    var menu_name: String,
    var item_cat_id: String,
    var item_cat_name: String,
    var image: String,
    var rate: Double,
    var ac_rate: Double,
    var parcel_rate: Double,
    var parcel_charge: Double,
    var tax_id: String,
    var tax_name: String,
    @Serializable(with = StringOrNumberSerializer::class)
    var tax_percentage: String,
    var kitchen_cat_id: Long,
    var kitchen_cat_name: String,
    var is_available: String,
    var preparation_time: Long,
    var is_favourite: Boolean,
    var stock_maintain: String,
    var rate_lock: String,
    var unit_id: String,
    var unit_name: String,
    var min_stock: Long,
    var hsn_code: String,
    var order_by: Long,
    var is_inventory: Long,
    var is_raw: String,
    var cess_per: String,
    var cess_specific: Double,
    var is_active: Long,
    var qty: Int = 0,
    var actual_rate: Double = 0.0,
    var show_product: Boolean,
    var expiry_lock:Boolean,
    var mrp_rate:Double,    val purchase_rate: Double,
    val discount :String,
    val location : String,

    var item_cat_group: TblInvItemCategoryGroup? = null
)

@Serializable
data class TblUnit(
    var unit_id: String,
    var unit_name: String,
    var fullname: String,
    var first_unit: Long =0,
    var second_unit: Long =0,
    var conversion: Long =1,
    var tamil_text: String = "",
    var order_by: Long=0,
    var is_active: Long
)

@Serializable
data class KitchenCategory(
    val kitchen_cat_id: Long,
    val kitchen_cat_name: String,
    val is_active: Long
)

@Serializable
data class InvLedgerMaster(
    val ledgerId: String?,
    val ledgerCode: String?,
    val ledgerName: String?,
    val address1: String?,
    val address2: String?,
    val place: String?,
    val phone: String?,
    val gstNo: String?,
    val outstanding: String?,
    val rateType: String?,
    val igstStatus: String?,
    val area: String?
)


@Serializable
data class InvItemMaster(
    val itemId: String?,
    val itemCode: String?,
    val itemName: String?,
    val pkg: String?,
    val category: String?,
    val mrp: Double?,
    val batchMrp: Double?,
    val saleRate: Double?,
    val schemeRates: List<SchemeRate>?,
    val stock: Double?,
    val offer: String?,
    val unitConversion: String?,
    val stockLock: String?,
    val rateLock: String?,
    val batch :List<Batches>?
)

@Serializable
data class Batches(
    val batchNo:String,
    val stock:Double,
    val batchNumber:String
)

@Serializable
data class SchemeRate(
    val schemeId: String,
    val schemeName: String,
    val rate: Double
)


/**
 * In-memory cart item used while building a Physical Stock entry in the UI.
 * This is NOT persisted directly; it is converted to InvPhysicalStockRequest
 * (defined in Product.kt) when saving.
 */
@Serializable
data class PhysicalStockCartItem(
    val physicalStockId: Long = 0, // 0 for new items, non-zero for existing
    val item: InvItemMaster,
    val menuItemResponse: TblMenuItemResponse,
    val batchId: String,          // numeric batch PK (0 if no batch)
    val batchNumber: String,    // human-readable batch number for display
    val actualQty: Double,      // physical count entered by user
    val stockQty: Double,       // current book stock (from InvItemMaster.stock)
    val rate: Double,           // purchase / cost rate
    val salesRate: Double,
    val taxAmount: Double,
    val amount: Double,          // actualQty * rate (before tax)
    val productEntries: List<ProductEntry> = emptyList()
)

@Serializable
data class InvoiceData(
    val invoiceNo: String = "",
    val invoiceDate: String = "",
    val dueDate: String = "",

    // Customer
    val customerName: String = "",
    val customerAddress: String = "",
    val customerGstin: String = "",
    val customerPhone: String = "",

    // Line items
    val items: List<LineItem> = emptyList(),

    // Totals
    val subTotal: Double = 0.0,
    val discountAmount: Double = 0.0,
    val taxableAmount: Double = 0.0,
    val gstSummaryList: List<GstSummary> = emptyList(),
    val totalGst: Double = 0.0,
    val roundOff: Double = 0.0,
    val grandTotal: Double = 0.0,
    val amountInWords: String = "",

    // Tax regime
    val isInterState: Boolean = false
)

@Serializable
data class LineItem(
    val name: String,
    val hsnCode: String = "",
    val qty: Double = 1.0,
    val unit: String = "",
    val rate: Double = 0.0,
    val discountPct: Double = 0.0,
    val gstPct: Double = 0.0,
    val amount: Double = 0.0
)

@Serializable
data class GstSummary(
    val rate: Double,
    val taxableAmount: Double,
    val cgst: Double = 0.0,
    val sgst: Double = 0.0,
    val igst: Double = 0.0
)

@Serializable
data class InvPhysicalStockProductResponse(
    var physical_stock_product_id: Long=0,
    var product:InvProductMasterResponse,
    var ledger:TblLedgerDetailsResponse,
    var godown:TblGodown,
    var product_date:String,
    var member:String,
    var member_id:String,
    var row:String,
    var bill_no:String,
    var purpose:String,
    var bagin:Double,
    var bagout:Double,
    var is_active:Boolean=true
)

@Serializable
data class InvPhysicalStockProductRequest(
    var physical_stock_product_id: Long=0,
    var product_id: String,
    var ledger_id:String,
    var godown_id:String,
    var product_date:String,
    var member:String,
    var member_id:String,
    var row:String,
    var bill_no:String,
    var purpose:String,
    var bagin:Double,
    var bagout:Double,
    var is_active:Boolean=true
)

@Serializable
data class InvPhysicalStockResponse(
    var physical_stock_id: Long=0,
    var item:TblMenuItemResponse,
    var batch:TblBatchResponse,
    var godown:TblGodown,
    var party:TblLedgerDetailsResponse,
    var transaction:InvTransactionResponse,
    var physical_date:String,
    var member:String,
    var member_id:String,
    var bill:String,
    var purpose:String,
    var rate:Double,
    var stock:Double,
    var actual:Double,
    var sales:Double,
    var stock_weight:Double,
    var actual_weight:Double,
    var sales_weight:Double,
    var tax:Double,
    var amount:Double,
    var is_active:Boolean=true
)

@Serializable
data class InvPhysicalStockRequest(
    var physical_stock_id: Long=0,
    var item_id:String,
    var batch_id:String,
    var godown_id:String,
    var party_id:String,
    var transaction_id:String,
    var physical_date:String,
    var member:String,
    var member_id:String,
    var bill:String,
    var purpose:String,
    var rate:Double,
    var stock:Double,
    var actual:Double,
    var sales:Double,
    var stock_weight:Double,
    var actual_weight:Double,
    var sales_weight:Double,
    var tax:Double,
    var amount:Double,
    var is_active:Boolean=true
)


@Serializable
data class PurchaseMasterRequest(
    var purchase_master_id: String,
    var purchase_date:String,
    var purchase_time :String,
    var ledger_id:String,
    var invoice_no:String,
    var invoice_date :String,
    var total_qty :Double,
    var total_amount:Double,
    var total_tax:Double,
    var discount:Double,
    var net_amount:Double,
    var remarks:String,
    var godown_id:String,
    var transaction_id:String,
    var total_box:Double,
    val member_id:String,
    val member:String,
    var is_active:Long=1
)

@Serializable
data class PurchaseMasterResponse(
    var purchase_master_id: String,
    var purchase_date:String,
    var purchase_time :String,
    var ledger:TblLedgerDetailsResponse,
    var invoice_no:String,
    var invoice_date :String,
    var total_qty :Double,
    var total_amount:Double,
    var total_tax:Double,
    var discount:Double,
    var net_amount:Double,
    var remarks:String,
    var godown_id:String,
    var transaction:InvTransactionResponse,
    var total_box:Double,
    val member_id:String,
    val member:String,
    var is_active:Long=1
)

@Serializable
data class PurchaseDetailsRequest(
    var purchase_details_id: Long=0,
    var purchase_master_id:String,
    var menu_item_id:String,
    var unit_id:String,
    var qty:Double,
    var box :Double,
    var free_qty:Double,
    var mrp_rate:Double,
    var rate:Double,
    var cost:Double,
    var sales_rate:Double,
    var amount:Double,
    var discount:Double,
    var batch_id:String,
    var tax_id:String,
    var tax_amount:Double,
    var cgst_per:String,
    var cgst_amt:Double,
    var sgst_per:String,
    var sgst_amt:Double,
    var igst_per:String,
    var igst_amt:Double,
    var profit_per:Double,
    var profit_amt:Double,
    var total:Double,
    var is_active:Long=1,
    var conversion:Double=0.0,
    var total_qty:Double=0.0,
    var free_id:String="",
    var discount_per:String="",
    var scheme_per:String="",
    var scheme_amount:Double=0.0,
    var narration:String="",
    var purchase_amount:Double=0.0,
    var sales_amount:Double=0.0,
    var narration1:String="",
    var narration2:String="",
    var weight:Double=0.0
)

@Serializable
data class PurchaseDetailsResponse(
    var purchase_details_id: Long=0,
    var purchase_master:PurchaseMasterResponse,
    var menu_item:TblMenuItemResponse,
    var unit:TblUnit,
    var qty:Double,
    var box :Double,
    var free_qty:Double,
    var mrp_rate:Double,
    var rate:Double,
    var cost:Double,
    var sales_rate:Double,
    var amount:Double,
    var discount:Double,
    var batch_id:String,
    var tax:TblTax,
    var tax_amount:Double,
    var cgst_per:String,
    var cgst_amt:Double,
    var sgst_per:String,
    var sgst_amt:Double,
    var igst_per:String,
    var igst_amt:Double,
    var profit_per:Double,
    var profit_amt:Double,
    var total:Double,
    var is_active:Long=1,
    var conversion:Double=0.0,
    var total_qty:Double=0.0,
    var free_id:String="",
    var discount_per:String="",
    var scheme_per:String="",
    var scheme_amount:Double=0.0,
    var narration:String="",
    var purchase_amount:Double=0.0,
    var sales_amount:Double=0.0,
    var narration1:String="",
    var narration2:String="",
    var weight:Double=0.0
)
@Serializable
data class TblTax(
    var tax_id: String,
    var tax_name:String,
    var tax_percentage:String,
    var cess_percentage:String,
    var is_active:Boolean=true
)
@Serializable
data class PurchaseCartItem(
    val item: InvItemMaster,
    val menuItemResponse: TblMenuItemResponse,
    val batchNumber: String,
    val batchId: String = "",
    val expiryDate: String="1990-01-01",
    val boxQty: Double,
    val unitQty: Double,
    val rate: Double,
    val mrpRate: Double,
    val salesRate: Double,
    val amount: Double,
    val discount: Double = 0.0,
    val taxAmount: Double = 0.0,
    val total: Double = 0.0,
    val isNewBatch: Boolean = false,
    val productEntries: List<ProductEntry> = emptyList()
)

/** In-memory record for one serialised/IMEI product unit entered in the purchase dialog. */
@Serializable
data class ProductEntry(
    val imeiOrSerial: String,
    val model: String,
    val description: String,
    val color: String=""
)

/** Request body for the tmp_product staging table. */
@Serializable
data class TmpProductRequest(
    val purchase_master_id: String,
    val menu_item_id: String,
    val product_no: String,
    val model: String,
    val description: String,
    val is_active: Boolean = true
)

/** Request body for creating a permanent inv_product_master record. */
@Serializable
data class InvProductMasterRequest(
    var product_master_id: String,
    var product_no:String,
    var model:String,
    var color:String,
    var description:String,
    var item_id:String,
    var is_active:Boolean=true
)

/** Request body for creating an inv_product_details record (transaction/movement). */
@Serializable
data class InvProductDetailsRequest(
    var product_details_id: Long=0,
    var product_master_id:String,
    var ledger_id:String,
    var godown_id:String,
    var product_date:String="",
    var member:String="",
    var member_id:String="",
    var row:String="",
    var bill_no:String="",
    var purpose:String="",
    var bagin:Double=0.0,
    var bagout:Double=0.0,
    var batch_id:String="",
    var is_active:Boolean=true
)

@Serializable
data class TblPurchaseReturnMasterResponse(
    var purchase_return_master_id: String,
    var purchase_return_date:String,
    var purchase_return_time :String,
    var ledger:TblLedgerDetailsResponse,
    var invoice_no:String,
    var invoice_date :String,
    var total_qty :Double,
    var total_amount:Double,
    var total_tax:Double,
    var discount:Double,
    var net_amount:Double,
    var remarks:String,
    var godown_id:String,
    var transaction:InvTransactionResponse,
    var total_box:Double,
    var is_active:Long=1,
    var purchase_master:PurchaseMasterResponse,
    val member_id:String,
    val member:String
)

@Serializable
data class TblPurchaseReturnDetailsResponse(
    var purchase_return_details_id: Long=0,
    var purchase_return_master:TblPurchaseReturnMasterResponse,
    var menu_item:TblMenuItemResponse,
    var unit:TblUnit,
    var qty:Double,
    var box :Double,
    var free_qty:Double,
    var mrp_rate:Double,
    var rate:Double,
    var cost:Double,
    var sales_rate:Double,
    var amount:Double,
    var discount:Double,
    var batch_id:String,
    var tax:TblTax,
    var tax_amount:Double,
    var cgst_per:String,
    var cgst_amt:Double,
    var sgst_per:String,
    var sgst_amt:Double,
    var igst_per:String,
    var igst_amt:Double,
    var profit_per:Double,
    var profit_amt:Double,
    var total:Double,
    var is_active:Long=1,
    var pur_qty:Double,
    var pur_box :Double
)

@Serializable
data class TblPurchaseReturnDetailsRequest(
    var purchase_return_details_id: Long=0,
    var purchase_return_master_id:String,
    var menu_item_id:String,
    var unit_id:String,
    var qty:Double,
    var box :Double,
    var free_qty:Double,
    var mrp_rate:Double,
    var rate:Double,
    var cost:Double,
    var sales_rate:Double,
    var amount:Double,
    var discount:Double,
    var batch_id:String,
    var tax_id:String,
    var tax_amount:Double,
    var cgst_per:String,
    var cgst_amt:Double,
    var sgst_per:String,
    var sgst_amt:Double,
    var igst_per:String,
    var igst_amt:Double,
    var profit_per:Double,
    var profit_amt:Double,
    var total:Double,
    var is_active:Long=1,
    var pur_qty:Double,
    var pur_box :Double
)

@Serializable
data class TblPurchaseReturnMasterRequest(
    var purchase_return_master_id: String,
    var purchase_return_date:String,
    var purchase_return_time :String,
    var ledger_id:String,
    var invoice_no:String,
    var invoice_date :String,
    var total_qty :Double,
    var total_amount:Double,
    var total_tax:Double,
    var discount:Double,
    var net_amount:Double,
    var remarks:String,
    var godown_id:String,
    var transaction_id:String,
    var total_box:Double,
    var is_active:Long=1,
    var purchase_master_id:String,
    val member_id:String,
    val member:String
)


@Serializable
data class PurchaseWithDetailsRequest(
    val master: PurchaseMasterRequest,
    val details: List<PurchaseDetailsRequest>,
    val ipAddress: String? = null,
    val voucherType: String? = null,
    val counterId: String? = null
)


@Serializable
data class Registration(
    val id: Long,
    val company_master_code: String,
    val company_name: String,
    val owner_name: String,
    val address1: String,
    val address2: String,
    val place: String,
    val pincode: String,
    val contact_no: String,
    val mail_id: String,
    val country: String,
    val state: String,
    val year: String,
    val database_name: String,
    val order_plan: String,
    val install_date: String,
    val subscription_days: Long,
    val expiry_date: String,
    val is_block: Boolean,
    val is_active: Boolean
)

@Serializable
data class RegistrationRequest(
    val company_master_code: String,
    val company_name: String,
    val owner_name: String,
    val address1: String,
    val address2: String,
    val place: String,
    val pincode: String,
    val contact_no: String,
    val mail_id: String,
    val country: String,
    val state: String,
    val year: String,
    val database_name: String,
    val order_plan: String,
    val install_date: String,
    val subscription_days: Long,
    val expiry_date: String,
    val is_block: Boolean = false
)

@Serializable
data class RegistrationResponse(
    val success: Boolean,
    val message: String,
    val data: Registration?
)

@Serializable
data class TodaySalesMetrics(
    val totalRevenue: Double,
    val totalOrders: Int,
    val averageOrderValue: Double,
    val taxCollected: Double
)

@Serializable
data class GstRateBreakdown(
    val rate: Double,
    val taxableAmount: Double,
    val cgst: Double,
    val sgst: Double,
    val igst: Double
)

@Serializable
data class GSTSummaryReport(
    val totalCGST: Double,
    val totalSGST: Double,
    val totalIGST: Double,
    val totalCess: Double,                          // ⬅ added so your card can show CESS
    val gstByRate: Map<String, GstRateBreakdown>
)

@Serializable
data class GstBreakdown(
    val cgst: Double,
    val sgst: Double,
    val igst: Double
) {
    val totalGst: Double get() = cgst + sgst + igst
}

@Serializable
data class HsnSummary(
    val hsnCode: String,
    val description: String,
    val quantity: Double,
    val taxableValue: Double,
    val cgst: Double,
    val sgst: Double,
    val igst: Double,
    val cess: Double,
    val totalTax: Double
)

/**
 * This matches how your screen is reading it:
 * todaySales.gstBreakdown, todaySales.cessTotal, todaySales.hsnSummary
 */
@Serializable
data class TodaySalesReport(
    val totalSales: Double,
    val totalOrders: Int,
    val totalTax: Double,
    val totalCess: Double,
    val salesByHour: Map<String, Double>,

    // extra fields your screen uses:
    val gstBreakdown: GstBreakdown,
    val cessTotal: Double,
    val hsnSummary: List<HsnSummary>
)

/** Unified payload your screen needs */
@Serializable
data class ReportResponse(
    val todaySalesMetrics: TodaySalesMetrics?,
    val gstSummary: GSTSummaryReport?,
    val todaySales: TodaySalesReport?
)

@Serializable
data class SalesReport(
    val orderNo: String,
    val billNo: String,
    val billDate: String,
    val customerName: String,
    val payMode: String,
    val billAmount: Double,
    val discount: Double,
    val receivedAmount: Double
)

@Serializable
data class ItemReport(
    val menu_item_id: Long,
    val menu_item_name: String,
    val item_cat_name: String,
    val rate: Double,
    val tax_id: String,
    val tax_amount: Double,
    val qty: Int,
    val total: Double,
    val cess: Double,
    val cess_specific: Double,
    val grand_total: Double,
)

@Serializable
data class CategoryReport(
    val item_cat_name: String,
    val qty: Int,
    val grand_total: Double
)

@Serializable
data class ReportGstB2CResponse(
    val tax_percentage: Double,
    val tax_amount: Double,
    val cess: Double,
    var type: String? = "B2C"
)

@Serializable
data class GstB2BResponse(
    val customer_name: String,
    val gst_no: String,
    val invoice_number: String,
    val invoice_date: String,
    val invoice_value: Double,
    val taxable_value: Double,
    val sgst: Double,
    val cgst: Double,
    val igst: Double,
)

@Serializable
data class BillingSummary(
    val month: String?,
    val amount: Double?,
    val discount: Double?,
    val tax: Double?,
    val others: Double?,
    val total: Double?,
    val billCount: Long?
)

@Serializable
data class InvItemReport(
    val menu_item_id: String,
    val menu_item_name: String,
    val item_cat_name: String,
    val rate: Double,
    val tax_id: String,
    val tax_amount: Double,
    val boxQty: Int,
    val unitQty: Int,
    val total: Double,
    val grand_total: Double,
    val is_inventory: Long
)

@Serializable
data class SalesDetailsReportResponse(
    val menu_item_name: String,
    val qty: Int,
    val amount: Double,
    val discount: Double,
    val tax: Double,
    val total: Double
)

@Serializable
data class PurcahseReportResponse(
    val menu_item_name: String,
    val qty: Int,
    val amount: Double
)

@Serializable
data class InvCategoryReport(
    val item_cat_name: String,
    val unitQty: Int,
    val boxQty: Int,
    val grand_total: Double
)

@Serializable
data class InvReportGSTResponse(
    val menu_item_id: String,
    val menu_item_name: String,
    val unitQty: Int,
    val boxQty: Int,
    val total: Double,
    val tax_percentage: Double,
    val tax_amount: Double,
    val sgst: Double,
    val cgst: Double,
    val igst: Double,
    val grand_total: Double,
)

@Serializable
data class InvReportGstB2CResponse(
    val tax_percentage: Double,
    val tax_amount: Double,
    var type: String? = "B2C"
)


@Serializable
data class InvHsnReport(
    val hsn_code: String,
    val item_cat_name: String,
    val unit_name: String,
    val unitQty: Int,
    val boxQty: Int,
    val total: Double,
    val tax_percentage: Double,
    val taxable_value: Double,
    val igst: Double,
    val cgst: Double,
    val sgst: Double
)

@Serializable
data class InvGstB2BResponse(
    val customer_name: String,
    val gst_no: String,
    val invoice_number: String,
    val invoice_date: String,
    val invoice_value: Double,
    val taxable_value: Double,
    val sgst: Double,
    val cgst: Double,
    val igst: Double,
)

@Serializable
data class ProductReportResponse(
    val menu_item_name: String,
    val product_no: String,
    val model: String,
    val color: String,
    val description: String,
    val stock: Double,
)

@Serializable
data class ProductReportResponseWithDate(
    val product_date: String,
    val menu_item_name: String,
    val product_no: String,
    val model: String,
    val color: String,
    val description: String,
    val stock: Double,
    val purpose: String
)

@Serializable
data class InvProductMasterResponse(
    var product_master_id: String,
    var product_no:String,
    var model:String,
    var color:String,
    var description:String,
    var item:TblMenuItemResponse,
    var is_active:Boolean=true
)
@Serializable
data class InvProductDetailsResponse(
    var product_details_id: Long=0,
    var productMaster:InvProductMasterResponse,
    var ledger:TblLedgerDetailsResponse,
    var godown:TblGodown,
    var product_date:String,
    var member:String,
    var member_id:String,
    var row: String,
    var bill_no:String,
    var purpose:String,
    var bagin:Double,
    var bagout:Double,
    var batch: TblBatchResponse,
    var is_active:Boolean=true
)
@Serializable
data class TblGodown(
    var godown_id: String,
    var godown_name:String,
    var full_name:String,
    var order_by:Long,
    var tamil_text:String,
    var under_by:String,
    var is_active: Boolean = true
)

@Serializable
data class DailyProfitResponse(
    val menu_item_name: String,
    val qty: Int,
    val samount: Double,
    val pamount: Double,
    val profit: Double
)

@Serializable
data class RestaurantProfile(
    var company_code: String,
    var company_name: String,
    var owner_name: String,
    var address1: String,
    var address2: String,
    var place: String,
    var pincode: String,
    var contact_no: String,
    var mail_id: String,
    var country: String,
    var state: String,
    var currency: String,
    var tax_no: String,
    var decimal_point: Long,
    var upi_id: String,
    var upi_name: String,
)

@Serializable
data class Role(
    var role_id: String,
    var role: String,
    var is_active: Boolean
)

@Serializable
data class SalesMasterRequest(
    val sales_master_id: String,
    val sales_date: String,
    val sales_time: String,
    val ledger_id: String,
    val total_box: Double,
    val total_qty: Double,
    val total_amount: Double,
    val total_tax: Double,
    val discount: Double,
    val net_amount: Double,
    val remarks: String,
    val godown_id: String,
    val is_active: Boolean,
    val transaction_id: String,
    val voucher_id: String,
    val member_id:String,
    val member:String
)

@Serializable
data class SalesMasterResponse(
    val sales_master_id: String,
    val sales_date: String,
    val sales_time: String,
    val ledger: TblLedgerDetails,
    val total_box: Double,
    val total_qty: Double,
    val total_amount: Double,
    val total_tax: Double,
    val discount: Double,
    val net_amount: Double,
    val remarks: String,
    val godown_id: String,
    val transaction: InvTransactionResponse,
    val is_active: Boolean,
    val voucher: TblVoucherResponse,
    val member_id:String,
    val member:String
)

@Serializable
data class Vehicle(
    val vehicle_id: String,
    val vehicle_name: String,
    val full_name: String,
    val display_order: Int,
    val vehicle_group: VehicleGroup
)
@Serializable
data class VehicleRequest(
    val vehicle_id: String,
    val vehicle_name: String,
    val full_name: String,
    val display_order: Int,
    val vehicle_group_id: String
)
@Serializable
data class VehicleGroup(
    val vehicle_group_id: String,
    val group_name: String,
    val full_name: String,
    val tamil_text: String,
    val display_order: Int,
    val is_active: Boolean = true
)



@Serializable
data class SalesDetailsRequest(
    val sales_master_id: String,
    val menu_item_id: String,
    val unit_id: String,
    val qty: Double,
    val box: Double,
    val rate: Double,
    val amount: Double,
    val discount: Double,
    val batch_id: String,
    val tax_id: String,
    val tax_amount: Double,
    val cgst_per: Double,
    val cgst_amt: Double,
    val sgst_per: Double,
    val sgst_amt: Double,
    val igst_per: Double,
    val igst_amt: Double,
    val profit_per: Double,
    val profit_amt: Double,
    val total: Double,
    val is_active: Boolean,
    val sales_details_id: Long=0,
    val free_qty: Double,
    @SerialName("batchNumber") var batchNumber: String="",
    var conversion:Double=0.0,
    var total_qty:Double=0.0,
    var free_id:String="",
    var discount_per:String="",
    var scheme_per:String="",
    var scheme_amount:Double=0.0,
    var narration:String="",
    var purchase_amount:Double=0.0,
    var sales_amount:Double=0.0,
    var narration1:String="",
    var narration2:String="",
    var weight:Double=0.0
)

@Serializable
data class SalesDetailsResponse(
    val sales_details_id: Long,
    val sales_master: SalesMasterResponse,
    val menu_item: TblMenuItemResponse,
    val unit: TblUnit,
    val qty: Double,
    val box: Double,
    val rate: Double,
    val amount: Double,
    val discount: Double,
    val batch_id: String,
    val tax: Tax,
    val free_qty: Double,
    val tax_amount: Double,
    val cgst_per: Double,
    val cgst_amt: Double,
    val sgst_per: Double,
    val sgst_amt: Double,
    val igst_per: Double,
    val igst_amt: Double,
    val profit_per: Double,
    val profit_amt: Double,
    val total: Double,
    val is_active: Boolean,
    var conversion:Double=0.0,
    var total_qty:Double=0.0,
    var free_id:String="",
    var discount_per:String="",
    var scheme_per:String="",
    var scheme_amount:Double=0.0,
    var narration:String="",
    var purchase_amount:Double=0.0,
    var sales_amount:Double=0.0,
    var narration1:String="",
    var narration2:String="",
    var weight:Double=0.0
)

@Serializable
data class TblItemDetailsRequest(
    val id: Long = 0,
    val item_id: String,
    val godown_id: String,
    val party_member: String,
    val party_id: String,
    val bill_no: String,
    val date: String,
    val member: String,
    val member_id: String,
    val bag_per_amt: Double,
    val bag_in: Double,
    val bag_out: Double,
    val weight_in: Double,
    val weight_out: Double,
    val amount_in: Double,
    val amount_out: Double,
    val transaction_id: String,
)

@Serializable
data class TblItemDetailsResponse(
    val id: Long,
    val godown_id: String,
    val item: TblMenuItemResponse,
    val party_member: String,
    val party_id: String,
    val bill_no: String,
    val date: String,
    val member: String,
    val member_id: String,
    val bag_per_amt: Double,
    val bag_in: Double,
    val bag_out: Double,
    val weight_in: Double,
    val weight_out: Double,
    val amount_in: Double,
    val amount_out: Double,
    val transaction: InvTransactionResponse,
)

@Serializable
data class SalesReturnMasterResponse(
    val sales_return_master_id: String,
    val sales_return_date: String,
    val sales_return_time: String,
    val ledger: TblLedgerDetails,
    val total_box: Double,
    val total_qty: Double,
    val total_amount: Double,
    val total_tax: Double,
    val discount: Double,
    val net_amount: Double,
    val remarks: String,
    val godown_id: String,
    val transaction: InvTransactionResponse,
    val is_active: Boolean,
    val voucher: TblVoucherResponse,
    val sales_master: SalesMasterResponse,
    val member_id:String,
    val member:String
)

@Serializable
data class SalesReturnDetailsResponse(
    val sales_return_details_id: Long,
    val sales_return_master: SalesReturnMasterResponse,
    val menu_item: TblMenuItemResponse,
    val unit: TblUnit,
    val qty: Double,
    val box: Double,
    val rate: Double,
    val amount: Double,
    val discount: Double,
    val batch_id: String,
    val tax: TblTax,
    val tax_amount: Double,
    val cgst_per: Double,
    val cgst_amt: Double,
    val sgst_per: Double,
    val sgst_amt: Double,
    val igst_per: Double,
    val igst_amt: Double,
    val profit_per: Double,
    val profit_amt: Double,
    val total: Double,
    val is_active: Boolean,
    val free_qty: Double,
    val sal_qty: Double,
    val sal_box: Double,
    val product_sno :Int
)

@Serializable
data class SalesReturnMasterRequest(
    val sales_return_master_id: String,
    val sales_return_date: String,
    val sales_return_time: String,
    val ledger_id: String,
    val total_box: Double,
    val total_qty: Double,
    val total_amount: Double,
    val total_tax: Double,
    val discount: Double,
    val net_amount: Double,
    val remarks: String,
    val godown_id: String,
    val is_active: Boolean,
    val transaction_id: String,
    val voucher_id: String,
    val sales_master_id:String,
    val member_id:String,
    val member:String
)

@Serializable
data class SalesReturnDetailsRequest(
    val sales_return_details_id: Long=0,
    val sales_return_master_id: String,
    val menu_item_id: String,
    val unit_id: String,
    val qty: Double,
    val box: Double,
    val rate: Double,
    val amount: Double,
    val discount: Double,
    val batch_id: String,
    val tax_id: String,
    val tax_amount: Double,
    val cgst_per: Double,
    val cgst_amt: Double,
    val sgst_per: Double,
    val sgst_amt: Double,
    val igst_per: Double,
    val igst_amt: Double,
    val profit_per: Double,
    val profit_amt: Double,
    val total: Double,
    val is_active: Boolean,
    val free_qty: Double,
    val sal_qty: Double,
    val sal_box: Double,
    val product_sno: Int = 0
)

@Serializable
data class InvStaffSalesReportResponse(
    val staff_name: String,
    val nos: Int,
    val amount: Double,
    val discount: Double,
    val tax_amount: Double,
    val total: Double,
    val sales_return: Double,
    val net_amount: Double
)
@Serializable
data class Scheme(
    val scheme_id: String,
    val scheme_name: String,
    val full_name: String,
    val profit: Double,
    val tamil_text: String,
    val display_order: Int,
    val is_active: Boolean = true
)

@Serializable
data class SchemeDetailsRequest(
    val id: Long? = null,
    val schemeId: String,
    val itemId: String,
    val boxRate: Double,
    val itemRate: Double,
    val discount: Double,
    val freeQty: Double,
    val freeId: String,
    val costPercent: Double,
    val mrpPercent: Double,
    val isActive: Boolean = true
)

@Serializable
data class SchemeDetailsResponse(
    val id: Long,
    val scheme: Scheme?,
    val item: MenuItem?,
    val boxRate: Double,
    val itemRate: Double,
    val discount: Double,
    val freeQty: Double,
    val freeId: String,
    val costPercent: Double,
    val mrpPercent: Double,
    val isActive: Boolean
)

@Serializable
data class Menu(
    val menu_id: String,
    val menu_name: String,
    @Serializable(with = StringOrNumberSerializer::class)
    val order_by: String,
    val start_time: Float,
    val end_time: Float,
    val is_active: Boolean,
    val fullname: String,
    val tamil_text: String,
    val group_by: String
)

object StringOrNumberSerializer : KSerializer<String> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("StringOrNumber", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): String {
        if (decoder !is JsonDecoder) return decoder.decodeString()

        val element = decoder.decodeJsonElement()
        val primitive = element as? JsonPrimitive
            ?: throw SerializationException("Expected a string or number")
        if (primitive is JsonNull || (!primitive.isString && primitive.booleanOrNull != null)) {
            throw SerializationException("Expected a string or number")
        }
        return primitive.content
    }

    override fun serialize(encoder: Encoder, value: String) {
        encoder.encodeString(value)
    }
}

@Serializable
data class Printer(
    val printer_id: Long,
    val printer_name: String,
    val kitchen_cat_id: Long,
    val ip_address: String,
    val is_active: Long
)

@Serializable
data class TblPrinterResponse(
    var printer_id: Long,
    var kitchen_cat: TblKitchenCategory,
    var printer_name: String,
    var ip_address: String,
    var is_active: Long
)

@Serializable
data class TblKitchenCategory(
    var kitchen_cat_id: Long,
    var kitchen_cat_name: String,
    var is_active: Long
)

@Serializable
data class InventorySettings(
    val id: Long = 0,
    val batch: Boolean,
    val bill: Boolean,
    val coupon: Boolean,
    val customer: Boolean,
    val finance: Boolean,
    val free: Boolean,
    val godown: Boolean,
    val is_order: Boolean,
    val price_offer: Boolean,
    val product: Boolean,
    val production: Boolean,
    val quotation: Boolean,
    val scheme: Boolean,
    val vehicle: Boolean,
    val weight: Boolean
)

@Serializable
data class InvTransactionRequest(
    val transactionId: String?,
    val transactionName: String?,
    val fullname: String?,
    val narration1: String?,
    val narration2: String?,
    val narration3: String?,
    val displayOrder: Int?,
    val printType: String?,
    val tax: Boolean?,
    val vatInclude: Boolean?,
    val categoryGroup: String?,
    val status: Boolean?,
    val transactionGroupId: String?,
    val isActive: Boolean? = true
)

@Serializable
data class InvTransactionResponse(
    val transactionId: String?,
    val transactionName: String?,
    val fullname: String?,
    val narration1: String?,
    val narration2: String?,
    val narration3: String?,
    val displayOrder: Int?,
    val printType: String?,
    val tax: Boolean?,
    val vatInclude: Boolean?,
    val categoryGroup: String?,
    val status: Boolean?,
    val transactionGroup: TblVoucherResponse?,
    val isActive: Boolean?
)

@Serializable
data class InvTransactionSettingsRequest(
    val transactionId: String?,
    val name: String?,
    val tableName: String?,
    val percentage: Double?,
    val dataType: String?,
    val accounts: String?,
    val locked: String?,
    val row: String?,
    val col_name: String?="",
    val displayName: String?="",
    val defaultValue: String?="",
    val isActive: Boolean? = true
)

@Serializable
data class InvTransactionSettingsResponse(
    val id: Long?,
    val transactionId: InvTransactionResponse,
    val name: String?,
    val tableName: String?,
    val col_name: String?,
    val percentage: Double?,
    val dataType: String?,
    val displayName: String?,
    val defaultValue: String?,
    val accounts: String?,
    val locked: String?,
    val row: String?,
    val isActive: Boolean?
)

@Serializable
data class InvTransactionDetailsRequest(
    val id: Long? = 0,
    val transactionId: String?,
    val transactionDate: String?,
    val member: String?,
    val memberId: String?,
    val billNo: String?,
    val name: String?,
    val percentage: Double?,
    val amount: String?,
    val dataType: String?,
    val locked: String?,
    val tableName: String?,
    val accounts: String?,
    val col_name:String?,
    val isActive: Boolean? = true
)
@Serializable
data class InvTransactionDetailsResponse(
    val id: Long?,
    val transactionId: InvTransactionResponse,
    val transactionDate: String?,
    val member: String?,
    val memberId: String?,
    val billNo: String?,
    val name: String?,
    val percentage: Double?,
    val amount: String?,
    val dataType: String?,
    val locked: String?,
    val tableName: String?,
    val accounts: String?,
    val col_name:String?,
    val isActive: Boolean?
)

/**
 * In-memory cart item used while building a Stock Journal entry (godown transfer).
 * Converted to TblItemDetailsRequest / TblVoucherDetailsRequest on save.
 */
@Serializable
data class StockJournalCartItem(
    val item: InvItemMaster,
    val menuItemResponse: TblMenuItemResponse,
    val batchNumber: String,    // display / batch_number string
    val boxQty: Double,         // number of boxes
    val nos: Double,            // number of pieces
    val totalQty: Double,       // effective qty (nos + box conversion)
    val rate: Double,           // cost / purchase rate
    val amount: Double,         // totalQty * rate
    val productEntries: List<ProductEntry> = emptyList()
)

@Serializable
data class Tax(
    var tax_id: String,
    var tax_name:String,
    var fullname:String,
    var tax_per:Double,
    var sgst_per:Double,
    var cgst_per:Double,
    var igst_per:Double,
    var order_by:Long,
    var is_active:Boolean=true
)

@Serializable
data class TblSettings(
    val settings_id: Long = 0,
    val formname: String,
    val field: String,
    val data: String
)

@Serializable
data class User(
    val id: Long,
    val username: String,
    val password: String,  // Note: In a real app, this would be hashed and not stored in the model
    val name: String,
    val role: String,      // e.g., "manager", "waiter", "chef"
    val companyCode: String // Restaurant's unique company code for multi-tenant system
)
@Serializable
data class TblStaff(
    var staff_id: String,
    var staff_name: String,
    var contact_no: String,
    var address: String,
    var user_name: String,
    var password: String,
    var role_id: String,
    var role: String,
    var last_login: String,
    var is_block: Boolean,
    var counter_id: String,
    var counter_name: String,
    var area_id: Long,
    var area_name: String,
    var commission: Double,
    var godown: TblGodown,
    var is_active: Long
)

@Serializable
data class PaymentModeData(
    val paymentMode: String,
    val amount: Double,
    val color: Long
)

@Serializable
data class staff(
    var staff_id: Long,
    var staff_name: String,
    var contact_no: String,
    var address: String,
    var user_name: String,
    var password: String,
    var role_id: String,
    var role: String,
    var last_login: String,
    var is_block: Boolean,
    var counter_id: Long,
    var counter_name: String,
    var area_id: Long,
    var area_name: String,
    var is_active: Long
)

@Serializable
data class TblStaffRequest(
    val staff_id: String,
    val staff_name: String,
    val contact_no: String,
    val address: String,
    val user_name: String,
    val password: String,
    val role_id: String,
    val last_login: String,
    val is_block: Boolean,
    val commission: Double,
    val counter_id: String,
    val area_id: Long,
    val godown_id: String,
    val is_active: Long
)

@Serializable
data class TblCompanyMaster(
    var id: Long=0,
    var company_master_code:String,
    var company_name:String,
    var owner_name:String,
    var address1:String,
    var address2:String,
    var place:String,
    var pincode:String,
    var contact_no:String,
    var mail_id:String,
    var country:String,
    var state:String,
    var year:String,
    var database_name:String,
    var order_plan:String,
    var install_date: String,
    var subscription_days:Long,
    var expiry_date:String,
    var is_block:Boolean=false,
    var is_active:Boolean=true
)
@Serializable
data class TblStaffResponse(
    val staff_id:String,
    val staff_name:String,
    val contact_no:String,
    val address:String,
    val user_name:String,
    val password:String,
    val role_id: String,
    val role:String,
    val last_login:String?,
    val is_block:Boolean,
    val commission:Double,
    val counter_id:String,
    val counter_name:String,
    val area_id:Long,
    val area_name:String,
    val godown_id: String,
    val is_active:Long
)


@Serializable
data class VehicleResponse(
    val vehicle_id: String,
    val vehicle_name: String,
    val vehicle_no: String,
    val vehicle_group: VehicleGroup,
    val is_active: Boolean
)

@Serializable
data class VehicleDetailsRequest(
    val id: Int = 0,
    val vehicle_id: String,
    val ledger_id: String,
    val trans_date: String,
    val member_name: String,
    val member_id: String,
    val bill_no: String,
    val purpose: String,
    val amount_in: Double,
    val amount_out: Double,
    val is_active: Boolean = true
)

@Serializable
data class VehicleDetailsResponse(
    val id: Int = 0,
    val vehicle: Vehicle,
    val ledger: TblLedgerDetails,
    val trans_date: String,
    val member_name: String,
    val member_id: String,
    val bill_no: String,
    val purpose: String,
    val amount_in: Double,
    val amount_out: Double,
    val is_active: Boolean
)

/**
 * Models for the vehicle settings API:
 * /api/vehicles and /api/vehicle-groups
 *
 * These are intentionally separate from the existing sales vehicle models.
 * The settings API returns vehicle_no and embeds the vehicle group in its
 * response, while the older sales API uses a different shape.
 */
@Serializable
data class VehicleSettingsGroup(
    val vehicle_group_id: String,
    val group_name: String = "",
    val full_name: String = "",
    val tamil_text: String = "",
    val display_order: Int = 0,
    val is_active: Boolean = true
)

@Serializable
data class VehicleSettingsResponse(
    val vehicle_id: String,
    val vehicle_name: String = "",
    val full_name: String = "",
    val display_order: Int,
    val vehicle_group: VehicleSettingsGroup,
    val is_active: Boolean = true
)

@Serializable
data class VehicleSettingsRequest(
    val vehicle_id: String,
    val vehicle_name: String = "",
    val full_name: String = vehicle_name,
    val display_order: Int,
    val vehicle_group_id: String ,
    val is_active: Boolean = true
)

@Serializable
data class VehicleSettingsGroupRequest(
    val vehicle_group_id: String,
    val group_name: String = "",
    val full_name: String = "",
    val tamil_text: String = "",
    val display_order: Int = 0,
    val is_active: Boolean = true
)

@Serializable
data class TblVoucherRequest(
    var voucher_id: String,
    var counter_id: String,
    var voucher_type: String,
    var voucher_name: String,
    var voucher_prefix: String,
    var voucher_suffix: String,
    var starting_no: String,
    var barcode_prefix: String,
    var barcode_starting_no: String,
    var barcode_size: Long,
    var is_active: Boolean
)

@Serializable
data class TblVoucherResponse(
    var voucher_id: String,
    var counter: TblCounter,
    var voucher_type: String,
    var voucher_name: String,
    var voucher_prefix: String,
    var voucher_suffix: String,
    var starting_no: String,
    var barcode_prefix: String,
    var barcode_starting_no: String,
    var barcode_size: Long,
    var is_active: Boolean
)

@Serializable
data class TblVoucherType(
    var voucher_Type_id: String,
    var voucher_type_name: String,
    var is_active: Boolean,
)

@Serializable
data class TblVoucherDetailsRequest(
    var voucher_details_id: Long=0,
    var voucher_primary:String,
    var voucher_date:String,
    var voucher_time:String,
    var id:String,
    var godown_id:String,
    var counter_id:String,
    var user_id:String,
    var member:String,
    var member_id:String,
    var narration:String,
    var debit:Double,
    var credit:Double
)

@Serializable
data class TblVoucherDetailsResponse(
    var voucher_details_id: Long = 0,
    var voucher:String,
    var voucher_date:String,
    var voucher_time:String,
    var ledger:TblLedgerDetailsResponse,
    var godown:TblGodown,
    var counter:TblCounter,
    var user:TblStaffResponse,
    var member:String,
    var member_id:String,
    var narration:String,
    var debit:Double,
    var credit:Double
)

@Serializable
data class TblVoucher(
    var voucher_id: String,
    var counter: TblCounter,
    var voucherType: TblVoucherType,
    var voucher_name: String,
    var voucher_prefix: String,
    var voucher_suffix: String,
    var starting_no: String,
    var barcodePrefix: String,
    var barcode_starting_no: String,
    var barcode_size: Long,
    var is_active: Boolean
)

   
@Serializable
data class NotificationResponse(
    val id: Long,
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean,
    val createdAt: String,
    val actionUrl: String? = null,
)

   
@Serializable
data class BackupResponse(
    val backupId: String,
    val status: String,
    val fileName: String?,
    val fileSize: Long?,
    val downloadUrl: String?,
)

   
@Serializable
data class BackupStatusResponse(
    val lastBackupAt: String?,
    val lastBackupStatus: String?,
    val nextScheduledBackup: String?,
    val autoBackupEnabled: Boolean,
)
