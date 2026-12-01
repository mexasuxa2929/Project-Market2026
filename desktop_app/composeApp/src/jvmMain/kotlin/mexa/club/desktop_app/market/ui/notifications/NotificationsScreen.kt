package mexa.club.desktop_app.market.ui.notifications

import mexa.club.desktop_app.localization.AppStrings
import mexa.club.desktop_app.localization.appLanguage
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import mexa.club.desktop_app.market.api.GatewayRealtimeHub
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import mexa.club.desktop_app.market.api.ApiClient
import mexa.club.desktop_app.market.api.itemsOrContentArray
import mexa.club.desktop_app.market.api.stringField
import mexa.club.desktop_app.market.ui.components.PaginationBar
import mexa.club.desktop_app.market.ui.theme.MexaWarehouseColors
import kotlinx.coroutines.flow.collect

data class NotificationRow(
    val id: String,
    val channel: String,
    val type: String,
    val recipientEmail: String,
    val recipientPhone: String,
    val subject: String,
    val status: String,
    val retryCount: Int,
    val errorMessage: String,
    val createdAt: String,
)

private val ALL_FILTER = "ALL"
val NOTIFICATION_STATUS_OPTIONS = listOf("PENDING", "SENT", "FAILED", "DEAD_LETTER")

fun notificationStatusLabel(status: String): String = when (status.uppercase()) {
    "PENDING" -> "Kutilmoqda"
    "SENT" -> "Yuborildi"
    "FAILED" -> "Xato"
    "DEAD_LETTER" -> "Bekor qilindi"
    else -> status
}

fun notificationStatusColors(status: String): Pair<Color, Color> = when (status.uppercase()) {
    "SENT" -> MexaWarehouseColors.statusActiveBg to MexaWarehouseColors.statusActiveFg
    "PENDING" -> MexaWarehouseColors.amberBadgeBg to Color(0xFFB45309)
    "FAILED", "DEAD_LETTER" -> MexaWarehouseColors.statusBlockedBg to MexaWarehouseColors.statusBlockedFg
    else -> MexaWarehouseColors.borderSubtle to MexaWarehouseColors.textMuted
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(modifier: Modifier = Modifier, initialQuery: String = "") {
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var requestSeq by remember { mutableStateOf(0) }
    var notifications by remember { mutableStateOf<List<NotificationRow>>(emptyList()) }
    var searchQuery by remember { mutableStateOf(initialQuery) }

    // T-H1: global qidiruvdan kelgan so'rovni qo'llash (ekran allaqachon ochiq bo'lsa ham)
    var page by remember { mutableStateOf(0) }
    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) {
            searchQuery = initialQuery
            page = 0
        }
    }
    var statusFilter by remember { mutableStateOf(ALL_FILTER) }
    var statusExpanded by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<NotificationRow?>(null) }
    var pageSize by remember { mutableStateOf(20) }
    // Server pagination (T-H4): jami soni serverdan
    var totalElements by remember { mutableStateOf(0L) }

    suspend fun fetchNotifications(): Pair<List<NotificationRow>, Long> = withContext(Dispatchers.IO) {
        val params = buildList {
            add("page=$page")
            add("size=$pageSize")
            if (statusFilter != ALL_FILTER) add("status=$statusFilter")
            if (searchQuery.isNotBlank()) {
                add("q=${java.net.URLEncoder.encode(searchQuery.trim(), "UTF-8")}")
            }
        }
        val text = ApiClient.get("/api/admin/notifications?${params.joinToString("&")}")
        val data = ApiClient.parseJsonObject(text)?.let { ApiClient.dataObject(it) }
        val items = data?.itemsOrContentArray() ?: JsonArray(emptyList())
        val rows = items.mapNotNull { el ->
            val n = el as? JsonObject ?: return@mapNotNull null
            NotificationRow(
                id = n.stringField("id").ifEmpty { return@mapNotNull null },
                channel = n.stringField("channel"),
                type = n.stringField("type"),
                recipientEmail = n.stringField("recipientEmail"),
                recipientPhone = n.stringField("recipientPhone"),
                subject = n.stringField("subject"),
                status = n.stringField("status").ifEmpty { "PENDING" },
                retryCount = n.stringField("retryCount").toIntOrNull() ?: 0,
                errorMessage = n.stringField("errorMessage"),
                createdAt = n.stringField("createdAt"),
            )
        }
        val total = (data?.get("totalElements") as? JsonPrimitive)?.content?.toLongOrNull()
            ?: rows.size.toLong()
        rows to total
    }

    fun reload() {
        scope.launch {
            val seq = ++requestSeq
            loading = true
            error = null
            runCatching { fetchNotifications() }
                .onSuccess { (rows, total) ->
                    if (seq != requestSeq) return@onSuccess
                    totalElements = total
                    val totalPages = if (total == 0L) 1 else ((total + pageSize - 1) / pageSize).toInt()
                    if (page > totalPages - 1) {
                        page = totalPages - 1 // effekt qayta ishga tushadi
                    } else {
                        notifications = rows
                    }
                }
                .onFailure { if (seq == requestSeq) error = it.message ?: "Xatolik" }
            if (seq == requestSeq) loading = false
        }
    }

    // Debounce: qidiruv/holat o'zgarishi → 300ms so'ng server so'rovi (T-H4)
    LaunchedEffect(searchQuery, statusFilter, page, pageSize) {
        delay(300)
        reload()
    }

    LaunchedEffect(Unit) {
        // Realtime NOTIFICATION_CREATED / admin mutatsiyalar → avtomatik yangilash (T-H7)
        GatewayRealtimeHub.events.filter { it.contains("/notifications") || it.contains("/templates") }.collect { reload() }
    }

    selected?.let { target ->
        NotificationDetailDialog(notification = target, onDismiss = { selected = null }, onResent = { selected = null; reload() })
    }

    val totalPages = if (totalElements == 0L) 1 else ((totalElements + pageSize - 1) / pageSize).toInt()
    val safePage = page.coerceIn(0, totalPages - 1)

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(40.dp).background(MexaWarehouseColors.indigoAccent.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = MexaWarehouseColors.indigoAccent, modifier = Modifier.size(22.dp))
            }
            Column {
                Text("Bildirishnomalar", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MexaWarehouseColors.textPrimary)
                Text("Yuborilgan email/SMS/push xabarlar tarixi", fontSize = 13.sp, color = MexaWarehouseColors.textMuted)
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it; page = 0 },
                placeholder = { Text("Email, telefon yoki mavzu bo'yicha...", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
            )
            ExposedDropdownMenuBox(expanded = statusExpanded, onExpandedChange = { statusExpanded = it }, modifier = Modifier.width(200.dp)) {
                OutlinedTextField(
                    value = if (statusFilter == ALL_FILTER) "Barcha holatlar" else notificationStatusLabel(statusFilter),
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                )
                ExposedDropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                    DropdownMenuItem(text = { Text(AppStrings.t(appLanguage(), "Barcha holatlar")) }, onClick = { statusFilter = ALL_FILTER; statusExpanded = false; page = 0 })
                    NOTIFICATION_STATUS_OPTIONS.forEach { opt ->
                        DropdownMenuItem(text = { Text(notificationStatusLabel(opt)) }, onClick = { statusFilter = opt; statusExpanded = false; page = 0 })
                    }
                }
            }
        }

        when {
            loading -> Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MexaWarehouseColors.indigoAccent)
            }
            error != null -> Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error ?: "Xatolik", color = MexaWarehouseColors.danger)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { reload() }) { Text(AppStrings.t(appLanguage(), "Qayta urinish")) }
                }
            }
            notifications.isEmpty() -> Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                Text("Bildirishnomalar topilmadi", color = MexaWarehouseColors.textMuted)
            }
            else -> NotificationsTable(notifications, onRowClick = { selected = it })
        }

        // ── Pagination (umumiy andoza: PaginationBar) — server total (T-H4) ──
        if (!loading && error == null && notifications.isNotEmpty()) {
            HorizontalDivider(color = MexaWarehouseColors.borderSubtle, thickness = 1.dp)
            PaginationBar(
                page = safePage,
                pageSize = pageSize,
                totalElements = totalElements.toInt(),
                infoText = run {
                    val from = safePage * pageSize + 1
                    val to = minOf((safePage + 1) * pageSize, totalElements.toInt())
                    "$from - $to / $totalElements ta bildirishnoma"
                },
                onPageChange = { page = it },
                onPageSizeChange = { pageSize = it; page = 0 },
            )
        }
    }
}

