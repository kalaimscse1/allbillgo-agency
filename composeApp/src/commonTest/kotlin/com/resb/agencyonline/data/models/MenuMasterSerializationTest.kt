package com.resb.agencyonline.data.models

import com.resb.agencyonline.core.network.backendJson
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.assertEquals
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MenuMasterSerializationTest {
    @Test
    fun menuOrderByAcceptsNumericResponseAndRemainsStringOnRequests() {
        val response = backendJson.decodeFromString<Menu>(
            """{"menu_id":"1","menu_name":"Lunch","fullname":"","tamil_text":"","order_by":0,"start_time":0.0,"end_time":0.0,"group_by":"1","is_active":true}"""
        )

        assertEquals("0", response.order_by)
        val requestFields = backendJson.parseToJsonElement(
            backendJson.encodeToString(response)
        ).jsonObject
        assertEquals(JsonPrimitive("0"), requestFields["order_by"])
    }

    @Test
    fun menuCategoryAcceptsNumericOrderBy() {
        val response = backendJson.decodeFromString<MenuCategoryResponse>(
            """{"item_cat_id":"1","item_cat_name":"Primary","order_by":0,"fullname":"","tamil_text":"","item_cat_group":{"item_cat_group_id":"1","item_cat_group_name":"Primary","order_by":1,"fullname":"","tamil_text":"","is_active":true},"is_active":true}"""
        )

        assertEquals("0", response.order_by)
    }

    @Test
    fun menuItemResponseAcceptsNumericTaxPercentage() {
        val response = backendJson.decodeFromString<TblMenuItemResponse>(
            """{"menu_item_id":"1","menu_item_code":"1","item_specification":"","food_cost":0.0,"weight":0.0,"menu_item_name":"Tea","menu_item_name_tamil":"","menu_id":"1","menu_name":"Lunch","item_cat_id":"1","item_cat_name":"Primary","image":"","rate":1.0,"ac_rate":1.0,"parcel_rate":1.0,"parcel_charge":0.0,"tax_id":"1","tax_name":"GST","tax_percentage":5,"kitchen_cat_id":1,"kitchen_cat_name":"","is_available":"YES","preparation_time":0,"is_favourite":false,"stock_maintain":"NO","rate_lock":"NO","unit_id":"1","unit_name":"Nos","min_stock":0,"hsn_code":"","order_by":0,"is_inventory":0,"is_raw":"NO","cess_per":"0","cess_specific":0.0,"is_active":1,"show_product":true,"expiry_lock":false,"mrp_rate":1.0,"purchase_rate":0.0,"discount":"0","location":""}"""
        )

        assertEquals("5", response.tax_percentage)
    }

    @Test
    fun menuItemRequestKeepsAndroidWireFieldNames() {
        val request = TblMenuItemRequest(
            menu_item_id = "ITEM-1",
            menu_item_code = "1001",
            menu_item_name = "Tea",
            item_specification = "Tea",
            weight = 0.0,
            menu_item_name_tamil = "",
            menu_id = "MENU-1",
            item_cat_id = "CAT-1",
            image = "",
            rate = 12.0,
            ac_rate = 12.0,
            parcel_rate = 12.0,
            food_cost = 0.0,
            parcel_charge = 0.0,
            tax_id = "TAX-1",
            kitchen_cat_id = 1,
            is_available = "YES",
            preparation_time = 0,
            is_favourite = false,
            stock_maintain = "YES",
            rate_lock = "NO",
            unit_id = "UNIT-1",
            min_stock = 0,
            hsn_code = "",
            order_by = 1,
            is_inventory = 1,
            is_raw = "NO",
            cess_specific = 0.0,
            expiry_lock = false,
            mrp_rate = 12.0,
            show_product = true,
            purchase_rate = 0.0,
            discount = "0",
            location = "",
            is_active = 1,
        )

        val fields = backendJson.parseToJsonElement(backendJson.encodeToString(request)).jsonObject

        assertTrue("menu_item_id" in fields)
        assertTrue("menu_id" in fields)
        assertTrue("item_cat_id" in fields)
        assertTrue("purchase_rate" in fields)
        assertFalse("menuItemId" in fields)
        assertFalse("menuId" in fields)
    }
}
