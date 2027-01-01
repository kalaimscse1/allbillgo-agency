package com.resb.agencyonline.presentation.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.*

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.resb.agencyonline.presentation.navigation.MainDestination
import com.resb.agencyonline.presentation.navigation.AppNavigator
import com.resb.agencyonline.presentation.ui.components.DrawerNavigationContent
import com.resb.agencyonline.presentation.ui.components.NavigationDrawerItem
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.ui.components.ResponsiveScaffold
import com.resb.agencyonline.presentation.ui.components.NavigationItem
import com.resb.agencyonline.presentation.ui.components.buildBranchOptions
import com.resb.agencyonline.presentation.viewmodel.DashboardViewModel
import com.resb.agencyonline.presentation.viewmodel.InventoryViewModel
import com.resb.agencyonline.presentation.viewmodel.LedgerViewModel
import com.resb.agencyonline.presentation.viewmodel.LedgerMasterViewModel
import com.resb.agencyonline.presentation.viewmodel.NotificationViewModel
import com.resb.agencyonline.presentation.viewmodel.ReportViewModel
import com.resb.agencyonline.presentation.viewmodel.SettingsViewModel
import com.resb.agencyonline.presentation.viewmodel.SchemeViewModel
import com.resb.agencyonline.presentation.viewmodel.StaffViewModel
import com.resb.agencyonline.presentation.viewmodel.TransactionViewModel
import com.resb.agencyonline.presentation.viewmodel.ProductViewModel
import com.resb.agencyonline.presentation.viewmodel.CustomerViewModel

import com.resb.agencyonline.presentation.viewmodel.MenuViewModel
import com.resb.agencyonline.presentation.viewmodel.MenuMasterViewModel
import com.resb.agencyonline.presentation.viewmodel.VoucherViewModel
import com.resb.agencyonline.presentation.viewmodel.VehicleViewModel
import com.resb.agencyonline.presentation.viewmodel.RoleViewModel
import com.resb.agencyonline.presentation.viewmodel.AreaViewModel
import com.resb.agencyonline.presentation.viewmodel.CounterViewModel
import com.resb.agencyonline.presentation.viewmodel.BackupViewModel
import com.resb.agencyonline.presentation.viewmodel.DayCloseViewModel
import com.resb.agencyonline.presentation.viewmodel.PhysicalStockViewModel
import com.resb.agencyonline.presentation.viewmodel.GodownViewModel
import com.resb.agencyonline.presentation.viewmodel.SalesViewModel
import com.resb.agencyonline.data.models.BranchResponse
import com.resb.agencyonline.data.repository.ApiRepository
import com.resb.agencyonline.data.repository.ApiResult
import com.resb.agencyonline.data.repository.LocalRepository
import com.resb.agencyonline.core.browser.reloadBrowserPage
import androidx.compose.material3.Icon
import androidx.compose.material3.Badge
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.launch
import com.resb.agencyonline.presentation.ui.screens.dashboard.DashboardScreen
import com.resb.agencyonline.presentation.ui.screens.inventory.TransactionsScreen
import com.resb.agencyonline.presentation.ui.screens.inventory.PhysicalStockScreen
import com.resb.agencyonline.presentation.ui.screens.inventory.ProductsScreen
import com.resb.agencyonline.presentation.ui.screens.inventory.GodownsScreen
import com.resb.agencyonline.presentation.ui.screens.accounting.LedgerScreen
import com.resb.agencyonline.presentation.ui.screens.admin.GroupManagementScreen
import com.resb.agencyonline.presentation.ui.screens.accounting.SchemesScreen
import com.resb.agencyonline.presentation.ui.screens.accounting.CustomersScreen
import com.resb.agencyonline.presentation.ui.screens.accounting.DayCloseScreen
import com.resb.agencyonline.presentation.ui.screens.reports.ReportsScreen
import com.resb.agencyonline.presentation.ui.screens.settings.SettingsScreen
import com.resb.agencyonline.presentation.ui.screens.admin.MenuManagementScreen
import com.resb.agencyonline.presentation.ui.screens.admin.MenuSettingsScreen
import com.resb.agencyonline.presentation.ui.screens.admin.MenuItemSettingsScreen
import com.resb.agencyonline.presentation.ui.screens.admin.MenuCategorySettingsScreen
import com.resb.agencyonline.presentation.ui.screens.admin.ItemCategoryGroupScreen
import com.resb.agencyonline.presentation.ui.screens.admin.StaffManagementScreen
import com.resb.agencyonline.presentation.ui.screens.admin.VoucherManagementScreen
import com.resb.agencyonline.presentation.ui.screens.admin.VehicleManagementScreen
import com.resb.agencyonline.presentation.ui.screens.admin.RoleManagementScreen
import com.resb.agencyonline.presentation.ui.screens.admin.AreaManagementScreen
import com.resb.agencyonline.presentation.ui.screens.admin.CounterManagementScreen
import com.resb.agencyonline.presentation.ui.screens.system.NotificationsScreen
import com.resb.agencyonline.presentation.ui.screens.system.BackupSyncScreen
import com.resb.agencyonline.presentation.ui.screens.sales.SalesScreen
import com.resb.agencyonline.presentation.ui.screens.sales.SalesEntryScreen
import com.resb.agencyonline.presentation.ui.screens.purchase.PurchaseEntryScreen
// Screen components

