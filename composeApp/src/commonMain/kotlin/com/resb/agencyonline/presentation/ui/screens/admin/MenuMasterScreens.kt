package com.resb.agencyonline.presentation.ui.screens.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.data.models.Menu
import com.resb.agencyonline.data.models.MenuCategoryRequest
import com.resb.agencyonline.data.models.MenuCategoryResponse
import com.resb.agencyonline.data.models.TblInvItemCategoryGroup
import com.resb.agencyonline.data.models.TblMenuItemRequest
import com.resb.agencyonline.data.models.TblMenuItemResponse
import com.resb.agencyonline.core.file.pickMenuItemImportFile
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.viewmodel.FormState
import com.resb.agencyonline.presentation.viewmodel.MasterListState
import com.resb.agencyonline.presentation.viewmodel.MenuMasterViewModel

@Composable
fun MenuSettingsScreen(viewModel: MenuMasterViewModel = org.koin.compose.koinInject()) {
    val state by viewModel.menus.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Menu?>(null) }
    var deleting by remember { mutableStateOf<Menu?>(null) }

    LaunchedEffect(Unit) { viewModel.loadMenus() }
    LaunchedEffect(formState) { if (formState is FormState.Submitted) showEditor = false }

    CatalogListPage(
        title = "Item Group",
        query = query,
        onQueryChange = { query = it },
        state = state,
        rows = state.items.filter { it.menu_name.contains(query, ignoreCase = true) },
        emptyMessage = "No Item Group found",
        onRefresh = viewModel::loadMenus,
        onAdd = { viewModel.resetFormState(); editing = null; showEditor = true },
    ) { menu ->
        CatalogRow(
            title = menu.menu_name,
            subtitle = listOf(menu.fullname, "Order ${menu.order_by}").filter(String::isNotBlank).joinToString(" · "),
            active = menu.is_active,
            onEdit = { viewModel.resetFormState(); editing = menu; showEditor = true },
            onDelete = { deleting = menu },
        )
    }

    if (showEditor) {
        MenuEditorDialog(
            menu = editing,
            defaultOrder = ((state.items.mapNotNull { it.order_by.toLongOrNull() }.maxOrNull() ?: 0L) + 1L).toString(),
            formState = formState,
            onDismiss = { showEditor = false },
            onSave = viewModel::saveMenu,
        )
    }
    DeleteDialog(
        title = deleting?.menu_name.orEmpty(),
        onDismiss = { deleting = null },
        onConfirm = { deleting?.let { viewModel.deleteMenu(it.menu_id) }; deleting = null },
    )
}

@Composable
fun MenuItemSettingsScreen(viewModel: MenuMasterViewModel = org.koin.compose.koinInject()) {
    val state by viewModel.menuItems.collectAsStateWithLifecycle()
    val references by viewModel.itemReferences.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TblMenuItemResponse?>(null) }
    var deleting by remember { mutableStateOf<TblMenuItemResponse?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadMenuItems()
        viewModel.loadMenuItemReferences()
    }
    LaunchedEffect(formState) { if (formState is FormState.Submitted) showEditor = false }

    CatalogListPage(
        title = "Items",
        query = query,
        onQueryChange = { query = it },
        state = state,
        rows = state.items.filter {
            it.menu_item_name.contains(query, ignoreCase = true) ||
                it.menu_item_name_tamil.contains(query, ignoreCase = true) ||
                it.menu_item_code.contains(query, ignoreCase = true)
        },
        emptyMessage = "No items found",
        onRefresh = { viewModel.loadMenuItems(); viewModel.loadMenuItemReferences() },
        onImport = {
            viewModel.resetFormState()
            pickMenuItemImportFile { fileName, base64, error ->
                when {
                    error != null -> viewModel.showImportError(error)
                    fileName != null && base64 != null -> viewModel.importMenuItems(fileName, base64)
                }
            }
        },
        feedback = formState,
        onAdd = { viewModel.resetFormState(); editing = null; showEditor = true },
    ) { item ->
        CatalogRow(
            title = item.menu_item_name,
            subtitle = listOf(
                item.menu_item_name_tamil,
                item.menu_name,
                item.item_cat_name,
                item.rate.toString(),
            ).filter(String::isNotBlank).joinToString(" · "),
            active = item.is_active != 0L,
            onEdit = { viewModel.resetFormState(); editing = item; showEditor = true },
            onDelete = { deleting = item },
        )
    }

    if (showEditor) {
        MenuItemEditorDialog(
            item = editing,
            references = references,
            defaultOrder = ((state.items.maxOfOrNull { it.order_by } ?: 0L) + 1L).toString(),
            formState = formState,
            onDismiss = { showEditor = false },
            onSave = viewModel::saveMenuItem,
        )
    }
    DeleteDialog(
        title = deleting?.menu_item_name.orEmpty(),
        onDismiss = { deleting = null },
        onConfirm = { deleting?.let { viewModel.deleteMenuItem(it.menu_item_id) }; deleting = null },
    )
}