@Composable
private fun NotificationsTable(notifications: List<NotificationRow>, onRowClick: (NotificationRow) -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, MexaWarehouseColors.borderSubtle, RoundedCornerShape(12.dp))
            .background(MexaWarehouseColors.surfaceLowest, RoundedCornerShape(12.dp)),
    ) {
        Row(
            Modifier.fillMaxWidth().background(MexaWarehouseColors.tableHeaderBg).padding(vertical = 12.dp, horizontal = 20.dp),
        ) {
            listOf("Kanal" to 0.8f, "Turi" to 1.4f, "Qabul qiluvchi" to 1.6f, "Mavzu" to 1.8f, "Holat" to 1f).forEach { (h, w) ->
                Text(h.uppercase(), modifier = Modifier.weight(w), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp, color = MexaWarehouseColors.outline)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(MexaWarehouseColors.borderSubtle))
        notifications.forEachIndexed { idx, n ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(if (idx % 2 == 0) MexaWarehouseColors.surfaceLowest else MexaWarehouseColors.surfaceContainerLow.copy(alpha = 0.35f))
                    .clickable { onRowClick(n) }
                    .padding(vertical = 14.dp, horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(n.channel, modifier = Modifier.weight(0.8f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MexaWarehouseColors.textPrimary)
                Text(n.type, modifier = Modifier.weight(1.4f), fontSize = 13.sp, color = MexaWarehouseColors.textMuted)
                Text(n.recipientEmail.ifBlank { n.recipientPhone }.ifBlank { "—" }, modifier = Modifier.weight(1.6f), fontSize = 13.sp, color = MexaWarehouseColors.textPrimary)
                Text(n.subject.ifBlank { "—" }, modifier = Modifier.weight(1.8f), fontSize = 13.sp, color = MexaWarehouseColors.textMuted)
                Box(Modifier.weight(1f)) {
                    val (bg, fg) = notificationStatusColors(n.status)
                    Box(Modifier.background(bg, RoundedCornerShape(6.dp)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(notificationStatusLabel(n.status), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = fg)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(MexaWarehouseColors.borderSubtle.copy(alpha = 0.6f)))
        }
    }
}
