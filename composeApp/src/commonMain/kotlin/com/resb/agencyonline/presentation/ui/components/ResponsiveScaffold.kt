package com.resb.agencyonline.presentation.ui.components

import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.*
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.NavigationBarItem
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import allbillgo_agency.composeapp.generated.resources.Res
import allbillgo_agency.composeapp.generated.resources.allbillgo_logo
import com.resb.agencyonline.presentation.navigation.MainDestination
import com.resb.agencyonline.data.models.BranchResponse
import com.resb.agencyonline.presentation.theme.rememberResponsiveSpacing
import com.resb.agencyonline.core.time.currentLocalDate
import kotlinx.coroutines.launch
import kotlin.math.min
import androidx.compose.ui.draw.clip

// Responsive breakpoints
object Breakpoints {
    val Compact = 600.dp   // Tablet
    val Medium = 960.dp    // Desktop
    val Large = 1280.dp    // Large desktop
}

private val LocalToggleDrawer = staticCompositionLocalOf<() -> Unit> { {} }

@Composable
fun ResponsiveScaffold(
    currentDestination: MainDestination,
    onDestinationClick: (MainDestination) -> Unit,
    onDrawerClose: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
    drawerContent: @Composable ColumnScope.((MainDestination) -> Unit) -> Unit = {},
    bottomBarContent: @Composable (RowScope.() -> Unit) = {},
    floatingActionButton: @Composable (() -> Unit)? = null,
    drawerWidth: Dp = 280.dp,
) {
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isTablet = screenWidth >= Breakpoints.Compact
    val isDesktop = screenWidth >= Breakpoints.Medium

    val responsiveDrawerWidth = when {
        isDesktop -> 256.dp
        isTablet -> 300.dp
        else -> minOf(240.dp, screenWidth * 0.82f)
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var isDesktopDrawerVisible by remember { mutableStateOf(true) }
    val toggleDrawer: () -> Unit = if (isDesktop) {
        { isDesktopDrawerVisible = !isDesktopDrawerVisible }
    } else {
        {
            scope.launch {
                if (drawerState.isOpen) drawerState.close() else drawerState.open()
            }
        }
    }
    val appContent: @Composable () -> Unit = {
        CompositionLocalProvider(LocalToggleDrawer provides toggleDrawer) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    if (!isDesktop) {
                        ResponsiveBottomNavigation(
                            currentDestination = currentDestination,
                            onDestinationClick = onDestinationClick,
                            content = bottomBarContent
                        )
                    }
                },
                floatingActionButton = { floatingActionButton?.invoke() },
                containerColor = MaterialTheme.colorScheme.surface,
                contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
            ) { padding ->
                content(padding)
            }
        }
    }

    if (isDesktop) {
        Row(Modifier.fillMaxSize()) {
            if (isDesktopDrawerVisible) {
                ResponsiveDrawer(
                    currentDestination = currentDestination,
                    onDestinationClick = onDestinationClick,
                    modifier = Modifier.width(responsiveDrawerWidth),
                    content = drawerContent,
                )
            }
            Box(Modifier.weight(1f)) { appContent() }
        }
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = !isDesktop,
            drawerContent = {
                ResponsiveDrawer(
                    currentDestination = currentDestination,
                    onDestinationClick = { destination ->
                        onDestinationClick(destination)
                        onDrawerClose()
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.width(responsiveDrawerWidth),
                    content = drawerContent,
                )
            },
            content = appContent,
        )
    }
}

@Composable
fun ResponsiveDrawer(
    currentDestination: MainDestination,
    onDestinationClick: (MainDestination) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.((MainDestination) -> Unit) -> Unit,
) {
    val scrollState = rememberScrollState()
    ModalDrawerSheet(
        modifier = modifier
            .fillMaxHeight()
            .background(Color(0xFFF7FAFF)),
        drawerShape = RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .background(Brush.linearGradient(listOf(Color(0xFF0875DD), Color(0xFF03458E)))),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(Res.drawable.allbillgo_logo),
                    contentDescription = "AllbillGo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .height(72.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
            ) {
                content(onDestinationClick)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF0875DD), Color(0xFF03458E))))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Powered by AllbillGo",
                    fontSize = 13.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Smart Billing | Faster Business",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "© ${currentLocalDate().year} All Rights Reserved",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
    }
}

@Composable
fun ResponsiveBottomNavigation(
    currentDestination: MainDestination,
    onDestinationClick: (MainDestination) -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow),
        containerColor = Color.Transparent,
    ) {
        content()
    }
}