@Composable
fun MenuCategorySettingsScreen(viewModel: MenuMasterViewModel = org.koin.compose.koinInject()) {
    val state by viewModel.categories.collectAsStateWithLifecycle()
    val groupsState by viewModel.groups.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<MenuCategoryResponse?>(null) }
    var deleting by remember { mutableStateOf<MenuCategoryResponse?>(null) }

    LaunchedEffect(Unit) { viewModel.loadCategories(); viewModel.loadGroups() }
    LaunchedEffect(formState) { if (formState is FormState.Submitted) showEditor = false }

    CatalogListPage(
        title = "Item Categories",
        query = query,
        onQueryChange = { query = it },
        state = state,
        rows = state.items.filter {
            it.item_cat_name.contains(query, ignoreCase = true) ||
                it.item_cat_group.item_cat_group_name.contains(query, ignoreCase = true)
        },
        emptyMessage = "No item categories found",
        onRefresh = { viewModel.loadCategories(); viewModel.loadGroups() },
        onAdd = { viewModel.resetFormState(); editing = null; showEditor = true },
    ) { category ->
        CatalogRow(
            title = category.item_cat_name,
            subtitle = listOf(category.item_cat_group.item_cat_group_name, category.fullname, "Order ${category.order_by}")
                .filter(String::isNotBlank).joinToString(" · "),
            active = category.is_active,
            onEdit = { viewModel.resetFormState(); editing = category; showEditor = true },
            onDelete = { deleting = category },
        )
    }

    if (showEditor) {
        MenuCategoryEditorDialog(
            category = editing,
            groups = groupsState.items,
            defaultOrder = ((state.items.mapNotNull { it.order_by.toLongOrNull() }.maxOrNull() ?: 0L) + 1L).toString(),
            formState = formState,
            onDismiss = { showEditor = false },
            onSave = viewModel::saveCategory,
        )
    }
    DeleteDialog(
        title = deleting?.item_cat_name.orEmpty(),
        onDismiss = { deleting = null },
        onConfirm = { deleting?.let { viewModel.deleteCategory(it.item_cat_id) }; deleting = null },
    )
}

