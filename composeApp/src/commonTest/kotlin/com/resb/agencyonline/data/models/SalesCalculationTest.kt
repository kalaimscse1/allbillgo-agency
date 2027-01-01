package com.resb.agencyonline.data.models

import com.resb.agencyonline.core.network.backendJson
import com.resb.agencyonline.presentation.viewmodel.isWithinSalesDateRange
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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
    fun salesEntryAppliesLineDiscountBeforeInclusiveGst() {
        val result = calculateSalesEntryLineAmounts(
            quantity = 2.0,
            rate = 59.0,
            discountPercent = 10.0,
            tax = Tax(
                tax_id = "T-1",
                tax_name = "GST 18%",
                fullname = "GST 18%",
                tax_per = 18.0,
                sgst_per = 9.0,
                cgst_per = 9.0,
                igst_per = 18.0,
                order_by = 1,
            ),
            isTaxIncluded = true,
        )

        assertEquals(118.0, result.grossAmount)
        assertEquals(11.8, result.discountAmount, 0.000001)
        assertEquals(90.0, result.gst.basePrice, 0.000001)
        assertEquals(16.2, result.gst.gstAmount, 0.000001)
        assertEquals(106.2, result.gst.totalPrice, 0.000001)
    }

    @Test
    fun salesEntryRejectsDiscountsAboveOneHundredPercent() {
        assertFailsWith<IllegalArgumentException> {
            calculateSalesEntryLineAmounts(
                quantity = 1.0,
                rate = 100.0,
                discountPercent = 100.1,
                tax = Tax(
                    tax_id = "T-1",
                    tax_name = "GST",
                    fullname = "GST",
                    tax_per = 0.0,
                    sgst_per = 0.0,
                    cgst_per = 0.0,
                    igst_per = 0.0,
                    order_by = 1,
                ),
                isTaxIncluded = false,
            )
        }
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

    @Test
    fun purchaseWithDetailsSerializesMasterItemsAndCounterMetadata() {
        val request = PurchaseWithDetailsRequest(
            master = PurchaseMasterRequest(
                purchase_master_id = "P-1",
                purchase_date = "2026-12-31",
                purchase_time = "12:00:00",
                ledger_id = "L-1",
                invoice_no = "SUP-1",
                invoice_date = "2026-12-31",
                total_qty = 2.0,
                total_amount = 100.0,
                total_tax = 18.0,
                discount = 0.0,
                net_amount = 118.0,
                remarks = "",
                godown_id = "G-1",
                transaction_id = "TR-1",
                total_box = 0.0,
                member_id = "1",
                member = "V-1",
            ),
            details = listOf(
                PurchaseDetailsRequest(
                    purchase_master_id = "P-1",
                    menu_item_id = "I-1",
                    unit_id = "U-1",
                    qty = 2.0,
                    box = 0.0,
                    free_qty = 0.0,
                    mrp_rate = 60.0,
                    rate = 50.0,
                    cost = 50.0,
                    sales_rate = 70.0,
                    amount = 100.0,
                    discount = 0.0,
                    batch_id = "B-1",
                    tax_id = "T-1",
                    tax_amount = 18.0,
                    cgst_per = "9",
                    cgst_amt = 9.0,
                    sgst_per = "9",
                    sgst_amt = 9.0,
                    igst_per = "0",
                    igst_amt = 0.0,
                    profit_per = 0.0,
                    profit_amt = 0.0,
                    total = 118.0,
                ),
            ),
            voucherType = "ITEM PURCHASE",
            counterId = "C-1",
        )

        val payload = backendJson.parseToJsonElement(backendJson.encodeToString(request)).jsonObject
        val detail = payload.getValue("details").jsonArray.single().jsonObject

        assertTrue("master" in payload)
        assertTrue("voucherType" in payload)
        assertTrue("counterId" in payload)
        assertEquals("P-1", detail.getValue("purchase_master_id").jsonPrimitive.content)
        assertEquals("B-1", detail.getValue("batch_id").jsonPrimitive.content)
        assertEquals("9", detail.getValue("cgst_per").jsonPrimitive.content)
    }
}
