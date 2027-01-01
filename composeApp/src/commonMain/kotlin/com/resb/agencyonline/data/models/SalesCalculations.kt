package com.resb.agencyonline.data.models

data class GstResult(
    val basePrice: Double,
    val gstAmount: Double,
    val totalPrice: Double,
    val cgst: Double,
    val sgst: Double,
)

fun calculateGst(
    amount: Double,
    gstRate: Double,
    isInclusive: Boolean,
    sgst: Double,
    cgst: Double,
): GstResult {
    return if (isInclusive) {
        val basePrice = amount / (1 + gstRate / 100)
        val gstAmount = basePrice * gstRate / 100
        val cgstAmount = basePrice * cgst / 100
        val sgstAmount = basePrice * sgst / 100
        GstResult(basePrice, gstAmount, basePrice + gstAmount, cgstAmount, sgstAmount)
    } else {
        val gstAmount = amount * gstRate / 100
        val cgstAmount = amount * cgst / 100
        val sgstAmount = amount * sgst / 100
        GstResult(amount, gstAmount, amount + gstAmount, cgstAmount, sgstAmount)
    }
}

fun calculateSalesRowAmount(
    boxQty: String,
    unitQty: String,
    rate: String,
    unitConversion: String?,
    discount: String = "0",
): Double {
    val boxes = boxQty.toDoubleOrNull() ?: 0.0
    val units = unitQty.toDoubleOrNull() ?: 0.0
    val unitRate = rate.toDoubleOrNull() ?: 0.0
    val discountAmount = discount.toDoubleOrNull() ?: 0.0
    val conversion = unitConversion?.toDoubleOrNull() ?: 1.0
    val convertedRate = if (conversion > 0) unitRate / conversion else unitRate
    return boxes * unitRate + units * convertedRate - discountAmount
}

data class SalesEntryLineAmounts(
    val grossAmount: Double,
    val discountAmount: Double,
    val gst: GstResult,
)

fun calculateSalesEntryLineAmounts(
    quantity: Double,
    rate: Double,
    discountPercent: Double,
    tax: Tax,
    isTaxIncluded: Boolean,
): SalesEntryLineAmounts {
    require(quantity.isFinite() && quantity > 0.0) { "Quantity must be greater than zero" }
    require(rate.isFinite() && rate >= 0.0) { "Rate must not be negative" }
    require(discountPercent.isFinite() && discountPercent in 0.0..100.0) {
        "Discount must be between 0 and 100 percent"
    }

    val grossAmount = quantity * rate
    require(grossAmount.isFinite()) { "Line amount is too large" }
    val discountAmount = grossAmount * discountPercent / 100.0
    val amountAfterDiscount = grossAmount - discountAmount
    val gst = calculateGst(
        amount = amountAfterDiscount,
        gstRate = tax.tax_per,
        isInclusive = isTaxIncluded,
        sgst = tax.sgst_per,
        cgst = tax.cgst_per,
    )
    return SalesEntryLineAmounts(
        grossAmount = grossAmount,
        discountAmount = discountAmount,
        gst = gst,
    )
}

data class SalesTransactionChargeSetting(
    val row: String?,
    val tableName: String?,
    val dataType: String?,
    val defaultValue: String?,
    val accounts: String?,
)

fun calculateSalesExtraCharges(
    settings: List<SalesTransactionChargeSetting>,
    selectedRows: Set<String>,
    values: Map<String, String>,
    baseAmount: Double,
): Double =
    settings.sumOf { setting ->
        val row = setting.row ?: return@sumOf 0.0
        if (row !in selectedRows || !setting.isSalesAmountSetting()) {
            return@sumOf 0.0
        }

        val value = (values[row] ?: setting.defaultValue ?: "0")
            .toDoubleOrNull() ?: 0.0
        val dataType = setting.dataType.orEmpty().trim().uppercase()
        val amount = if (dataType in PERCENTAGE_DATA_TYPES) {
            baseAmount * value / 100.0
        } else {
            value
        }
        if (setting.accounts?.trim()?.uppercase() in DEBIT_ACCOUNT_TYPES) -amount else amount
    }

private fun SalesTransactionChargeSetting.isSalesAmountSetting(): Boolean {
    val tableName = tableName.orEmpty()
        .lowercase()
        .replace("_", "")
        .replace("-", "")
    if (tableName in NON_AMOUNT_TRANSACTION_TABLES) return false

    val normalizedDataType = dataType.orEmpty().trim().uppercase()
    return normalizedDataType in AMOUNT_DATA_TYPES || normalizedDataType.isBlank()
}

private val NON_AMOUNT_TRANSACTION_TABLES = setOf(
    "customer",
    "customerid",
    "empid",
    "billnoid",
    "billnoid1",
    "ledgerid",
    "vehicleid",
    "quotationid",
)

private val AMOUNT_DATA_TYPES = setOf(
    "N",
    "NUMBER",
    "NUMERIC",
    "AMOUNT",
    "DECIMAL",
    "DOUBLE",
    "FLOAT",
    "P",
    "PCT",
    "PERCENT",
    "PERCENTAGE",
)

private val PERCENTAGE_DATA_TYPES = setOf("P", "PCT", "PERCENT", "PERCENTAGE")
private val DEBIT_ACCOUNT_TYPES = setOf("D", "DEBIT")