@Composable
fun ItemCategoryGroupScreen(viewModel: MenuMasterViewModel = org.koin.compose.koinInject()) {
    val state by viewModel.groups.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var showEditor by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TblInvItemCategoryGroup?>(null) }
    var deleting by remember { mutableStateOf<TblInvItemCategoryGroup?>(null) }

    LaunchedEffect(Unit) { viewModel.loadGroups() }
    LaunchedEffect(formState) { if (formState is FormState.Submitted) showEditor = false }

    CatalogListPage(
        title = "Item Category Groups",
        query = query,
        onQueryChange = { query = it },
        state = state,
        rows = state.items.filter {
            it.item_cat_group_name.contains(query, ignoreCase = true) ||
                it.fullname.contains(query, ignoreCase = true)
        },
        emptyMessage = "No item category groups found",
        onRefresh = viewModel::loadGroups,
        onAdd = { viewModel.resetFormState(); editing = null; showEditor = true },
    ) { group ->
        CatalogRow(
            title = group.item_cat_group_name,
            subtitle = listOf(group.fullname, "Order ${group.order_by}").filter(String::isNotBlank).joinToString(" · "),
            active = group.is_active,
            onEdit = { viewModel.resetFormState(); editing = group; showEditor = true },
            onDelete = { deleting = group },
        )
    }

    if (showEditor) {
        CategoryGroupEditorDialog(
            group = editing,
            defaultOrder = ((state.items.maxOfOrNull { it.order_by } ?: 0L) + 1L).toString(),
            formState = formState,
            onDismiss = { showEditor = false },
            onSave = viewModel::saveGroup,
        )
    }
    DeleteDialog(
        title = deleting?.item_cat_group_name.orEmpty(),
        onDismiss = { deleting = null },
        onConfirm = { deleting?.let { viewModel.deleteGroup(it.item_cat_group_id) }; deleting = null },
    )
}

@Composable
private fun <T> CatalogListPage(
    title: String,
    query: String,
    onQueryChange: (String) -> Unit,
    state: MasterListState<T>,
    rows: List<T>,
    emptyMessage: String,
    onRefresh: () -> Unit,
    onImport: (() -> Unit)? = null,
    feedback: FormState? = null,
    onAdd: () -> Unit,
    row: @Composable (T) -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = title,
                actions = {
                    if (onImport != null) {
                        TextButton(onClick = onImport) { Text("Import Excel") }
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onAdd) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                    }
                },
            )
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Search") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Text(
                text = "Total: ${rows.size}",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            when (feedback) {
                is FormState.Error -> Text(feedback.message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                is FormState.Invalid -> Text(feedback.errors.values.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                is FormState.Submitted -> Text("Operation completed.", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                else -> Unit
            }
            when {
                state.loading && state.items.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                state.error != null && state.items.isEmpty() -> Text(
                    text = state.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp),
                )
                rows.isEmpty() -> Text(emptyMessage, modifier = Modifier.padding(16.dp))
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(rows) { row(it) }
                }
            }
        }
    }
}

@Composable
private fun CatalogRow(
    title: String,
    subtitle: String,
    active: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, top = 10.dp, end = 8.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(
                    listOf(subtitle, if (active) "Active" else "Inactive").filter(String::isNotBlank).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
        }
    }
}

@Composable
private fun MenuEditorDialog(
    menu: Menu?,
    defaultOrder: String,
    formState: FormState,
    onDismiss: () -> Unit,
    onSave: (Menu, Boolean) -> Unit,
) {
    var name by remember(menu) { mutableStateOf(menu?.menu_name.orEmpty()) }
    var fullname by remember(menu) { mutableStateOf(menu?.fullname.orEmpty()) }
    var tamil by remember(menu) { mutableStateOf(menu?.tamil_text.orEmpty()) }
    var order by remember(menu) { mutableStateOf(menu?.order_by ?: defaultOrder) }
    var startTime by remember(menu) { mutableStateOf(menu?.start_time?.toString().orEmpty()) }
    var endTime by remember(menu) { mutableStateOf(menu?.end_time?.toString().orEmpty()) }
    var groupBy by remember(menu) { mutableStateOf(menu?.group_by.orEmpty()) }
    var active by remember(menu) { mutableStateOf(menu?.is_active ?: true) }

    EditorDialog(
        title = if (menu == null) "Add Menu" else "Edit Menu",
        formState = formState,
        onDismiss = onDismiss,
        onSave = {
            onSave(
                Menu(
                    menu_id = menu?.menu_id.orEmpty(),
                    menu_name = name.trim(),
                    order_by = order,
                    start_time = startTime.toFloatOrNull() ?: 0f,
                    end_time = endTime.toFloatOrNull() ?: 0f,
                    is_active = active,
                    fullname = fullname,
                    tamil_text = tamil,
                    group_by = groupBy,
                ),
                menu != null,
            )
        },
    ) {
        CatalogField(name, { name = it }, "Menu name *")
        CatalogField(fullname, { fullname = it }, "Full name")
        CatalogField(tamil, { tamil = it }, "Tamil text")
        CatalogField(order, { order = it }, "Order", KeyboardType.Number)
        CatalogField(startTime, { startTime = it }, "Start time", KeyboardType.Decimal)
        CatalogField(endTime, { endTime = it }, "End time", KeyboardType.Decimal)
        CatalogField(groupBy, { groupBy = it }, "Group by")
        ActiveSwitch(active, { active = it })
    }
}