val LocalMainNavigator = compositionLocalOf<MainNavigator> { error("No MainNavigator provided") }

interface MainNavigator {
    fun navigateTo(destination: MainDestination)
    fun pop()
    fun popTo(destination: MainDestination)
    fun replace(destination: MainDestination)
}

class DecomposeMainNavigator(
    private val mainComponent: AppNavigator.MainComponent
) : MainNavigator {
    override fun navigateTo(destination: MainDestination) = mainComponent.navigateTo(destination)
    override fun pop() = mainComponent.pop()
    override fun popTo(destination: MainDestination) = mainComponent.popTo(destination)
    override fun replace(destination: MainDestination) = mainComponent.replace(destination)
}

@Composable
fun MainScreen(
    appNavigator: AppNavigator.MainComponent,
    onLogout: () -> Unit = {},
    dashboardViewModel: DashboardViewModel = org.koin.compose.koinInject(),
    inventoryViewModel: InventoryViewModel = org.koin.compose.koinInject(),
    transactionViewModel: TransactionViewModel = org.koin.compose.koinInject(),
    productViewModel: ProductViewModel = org.koin.compose.koinInject(),
    customerViewModel: CustomerViewModel = org.koin.compose.koinInject(),
    settingsViewModel: SettingsViewModel = org.koin.compose.koinInject(),
    ledgerViewModel: LedgerViewModel = org.koin.compose.koinInject(),
    ledgerMasterViewModel: LedgerMasterViewModel = org.koin.compose.koinInject(),
    schemeViewModel: SchemeViewModel = org.koin.compose.koinInject(),
    staffViewModel: StaffViewModel = org.koin.compose.koinInject(),
    reportViewModel: ReportViewModel = org.koin.compose.koinInject(),
    menuViewModel: MenuViewModel = org.koin.compose.koinInject(),
    menuMasterViewModel: MenuMasterViewModel = org.koin.compose.koinInject(),
    voucherViewModel: VoucherViewModel = org.koin.compose.koinInject(),
    vehicleViewModel: VehicleViewModel = org.koin.compose.koinInject(),
    roleViewModel: RoleViewModel = org.koin.compose.koinInject(),
    areaViewModel: AreaViewModel = org.koin.compose.koinInject(),
    counterViewModel: CounterViewModel = org.koin.compose.koinInject(),
    notificationViewModel: NotificationViewModel = org.koin.compose.koinInject(),
    backupViewModel: BackupViewModel = org.koin.compose.koinInject(),
    dayCloseViewModel: DayCloseViewModel = org.koin.compose.koinInject(),
    physicalStockViewModel: PhysicalStockViewModel = org.koin.compose.koinInject(),
    godownViewModel: GodownViewModel = org.koin.compose.koinInject(),
    salesViewModel: SalesViewModel = org.koin.compose.koinInject(),
    apiRepository: ApiRepository = org.koin.compose.koinInject(),
    localRepository: LocalRepository = org.koin.compose.koinInject(),
) {
    val mainComponent = appNavigator
    val mainNavigator = remember { DecomposeMainNavigator(mainComponent) }

    // Observe unread notifications
    val unreadNotifications by dashboardViewModel.unreadNotifications.collectAsState()
    val drawerProfile by dashboardViewModel.drawerProfile.collectAsState()
    var branches by remember { mutableStateOf<List<BranchResponse>>(emptyList()) }
    var branchLoading by remember { mutableStateOf(false) }
    var branchError by remember { mutableStateOf<String?>(null) }
    var branchLoadVersion by remember { mutableStateOf(0) }
    val userRole = drawerProfile.roleName.orEmpty()
    val canSwitchBranches = userRole.equals("Admin", ignoreCase = true) ||
        userRole.equals("RESBADMIN", ignoreCase = true)
    val companyMasterCode = localRepository.getCompanyMasterCode()
        ?: localRepository.getCompanyCode().orEmpty()
    val selectedBranchCode = localRepository.getCompanyCode().orEmpty()

    LaunchedEffect(canSwitchBranches, companyMasterCode, branchLoadVersion) {
        if (canSwitchBranches && companyMasterCode.isNotBlank()) {
            branchLoading = true
            branchError = null
            try {
                when (val result = apiRepository.getBranches()) {
                    is ApiResult.Success -> branches = result.data
                    is ApiResult.Failure -> branchError = result.message
                }
            } finally {
                branchLoading = false
            }
        } else {
            branches = emptyList()
            branchError = null
        }
    }

    // Current destination from child stack
    val childStack by mainComponent.childStack.subscribeAsState()
    val currentDestination = childStack.active.instance.destination

    CompositionLocalProvider(LocalMainNavigator provides mainNavigator) {
        ResponsiveScaffold(
            currentDestination = currentDestination,
            onDestinationClick = { destination ->
                mainNavigator.navigateTo(destination)
            },
            onDrawerClose = { /* Drawer closes automatically */ },
            content = { padding ->
                Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                    MainSubHeader(
                        currentDestination = currentDestination,
                        companyName = drawerProfile.companyName,
                        companyLoading = drawerProfile.companyLoading,
                        profileError = drawerProfile.companyError ?: drawerProfile.staffError,
                        onProfileRetry = dashboardViewModel::loadDrawerProfile,
                        companyMasterCode = companyMasterCode,
                        canSwitchBranches = canSwitchBranches,
                        branches = branches,
                        selectedBranchCode = selectedBranchCode,
                        staffName = drawerProfile.staffName,
                        branchLoading = branchLoading,
                        branchError = branchError,
                        onBranchRetry = { branchLoadVersion++ },
                        onBranchSelected = { branchCode ->
                            if (branchCode != selectedBranchCode) {
                                localRepository.saveCompanyCode(branchCode)
                                reloadBrowserPage()
                            }
                        }
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(Color(0xFFF0F2F5))
                    ) {
                        // Render current screen based on destination
                        when (val destination = childStack.active.instance) {
                            is AppNavigator.DashboardComponent -> DashboardScreen(
                                viewModel = dashboardViewModel,
                                onQuickActionClick = { action ->
                                    handleQuickAction(action, mainNavigator)
                                }
                            )
                            is AppNavigator.SalesComponent -> SalesScreen(viewModel = salesViewModel)
                            is AppNavigator.SalesEntryComponent -> SalesEntryScreen(viewModel = salesViewModel)
                            is AppNavigator.PurchaseEntryComponent -> PurchaseEntryScreen()
                            is AppNavigator.TransactionsComponent -> TransactionsScreen(viewModel = transactionViewModel)
                            is AppNavigator.PhysicalStockComponent -> PhysicalStockScreen(viewModel = physicalStockViewModel)
                            is AppNavigator.ProductsComponent -> ProductsScreen(viewModel = productViewModel)
                            is AppNavigator.GodownsComponent -> GodownsScreen(viewModel = godownViewModel)
                            is AppNavigator.LedgerComponent -> LedgerScreen(
                                viewModel = ledgerViewModel,
                                masterViewModel = ledgerMasterViewModel,
                            )
                            is AppNavigator.GroupsComponent -> GroupManagementScreen(viewModel = ledgerMasterViewModel)
                            is AppNavigator.SchemesComponent -> SchemesScreen(viewModel = schemeViewModel)
                            is AppNavigator.CustomersComponent -> CustomersScreen(viewModel = customerViewModel)
                            is AppNavigator.DayCloseComponent -> DayCloseScreen(viewModel = dayCloseViewModel)
                            is AppNavigator.ReportsComponent -> ReportsScreen(viewModel = reportViewModel)
                            is AppNavigator.SettingsComponent -> SettingsScreen(viewModel = settingsViewModel)
                            is AppNavigator.MenuManagementComponent -> MenuManagementScreen(viewModel = menuViewModel)
                            is AppNavigator.MenuSettingsComponent -> MenuSettingsScreen(viewModel = menuMasterViewModel)
                            is AppNavigator.MenuItemsComponent -> MenuItemSettingsScreen(viewModel = menuMasterViewModel)
                            is AppNavigator.MenuCategoriesComponent -> MenuCategorySettingsScreen(viewModel = menuMasterViewModel)
                            is AppNavigator.ItemCategoryGroupsComponent -> ItemCategoryGroupScreen(viewModel = menuMasterViewModel)
                            is AppNavigator.StaffManagementComponent -> StaffManagementScreen(viewModel = staffViewModel)
                            is AppNavigator.VoucherManagementComponent -> VoucherManagementScreen(viewModel = voucherViewModel)
                            is AppNavigator.VehicleManagementComponent -> VehicleManagementScreen(viewModel = vehicleViewModel)
                            is AppNavigator.RoleManagementComponent -> RoleManagementScreen(viewModel = roleViewModel)
                            is AppNavigator.AreaManagementComponent -> AreaManagementScreen(viewModel = areaViewModel)
                            is AppNavigator.CounterManagementComponent -> CounterManagementScreen(viewModel = counterViewModel)
                            is AppNavigator.NotificationsComponent -> NotificationsScreen(viewModel = notificationViewModel)
                            is AppNavigator.BackupSyncComponent -> BackupSyncScreen(viewModel = backupViewModel)
                            else -> Box(modifier = Modifier.fillMaxSize()) {
                                androidx.compose.material3.Text(
                                    text = "Screen not implemented: ${destination::class.simpleName}",
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            },
            drawerContent = { drawerNavigate ->
                DrawerNavigationContent(
                    currentDestination = currentDestination,
                    onDestinationClick = drawerNavigate,
                    unreadNotifications = unreadNotifications,
                    onLogout = onLogout,
                )
            },
            bottomBarContent = {
                BottomNavigationContent(
                    currentDestination = currentDestination,
                    onDestinationClick = { destination ->
                        mainNavigator.navigateTo(destination)
                    },
                    unreadNotifications = unreadNotifications
                )
            }
        )
    }
}

@Composable
private fun MainSubHeader(
    currentDestination: MainDestination,
    companyName: String?,
    companyLoading: Boolean,
    profileError: String?,
    onProfileRetry: () -> Unit,
    companyMasterCode: String,
    canSwitchBranches: Boolean,
    branches: List<BranchResponse>,
    selectedBranchCode: String,
    staffName: String?,
    branchLoading: Boolean,
    branchError: String?,
    onBranchRetry: () -> Unit,
    onBranchSelected: (String) -> Unit
) {
    val branchOptions = remember(branches, companyMasterCode, companyName) {
        buildBranchOptions(branches, companyMasterCode, companyName)
    }
    val selectedBranchName = branchOptions.firstOrNull { it.branch_code == selectedBranchCode }?.company_name
        ?: if (selectedBranchCode.isNotBlank() && selectedBranchCode != companyMasterCode) selectedBranchCode
        else companyName?.takeIf(String::isNotBlank) ?: "Main Branch"
    var branchMenuExpanded by remember { mutableStateOf(false) }
    val isCompact = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp() < 600.dp
    val sectionTitle = when (currentDestination) {
        MainDestination.Dashboard -> "Dashboard"
        MainDestination.Sales, MainDestination.SalesEntry -> "Sales"
        MainDestination.PurchaseEntry -> "Purchase"
        MainDestination.Inventory, MainDestination.Transactions, MainDestination.PhysicalStock,
        MainDestination.Products, MainDestination.Godowns -> "Inventory"
        MainDestination.Ledger, MainDestination.Groups, MainDestination.Schemes,
        MainDestination.Customers, MainDestination.DayClose -> "Accounts"
        MainDestination.Reports -> "Reports"
        MainDestination.Settings -> "Settings"
        MainDestination.MenuManagement, MainDestination.MenuSettings, MainDestination.MenuItems,
        MainDestination.MenuCategories, MainDestination.ItemCategoryGroups, MainDestination.StaffManagement,
        MainDestination.VoucherManagement, MainDestination.VehicleManagement, MainDestination.RoleManagement,
        MainDestination.AreaManagement, MainDestination.CounterManagement -> "Masters"
        MainDestination.Notifications -> "Notifications"
        MainDestination.BackupSync -> "Backup & Restore"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFFF9FBFF),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = if (isCompact) 12.dp else 24.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Home, null, tint = Color(0xFF0056B9))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(sectionTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF092C64))
                    Text(
                        companyName?.takeIf(String::isNotBlank)
                            ?: if (companyLoading) "Loading company…" else "Company",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (profileError != null) {
                    IconButton(onClick = onProfileRetry) {
                        Icon(Icons.Default.Refresh, "Retry profile loading", tint = Color(0xFF0056B9))
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (canSwitchBranches && branchOptions.isNotEmpty()) {
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF0F5FF))
                                .clickable { branchMenuExpanded = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Business, null, modifier = Modifier.size(16.dp), tint = Color(0xFF0056B9))
                            Spacer(Modifier.width(8.dp))
                            Text(selectedBranchName, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 130.dp))
                            Icon(Icons.Default.ArrowDropDown, null)
                        }
                        DropdownMenu(expanded = branchMenuExpanded, onDismissRequest = { branchMenuExpanded = false }) {
                            branchOptions.forEach { branch ->
                                DropdownMenuItem(
                                    text = { Text(branch.company_name) },
                                    onClick = {
                                        branchMenuExpanded = false
                                        onBranchSelected(branch.branch_code)
                                    }
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF0F5FF))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Business, null, modifier = Modifier.size(16.dp), tint = Color(0xFF0056B9))
                        Spacer(Modifier.width(8.dp))
                        Text(selectedBranchName, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (canSwitchBranches && branchLoading) {
                    Text("Loading branches…", fontSize = 11.sp, color = Color(0xFF64748B))
                } else if (canSwitchBranches && branchError != null) {
                    TextButton(onClick = onBranchRetry) { Text("Retry", fontSize = 11.sp) }
                }

                if (!isCompact) Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF0F5FF))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(16.dp), tint = Color(0xFF0056B9))
                    Spacer(Modifier.width(8.dp))
                    Text("01/12/2026 - 31/12/2026", fontSize = 14.sp)
                    Icon(Icons.Default.ArrowDropDown, null)
                }

                // Profile
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(32.dp).clip(CircleShape).background(Color(0xFF0056B9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(staffName ?: "Admin", fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ArrowDropDown, null)
                }
            }
        }
    }
}