@Composable
fun NavigationItem(
    destination: MainDestination,
    currentDestination: MainDestination,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    badgeCount: Int? = null,
) {
    val isSelected = currentDestination == destination
    val colors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) colors.selectedIconColor else colors.unselectedIconColor,
                modifier = Modifier.size(24.dp)
            )
            if (badgeCount != null && badgeCount > 0) {
                Badge(modifier = Modifier.align(Alignment.TopEnd)) {
                    Text(text = if (badgeCount > 99) "99+" else badgeCount.toString(), fontSize = 10.sp)
                }
            }
        }
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (isSelected) colors.selectedTextColor else colors.unselectedTextColor,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResponsiveAppBar(
    title: String,
    onMenuClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
) {
    val toggleDrawer = LocalToggleDrawer.current
    val resolvedContainerColor = containerColor ?: MaterialTheme.colorScheme.surfaceContainerLow
    val resolvedContentColor = contentColor ?: MaterialTheme.colorScheme.onSurface

    TopAppBar(
        modifier = modifier,
        title = {
            Column {
                Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                subtitle?.let {
                    Text(
                        text = it,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = resolvedContentColor.copy(alpha = 0.8f),
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onMenuClick ?: toggleDrawer) {
                Icon(imageVector = androidx.compose.material.icons.Icons.Default.Menu, contentDescription = "Menu")
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = resolvedContainerColor,
            titleContentColor = resolvedContentColor,
            navigationIconContentColor = resolvedContentColor,
            actionIconContentColor = resolvedContentColor,
        ),
        scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    )
}

// Drawer navigation items grouped by category
@Composable
fun DrawerNavigationContent(
    currentDestination: MainDestination,
    onDestinationClick: (MainDestination) -> Unit,
    unreadNotifications: Int = 0,
    companyName: String? = null,
    staffName: String? = null,
    roleName: String? = null,
    companyLoading: Boolean = false,
    staffLoading: Boolean = false,
    profileError: String? = null,
    onProfileRetry: () -> Unit = {},
    branches: List<BranchResponse> = emptyList(),
    companyMasterCode: String = "",
    selectedBranchCode: String = "",
    branchLoading: Boolean = false,
    branchError: String? = null,
    onBranchRetry: () -> Unit = {},
    onBranchSelected: (String) -> Unit = {},
    onLogout: () -> Unit = {},
) {
    val groups = listOf(
        DrawerGroup(
            "Masters",
            androidx.compose.material.icons.Icons.Default.Layers,
            listOf(
                "Item" to (MainDestination.MenuItems() to androidx.compose.material.icons.Icons.Default.Inventory),
                "Item Categories" to (MainDestination.MenuCategories() to androidx.compose.material.icons.Icons.Default.Category),
                "Item Category Groups" to (MainDestination.ItemCategoryGroups() to androidx.compose.material.icons.Icons.Default.Layers),
                "Item Group" to (MainDestination.MenuSettings() to androidx.compose.material.icons.Icons.Default.RestaurantMenu),
                "Customers" to (MainDestination.Customers() to androidx.compose.material.icons.Icons.Default.People),
                "Schemes" to (MainDestination.Schemes() to androidx.compose.material.icons.Icons.Default.LocalOffer),
                "Staff" to (MainDestination.StaffManagement() to androidx.compose.material.icons.Icons.Default.Badge),
                "Roles" to (MainDestination.RoleManagement() to androidx.compose.material.icons.Icons.Default.Security),
                "Areas" to (MainDestination.AreaManagement() to androidx.compose.material.icons.Icons.Default.Map),
                "Counters" to (MainDestination.CounterManagement() to androidx.compose.material.icons.Icons.Default.PointOfSale),
                "Vehicles" to (MainDestination.VehicleManagement() to androidx.compose.material.icons.Icons.Default.LocalShipping),
            ),
        ),
        DrawerGroup(
            "Inventory Settings",
            androidx.compose.material.icons.Icons.Default.Inventory,
            listOf(
                "General Settings" to (MainDestination.Settings() to androidx.compose.material.icons.Icons.Default.Settings),
                "Godowns" to (MainDestination.Godowns() to androidx.compose.material.icons.Icons.Default.Warehouse),
                "Physical Stock" to (MainDestination.PhysicalStock() to androidx.compose.material.icons.Icons.Default.Inventory2),
            ),
        ),
        DrawerGroup(
            "Accounts Entry",
            androidx.compose.material.icons.Icons.Default.AccountBalance,
            listOf(
                "Ledger" to (MainDestination.Ledger() to androidx.compose.material.icons.Icons.Default.AccountBalanceWallet),
                "Vouchers" to (MainDestination.VoucherManagement() to androidx.compose.material.icons.Icons.Default.Receipt),
            ),
        ),
        DrawerGroup(
            "Sales",
            androidx.compose.material.icons.Icons.Default.PointOfSale,
            listOf(
                "Sales History" to (MainDestination.Sales() to androidx.compose.material.icons.Icons.Default.ReceiptLong),
            ),
        ),
        DrawerGroup(
            "Day Entry",
            androidx.compose.material.icons.Icons.Default.CalendarMonth,
            listOf(
                "Day Close" to (MainDestination.DayClose() to androidx.compose.material.icons.Icons.Default.PointOfSale),
            ),
        ),
        DrawerGroup(
            "Inventory Transaction",
            androidx.compose.material.icons.Icons.Default.SwapHoriz,
            listOf(
                "Transactions" to (MainDestination.Transactions() to androidx.compose.material.icons.Icons.Default.ReceiptLong),
            ),
        ),
        DrawerGroup(
            "Reports",
            androidx.compose.material.icons.Icons.Default.Analytics,
            listOf("Reports" to (MainDestination.Reports() to androidx.compose.material.icons.Icons.Default.BarChart)),
        ),
        DrawerGroup(
            "Support",
            androidx.compose.material.icons.Icons.Default.SupportAgent,
            listOf(
                "Notifications" to (MainDestination.Notifications() to androidx.compose.material.icons.Icons.Default.Notifications),
                "Backup & Sync" to (MainDestination.BackupSync() to androidx.compose.material.icons.Icons.Default.Backup),
            ),
        ),
    )
    var expandedGroups by remember { mutableStateOf(setOf<String>()) }
    var collapsedGroups by remember { mutableStateOf(setOf<String>()) }
    var branchMenuExpanded by remember { mutableStateOf(false) }
    val profileBackground = Brush.linearGradient(listOf(Color(0xFF078FEA), Color(0xFF0753B1)))
    val isAdmin = roleName.equals("Admin", ignoreCase = true) ||
        roleName.equals("RESBADMIN", ignoreCase = true)
    val branchOptions = buildBranchOptions(branches, companyMasterCode, companyName)

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(profileBackground)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    androidx.compose.material.icons.Icons.Default.Store,
                    contentDescription = null,
                    tint = Color(0xFF0753B1),
                    modifier = Modifier.size(29.dp),
                )
            }
            Column(Modifier.weight(1f).padding(start = 11.dp)) {
                Text(
                    text = when {
                        companyName != null -> companyName
                        companyLoading -> "Loading company..."
                        else -> "Company profile unavailable"
                    },
                    color = Color.White,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = when {
                        staffName != null -> "${roleName.orEmpty().ifBlank { "Staff" }} - $staffName"
                        staffLoading -> "Loading account..."
                        else -> "Account unavailable"
                    },
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!roleName.isNullOrBlank()) {
                    Text(
                        roleName,
                        color = Color(0xFF145324),
                        fontSize = 10.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF87F39A))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            Icon(
                androidx.compose.material.icons.Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.White,
            )
        }
        if (profileError != null) {
            TextButton(
                onClick = onProfileRetry,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text("Profile unavailable - Retry", color = Color(0xFF0753B1), fontSize = 11.sp)
            }
        }
        if (isAdmin && (branchLoading || branchError != null || branchOptions.isNotEmpty())) {
            if (branchLoading) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            } else if (branchError != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        branchError,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onBranchRetry) { Text("Retry") }
                }
            }
            if (branchOptions.isNotEmpty()) {
                val selectedBranchName = branchOptions
                    .firstOrNull { it.branch_code == selectedBranchCode }
                    ?.company_name
                    ?: selectedBranchCode
                Box {
                    OutlinedButton(
                        onClick = { branchMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            "Branch: $selectedBranchName",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    DropdownMenu(
                        expanded = branchMenuExpanded,
                        onDismissRequest = { branchMenuExpanded = false },
                    ) {
                        branchOptions.forEach { branch ->
                            DropdownMenuItem(
                                text = { Text(branch.company_name) },
                                onClick = {
                                    branchMenuExpanded = false
                                    onBranchSelected(branch.branch_code)
                                },
                            )
                        }
                    }
                }
            }
        }

        DrawerRouteItem(
            label = "Dashboard",
            icon = androidx.compose.material.icons.Icons.Default.Dashboard,
            selected = currentDestination == MainDestination.Dashboard,
            onClick = { onDestinationClick(MainDestination.Dashboard()) },
        )
        groups.forEach { group ->
            val hasSelectedDestination = group.items.any { it.second.first == currentDestination }
            val isExpanded = group.title !in collapsedGroups &&
                (group.title in expandedGroups || hasSelectedDestination)
            DrawerGroupItem(
                group = group,
                expanded = isExpanded,
                selected = hasSelectedDestination,
                onClick = {
                    if (isExpanded) {
                        collapsedGroups = collapsedGroups + group.title
                    } else {
                        collapsedGroups = collapsedGroups - group.title
                        expandedGroups = expandedGroups + group.title
                    }
                },
            )
            if (isExpanded) {
                group.items.forEach { (label, destinationAndIcon) ->
                    val (destination, icon) = destinationAndIcon
                    DrawerRouteItem(
                        label = label,
                        icon = icon,
                        selected = destination == currentDestination,
                        badgeCount = if (destination == MainDestination.Notifications && unreadNotifications > 0) unreadNotifications else null,
                        nested = true,
                        onClick = { onDestinationClick(destination) },
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFFFE9E9))
                .clickable(onClick = onLogout)
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                androidx.compose.material.icons.Icons.Default.Logout,
                contentDescription = null,
                tint = Color(0xFFD52F35),
            )
            Text(
                "Logout",
                Modifier.weight(1f).padding(start = 12.dp),
                color = Color(0xFFD52F35),
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                fontSize = 14.sp,
            )
            Icon(
                androidx.compose.material.icons.Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFD52F35),
            )
        }
    }
}