@Composable
private fun MenuCategoryEditorDialog(
    category: MenuCategoryResponse?,
    groups: List<TblInvItemCategoryGroup>,
    defaultOrder: String,
    formState: FormState,
    onDismiss: () -> Unit,
    onSave: (MenuCategoryRequest, Boolean) -> Unit,
) {
    var name by remember(category) { mutableStateOf(category?.item_cat_name.orEmpty()) }
    var fullname by remember(category) { mutableStateOf(category?.fullname.orEmpty()) }
    var tamil by remember(category) { mutableStateOf(category?.tamil_text.orEmpty()) }
    var order by remember(category) { mutableStateOf(category?.order_by ?: defaultOrder) }
    var groupId by remember(category) {
        mutableStateOf(category?.item_cat_group?.item_cat_group_id.orEmpty())
    }
    var active by remember(category) { mutableStateOf(category?.is_active ?: true) }
    LaunchedEffect(category, groups) {
        if (category == null && groupId.isBlank()) groupId = groups.firstOrNull()?.item_cat_group_id.orEmpty()
    }

    EditorDialog(
        title = if (category == null) "Add Menu Category" else "Edit Menu Category",
        formState = formState,
        onDismiss = onDismiss,
        onSave = {
            onSave(
                MenuCategoryRequest(
                    item_cat_id = category?.item_cat_id.orEmpty(),
                    item_cat_name = name.trim(),
                    order_by = order,
                    fullname = fullname,
                    tamil_text = tamil,
                    item_cat_group_id = groupId,
                    is_active = active,
                ),
                category != null,
            )
        },
    ) {
        CatalogField(name, { name = it }, "Category name *")
        CatalogField(fullname, { fullname = it }, "Full name")
        CatalogField(tamil, { tamil = it }, "Tamil text")
        CatalogField(order, { order = it }, "Order", KeyboardType.Number)
        CatalogDropdown(
            label = "Item category group *",
            selected = groups.firstOrNull { it.item_cat_group_id == groupId }?.item_cat_group_name.orEmpty(),
            options = groups.map { it.item_cat_group_id to it.item_cat_group_name },
            onSelected = { groupId = it },
        )
        ActiveSwitch(active, { active = it })
    }
}

@Composable
private fun CategoryGroupEditorDialog(
    group: TblInvItemCategoryGroup?,
    defaultOrder: String,
    formState: FormState,
    onDismiss: () -> Unit,
    onSave: (TblInvItemCategoryGroup, Boolean) -> Unit,
) {
    var name by remember(group) { mutableStateOf(group?.item_cat_group_name.orEmpty()) }
    var fullname by remember(group) { mutableStateOf(group?.fullname.orEmpty()) }
    var tamil by remember(group) { mutableStateOf(group?.tamil_text.orEmpty()) }
    var order by remember(group) { mutableStateOf(group?.order_by?.toString() ?: defaultOrder) }
    var active by remember(group) { mutableStateOf(group?.is_active ?: true) }

    EditorDialog(
        title = if (group == null) "Add Item Category Group" else "Edit Item Category Group",
        formState = formState,
        onDismiss = onDismiss,
        onSave = {
            onSave(
                TblInvItemCategoryGroup(
                    item_cat_group_id = group?.item_cat_group_id.orEmpty(),
                    item_cat_group_name = name.trim(),
                    order_by = order.toLongOrNull() ?: 0L,
                    fullname = fullname,
                    tamil_text = tamil,
                    is_active = active,
                ),
                group != null,
            )
        },
    ) {
        CatalogField(name, { name = it }, "Group name *")
        CatalogField(fullname, { fullname = it }, "Full name")
        CatalogField(tamil, { tamil = it }, "Tamil text")
        CatalogField(order, { order = it }, "Order", KeyboardType.Number)
        ActiveSwitch(active, { active = it })
    }
}

