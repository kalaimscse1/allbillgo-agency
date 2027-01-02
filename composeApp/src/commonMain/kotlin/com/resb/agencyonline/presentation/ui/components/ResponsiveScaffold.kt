package com.resb.agencyonline.presentation.ui.components

import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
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
private val LocalCloseDrawer = staticCompositionLocalOf<() -> Unit> { {} }
private val LocalDrawerOpen = staticCompositionLocalOf { false }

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
    val closeDrawer: () -> Unit = {
        if (isDesktop) {
            isDesktopDrawerVisible = false
        } else {
            onDrawerClose()
            scope.launch { drawerState.close() }
        }
    }
    val handleDrawerEscape: (androidx.compose.ui.input.key.KeyEvent) -> Boolean = { event ->
        val drawerIsVisible = if (isDesktop) isDesktopDrawerVisible else drawerState.isOpen
        if (drawerIsVisible && event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
            closeDrawer()
            true
        } else {
            false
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
        Row(Modifier.fillMaxSize().onPreviewKeyEvent(handleDrawerEscape)) {
            if (isDesktopDrawerVisible) {
                CompositionLocalProvider(
                    LocalCloseDrawer provides closeDrawer,
                    LocalDrawerOpen provides isDesktopDrawerVisible,
                ) {
                    ResponsiveDrawer(
                        currentDestination = currentDestination,
                        onDestinationClick = onDestinationClick,
                        modifier = Modifier.width(responsiveDrawerWidth),
                        content = drawerContent,
                    )
                }
            }
            Box(Modifier.weight(1f)) { appContent() }
        }
    } else {
        ModalNavigationDrawer(
            modifier = Modifier.onPreviewKeyEvent(handleDrawerEscape),
            drawerState = drawerState,
            gesturesEnabled = !isDesktop,
            drawerContent = {
                CompositionLocalProvider(
                    LocalCloseDrawer provides closeDrawer,
                    LocalDrawerOpen provides drawerState.isOpen,
                ) {
                    ResponsiveDrawer(
                        currentDestination = currentDestination,
                        onDestinationClick = { destination ->
                            onDestinationClick(destination)
                            closeDrawer()
                        },
                        modifier = Modifier.width(responsiveDrawerWidth),
                        content = drawerContent,
                    )
                }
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
    ModalDrawerSheet(
        modifier = modifier
            .fillMaxHeight()
            .background(Color.Transparent),
        drawerShape = RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp),
        drawerContainerColor = Color.Transparent,
        drawerTonalElevation = 0.dp,
        windowInsets = WindowInsets(0.dp),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0052CC), Color(0xFF0038A8), Color(0xFF001F60)),
                    ),
                ),
        ) {
            Column(Modifier.fillMaxSize()) {
                content(onDestinationClick)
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
    val menu = remember(unreadNotifications) { drawerMenuItems(unreadNotifications) }
    val logoutNode = remember { DrawerMenuNode("logout", "Logout", Icons.Default.Logout) }
    var expandedKeys by remember(currentDestination) {
        mutableStateOf(
            menu.flatMap { it.expandedKeysFor(currentDestination) }.toSet(),
        )
    }
    val allMenuNodes = remember(menu, logoutNode) { menu.flatMap { it.allNodes() } + logoutNode }
    val focusRequesters = remember(allMenuNodes) {
        allMenuNodes.associate { it.key to FocusRequester() }
    }
    val initialHighlightedKey = remember(menu, currentDestination) {
        menu.asSequence().flatMap { it.allNodes().asSequence() }
            .firstOrNull { it.destination == currentDestination }?.key
    }
    var keyboardHighlightedKey by remember(currentDestination) {
        mutableStateOf(initialHighlightedKey)
    }
    val closeDrawer = LocalCloseDrawer.current
    val drawerOpen = LocalDrawerOpen.current

    fun focusItem(node: DrawerMenuNode) {
        keyboardHighlightedKey = node.key
        focusRequesters[node.key]?.requestFocus()
    }

    fun activateItem(node: DrawerMenuNode) {
        focusItem(node)
        when {
            node.key == logoutNode.key -> onLogout()
            node.children.isNotEmpty() -> {
                expandedKeys = drawerExpandedKeysAfterActivation(expandedKeys, node.key)
            }
            else -> node.destination?.let(onDestinationClick)
        }
    }

    LaunchedEffect(drawerOpen, currentDestination) {
        if (drawerOpen) {
            val visibleItems = menu.flatMap { it.visibleNodes(expandedKeys) } + logoutNode
            val targetKey = drawerInitialKeyboardTarget(visibleItems.map { it.key }, initialHighlightedKey)
            visibleItems.firstOrNull { it.key == targetKey }?.let(::focusItem)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0052CC), Color(0xFF0038A8), Color(0xFF001F60)))),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(Res.drawable.allbillgo_logo),
                contentDescription = "AllBillGo logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(42.dp).widthIn(max = 160.dp),
            )
        }

        Surface(
            Modifier.weight(1f).fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            color = Color.White,
            shadowElevation = 8.dp,
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) {
                            false
                        } else {
                            val visibleItems = menu.flatMap { it.visibleNodes(expandedKeys) } + logoutNode
                            when (event.key) {
                                Key.DirectionDown -> {
                                    drawerKeyboardTarget(
                                        visibleItems.map { it.key },
                                        keyboardHighlightedKey,
                                        menu.asSequence().flatMap { it.allNodes().asSequence() }
                                            .firstOrNull { it.destination == currentDestination }?.key,
                                        1,
                                    )?.let { key -> visibleItems.firstOrNull { it.key == key }?.let(::focusItem) }
                                    true
                                }
                                Key.DirectionUp -> {
                                    drawerKeyboardTarget(
                                        visibleItems.map { it.key },
                                        keyboardHighlightedKey,
                                        menu.asSequence().flatMap { it.allNodes().asSequence() }
                                            .firstOrNull { it.destination == currentDestination }?.key,
                                        -1,
                                    )?.let { key -> visibleItems.firstOrNull { it.key == key }?.let(::focusItem) }
                                    true
                                }
                                Key.Home -> {
                                    visibleItems.firstOrNull()?.let(::focusItem)
                                    true
                                }
                                Key.MoveEnd -> {
                                    visibleItems.lastOrNull()?.let(::focusItem)
                                    true
                                }
                                Key.Enter, Key.Spacebar -> {
                                    val activeKey = keyboardHighlightedKey
                                        ?: menu.asSequence().flatMap { it.allNodes().asSequence() }
                                            .firstOrNull { it.destination == currentDestination }?.key
                                    visibleItems.firstOrNull { it.key == activeKey }?.let(::activateItem)
                                    true
                                }
                                Key.Escape -> {
                                    closeDrawer()
                                    true
                                }
                                else -> false
                            }
                        }
                    }
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                menu.forEachIndexed { index, node ->
                    DrawerMenuNodeItem(
                        node = node,
                        currentDestination = currentDestination,
                        expandedKeys = expandedKeys,
                        onActivate = ::activateItem,
                        focusRequesters = focusRequesters,
                        keyboardHighlightedKey = keyboardHighlightedKey,
                        onFocused = { key -> keyboardHighlightedKey = key },
                    )
                    if (index < menu.lastIndex) {
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                DrawerMenuRow(
                    label = "Logout",
                    icon = Icons.Default.Logout,
                    selected = false,
                    depth = 0,
                    keyboardHighlighted = keyboardHighlightedKey == logoutNode.key,
                    focusRequester = focusRequesters.getValue(logoutNode.key),
                    onFocused = { keyboardHighlightedKey = logoutNode.key },
                    onClick = { activateItem(logoutNode) },
                    contentColor = Color(0xFFE11D2A),
                )
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.BarChart, null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text("AllBillGo  ·  Smart Business Solution", color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
        }
    }
}

