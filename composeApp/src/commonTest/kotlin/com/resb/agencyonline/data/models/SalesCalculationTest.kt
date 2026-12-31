package com.resb.agencyonline.data.models

import com.resb.agencyonline.core.network.backendJson
import com.resb.agencyonline.presentation.viewmodel.isWithinSalesDateRange
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SalesCalculationTest {
    @Test
    fun exclusiveGstMatchesAndroidCalculation() {
        val result = calculateGst(
            amount = 100.0,
            gstRate = 18.0,
            isInclusive = false,
            sgst = 9.0,
            cgst = 9.0,
        )

        assertEquals(100.0, result.basePrice)
        assertEquals(18.0, result.gstAmount)
        assertEquals(118.0, result.totalPrice)
        assertEquals(9.0, result.cgst)
        assertEquals(9.0, result.sgst)
    }

    @Test
    fun inclusiveGstExtractsTaxFromGrossAmount() {
        val result = calculateGst(
            amount = 118.0,
            gstRate = 18.0,
            isInclusive = true,
            sgst = 9.0,
            cgst = 9.0,
        )

        assertEquals(100.0, result.basePrice, 0.000001)
        assertEquals(18.0, result.gstAmount, 0.000001)
        assertEquals(118.0, result.totalPrice, 0.000001)
        assertEquals(9.0, result.cgst, 0.000001)
        assertEquals(9.0, result.sgst, 0.000001)
    }

    @Test
    fun salesRowAmountAppliesBoxConversionAndDiscount() {
        assertEquals(
            13.0,
            calculateSalesRowAmount(
                boxQty = "1",
                unitQty = "2",
                rate = "12",
                unitConversion = "6",
                discount = "3",
            ),
        )
    }

    @Test
    fun salesExtraChargesApplySelectionPercentageAndDebitDirection() {
        val settings = listOf(
            SalesTransactionChargeSetting(
                row = "percent",
                tableName = "amount",
                dataType = "PERCENTAGE",
                defaultValue = "5",
                accounts = "C",
            ),
            SalesTransactionChargeSetting(
                row = "debit",
                tableName = "amount",
                dataType = "AMOUNT",
                defaultValue = "7",
                accounts = "DEBIT",
            ),
            SalesTransactionChargeSetting(
                row = "customer",
                tableName = "customer_id",
                dataType = "NUMBER",
                defaultValue = "100",
                accounts = "C",
            ),
            SalesTransactionChargeSetting(
                row = "unselected",
                tableName = "amount",
                dataType = "AMOUNT",
                defaultValue = "50",
                accounts = "C",
            ),
        )

        assertEquals(
            3.0,
            calculateSalesExtraCharges(
                settings = settings,
                selectedRows = setOf("percent", "debit", "customer"),
                values = emptyMap(),
                baseAmount = 200.0,
            ),
        )
    }

    @Test
    fun salesDateRangeIncludesBothBoundsAndRejectsReversedOrMalformedDates() {
        assertTrue(isWithinSalesDateRange("2026-12-30", "2026-12-30", "2026-12-31"))
        assertTrue(isWithinSalesDateRange("2026-12-31T12:15:00", "2026-12-30", "2026-12-31"))
        assertFalse(isWithinSalesDateRange("2026-12-29", "2026-12-30", "2026-12-31"))
        assertFalse(isWithinSalesDateRange("2026-12-30", "2026-12-31", "2026-12-30"))
        assertFalse(isWithinSalesDateRange("bad", "2026-12-30", "2026-12-31"))
    }

    @Test
    fun salesDetailsPreserveGsonCamelCaseBatchNumberField() {
        val request = SalesDetailsRequest(
            sales_master_id = "S-1",
            menu_item_id = "ITEM-1",
            unit_id = "UNIT-1",
            qty = 1.0,
            box = 0.0,
            rate = 12.0,
            amount = 12.0,
            discount = 0.0,
            batch_id = "B-1",
            tax_id = "T-1",
            tax_amount = 2.16,
            cgst_per = 9.0,
            cgst_amt = 1.08,
            sgst_per = 9.0,
            sgst_amt = 1.08,
            igst_per = 0.0,
            igst_amt = 0.0,
            profit_per = 0.0,
            profit_amt = 0.0,
            total = 14.16,
            is_active = true,
            free_qty = 0.0,
            batchNumber = "LOT-1",
        )
        val encoded = backendJson.encodeToString(request)
        val fields = backendJson.parseToJsonElement(encoded).jsonObject

        assertTrue("batchNumber" in fields)
        assertFalse("batch_number" in fields)
    }
}