@Composable
private fun MenuItemEditorDialog(
    item: TblMenuItemResponse?,
    references: com.resb.agencyonline.presentation.viewmodel.MenuItemMasterReferences,
    defaultOrder: String,
    formState: FormState,
    onDismiss: () -> Unit,
    onSave: (TblMenuItemRequest, Boolean) -> Unit,
) {
    var name by remember(item) { mutableStateOf(item?.menu_item_name.orEmpty()) }
    var specification by remember(item) { mutableStateOf(item?.item_specification.orEmpty()) }
    var tamil by remember(item) { mutableStateOf(item?.menu_item_name_tamil.orEmpty()) }
    var barcode by remember(item) { mutableStateOf(item?.menu_item_code.orEmpty()) }
    var menuId by remember(item) { mutableStateOf(item?.menu_id.orEmpty()) }
    var categoryId by remember(item) { mutableStateOf(item?.item_cat_id.orEmpty()) }
    var taxId by remember(item) { mutableStateOf(item?.tax_id.orEmpty()) }
    var kitchenId by remember(item) { mutableStateOf(item?.kitchen_cat_id ?: 0L) }
    var unitId by remember(item) { mutableStateOf(item?.unit_id.orEmpty()) }
    var rate by remember(item) { mutableStateOf(item?.rate?.toString().orEmpty()) }
    var acRate by remember(item) { mutableStateOf(item?.ac_rate?.toString().orEmpty()) }
    var parcelRate by remember(item) { mutableStateOf(item?.parcel_rate?.toString().orEmpty()) }
    var parcelCharge by remember(item) { mutableStateOf(item?.parcel_charge?.toString().orEmpty()) }
    var purchaseRate by remember(item) { mutableStateOf(item?.purchase_rate?.toString().orEmpty()) }
    var mrpRate by remember(item) { mutableStateOf(item?.mrp_rate?.toString().orEmpty()) }
    var minStock by remember(item) { mutableStateOf(item?.min_stock?.toString().orEmpty()) }
    var hsn by remember(item) { mutableStateOf(item?.hsn_code.orEmpty()) }
    var order by remember(item) { mutableStateOf(item?.order_by?.toString() ?: defaultOrder) }
    var preparationTime by remember(item) { mutableStateOf(item?.preparation_time?.toString().orEmpty()) }
    var weight by remember(item) { mutableStateOf(item?.weight?.toString().orEmpty()) }
    var discount by remember(item) { mutableStateOf(item?.discount.orEmpty()) }
    var location by remember(item) { mutableStateOf(item?.location.orEmpty()) }
    var available by remember(item) { mutableStateOf(item?.is_available ?: "YES") }
    var stockMaintain by remember(item) { mutableStateOf(item?.stock_maintain ?: "YES") }
    var rateLock by remember(item) { mutableStateOf(item?.rate_lock ?: "NO") }
    var raw by remember(item) { mutableStateOf(item?.is_raw ?: "NO") }
    var inventory by remember(item) { mutableStateOf(item?.is_inventory ?: 1L) }
    var active by remember(item) { mutableStateOf(item?.is_active != 0L) }
    var favorite by remember(item) { mutableStateOf(item?.is_favourite ?: false) }
    var showProduct by remember(item) { mutableStateOf(item?.show_product ?: false) }
    var expiryLock by remember(item) { mutableStateOf(item?.expiry_lock ?: false) }
    LaunchedEffect(item, references) {
        if (item == null) {
            if (menuId.isBlank()) menuId = references.menus.firstOrNull()?.menu_id.orEmpty()
            if (categoryId.isBlank()) categoryId = references.categories.firstOrNull()?.item_cat_id.orEmpty()
            if (taxId.isBlank()) taxId = references.taxes.firstOrNull()?.tax_id.orEmpty()
            if (kitchenId == 0L) kitchenId = references.kitchenCategories.firstOrNull()?.kitchen_cat_id ?: 0L
            if (unitId.isBlank()) unitId = references.units.firstOrNull()?.unit_id.orEmpty()
        }
    }

    EditorDialog(
        title = if (item == null) "Add Menu Item" else "Edit Menu Item",
        formState = formState,
        onDismiss = onDismiss,
        onSave = {
            onSave(
                TblMenuItemRequest(
                    menu_item_id = item?.menu_item_id.orEmpty(),
                    menu_item_code = barcode,
                    menu_item_name = name.trim(),
                    item_specification = specification.ifBlank { name.trim() },
                    weight = weight.toDoubleOrNull() ?: 0.0,
                    menu_item_name_tamil = tamil,
                    menu_id = menuId,
                    item_cat_id = categoryId,
                    image = item?.image.orEmpty(),
                    rate = rate.toDoubleOrNull() ?: 0.0,
                    ac_rate = acRate.toDoubleOrNull() ?: 0.0,
                    parcel_rate = parcelRate.toDoubleOrNull() ?: 0.0,
                    food_cost = item?.food_cost ?: 0.0,
                    parcel_charge = parcelCharge.toDoubleOrNull() ?: 0.0,
                    tax_id = taxId,
                    kitchen_cat_id = kitchenId,
                    is_available = available,
                    preparation_time = preparationTime.toLongOrNull() ?: 0L,
                    is_favourite = favorite,
                    stock_maintain = stockMaintain,
                    rate_lock = rateLock,
                    unit_id = unitId,
                    min_stock = minStock.toLongOrNull() ?: 0L,
                    hsn_code = hsn,
                    order_by = order.toLongOrNull() ?: 0L,
                    is_inventory = inventory,
                    is_raw = raw,
                    cess_specific = item?.cess_specific ?: 0.0,
                    expiry_lock = expiryLock,
                    mrp_rate = mrpRate.toDoubleOrNull() ?: 0.0,
                    show_product = showProduct,
                    purchase_rate = purchaseRate.toDoubleOrNull() ?: 0.0,
                    discount = discount,
                    location = location,
                    is_active = if (active) 1L else 0L,
                ),
                item != null,
            )
        },
    ) {
        if (references.error != null) Text(references.error, color = MaterialTheme.colorScheme.error)
        CatalogField(name, { name = it; if (specification.isBlank()) specification = it }, "Name *")
        CatalogField(specification, { specification = it }, "Item specification")
        CatalogField(tamil, { tamil = it }, "Name (Tamil)")
        CatalogField(barcode, { barcode = it }, "Barcode")
        CatalogDropdown("Menu / item group *", references.menus.firstOrNull { it.menu_id == menuId }?.menu_name.orEmpty(), references.menus.map { it.menu_id to it.menu_name }) { menuId = it }
        CatalogDropdown("Item category *", references.categories.firstOrNull { it.item_cat_id == categoryId }?.item_cat_name.orEmpty(), references.categories.map { it.item_cat_id to it.item_cat_name }) { categoryId = it }
        CatalogDropdown("Tax *", references.taxes.firstOrNull { it.tax_id == taxId }?.tax_name.orEmpty(), references.taxes.map { it.tax_id to it.tax_name }) { taxId = it }
        CatalogDropdown("Kitchen category", references.kitchenCategories.firstOrNull { it.kitchen_cat_id == kitchenId }?.kitchen_cat_name.orEmpty(), references.kitchenCategories.map { it.kitchen_cat_id.toString() to it.kitchen_cat_name }) { kitchenId = it.toLongOrNull() ?: 0L }
        CatalogDropdown("Unit", references.units.firstOrNull { it.unit_id == unitId }?.unit_name.orEmpty(), references.units.map { it.unit_id to it.unit_name }) { unitId = it }
        CatalogField(rate, { rate = it }, "Rate", KeyboardType.Decimal)
        CatalogField(acRate, { acRate = it }, "AC rate", KeyboardType.Decimal)
        CatalogField(parcelRate, { parcelRate = it }, "Parcel rate", KeyboardType.Decimal)
        CatalogField(parcelCharge, { parcelCharge = it }, "Parcel charge", KeyboardType.Decimal)
        CatalogField(purchaseRate, { purchaseRate = it }, "Purchase rate", KeyboardType.Decimal)
        CatalogField(mrpRate, { mrpRate = it }, "MRP rate", KeyboardType.Decimal)
        CatalogField(minStock, { minStock = it }, "Minimum stock", KeyboardType.Number)
        CatalogField(hsn, { hsn = it }, "HSN code")
        CatalogField(order, { order = it }, "Order", KeyboardType.Number)
        CatalogField(preparationTime, { preparationTime = it }, "Preparation time", KeyboardType.Number)
        CatalogField(weight, { weight = it }, "Weight", KeyboardType.Decimal)
        CatalogField(discount, { discount = it }, "Discount")
        CatalogField(location, { location = it }, "Location")
        ChoiceField("Availability", available, listOf("YES", "NO")) { available = it }
        ChoiceField("Stock maintain", stockMaintain, listOf("YES", "NO")) { stockMaintain = it }
        ChoiceField("Rate lock", rateLock, listOf("YES", "NO")) { rateLock = it }
        ChoiceField("Raw item", raw, listOf("YES", "NO")) { raw = it }
        ChoiceField("Inventory item", inventory.toString(), listOf("1", "0")) { inventory = it.toLongOrNull() ?: 1L }
        ActiveSwitch(active, { active = it })
        ActiveSwitch(favorite, { favorite = it }, "Favourite")
        ActiveSwitch(showProduct, { showProduct = it }, "Show product")
        ActiveSwitch(expiryLock, { expiryLock = it }, "Expiry lock")
    }
}

