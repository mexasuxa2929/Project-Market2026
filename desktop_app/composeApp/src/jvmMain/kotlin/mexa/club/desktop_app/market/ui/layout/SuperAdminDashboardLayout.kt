package mexa.club.desktop_app.market.ui.layout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.GroupWork
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mexa.club.desktop_app.update.UpdateChecker
import mexa.club.desktop_app.update.UpdateInfo
import androidx.compose.ui.unit.dp
import java.util.Locale
import mexa.club.desktop_app.auth.AuthSession
import mexa.club.desktop_app.localization.AppStrings
import mexa.club.desktop_app.localization.appLanguage
import mexa.club.desktop_app.localization.formatLocalizedDateLong
import mexa.club.desktop_app.market.navigation.AdminNavScreen
import mexa.club.desktop_app.market.session.SessionManager
import mexa.club.desktop_app.market.ui.components.AdminSidebar
import mexa.club.desktop_app.market.ui.components.AdminSidebarItem
import mexa.club.desktop_app.market.ui.components.SuperAdminTopBar
import mexa.club.desktop_app.market.ui.roles.RolesScreen
import mexa.club.desktop_app.market.ui.products.ProductsScreen
import mexa.club.desktop_app.market.ui.orders.OrdersScreen
import mexa.club.desktop_app.market.ui.analytics.AnalyticsScreen
import mexa.club.desktop_app.market.ui.promotions.PromotionsScreen
import mexa.club.desktop_app.market.ui.groups.GroupsScreen
import mexa.club.desktop_app.market.ui.search.SearchOpsScreen
import mexa.club.desktop_app.market.ui.delivery.DeliveryPricingScreen
import mexa.club.desktop_app.market.ui.delivery.DeliveryScreen
import mexa.club.desktop_app.market.ui.couriers.CouriersScreen
import mexa.club.desktop_app.market.ui.notifications.NotificationsScreen
import mexa.club.desktop_app.market.ui.templates.TemplatesScreen
import mexa.club.desktop_app.market.ui.reports.ReportsScreen
import mexa.club.desktop_app.market.ui.auditlog.AuditLogScreen
import mexa.club.desktop_app.market.ui.settings.SettingsScreen
import mexa.club.desktop_app.market.ui.reviews.ReviewsScreen
import mexa.club.desktop_app.market.ui.screens.SuperAdminDashboardScreen
import mexa.club.desktop_app.market.ui.theme.MexaWarehouseColors
import mexa.club.desktop_app.market.ui.users.UsersScreen
import mexa.club.desktop_app.market.ui.warehouses.WarehousesScreen
import mexa.club.desktop_app.market.ui.maps.MarketMapScreen

private fun userDisplayName(raw: String?): String {
    val u = raw?.trim().orEmpty()
    if (u.isEmpty()) return "Super Admin"
    return if (u.length > 24) u.take(24) + "…" else u
}

private fun avatarInitials(raw: String?): String {
    val u = raw?.trim().orEmpty()
    if (u.isEmpty()) return "SA"
    val parts = u.split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.size >= 2 ->
            "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"

        u.length >= 2 -> u.take(2).uppercase(Locale.getDefault())
        else -> "${u.first().uppercaseChar()}A"
    }
}