@Composable
fun BottomNavigationContent(
    currentDestination: MainDestination,
    onDestinationClick: (MainDestination) -> Unit,
    unreadNotifications: Int = 0,
) {
    val bottomNavDestinations = listOf(
        MainDestination.Dashboard() to Icons.Default.Dashboard,
        MainDestination.Transactions() to Icons.Default.ReceiptLong,
        MainDestination.Products() to Icons.Default.Inventory,
        MainDestination.Customers() to Icons.Default.People,
        MainDestination.Reports() to Icons.Default.Analytics,
    )

    NavigationBar(
        modifier = androidx.compose.ui.Modifier.fillMaxWidth(),
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        bottomNavDestinations.forEach { (destination, icon) ->
            val isSelected = currentDestination == destination
            NavigationBarItem(
                selected = isSelected,
                onClick = { onDestinationClick(destination) },
                icon = {
                    Box {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = androidx.compose.ui.Modifier.size(24.dp)
                        )
                        if (destination == MainDestination.Notifications() && unreadNotifications > 0) {
                            Badge {
                                androidx.compose.material3.Text(
                                    text = if (unreadNotifications > 99) "99+" else unreadNotifications.toString(),
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }
                },
                label = { androidx.compose.material3.Text(text = getBottomNavLabel(destination), fontSize = 12.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = androidx.compose.ui.Modifier.fillMaxWidth().wrapContentHeight()
            )
        }
    }
}

fun getBottomNavLabel(destination: MainDestination): String = when (destination) {
    is MainDestination.Dashboard -> "Dashboard"
    is MainDestination.Transactions -> "Transactions"
    is MainDestination.Products -> "Products"
    is MainDestination.Customers -> "Customers"
    is MainDestination.Reports -> "Reports"
    else -> ""
}

fun handleQuickAction(action: String, navigator: MainNavigator) {
    when (action) {
        "new_transaction" -> navigator.navigateTo(MainDestination.Transactions())
        "new_product" -> navigator.navigateTo(MainDestination.Products())
        "new_customer" -> navigator.navigateTo(MainDestination.Customers())
        "view_reports" -> navigator.navigateTo(MainDestination.Reports())
        "physical_stock" -> navigator.navigateTo(MainDestination.PhysicalStock())
        "day_close" -> navigator.navigateTo(MainDestination.DayClose())
        "notifications" -> navigator.navigateTo(MainDestination.Notifications())
        else -> { }
    }
}

// Extension to get destination from component
