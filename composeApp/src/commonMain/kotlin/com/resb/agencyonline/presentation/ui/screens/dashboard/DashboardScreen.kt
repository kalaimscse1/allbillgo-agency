package com.resb.agencyonline.presentation.ui.screens.dashboard
import com.resb.agencyonline.data.models.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.core.time.currentLocalDate
import com.resb.agencyonline.data.models.DashboardStats
import com.resb.agencyonline.data.models.NotificationResponse
import com.resb.agencyonline.data.models.WeeklySalesData
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.viewmodel.DashboardViewModel
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.minus

private val DashboardBlue = Color(0xFF0875E1)
private val DashboardGreen = Color(0xFF00A85A)
private val DashboardOrange = Color(0xFFFF8500)
private val DashboardPurple = Color(0xFF8425D1)

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = org.koin.compose.koinInject(),
    onQuickActionClick: (String) -> Unit,
) {
    val statsState by viewModel.uiState.collectAsStateWithLifecycle()
    val weeklySalesState by viewModel.weeklySalesState.collectAsStateWithLifecycle()
    val recentNotifications by viewModel.recentNotifications.collectAsStateWithLifecycle()
    val notificationError by viewModel.notificationError.collectAsStateWithLifecycle()
    val unreadNotifications by viewModel.unreadNotifications.collectAsStateWithLifecycle()
    val screenWidth = com.resb.agencyonline.presentation.ui.components.currentScreenWidthDp()
    val isCompact = screenWidth < 600.dp
    val isDesktop = screenWidth >= 960.dp
    val stats = (statsState as? DashboardViewModel.State.Success)?.stats
    val weekItems = (weeklySalesState as? DashboardViewModel.WeeklySalesState.Success)?.items
    val today = currentLocalDate()
    val todaySales = weekItems?.firstOrNull { it.date.take(10) == today.toString() }

    Column(Modifier.fillMaxSize()) {
        ResponsiveAppBar(
            title = "Admin Dashboard",
            subtitle = "Business Overview at a Glance",
            containerColor = Color(0xFF064B9A),
            contentColor = Color.White,
            actions = {
                if (!isCompact) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(today.toString(), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
                Box {
                    IconButton(onClick = { onQuickActionClick("notifications") }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                    if (unreadNotifications > 0) {
                        Badge(Modifier.align(Alignment.TopEnd)) {
                            Text(if (unreadNotifications > 99) "99+" else unreadNotifications.toString())
                        }
                    }
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF0F6FF))
                .verticalScroll(rememberScrollState())
                .padding(if (isCompact) 12.dp else 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            if (statsState is DashboardViewModel.State.Error) {
                DashboardMessage(
                    message = (statsState as DashboardViewModel.State.Error).message,
                    onRetry = viewModel::refreshDashboard,
                )
            }

            val kpis = dashboardKpis(stats)
            if (isCompact) {
                kpis.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { item ->
                            KpiCard(item, Modifier.weight(1f))
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    kpis.forEach { item -> KpiCard(item, Modifier.weight(1f)) }
                }
            }

            if (isDesktop) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    PaymentModesCard(
                        report = todaySales,
                        isLoading = weeklySalesState is DashboardViewModel.WeeklySalesState.Loading,
                        modifier = Modifier.weight(1f),
                    )
                    TodaySummaryCard(stats, modifier = Modifier.weight(1f))
                    WeeklySalesCard(
                        weeklySalesState,
                        viewModel,
                        modifier = Modifier.weight(2.05f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    QuickActionsCard(onQuickActionClick, Modifier.weight(1.05f))
                    RecentActivityCard(
                        recentNotifications,
                        notificationError,
                        onQuickActionClick,
                        viewModel::loadUnreadNotifications,
                        Modifier.weight(1.6f),
                    )
                }
            } else {
                if (!isCompact) Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PaymentModesCard(
                        report = todaySales,
                        isLoading = weeklySalesState is DashboardViewModel.WeeklySalesState.Loading,
                        modifier = Modifier.weight(1f),
                    )
                    TodaySummaryCard(stats, modifier = Modifier.weight(1f))
                } else {
                    PaymentModesCard(
                        report = todaySales,
                        isLoading = weeklySalesState is DashboardViewModel.WeeklySalesState.Loading,
                    )
                    TodaySummaryCard(stats)
                }
                WeeklySalesCard(weeklySalesState, viewModel)
                QuickActionsCard(onQuickActionClick)
                RecentActivityCard(
                    recentNotifications,
                    notificationError,
                    onQuickActionClick,
                    viewModel::loadUnreadNotifications,
                )
            }
        }
    }
}

private data class Kpi(
    val title: String,
    val value: Double?,
    val icon: ImageVector,
    val colors: List<Color>,
)

private fun dashboardKpis(stats: DashboardStats?): List<Kpi> = listOf(
    Kpi("Total Sales", stats?.totalSales, Icons.Default.BarChart, listOf(Color(0xFF168DF4), Color(0xFF0753B7))),
    Kpi("Total Purchase", stats?.totalPurchases, Icons.Default.ShoppingCart, listOf(Color(0xFF0BCB61), Color(0xFF007A3C))),
    Kpi("Customer Outstanding", stats?.totalReceivable, Icons.Default.Badge, listOf(Color(0xFFFFAB0B), Color(0xFFF04400))),
    Kpi("Supplier Outstanding", stats?.totalOutstanding, Icons.Default.AddShoppingCart, listOf(Color(0xFFB63EE7), Color(0xFF6200B8))),
)

@Composable
private fun KpiCard(kpi: Kpi, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(150.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(kpi.colors))
            .padding(18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(kpi.icon, null, tint = Color.White, modifier = Modifier.size(27.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    kpi.title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = kpi.value?.let(::currencyText) ?: "—",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PaymentModesCard(
    report: WeeklySalesData?,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    DashboardPanel(
        title = "Payment Modes - Today",
        icon = Icons.Default.CreditCard,
        modifier = modifier,
        content = {
            if (isLoading) {
                LoadingLine()
            } else if (report == null) {
                EmptyLine("Today's payment report is unavailable")
            } else {
                PaymentRow("Cash", report.cashSales, Color(0xFF00A85A), Icons.Default.AttachMoney)
                PaymentRow("Card", report.cardSales, DashboardBlue, Icons.Default.CreditCard)
                PaymentRow("UPI", report.upiSales, DashboardOrange, Icons.Default.PointOfSale)
                PaymentRow("Credit", report.creditSales, DashboardPurple, Icons.Default.AccountBalanceWallet)
            }
        },
    )
}

@Composable
private fun PaymentRow(label: String, amount: Double, color: Color, icon: ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(color.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(19.dp))
        }
        Text(label, Modifier.weight(1f).padding(start = 10.dp), fontSize = 14.sp)
        Text(currencyText(amount), fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun TodaySummaryCard(stats: DashboardStats?, modifier: Modifier = Modifier) {
    DashboardPanel(
        title = "Today's Summary",
        icon = Icons.Default.ReceiptLong,
        modifier = modifier,
        content = {
            SummaryRow("Today's Sales", stats?.todaySales, DashboardGreen, Icons.Default.TrendingUp)
            SummaryRow("Collections", stats?.todayCollections, DashboardBlue, Icons.Default.AccountBalanceWallet)
            SummaryRow("Customers", stats?.totalCustomers?.toDouble(), DashboardOrange, Icons.Default.Badge, isCurrency = false)
            SummaryRow("Low Stock Items", stats?.lowStockItems?.toDouble(), DashboardPurple, Icons.Default.Inventory, isCurrency = false)
        },
    )
}

@Composable
private fun SummaryRow(
    label: String,
    value: Double?,
    color: Color,
    icon: ImageVector,
    isCurrency: Boolean = true,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(color),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            label,
            Modifier.weight(1f).padding(start = 9.dp),
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            value?.let { if (isCurrency) currencyText(it) else it.toLong().toString() } ?: "—",
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
        )
    }
}

@Composable
private fun WeeklySalesCard(
    state: DashboardViewModel.WeeklySalesState,
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier,
) {
    DashboardPanel(
        title = "This Week Sales",
        icon = Icons.Default.BarChart,
        modifier = modifier,
        trailing = {
            val total = (state as? DashboardViewModel.WeeklySalesState.Success)
                ?.items?.sumOf { it.totalSales }
            if (total != null) {
                Text(
                    "Total: ${currencyText(total)}",
                    color = Color(0xFF09245D),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFE7F0FF))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        },
        content = {
            when (state) {
                DashboardViewModel.WeeklySalesState.Loading -> LoadingLine()
                is DashboardViewModel.WeeklySalesState.Error -> DashboardMessage(
                    state.message,
                    onRetry = viewModel::loadWeeklySales,
                )
                DashboardViewModel.WeeklySalesState.Idle -> EmptyLine("Sales report has not loaded")
                is DashboardViewModel.WeeklySalesState.Success -> {
                    if (state.items.isEmpty()) {
                        EmptyLine("No sales data for this week")
                    } else {
                        SalesChart(state.items)
                    }
                }
            }
        },
    )
}

@Composable
private fun SalesChart(items: List<WeeklySalesData>) {
    val today = currentLocalDate()
    val byDate = items.associateBy { it.date.take(10) }
    val days = (6 downTo 0).map { offset ->
        val date = today.minus(DatePeriod(days = offset))
        SalesDay(
            label = date.dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() },
            amount = byDate[date.toString()]?.totalSales ?: 0.0,
        )
    }
    val maxAmount = days.maxOfOrNull { it.amount }?.takeIf { it > 0.0 } ?: 1.0
    Row(
        modifier = Modifier.fillMaxWidth().height(190.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        days.forEach { day ->
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        if (day.amount > 0) {
                            Text(
                                compactCurrency(day.amount),
                                fontSize = 10.sp,
                                color = Color(0xFF14366D),
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(5.dp))
                        }
                        Box(
                            Modifier
                                .fillMaxWidth(0.62f)
                                .fillMaxHeight((day.amount / maxAmount).toFloat().coerceIn(0.04f, 1f))
                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF49B8FF), DashboardBlue))),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(day.label, color = Color(0xFF10275A), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

private data class SalesDay(val label: String, val amount: Double)

@Composable
private fun QuickActionsCard(
    onQuickActionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val actions = listOf(
        QuickAction("New Bill", "new_transaction", Icons.Default.ReceiptLong, DashboardBlue),
        QuickAction("New Purchase", "new_transaction", Icons.Default.ShoppingCart, DashboardGreen),
        QuickAction("Add Item", "new_product", Icons.Default.Inventory, DashboardOrange),
        QuickAction("View Reports", "view_reports", Icons.Default.Analytics, DashboardPurple),
    )
    DashboardPanel(
        title = "Quick Actions",
        icon = Icons.Default.PointOfSale,
        modifier = modifier,
        content = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                actions.forEach { action ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onQuickActionClick(action.route) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(action.color.copy(alpha = 0.75f), action.color))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(action.icon, null, tint = Color.White, modifier = Modifier.size(29.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            action.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
    )
}

private data class QuickAction(
    val title: String,
    val route: String,
    val icon: ImageVector,
    val color: Color,
)

@Composable
private fun RecentActivityCard(
    notifications: List<NotificationResponse>,
    error: String?,
    onQuickActionClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DashboardPanel(
        title = "Recent Activities",
        icon = Icons.Default.Notifications,
        modifier = modifier,
        trailing = {
            TextButton(onClick = { onQuickActionClick("notifications") }) {
                Text("View All  →", color = DashboardBlue, fontWeight = FontWeight.SemiBold)
            }
        },
        content = {
            if (error != null) {
                DashboardMessage(error, onRetry)
            } else if (notifications.isEmpty()) {
                EmptyLine("No recent activity")
            } else {
                notifications.take(4).forEach { notification ->
                    ActivityRow(notification)
                }
            }
        },
    )
}

@Composable
private fun ActivityRow(notification: NotificationResponse) {
    val color = when (notification.type.uppercase()) {
        "SALE" -> DashboardGreen
        "PURCHASE" -> DashboardBlue
        "PAYMENT" -> DashboardOrange
        "STOCK", "STOCK_ALERT" -> Color(0xFFD52F3E)
        else -> Color(0xFF63728C)
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(30.dp).clip(CircleShape).background(color.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Notifications, null, tint = color, modifier = Modifier.size(17.dp))
        }
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(
                notification.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                notification.message,
                fontSize = 11.sp,
                color = Color(0xFF65728A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            notification.createdAt,
            fontSize = 10.sp,
            color = Color(0xFF78849A),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.width(88.dp),
        )
    }
}

@Composable
private fun DashboardPanel(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, null, tint = DashboardBlue, modifier = Modifier.size(24.dp))
                Text(
                    title,
                    Modifier.weight(1f).padding(start = 10.dp),
                    color = Color(0xFF10275A),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                trailing()
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE9EFF8)))
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun DashboardMessage(message: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFFF1F0))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(message, Modifier.weight(1f), color = Color(0xFF9A2828), fontSize = 13.sp)
        TextButton(onClick = onRetry) { Text("Retry") }
    }
}

@Composable
private fun LoadingLine() {
    Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
    }
}

@Composable
private fun EmptyLine(message: String) {
    Text(
        message,
        Modifier.fillMaxWidth().padding(vertical = 22.dp),
        color = Color(0xFF65728A),
        fontSize = 13.sp,
        textAlign = TextAlign.Center,
    )
}

private fun currencyText(value: Double): String {
    val amount = value.toLong()
    val negative = amount < 0
    val digits = amount.toString().removePrefix("-")
    val grouped = if (digits.length <= 3) {
        digits
    } else {
        val lastThree = digits.takeLast(3)
        val preceding = digits.dropLast(3).reversed().chunked(2).joinToString(",") { it.reversed() }.reversed()
        "$preceding,$lastThree"
    }
    return "₹ ${if (negative) "-" else ""}$grouped"
}

private fun compactCurrency(value: Double): String = when {
    value >= 100_000 -> {
        val tenths = (value / 10_000).toInt()
        val amount = if (tenths % 10 == 0) (tenths / 10).toString() else "${tenths / 10}.${tenths % 10}"
        "₹${amount}L"
    }
    value >= 1_000 -> {
        val tenths = (value / 100).toInt()
        val amount = if (tenths % 10 == 0) (tenths / 10).toString() else "${tenths / 10}.${tenths % 10}"
        "₹${amount}K"
    }
    else -> "₹${value.toLong()}"
}
