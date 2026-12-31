package com.resb.agencyonline.presentation.viewmodel

import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    // General Settings
    sealed interface GeneralSettingsState {
        data class Loading(val message: String = "Loading settings...") : GeneralSettingsState
        data class Success(val settings: GeneralSettings) : GeneralSettingsState
        data class Error(val message: String) : GeneralSettingsState
    }

    private val _generalSettingsState = MutableStateFlow<GeneralSettingsState>(GeneralSettingsState.Loading())
    val generalSettingsState = _generalSettingsState.asStateFlow()

    // Inventory Settings
    sealed interface InventorySettingsState {
        data class Loading(val message: String = "Loading inventory settings...") : InventorySettingsState
        data class Success(val settings: InventorySettings) : InventorySettingsState
        data class Error(val message: String) : InventorySettingsState
    }

    private val _inventorySettingsState = MutableStateFlow<InventorySettingsState>(InventorySettingsState.Loading())
    val inventorySettingsState = _inventorySettingsState.asStateFlow()

    // Form state for general settings
    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data object Success : FormState { operator fun invoke() = this }
        data class Error(val message: String) : FormState
    }

    private val _generalFormState = MutableStateFlow<FormState>(FormState.Valid())
    val generalFormState = _generalFormState.asStateFlow()

    private val _inventoryFormState = MutableStateFlow<FormState>(FormState.Valid())
    val inventoryFormState = _inventoryFormState.asStateFlow()

    // General Settings Fields
    private var currentGeneralSettings: GeneralSettings? = null
    var companyNameFont: Int = 14
    var addressFont: Int = 12
    var isTax: Boolean = false
    var isTaxIncluded: Boolean = false
    var isRoundOff: Boolean = false
    var isAllowedDisc: Boolean = false
    var discBy: Int = 0
    var discAmt: Double = 0.0
    var isTendered: Boolean = false
    var isGstSummary: Boolean = false
    var isReceipt: Boolean = false
    var isKot: Boolean = false
    var isLogo: Boolean = false
    var logoPath: String = ""
    var isCess: Boolean = false
    var isDeliveryCharge: Boolean = false
    var isTableAllowed: Boolean = false
    var isWaiterAllowed: Boolean = false
    var menuShowInTime: Boolean = false
    var tamilReceiptPrint: Boolean = false
    var logoSize: Long = 0
    var isSplitGst: Boolean = false
    var billFooter: String = ""
    var isCompanyShow: Boolean = false
    var isQrShow: Boolean = false
    var remark1: String = ""
    var remark2: String = ""
    var businessDate: String = ""
    var isAccounts: Boolean = false
    var isInventory: Boolean = false
    var isDraftBill: Boolean = false
    var isOnline: Boolean = false
    var isYearly: Boolean = false
    var isOtp: Boolean = false
    var secretKey: String = ""
    var accountKey: String = ""
    var recipientNo: String = ""
    var staffIncentiveProduction: Boolean = false
    var isResb: Boolean = false

    // Inventory Settings Fields
    private var currentInventorySettings: InventorySettings? = null
    var batch: Boolean = false
    var bill: Boolean = false
    var coupon: Boolean = false
    var customer: Boolean = false
    var finance: Boolean = false
    var free: Boolean = false
    var godown: Boolean = false
    var isOrder: Boolean = false
    var priceOffer: Boolean = false
    var product: Boolean = false
    var production: Boolean = false
    var quotation: Boolean = false
    var scheme: Boolean = false
    var vehicle: Boolean = false
    var weight: Boolean = false

    // Theme and UI preferences
    var themeMode: Int = 0 // 0 = system, 1 = light, 2 = dark
    var language: String = "en"
    var compactMode: Boolean = false

    init {
        loadSettings()
        loadPreferences()
    }

    fun loadSettings() {
        // General Settings
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { settingsList: List<GeneralSettings> ->
                val settings = settingsList.firstOrNull()
                if (settings == null) {
                    _generalSettingsState.value = GeneralSettingsState.Error("No general settings found")
                } else {
                    _generalSettingsState.value = GeneralSettingsState.Success(settings)
                    populateGeneralSettings(settings)
                }
            },
            onError = { message ->
                _generalSettingsState.value = GeneralSettingsState.Error(message)
            }
        ) {
            apiRepository.getGeneralSettings()
        }

        // Inventory Settings
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { settingsList: List<InventorySettings> ->
                val settings = settingsList.firstOrNull()
                if (settings == null) {
                    _inventorySettingsState.value = InventorySettingsState.Error("No inventory settings found")
                } else {
                    _inventorySettingsState.value = InventorySettingsState.Success(settings)
                    populateInventorySettings(settings)
                }
            },
            onError = { message ->
                _inventorySettingsState.value = InventorySettingsState.Error(message)
            }
        ) {
            apiRepository.getInventorySettings()
        }
    }

    private fun populateGeneralSettings(settings: GeneralSettings) {
        currentGeneralSettings = settings
        companyNameFont = settings.company_name_font
        addressFont = settings.address_font
        isTax = settings.is_tax
        isTaxIncluded = settings.is_tax_included
        isRoundOff = settings.is_round_off
        isAllowedDisc = settings.is_allowed_disc
        discBy = settings.disc_by
        discAmt = settings.disc_amt
        isTendered = settings.is_tendered
        isGstSummary = settings.is_gst_summary
        isReceipt = settings.is_receipt
        isKot = settings.is_kot
        isLogo = settings.is_logo
        logoPath = settings.logo_path
        isCess = settings.is_cess
        isDeliveryCharge = settings.is_delivery_charge
        isTableAllowed = settings.is_table_allowed
        isWaiterAllowed = settings.is_waiter_allowed
        menuShowInTime = settings.menu_show_in_time
        tamilReceiptPrint = settings.tamil_receipt_print
        logoSize = settings.logo_size
        isSplitGst = settings.is_split_gst
        billFooter = settings.bill_footer
        isCompanyShow = settings.is_company_show
        isQrShow = settings.is_qr_show
        remark1 = settings.remark1
        remark2 = settings.remark2
        businessDate = settings.business_date
        isAccounts = settings.is_accounts
        isInventory = settings.is_inventory
        isDraftBill = settings.is_draft_bill
        isOnline = settings.is_online
        isYearly = settings.is_yearly
        isOtp = settings.is_otp
        secretKey = settings.secret_key
        accountKey = settings.account_key
        recipientNo = settings.recipient_no
        staffIncentiveProduction = settings.staff_incentive_production
        isResb = settings.is_resb
    }

    private fun populateInventorySettings(settings: InventorySettings) {
        currentInventorySettings = settings
        batch = settings.batch
        bill = settings.bill
        coupon = settings.coupon
        customer = settings.customer
        finance = settings.finance
        free = settings.free
        godown = settings.godown
        isOrder = settings.is_order
        priceOffer = settings.price_offer
        product = settings.product
        production = settings.production
        quotation = settings.quotation
        scheme = settings.scheme
        vehicle = settings.vehicle
        weight = settings.weight
    }

    fun saveGeneralSettings() {
        val currentSettings = currentGeneralSettings
        if (currentSettings == null) {
            _generalFormState.value = FormState.Error("General settings have not loaded")
            return
        }

        _generalFormState.value = FormState.Submitting()

        val request = currentSettings.copy(
            company_name_font = companyNameFont,
            address_font = addressFont,
            is_tax = isTax,
            is_tax_included = isTaxIncluded,
            is_round_off = isRoundOff,
            is_allowed_disc = isAllowedDisc,
            disc_by = discBy,
            disc_amt = discAmt,
            is_tendered = isTendered,
            is_gst_summary = isGstSummary,
            is_receipt = isReceipt,
            is_kot = isKot,
            is_logo = isLogo,
            logo_path = logoPath,
            is_cess = isCess,
            is_delivery_charge = isDeliveryCharge,
            is_table_allowed = isTableAllowed,
            is_waiter_allowed = isWaiterAllowed,
            menu_show_in_time = menuShowInTime,
            tamil_receipt_print = tamilReceiptPrint,
            logo_size = logoSize,
            is_split_gst = isSplitGst,
            bill_footer = billFooter,
            is_company_show = isCompanyShow,
            is_qr_show = isQrShow,
            remark1 = remark1,
            remark2 = remark2,
            business_date = businessDate,
            is_accounts = isAccounts,
            is_inventory = isInventory,
            is_draft_bill = isDraftBill,
            is_online = isOnline,
            is_yearly = isYearly,
            is_otp = isOtp,
            secret_key = secretKey,
            account_key = accountKey,
            recipient_no = recipientNo,
            staff_incentive_production = staffIncentiveProduction,
            is_resb = isResb
        )

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { settings: GeneralSettings ->
                populateGeneralSettings(settings)
                _generalSettingsState.value = GeneralSettingsState.Success(settings)
                _generalFormState.value = FormState.Success()
                localRepository.saveThemeMode(themeMode)
                localRepository.saveLanguage(language)
                localRepository.saveCompactMode(compactMode)
            },
            onError = { message ->
                _generalFormState.value = FormState.Error(message)
            }
        ) {
            apiRepository.updateGeneralSettings(request)
        }
    }

    fun saveInventorySettings() {
        val currentSettings = currentInventorySettings
        if (currentSettings == null) {
            _inventoryFormState.value = FormState.Error("Inventory settings have not loaded")
            return
        }

        _inventoryFormState.value = FormState.Submitting()

        val request = currentSettings.copy(
            batch = batch,
            bill = bill,
            coupon = coupon,
            customer = customer,
            finance = finance,
            free = free,
            godown = godown,
            is_order = isOrder,
            price_offer = priceOffer,
            product = product,
            production = production,
            quotation = quotation,
            scheme = scheme,
            vehicle = vehicle,
            weight = weight
        )

        executeRequest(
            onLoading = { _ -> },
            onSuccess = { settings: InventorySettings ->
                populateInventorySettings(settings)
                _inventorySettingsState.value = InventorySettingsState.Success(settings)
                _inventoryFormState.value = FormState.Success()
            },
            onError = { message ->
                _inventoryFormState.value = FormState.Error(message)
            }
        ) {
            apiRepository.updateInventorySettings(request)
        }
    }

    private fun loadPreferences() {
        themeMode = localRepository.getThemeMode()
        language = localRepository.getLanguage()
        compactMode = localRepository.getCompactMode()
    }

    fun savePreferences() {
        localRepository.saveThemeMode(themeMode)
        localRepository.saveLanguage(language)
        localRepository.saveCompactMode(compactMode)
    }

    // Reference data for dropdowns
    val valuationMethods = listOf("FIFO", "LIFO", "WEIGHTED_AVERAGE", "SPECIFIC_IDENTIFICATION")
    val backupFrequencies = listOf("DAILY", "WEEKLY", "MONTHLY", "MANUAL")
    val dateFormats = listOf("dd-MM-yyyy", "MM/dd/yyyy", "yyyy-MM-dd", "dd/MM/yyyy")
    val timeFormats = listOf("HH:mm:ss", "hh:mm:ss a", "HH:mm")
    val languages = listOf("en", "hi", "gu", "mr")
}