private data class DrawerGroup(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val items: List<Pair<String, Pair<MainDestination, androidx.compose.ui.graphics.vector.ImageVector>>>,
)

@Composable
private fun DrawerGroupItem(
    group: DrawerGroup,
    expanded: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val contentColor = if (selected) Color(0xFF0753B1) else Color(0xFF27354D)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(if (selected) Color(0xFFDDEEFF) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(group.icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
        Text(
            group.title,
            Modifier.weight(1f).padding(start = 13.dp),
            fontSize = 14.sp,
            fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            if (expanded) androidx.compose.material.icons.Icons.Default.ExpandLess else androidx.compose.material.icons.Icons.Default.ChevronRight,
            contentDescription = if (expanded) "Collapse ${group.title}" else "Expand ${group.title}",
            tint = contentColor,
        )
    }
}

@Composable
private fun DrawerRouteItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    badgeCount: Int? = null,
    nested: Boolean = false,
    onClick: () -> Unit,
) {
    val contentColor = if (selected) Color(0xFF073985) else Color(0xFF27354D)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = if (nested) 18.dp else 0.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFFBDE0FF) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(22.dp))
        Text(
            label,
            Modifier.weight(1f).padding(start = 13.dp),
            fontSize = 14.sp,
            fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium,
            color = contentColor,
        )
        if (badgeCount != null && badgeCount > 0) {
            Badge {
                Text(if (badgeCount > 99) "99+" else badgeCount.toString(), fontSize = 10.sp)
            }
        } else if (!nested) {
            Icon(
                androidx.compose.material.icons.Icons.Default.ChevronRight,
                contentDescription = null,
                tint = contentColor,
            )
        }
    }
}

@Composable
fun DrawerSectionHeader(title: String) {
    val spacing = rememberResponsiveSpacing()
    Text(
        text = title.uppercase(),
        fontSize = 12.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = spacing.xs)
    )
}

@Composable
fun NavigationDrawerItem(
    destination: MainDestination,
    currentDestination: MainDestination,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeCount: Int? = null,
    onClick: () -> Unit,
) {
    val isSelected = currentDestination == destination
    val spacing = rememberResponsiveSpacing()

    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color.Transparent
    }

    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = spacing.xs)
            .background(containerColor, shape = MaterialTheme.shapes.medium)
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(24.dp).padding(end = spacing.md)
        )
        Text(
            text = label,
            fontSize = 14.sp,
            color = contentColor,
            modifier = Modifier.weight(1f)
        )
        if (badgeCount != null && badgeCount > 0) {
            Badge(modifier = Modifier.align(Alignment.CenterVertically)) {
                Text(text = if (badgeCount > 99) "99+" else badgeCount.toString(), fontSize = 10.sp)
            }
        }
    }

}

@Composable
fun MenuButton(
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    androidx.compose.material3.TextButton(onClick = onClick, content = content)
}