private data class DrawerMenuNode(
    val key: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val destination: MainDestination? = null,
    val children: List<DrawerMenuNode> = emptyList(),
    val badgeCount: Int? = null,
)

internal fun drawerKeyboardTarget(
    visibleKeys: List<String>,
    highlightedKey: String?,
    currentDestinationKey: String?,
    direction: Int,
): String? {
    if (visibleKeys.isEmpty()) return null
    val selectedIndex = visibleKeys.indexOf(highlightedKey).takeIf { it >= 0 }
        ?: visibleKeys.indexOf(currentDestinationKey).coerceAtLeast(0)
    return visibleKeys[(selectedIndex + direction).coerceIn(0, visibleKeys.lastIndex)]
}

internal fun drawerInitialKeyboardTarget(visibleKeys: List<String>, currentDestinationKey: String?): String? =
    currentDestinationKey?.takeIf { it in visibleKeys } ?: visibleKeys.firstOrNull()

internal fun drawerExpandedKeysAfterActivation(expandedKeys: Set<String>, groupKey: String): Set<String> =
    if (groupKey in expandedKeys) expandedKeys - groupKey else expandedKeys + groupKey

@Composable
private fun DrawerMenuNodeItem(
    node: DrawerMenuNode,
    currentDestination: MainDestination,
    expandedKeys: Set<String>,
    onActivate: (DrawerMenuNode) -> Unit,
    focusRequesters: Map<String, FocusRequester>,
    keyboardHighlightedKey: String?,
    onFocused: (String) -> Unit,
    depth: Int = 0,
) {
    val selected = node.contains(currentDestination)
    val expanded = node.key in expandedKeys
    val isGroup = node.children.isNotEmpty()
    DrawerMenuRow(
        label = node.label,
        icon = node.icon,
        selected = selected,
        depth = depth,
        expanded = expanded.takeIf { isGroup },
        badgeCount = node.badgeCount,
        keyboardHighlighted = keyboardHighlightedKey == node.key,
        focusRequester = focusRequesters.getValue(node.key),
        onFocused = { onFocused(node.key) },
        onClick = { onActivate(node) },
    )
    if (isGroup && expanded) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(start = 8.dp),
        ) {
            node.children.forEach { child ->
                DrawerMenuNodeItem(
                    node = child,
                    currentDestination = currentDestination,
                    expandedKeys = expandedKeys,
                    onActivate = onActivate,
                    focusRequesters = focusRequesters,
                    keyboardHighlightedKey = keyboardHighlightedKey,
                    onFocused = onFocused,
                    depth = depth + 1,
                )
            }
        }
    }
}