@Composable
fun SuperAdminDashboardLayout(modifier: Modifier = Modifier, onLogout: () -> Unit) {
    var current by remember { mutableStateOf<AdminNavScreen>(AdminNavScreen.Dashboard) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }

    LaunchedEffect(Unit) {
        // Yangi versiyani faqat bir marta, fonda tekshiramiz (offline'da jim).
        updateInfo = withContext(Dispatchers.IO) { UpdateChecker.check() }
    }

    val isSuperAdmin = AuthSession.isSuperAdmin

    val displayName = userDisplayName(
        SessionManager.currentUser?.username ?: AuthSession.username,
    )
    val initials = avatarInitials(
        SessionManager.currentUser?.username ?: AuthSession.username,
    )
    val topBarLang = appLanguage()
    val todayLine = remember(topBarLang) {
        val date = runCatching {
            formatLocalizedDateLong(java.time.LocalDate.now(), topBarLang)
        }.getOrElse { "" }
        if (date.isBlank()) {
            null
        } else {
            // Bosh harfni kattalashtiramiz: "11 oktyabr..." → "11 Oktyabr ..."
            date.replaceFirstChar { it.uppercaseChar() }
        }
    }

    // O-45: items barqiya har recompositionda yangi List — remember bilan barqaror.
    // S-48: sidebar matnlari AppStrings orqali (hardcoded emas).
    val sidebarLang = appLanguage()
    val items = remember(isSuperAdmin, sidebarLang) {
        listOf(
            AdminSidebarItem(AppStrings.t(sidebarLang, "Dashboard"), AdminNavScreen.Dashboard, Icons.Filled.Dashboard),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Users"), AdminNavScreen.Users, Icons.Filled.SupervisorAccount),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Roles"), AdminNavScreen.Roles, Icons.Filled.Security),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Warehouses"), AdminNavScreen.Warehouses, Icons.Filled.Warehouse),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Products"), AdminNavScreen.Products, Icons.Filled.Inventory2),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Orders"), AdminNavScreen.Orders, Icons.Filled.ShoppingCart),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Deliveries"), AdminNavScreen.Deliveries, Icons.Filled.LocalShipping),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Couriers"), AdminNavScreen.Couriers, Icons.Filled.DeliveryDining),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Delivery Pricing"), AdminNavScreen.Delivery, Icons.Filled.PriceChange),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Notifications"), AdminNavScreen.Notifications, Icons.Filled.Notifications),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Templates"), AdminNavScreen.Templates, Icons.Filled.Description),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Reports"), AdminNavScreen.Reports, Icons.Filled.Assessment),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Analytics"), AdminNavScreen.Analytics, Icons.Filled.BarChart),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Promotions"), AdminNavScreen.Promotions, Icons.Filled.LocalOffer),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Groups"), AdminNavScreen.Groups, Icons.Filled.GroupWork),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Search"), AdminNavScreen.SearchOps, Icons.Filled.Search),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Audit Log"), AdminNavScreen.AuditLog, Icons.Filled.History),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Sharhlar"), AdminNavScreen.Reviews, Icons.Filled.RateReview),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Xarita"), AdminNavScreen.Map, Icons.Filled.Map),
            AdminSidebarItem(AppStrings.t(sidebarLang, "Settings"), AdminNavScreen.Settings, Icons.Filled.Settings),
        ).filter { isSuperAdmin || !it.screen.superAdminOnly }
    }

    LaunchedEffect(items) {
        if (current.superAdminOnly && !isSuperAdmin) {
            current = AdminNavScreen.Dashboard
        }
    }

    Row(modifier.fillMaxSize()) {
            AdminSidebar(
                modifier = Modifier.width(240.dp),
                items = items,
                selected = current,
                onSelect = { current = it },
                title = "MEXA WAREHOUSE",
                subtitle = AppStrings.t(
                    appLanguage(),
                    if (isSuperAdmin) "SUPER ADMIN PANEL" else "WAREHOUSE ADMIN PANEL",
                ),
                onLogout = { showLogoutDialog = true },
            )
            Column(Modifier.weight(1f).fillMaxHeight()) {
                updateInfo?.let { info ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEFF6FF))
                            .padding(horizontal = 24.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            AppStrings.t(topBarLang, "Yangi versiya mavjud") + ": ${info.latestVersion}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1D4ED8),
                        )
                        TextButton(onClick = {
                            runCatching {
                                if (java.awt.Desktop.isDesktopSupported()) {
                                    java.awt.Desktop.getDesktop().browse(java.net.URI(info.url))
                                }
                            }
                        }) {
                            Text(
                                AppStrings.t(topBarLang, "Yuklab olish"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1D4ED8),
                            )
                        }
                    }
                }
                SuperAdminTopBar(
                    title = items.firstOrNull { it.screen == current }?.title
                        ?: AppStrings.t(topBarLang, "Dashboard"),
                    dateLine = todayLine,
                    displayName = displayName,
                    roleLabel = AppStrings.t(
                        topBarLang,
                        if (isSuperAdmin) "Super admin" else "Admin",
                    ),
                    avatarInitials = initials,
                )
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(MexaWarehouseColors.backgroundPage)
                        // Xarita brauzeri chegaralarga yopishishi uchun — padding'siz to'liq egallaydi.
                        .then(if (current == AdminNavScreen.Map) Modifier else Modifier.padding(horizontal = 24.dp, vertical = 20.dp))
                ) {
                    // O-45: sahifa holati saqlanadi — Orders 5-sahifadan chiqib
                    // qaytsa state yo'qolmaydi (SaveableStateHolder + kalit).
                    val saveableStateHolder = rememberSaveableStateHolder()
                    saveableStateHolder.SaveableStateProvider(key = current.toString()) {
                    when (current) {
                        AdminNavScreen.Dashboard     -> SuperAdminDashboardScreen()
                        AdminNavScreen.Users         -> UsersScreen()
                        AdminNavScreen.Roles         -> RolesScreen()
                        AdminNavScreen.Warehouses    -> WarehousesScreen()
                        AdminNavScreen.Products      -> ProductsScreen()
                        AdminNavScreen.Orders        -> OrdersScreen()
                        AdminNavScreen.Deliveries    -> DeliveryScreen()
                        AdminNavScreen.Couriers      -> CouriersScreen()
                        AdminNavScreen.Delivery      -> DeliveryPricingScreen()
                        AdminNavScreen.Notifications -> NotificationsScreen()
                        AdminNavScreen.Templates     -> TemplatesScreen()
                        AdminNavScreen.Reports       -> ReportsScreen()
                        AdminNavScreen.Analytics     -> AnalyticsScreen()
                        AdminNavScreen.Promotions    -> PromotionsScreen()
                        AdminNavScreen.Groups        -> GroupsScreen()
                        AdminNavScreen.SearchOps     -> SearchOpsScreen()
                        AdminNavScreen.AuditLog      -> AuditLogScreen()
                        AdminNavScreen.Reviews       -> ReviewsScreen()
                        AdminNavScreen.Map           -> MarketMapScreen()
                        AdminNavScreen.Settings      -> SettingsScreen()
                    }
                    }
                }
            }
        }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            icon = {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MexaWarehouseColors.danger)
            },
            title = { Text(AppStrings.logoutDialogTitle(appLanguage())) },
            text = {
                Text(
                    AppStrings.logoutDialogMessage(appLanguage()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MexaWarehouseColors.textMuted,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                ) {
                    Text(AppStrings.logout(appLanguage()), color = MexaWarehouseColors.danger, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(AppStrings.cancel(appLanguage()), color = MexaWarehouseColors.textMuted)
                }
            },
        )
    }
}