@Composable
private fun EditorDialog(
    title: String,
    formState: FormState,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    fields: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(max = 600.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                fields()
                when (formState) {
                    is FormState.Invalid -> Text(formState.errors.values.firstOrNull().orEmpty(), color = MaterialTheme.colorScheme.error)
                    is FormState.Error -> Text(formState.message, color = MaterialTheme.colorScheme.error)
                    is FormState.Submitting -> CircularProgressIndicator()
                    else -> Unit
                }
            }
        },
        confirmButton = {
            Button(enabled = formState !is FormState.Submitting, onClick = onSave) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun CatalogField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun CatalogDropdown(
    label: String,
    selected: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: ${selected.ifBlank { "Select" }}")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = { onSelected(id); expanded = false },
                )
            }
        }
    }
}

@Composable
private fun ChoiceField(label: String, selected: String, options: List<String>, onSelected: (String) -> Unit) =
    CatalogDropdown(label, selected, options.map { it to it }, onSelected)

@Composable
private fun ActiveSwitch(active: Boolean, onChange: (Boolean) -> Unit, label: String = "Active") {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = active, onCheckedChange = onChange)
    }
}

@Composable
private fun DeleteDialog(title: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    if (title.isNotBlank()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Delete record?") },
            text = { Text("Delete \"$title\"? This operation cannot be undone.") },
            confirmButton = { Button(onClick = onConfirm) { Text("Delete") } },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        )
    }
}
