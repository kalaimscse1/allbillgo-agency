package com.resb.agencyonline.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.resb.agencyonline.core.file.decodeMenuItemImportBase64
import com.resb.agencyonline.data.models.*
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.ApiResult
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.data.repository.Result
import com.resb.agencyonline.data.repository.apiFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MasterListState<T>(
    val loading: Boolean = true,
    val items: List<T> = emptyList(),
    val error: String? = null,
)

data class MenuItemMasterReferences(
    val menus: List<Menu> = emptyList(),
    val categories: List<MenuCategoryResponse> = emptyList(),
    val groups: List<TblInvItemCategoryGroup> = emptyList(),
    val kitchenCategories: List<KitchenCategory> = emptyList(),
    val taxes: List<Tax> = emptyList(),
    val units: List<TblUnit> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
)

class MenuMasterViewModel(
    apiRepository: ApiRepository,
    localRepository: LocalRepository,
) : BaseViewModel(apiRepository, localRepository) {
    private val _menus = MutableStateFlow(MasterListState<Menu>())
    val menus = _menus.asStateFlow()

    private val _menuItems = MutableStateFlow(MasterListState<TblMenuItemResponse>())
    val menuItems = _menuItems.asStateFlow()

    private val _categories = MutableStateFlow(MasterListState<MenuCategoryResponse>())
    val categories = _categories.asStateFlow()

    private val _groups = MutableStateFlow(MasterListState<TblInvItemCategoryGroup>())
    val groups = _groups.asStateFlow()

    private val _itemReferences = MutableStateFlow(MenuItemMasterReferences())
    val itemReferences = _itemReferences.asStateFlow()

    private val _formState = MutableStateFlow<FormState>(FormState.Valid())
    val formState = _formState.asStateFlow()

    fun loadMenus() {
        executeRequest(
            onLoading = { _menus.value = _menus.value.copy(loading = true, error = null) },
            onSuccess = { rows -> _menus.value = MasterListState(false, rows.filter { it.menu_name != "--" }.sortedBy { it.menu_name }) },
            onError = { _menus.value = _menus.value.copy(loading = false, error = it) },
            block = { apiRepository.getMasterMenus() },
        )
    }

    fun loadMenuItems() {
        executeRequest(
            onLoading = { _menuItems.value = _menuItems.value.copy(loading = true, error = null) },
            onSuccess = { rows -> _menuItems.value = MasterListState(false, rows.sortedBy { it.menu_item_name }) },
            onError = { _menuItems.value = _menuItems.value.copy(loading = false, error = it) },
            block = { apiRepository.getMasterMenuItems() },
        )
    }

    fun loadCategories() {
        executeRequest(
            onLoading = { _categories.value = _categories.value.copy(loading = true, error = null) },
            onSuccess = { rows -> _categories.value = MasterListState(false, rows.filter { it.item_cat_name != "--" }.sortedBy { it.item_cat_name }) },
            onError = { _categories.value = _categories.value.copy(loading = false, error = it) },
            block = { apiRepository.getMasterMenuCategories() },
        )
    }

    fun loadGroups() {
        executeRequest(
            onLoading = { _groups.value = _groups.value.copy(loading = true, error = null) },
            onSuccess = { rows -> _groups.value = MasterListState(false, rows.sortedBy { it.item_cat_group_name }) },
            onError = { _groups.value = _groups.value.copy(loading = false, error = it) },
            block = { apiRepository.getItemCategoryGroups() },
        )
    }

    fun loadMenuItemReferences() {
        _itemReferences.value = _itemReferences.value.copy(loading = true, error = null)
        executeRequest(
            onSuccess = { rows ->
                _itemReferences.value = _itemReferences.value.copy(menus = rows, loading = false)
            },
            onError = { failReferences(it) },
            block = { apiRepository.getMasterMenus() },
        )
        loadMenuItemCategories()
        loadMenuItemGroups()
        loadKitchenCategories()
        loadTaxes()
        loadUnits()
    }

    private fun loadMenuItemCategories() {
        executeRequest(
            onSuccess = { _itemReferences.value = _itemReferences.value.copy(categories = it, loading = false) },
            onError = { failReferences(it) },
            block = { apiRepository.getMasterMenuCategories() },
        )
    }

    private fun loadMenuItemGroups() {
        executeRequest(
            onSuccess = { _itemReferences.value = _itemReferences.value.copy(groups = it, loading = false) },
            onError = { failReferences(it) },
            block = { apiRepository.getItemCategoryGroups() },
        )
    }

    private fun loadKitchenCategories() {
        executeRequest(
            onSuccess = { _itemReferences.value = _itemReferences.value.copy(kitchenCategories = it, loading = false) },
            onError = { failReferences(it) },
            block = { apiRepository.getKitchenCategories() },
        )
    }

    private fun loadTaxes() {
        executeRequest(
            onSuccess = { _itemReferences.value = _itemReferences.value.copy(taxes = it.content, loading = false) },
            onError = { failReferences(it) },
            block = { apiRepository.getTaxes(0, 100) },
        )
    }

    private fun loadUnits() {
        executeRequest(
            onSuccess = { _itemReferences.value = _itemReferences.value.copy(units = it.content, loading = false) },
            onError = { failReferences(it) },
            block = { apiRepository.getUnits(0, 100) },
        )
    }

    private fun failReferences(message: String) {
        _itemReferences.value = _itemReferences.value.copy(loading = false, error = message)
    }

    fun resetFormState() {
        _formState.value = FormState.Valid()
    }

    private fun submit(block: suspend () -> Result<*>, onSuccess: () -> Unit) {
        _formState.value = FormState.Submitting()
        viewModelScope.launch {
            when (val result = block()) {
                is ApiResult.Success -> {
                    _formState.value = FormState.Submitted()
                    onSuccess()
                }
                is ApiResult.Failure -> _formState.value = FormState.Error(result.message)
            }
        }
    }

    private suspend fun <T> requireAvailable(
        checkResult: Result<Boolean>,
        label: String,
        create: suspend () -> Result<T>,
    ): Result<T> = when (checkResult) {
        is ApiResult.Success -> if (checkResult.data) create() else apiFailure(IllegalArgumentException("$label already exists"), "$label already exists")
        is ApiResult.Failure -> checkResult
    }

    private suspend fun <T> withNextCode(
        codeResult: Result<Map<String, String>>,
        create: suspend (String) -> Result<T>,
    ): Result<T> = when (codeResult) {
        is ApiResult.Success -> {
            val code = codeResult.data["nextCode"]
            if (code.isNullOrBlank()) apiFailure(IllegalStateException("The server did not return the next code"), "Unable to generate the next code")
            else create(code)
        }
        is ApiResult.Failure -> codeResult
    }

    fun saveMenu(menu: Menu, editing: Boolean) {
        val name = menu.menu_name.trim()
        if (name.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("name" to "Menu name is required"))
            return
        }
        if (menu.order_by.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("order" to "Order is required"))
            return
        }
        submit(
            block = {
                val oldName = _menus.value.items.firstOrNull { it.menu_id == menu.menu_id }?.menu_name
                if (editing && oldName == name) {
                    apiRepository.updateMasterMenu(menu.menu_id, menu)
                } else {
                    requireAvailable(apiRepository.checkMasterMenuExists(name), "Menu name") {
                        if (editing) apiRepository.updateMasterMenu(menu.menu_id, menu)
                        else withNextCode(apiRepository.getNextMasterMenuCode()) { code ->
                            apiRepository.createMasterMenu(menu.copy(menu_id = code))
                        }
                    }
                }
            },
            onSuccess = ::loadMenus,
        )
    }

    fun deleteMenu(id: String) = submit(
        block = { apiRepository.deleteMasterMenu(id) },
        onSuccess = ::loadMenus,
    )

    fun saveCategory(category: MenuCategoryRequest, editing: Boolean) {
        if (category.item_cat_name.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("name" to "Category name is required"))
            return
        }
        if (category.order_by.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("order" to "Order is required"))
            return
        }
        if (category.item_cat_group_id.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("group" to "Select an item category group"))
            return
        }
        submit(
            block = {
                val oldCategory = _categories.value.items.firstOrNull { it.item_cat_id == category.item_cat_id }
                if (editing && oldCategory != null && oldCategory.item_cat_name == category.item_cat_name &&
                    oldCategory.item_cat_group.item_cat_group_id == category.item_cat_group_id
                ) {
                    apiRepository.updateMasterMenuCategory(category.item_cat_id, category)
                } else {
                    requireAvailable(
                        apiRepository.checkMasterMenuCategoryExists(category.item_cat_group_id, category.item_cat_name),
                        "Category name",
                    ) {
                        if (editing) apiRepository.updateMasterMenuCategory(category.item_cat_id, category)
                        else withNextCode(apiRepository.getNextMasterMenuCategoryCode()) { code ->
                            apiRepository.createMasterMenuCategory(category.copy(item_cat_id = code))
                        }
                    }
                }
            },
            onSuccess = ::loadCategories,
        )
    }

    fun deleteCategory(id: String) = submit(
        block = { apiRepository.deleteMasterMenuCategory(id) },
        onSuccess = ::loadCategories,
    )

    fun saveGroup(group: TblInvItemCategoryGroup, editing: Boolean) {
        if (group.item_cat_group_name.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("name" to "Group name is required"))
            return
        }
        submit(
            block = {
                val oldName = _groups.value.items.firstOrNull {
                    it.item_cat_group_id == group.item_cat_group_id
                }?.item_cat_group_name
                if (editing && oldName == group.item_cat_group_name) {
                    apiRepository.updateItemCategoryGroup(group.item_cat_group_id, group)
                } else {
                    requireAvailable(apiRepository.checkItemCategoryGroupExists(group.item_cat_group_name), "Group name") {
                        if (editing) apiRepository.updateItemCategoryGroup(group.item_cat_group_id, group)
                        else withNextCode(apiRepository.getNextItemCategoryGroupCode()) { code ->
                            apiRepository.createItemCategoryGroup(group.copy(item_cat_group_id = code))
                        }
                    }
                }
            },
            onSuccess = ::loadGroups,
        )
    }

    fun deleteGroup(id: String) = submit(
        block = { apiRepository.deleteItemCategoryGroup(id) },
        onSuccess = ::loadGroups,
    )

    fun saveMenuItem(item: TblMenuItemRequest, editing: Boolean) {
        if (item.menu_item_name.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("name" to "Item name is required"))
            return
        }
        if (item.menu_id.isBlank() || item.item_cat_id.isBlank() || item.tax_id.isBlank()) {
            _formState.value = FormState.Invalid(mapOf("references" to "Select an item group, category and tax"))
            return
        }
        submit(
            block = {
                val oldName = _menuItems.value.items.firstOrNull {
                    it.menu_item_id == item.menu_item_id
                }?.menu_item_name
                if (editing && oldName == item.menu_item_name) {
                    apiRepository.updateMasterMenuItem(item.menu_item_id, item)
                } else {
                    requireAvailable(apiRepository.checkMasterMenuItemExists(item.menu_item_name), "Menu item name") {
                        if (editing) apiRepository.updateMasterMenuItem(item.menu_item_id, item)
                        else withNextCode(apiRepository.getNextMasterMenuItemCode()) { code ->
                            apiRepository.createMasterMenuItem(item.copy(menu_item_id = code))
                        }
                    }
                }
            },
            onSuccess = ::loadMenuItems,
        )
    }

    fun deleteMenuItem(id: String) = submit(
        block = {
            when (val settings = apiRepository.getInventorySettings()) {
                is ApiResult.Success -> {
                    val batchEnabled = settings.data.firstOrNull()?.batch
                        ?: return@submit apiFailure(IllegalStateException("Inventory settings are unavailable"), "Inventory settings are unavailable")
                    if (batchEnabled) apiRepository.deleteMasterMenuItem(id)
                    else apiRepository.deleteMasterMenuItemForBatch(id)
                }
                is ApiResult.Failure -> settings
            }
        },
        onSuccess = ::loadMenuItems,
    )

    fun importMenuItems(fileName: String, base64: String) {
        val bytes = try {
            decodeMenuItemImportBase64(base64)
        } catch (error: IllegalArgumentException) {
            _formState.value = FormState.Error(error.message ?: "The selected file is invalid")
            return
        }
        if (bytes.isEmpty()) {
            _formState.value = FormState.Error("The selected file is empty")
            return
        }
        submit(
            block = { apiRepository.importMasterMenuItems(fileName, bytes) },
            onSuccess = ::loadMenuItems,
        )
    }

    fun showImportError(message: String) {
        _formState.value = FormState.Error(message)
    }

}