@Composable
private fun DrawerMenuRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    depth: Int,
    onClick: () -> Unit,
    expanded: Boolean? = null,
    badgeCount: Int? = null,
    keyboardHighlighted: Boolean = false,
    focusRequester: FocusRequester,
    onFocused: () -> Unit,
    contentColor: Color = if (selected) Color(0xFF0753B1) else Color(0xFF27354D),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    var hasFocus by remember { mutableStateOf(false) }
    val rowShape = RoundedCornerShape(10.dp)
    val rowBackground = when {
        selected -> Color(0xFFDDEEFF)
        keyboardHighlighted || isHovered || hasFocus -> Color(0xFFF1F5F9)
        else -> Color.Transparent
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = (depth * 8).dp)
            .clip(rowShape)
            .background(rowBackground)
            .then(if (hasFocus) Modifier.border(1.dp, Color(0xFF0753B1), rowShape) else Modifier)
            .focusRequester(focusRequester)
            .onFocusChanged { focusState ->
                hasFocus = focusState.isFocused
                if (focusState.isFocused) onFocused()
            }
            .hoverable(interactionSource)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = if (depth == 0) 11.dp else 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(if (depth == 0) 21.dp else 18.dp))
        Text(
            label,
            Modifier.weight(1f).padding(start = 12.dp),
            fontSize = if (depth == 0) 14.sp else 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        expanded?.let {
            Icon(
                if (it) Icons.Default.ExpandLess else Icons.Default.ChevronRight,
                contentDescription = if (it) "Collapse $label" else "Expand $label",
                tint = contentColor,
            )
        }
        if (badgeCount != null && badgeCount > 0) {
            Badge {
                Text(if (badgeCount > 99) "99+" else badgeCount.toString(), fontSize = 10.sp)
            }
        }
    }
}

private fun DrawerMenuNode.allNodes(): List<DrawerMenuNode> =
    listOf(this) + children.flatMap { it.allNodes() }

private fun DrawerMenuNode.visibleNodes(expandedKeys: Set<String>): List<DrawerMenuNode> =
    listOf(this) + if (key in expandedKeys) children.flatMap { it.visibleNodes(expandedKeys) } else emptyList()

private fun DrawerMenuNode.contains(destination: MainDestination): Boolean =
    this.destination == destination || children.any { it.contains(destination) }

private fun DrawerMenuNode.expandedKeysFor(destination: MainDestination): Set<String> =
    if (children.isNotEmpty() && contains(destination)) {
        setOf(key) + children.flatMap { it.expandedKeysFor(destination) }
    } else {
        emptySet()
    }

