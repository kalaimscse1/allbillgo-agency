package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MenuViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {

    sealed interface MenuListState {
        data class Loading(val message: String = "Loading menus...") : MenuListState
        data class Success(val menus: List<MenuResponse>) : MenuListState
        data class Error(val message: String) : MenuListState
    }

    private val _menuListState = MutableStateFlow<MenuListState>(MenuListState.Loading())
    val menuListState = _menuListState.asStateFlow()

    sealed interface MenuItemState {
        data class Loading(val message: String = "Loading menu items...") : MenuItemState
        data class Success(
            val items: List<MenuItemResponse>,
            val hasMore: Boolean,
            val currentPage: Int
        ) : MenuItemState
        data class Error(val message: String) : MenuItemState
    }

    private val _menuItemState = MutableStateFlow<MenuItemState>(MenuItemState.Loading())
    val menuItemState = _menuItemState.asStateFlow()

    sealed interface FormState {
        data object Valid : FormState { operator fun invoke() = this }
        data class Invalid(val errors: Map<String, String>) : FormState
        data object Submitting : FormState { operator fun invoke() = this }
        data object Success : FormState { operator fun invoke() = this }
        data class Error(val message: String) : FormState
    }

    private val _menuFormState = MutableStateFlow<FormState>(FormState.Valid())
    val menuFormState = _menuFormState.asStateFlow()

    private val _menuItemFormState = MutableStateFlow<FormState>(FormState.Valid())
    val menuItemFormState = _menuItemFormState.asStateFlow()

    var currentMenuId: Long by mutableStateOf(0)
    var currentItemPage = 0
    private val pageSize = 20

    // Menu form fields
    var menuName: String by mutableStateOf("")
    var menuDescription: String by mutableStateOf("")
    var menuIsActive: Boolean by mutableStateOf(true)

    // Menu Item form fields
    var menuItemName: String by mutableStateOf("")
    var price: Double by mutableStateOf(0.0)
    var categoryId: Long? by mutableStateOf(null)
    var description: String by mutableStateOf("")
    var imageUrl: String by mutableStateOf("")
    var isVeg: Boolean by mutableStateOf(true)
    var isActive: Boolean by mutableStateOf(true)
    var sortOrder: Int by mutableStateOf(0)

    private val _categories = MutableStateFlow<List<MenuItemResponse>>(emptyList())
    val categories = _categories.asStateFlow()

    init {
        loadMenus()
    }

    fun loadMenus() {
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<MenuResponse> ->
                _menuListState.value = MenuListState.Success(response.content)
            },
            onError = { message -> _menuListState.value = MenuListState.Error(message) }
        ) {
            apiRepository.getMenus(0, 100)
        }
    }

    fun loadMenuItems(menuId: Long, append: Boolean = false) {
        currentMenuId = menuId
        if (!append) currentItemPage = 0
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: PaginatedResponse<MenuItemResponse> ->
                val currentData = when (val state = _menuItemState.value) {
                    is MenuItemState.Success -> state.items
                    else -> emptyList()
                }
                val newData = if (append) currentData + response.content else response.content
                _menuItemState.value = MenuItemState.Success(
                    items = newData,
                    hasMore = !response.last,
                    currentPage = response.pageNumber
                )
                currentItemPage = response.pageNumber + 1
            },
            onError = { message -> _menuItemState.value = MenuItemState.Error(message) }
        ) {
            apiRepository.getMenuItems(menuId, currentItemPage, pageSize)
        }
    }

    fun loadMoreMenuItems() {
        val state = _menuItemState.value
        if (state is MenuItemState.Success && state.hasMore) loadMenuItems(currentMenuId, append = true)
    }

    fun createMenu() {
        val errors = mutableMapOf<String, String>()
        if (menuName.isBlank()) errors["menuName"] = "Menu name required"
        if (errors.isNotEmpty()) { _menuFormState.value = FormState.Invalid(errors); return }
        _menuFormState.value = FormState.Submitting()
        val request = MenuRequest(
            menu_id = "", menu_name = menuName, order_by = "0", start_time = 0f,
            end_time = 0f, is_active = menuIsActive, fullname = menuDescription,
            tamil_text = "", group_by = ""
        )
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: MenuResponse ->
                _menuFormState.value = FormState.Success()
                val state = _menuListState.value
                if (state is MenuListState.Success) {
                    _menuListState.value = MenuListState.Success(menus = listOf(response) + state.menus)
                }
            },
            onError = { message -> _menuFormState.value = FormState.Error(message) }
        ) {
            apiRepository.createMenu(request)
        }
    }

    fun createMenuItem() {
        val errors = mutableMapOf<String, String>()
        if (menuItemName.isBlank()) errors["menuItemName"] = "Item name required"
        if (price <= 0) errors["price"] = "Price must be greater than 0"
        if (errors.isNotEmpty()) { _menuItemFormState.value = FormState.Invalid(errors); return }
        _menuItemFormState.value = FormState.Submitting()
        val request = MenuItemRequest(
            menu_item_id = "", menu_item_code = "", menu_item_name = menuItemName,
            item_specification = description, weight = 0.0, menu_item_name_tamil = "",
            menu_id = currentMenuId.toString(), item_cat_id = categoryId?.toString().orEmpty(),
            image = imageUrl, rate = price, ac_rate = price, parcel_rate = price,
            food_cost = 0.0, parcel_charge = 0.0, tax_id = "", kitchen_cat_id = 0,
            is_available = if (isActive) "1" else "0", preparation_time = 0,
            is_favourite = isVeg, stock_maintain = "", rate_lock = "",
            unit_id = "", min_stock = 0, hsn_code = "", order_by = sortOrder.toLong(),
            is_inventory = 1, is_raw = "", cess_specific = 0.0, expiry_lock = false,
            mrp_rate = price, show_product = true, purchase_rate = price,
            discount = "0", location = "", is_active = if (isActive) 1 else 0
        )
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: MenuItemResponse ->
                _menuItemFormState.value = FormState.Success()
                val state = _menuItemState.value
                if (state is MenuItemState.Success) {
                    _menuItemState.value = MenuItemState.Success(items = listOf(response) + state.items, hasMore = state.hasMore, currentPage = state.currentPage)
                }
            },
            onError = { message -> _menuItemFormState.value = FormState.Error(message) }
        ) {
            apiRepository.createMenuItem(request)
        }
    }

    fun updateMenuItem(id: Long) {
        val errors = mutableMapOf<String, String>()
        if (menuItemName.isBlank()) errors["menuItemName"] = "Item name required"
        if (price <= 0) errors["price"] = "Price must be greater than 0"
        if (errors.isNotEmpty()) { _menuItemFormState.value = FormState.Invalid(errors); return }
        _menuItemFormState.value = FormState.Submitting()
        val request = MenuItemRequest(
            menu_item_id = id.toString(), menu_item_code = "", menu_item_name = menuItemName,
            item_specification = description, weight = 0.0, menu_item_name_tamil = "",
            menu_id = currentMenuId.toString(), item_cat_id = categoryId?.toString().orEmpty(),
            image = imageUrl, rate = price, ac_rate = price, parcel_rate = price,
            food_cost = 0.0, parcel_charge = 0.0, tax_id = "", kitchen_cat_id = 0,
            is_available = if (isActive) "1" else "0", preparation_time = 0,
            is_favourite = isVeg, stock_maintain = "", rate_lock = "",
            unit_id = "", min_stock = 0, hsn_code = "", order_by = sortOrder.toLong(),
            is_inventory = 1, is_raw = "", cess_specific = 0.0, expiry_lock = false,
            mrp_rate = price, show_product = true, purchase_rate = price,
            discount = "0", location = "", is_active = if (isActive) 1 else 0
        )
        executeRequest(
            onLoading = { _ -> },
            onSuccess = { response: MenuItemResponse ->
                _menuItemFormState.value = FormState.Success()
                val state = _menuItemState.value
                if (state is MenuItemState.Success) {
                    _menuItemState.value = state.copy(items = state.items.map { if (it.id == id.toString()) response else it })
                }
            },
            onError = { message -> _menuItemFormState.value = FormState.Error(message) }
        ) {
            apiRepository.updateMenuItem(id, request)
        }
    }

    fun deleteMenuItem(id: Long, onSuccess: () -> Unit) {
        executeRequest(onLoading = { _ -> }, onSuccess = { _: Boolean -> onSuccess() }, onError = { message -> _menuItemFormState.value = FormState.Error(message) }) {
            apiRepository.deleteMenuItem(id)
        }
    }

    fun clearMenuForm() {
        menuName = ""; menuDescription = ""; menuIsActive = true
        _menuFormState.value = FormState.Valid()
    }

    fun clearMenuItemForm() {
        menuItemName = ""; price = 0.0; categoryId = null; description = ""; imageUrl = ""; isVeg = true; isActive = true; sortOrder = 0
        _menuItemFormState.value = FormState.Valid()
    }

    fun populateFromMenuItem(item: MenuItemResponse) {
        menuItemName = item.menuItemName
        price = item.price
        categoryId = item.categoryId.toLongOrNull()
        description = item.description ?: ""
        imageUrl = item.imageUrl ?: ""
        isVeg = item.isVeg
        isActive = item.isActive
        sortOrder = item.sortOrder
    }
}