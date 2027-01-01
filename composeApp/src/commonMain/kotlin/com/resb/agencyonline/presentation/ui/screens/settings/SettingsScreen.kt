package com.resb.agencyonline.presentation.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.resb.agencyonline.presentation.ui.components.ResponsiveAppBar
import com.resb.agencyonline.presentation.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = org.koin.compose.koinInject()) {
    val generalState by viewModel.generalSettingsState.collectAsStateWithLifecycle()
    val inventoryState by viewModel.inventorySettingsState.collectAsStateWithLifecycle()
    val generalForm by viewModel.generalFormState.collectAsStateWithLifecycle()
    val inventoryForm by viewModel.inventoryFormState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    androidx.compose.runtime.LaunchedEffect(generalForm, inventoryForm) {
        val failure = listOf(generalForm, inventoryForm).filterIsInstance<SettingsViewModel.FormState.Error>().firstOrNull()
        if (failure != null) snackbar.showSnackbar(failure.message)
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFFF3F7FE)) {
        Column(Modifier.fillMaxSize()) {
            ResponsiveAppBar(
                title = "Settings",
                subtitle = "Business preferences and system setup",
                actions = {
                    IconButton(onClick = viewModel::loadSettings) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload settings")
                    }
                },
            )
            androidx.compose.foundation.lazy.LazyColumn(
                Modifier.weight(1f).fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    SettingsCard("General settings") {
                        NumberSetting("Company name font", viewModel.companyNameFont.toString()) {
                            viewModel.companyNameFont = it.toIntOrNull() ?: viewModel.companyNameFont
                        }
                        NumberSetting("Address font", viewModel.addressFont.toString()) {
                            viewModel.addressFont = it.toIntOrNull() ?: viewModel.addressFont
                        }
                        ToggleSetting("Tax enabled", viewModel.isTax) { viewModel.isTax = it }
                        ToggleSetting("Tax included", viewModel.isTaxIncluded) { viewModel.isTaxIncluded = it }
                        ToggleSetting("Round off", viewModel.isRoundOff) { viewModel.isRoundOff = it }
                        ToggleSetting("Discount allowed", viewModel.isAllowedDisc) { viewModel.isAllowedDisc = it }
                        NumberSetting("Discount by", viewModel.discBy.toString()) {
                            viewModel.discBy = it.toIntOrNull() ?: viewModel.discBy
                        }
                        NumberSetting("Discount amount", viewModel.discAmt.toString()) {
                            viewModel.discAmt = it.toDoubleOrNull() ?: viewModel.discAmt
                        }
                        ToggleSetting("Tendered amount", viewModel.isTendered) { viewModel.isTendered = it }
                        ToggleSetting("GST summary", viewModel.isGstSummary) { viewModel.isGstSummary = it }
                        ToggleSetting("Receipt printing", viewModel.isReceipt) { viewModel.isReceipt = it }
                        ToggleSetting("KOT printing", viewModel.isKot) { viewModel.isKot = it }
                        ToggleSetting("Show logo", viewModel.isLogo) { viewModel.isLogo = it }
                        TextSetting("Logo path", viewModel.logoPath) { viewModel.logoPath = it }
                        NumberSetting("Logo size", viewModel.logoSize.toString()) {
                            viewModel.logoSize = it.toLongOrNull() ?: viewModel.logoSize
                        }
                        ToggleSetting("Cess enabled", viewModel.isCess) { viewModel.isCess = it }
                        ToggleSetting("Delivery charge enabled", viewModel.isDeliveryCharge) { viewModel.isDeliveryCharge = it }
                        ToggleSetting("Table allowed", viewModel.isTableAllowed) { viewModel.isTableAllowed = it }
                        ToggleSetting("Waiter allowed", viewModel.isWaiterAllowed) { viewModel.isWaiterAllowed = it }
                        ToggleSetting("Show menu by time", viewModel.menuShowInTime) { viewModel.menuShowInTime = it }
                        ToggleSetting("Tamil receipt printing", viewModel.tamilReceiptPrint) { viewModel.tamilReceiptPrint = it }
                        ToggleSetting("Split GST", viewModel.isSplitGst) { viewModel.isSplitGst = it }
                        TextSetting("Bill footer", viewModel.billFooter) { viewModel.billFooter = it }
                        ToggleSetting("Show company", viewModel.isCompanyShow) { viewModel.isCompanyShow = it }
                        ToggleSetting("Show QR code", viewModel.isQrShow) { viewModel.isQrShow = it }
                        TextSetting("Remark 1", viewModel.remark1) { viewModel.remark1 = it }
                        TextSetting("Remark 2", viewModel.remark2) { viewModel.remark2 = it }
                        TextSetting("Business date", viewModel.businessDate) { viewModel.businessDate = it }
                        ToggleSetting("Accounts enabled", viewModel.isAccounts) { viewModel.isAccounts = it }
                        ToggleSetting("Inventory enabled", viewModel.isInventory) { viewModel.isInventory = it }
                        ToggleSetting("Draft bills enabled", viewModel.isDraftBill) { viewModel.isDraftBill = it }
                        ToggleSetting("Online mode", viewModel.isOnline) { viewModel.isOnline = it }
                        ToggleSetting("Yearly mode", viewModel.isYearly) { viewModel.isYearly = it }
                        ToggleSetting("OTP enabled", viewModel.isOtp) { viewModel.isOtp = it }
                        ToggleSetting(
                            "Staff incentive production",
                            viewModel.staffIncentiveProduction
                        ) { viewModel.staffIncentiveProduction = it }
                        ToggleSetting("RESB mode", viewModel.isResb) { viewModel.isResb = it }
                        Button(modifier = Modifier.fillMaxWidth(), onClick = viewModel::saveGeneralSettings) { Text("Save general settings") }
                        when (val state = generalState) {
                            is SettingsViewModel.GeneralSettingsState.Loading -> Text(state.message)
                            is SettingsViewModel.GeneralSettingsState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
                            is SettingsViewModel.GeneralSettingsState.Success -> Unit
                        }
                    }
                }
                item {
                    SettingsCard("Inventory settings") {
                        ToggleSetting("Batch", viewModel.batch) { viewModel.batch = it }
                        ToggleSetting("Bill", viewModel.bill) { viewModel.bill = it }
                        ToggleSetting("Coupon", viewModel.coupon) { viewModel.coupon = it }
                        ToggleSetting("Customer", viewModel.customer) { viewModel.customer = it }
                        ToggleSetting("Finance", viewModel.finance) { viewModel.finance = it }
                        ToggleSetting("Free", viewModel.free) { viewModel.free = it }
                        ToggleSetting("Godown", viewModel.godown) { viewModel.godown = it }
                        ToggleSetting("Order", viewModel.isOrder) { viewModel.isOrder = it }
                        ToggleSetting("Price offer", viewModel.priceOffer) { viewModel.priceOffer = it }
                        ToggleSetting("Product", viewModel.product) { viewModel.product = it }
                        ToggleSetting("Production", viewModel.production) { viewModel.production = it }
                        ToggleSetting("Quotation", viewModel.quotation) { viewModel.quotation = it }
                        ToggleSetting("Scheme", viewModel.scheme) { viewModel.scheme = it }
                        ToggleSetting("Vehicle", viewModel.vehicle) { viewModel.vehicle = it }
                        ToggleSetting("Weight", viewModel.weight) { viewModel.weight = it }
                        Button(modifier = Modifier.fillMaxWidth(), onClick = viewModel::saveInventorySettings) { Text("Save inventory settings") }
                        when (val state = inventoryState) {
                            is SettingsViewModel.InventorySettingsState.Loading -> Text(state.message)
                            is SettingsViewModel.InventorySettingsState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
                            is SettingsViewModel.InventorySettingsState.Success -> Unit
                        }
                    }
                }
                item {
                    SettingsCard("Application preferences") {
                        var themeMenu by remember { mutableStateOf(false) }
                        TextButton(onClick = { themeMenu = true }) {
                            Text("Theme: ${listOf("System", "Light", "Dark").getOrElse(viewModel.themeMode) { "System" }}")
                        }
                        DropdownMenu(themeMenu, { themeMenu = false }) {
                            listOf("System", "Light", "Dark").forEachIndexed { index, label ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = { viewModel.themeMode = index; themeMenu = false },
                                )
                            }
                        }
                        ToggleSetting("Compact mode", viewModel.compactMode) { viewModel.compactMode = it }
                        TextSetting("Language", viewModel.language) { viewModel.language = it }
                        Button(modifier = Modifier.fillMaxWidth(), onClick = viewModel::savePreferences) { Text("Save preferences") }
                    }
                }
            }
        }
        SnackbarHost(snackbar)
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val icon = when (title) {
                    "General settings" -> Icons.Default.Business
                    "Inventory settings" -> Icons.Default.Inventory
                    else -> Icons.Default.Tune
                }
                Box(
                    Modifier
                        .size(42.dp)
                        .background(Color(0xFFEAF2FF), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = Color(0xFF0753B1))
                }
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color(0xFF092C64))
            }
            content()
        }
    }
}

@Composable
private fun TextSetting(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun NumberSetting(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth())
}

@Composable
private fun ToggleSetting(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F8FE), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