private fun drawerMenuItems(unreadNotifications: Int): List<DrawerMenuNode> = listOf(
    DrawerMenuNode("dashboard", "Dashboard", Icons.Default.Dashboard, MainDestination.Dashboard),
    DrawerMenuNode(
        "masters", "Masters", Icons.Default.Layers,
        children = listOf(
            DrawerMenuNode(
                "master-accounts", "Accounts", Icons.Default.AccountBalance,
                children = listOf(
                    DrawerMenuNode("ledger", "Ledger", Icons.Default.AccountBalanceWallet, MainDestination.Ledger),
                    DrawerMenuNode("groups", "Group", Icons.Default.GroupWork, MainDestination.Groups),
                ),
            ),
            DrawerMenuNode(
                "master-inventory", "Inventory", Icons.Default.Inventory2,
                children = listOf(
                    DrawerMenuNode("items", "Item", Icons.Default.Factory, MainDestination.MenuItems),
                    DrawerMenuNode("item-categories", "Item Category", Icons.Default.Category, MainDestination.MenuCategories),
                    DrawerMenuNode("item-category-groups", "Item Category Group", Icons.Default.Folder, MainDestination.ItemCategoryGroups),
                    DrawerMenuNode("item-groups", "Item Group", Icons.Default.GridView, MainDestination.MenuSettings),
                    DrawerMenuNode("menu-management", "Menu Management", Icons.Default.RestaurantMenu, MainDestination.MenuManagement),
                ),
            ),
            DrawerMenuNode(
                "master-other", "Other", Icons.Default.TrackChanges,
                children = listOf(
                    DrawerMenuNode("staff", "Staff", Icons.Default.Person, MainDestination.StaffManagement),
                    DrawerMenuNode("godowns", "Godown", Icons.Default.Store, MainDestination.Godowns),
                    DrawerMenuNode("customers", "Customer", Icons.Default.People, MainDestination.Customers),
                    DrawerMenuNode("schemes", "Scheme", Icons.Default.LocalOffer, MainDestination.Schemes),
                    DrawerMenuNode("vehicles", "Vehicles", Icons.Default.DirectionsCar, MainDestination.VehicleManagement),
                    DrawerMenuNode("areas", "Area", Icons.Default.Place, MainDestination.AreaManagement),
                    DrawerMenuNode("vouchers", "Vouchers", Icons.Default.ReceiptLong, MainDestination.VoucherManagement),
                    DrawerMenuNode("roles", "Roles", Icons.Default.AdminPanelSettings, MainDestination.RoleManagement),
                    DrawerMenuNode("counters", "Counters", Icons.Default.PointOfSale, MainDestination.CounterManagement),
                ),
            ),
        ),
    ),
    DrawerMenuNode(
        "transaction", "Transaction", Icons.Default.SyncAlt,
        children = listOf(
            DrawerMenuNode(
                "transaction-accounts", "Accounts", Icons.Default.AccountBox,
                children = listOf(
                    DrawerMenuNode("day-entry", "Day Entry", Icons.Default.EventNote, MainDestination.DayClose),
                ),
            ),
            DrawerMenuNode(
                "transaction-inventory", "Inventory", Icons.Default.Inventory,
                children = listOf(
                    DrawerMenuNode("purchase-entry", "Purchase Entry", Icons.Default.ShoppingCart, MainDestination.PurchaseEntry),
                    DrawerMenuNode("sales-entry", "Sales Entry", Icons.Default.PointOfSale, MainDestination.SalesEntry),
                    DrawerMenuNode("sales", "Sales", Icons.Default.ReceiptLong, MainDestination.Sales),
                    DrawerMenuNode("physical-stock", "Physical Stock", Icons.Default.FactCheck, MainDestination.PhysicalStock),
                    DrawerMenuNode("stock-journal", "Stock Journal", Icons.Default.SwapHoriz, MainDestination.Transactions),
                ),
            ),
        ),
    ),
    DrawerMenuNode("inventory-settings", "Inventory Settings", Icons.Default.Inbox, MainDestination.Inventory),
    DrawerMenuNode("reports", "Reports", Icons.Default.BarChart, MainDestination.Reports),
    DrawerMenuNode(
        "notifications", "Notifications", Icons.Default.Notifications, MainDestination.Notifications,
        badgeCount = unreadNotifications.takeIf { it > 0 },
    ),
    DrawerMenuNode("settings", "Settings", Icons.Default.Settings, MainDestination.Settings),
    DrawerMenuNode("backup-sync", "Backup & Restore", Icons.Default.CloudSync, MainDestination.BackupSync),
)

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