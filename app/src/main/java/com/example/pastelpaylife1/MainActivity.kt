package com.example.pastelpaylife1

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.speech.tts.TextToSpeech
import android.util.Log
import android.widget.Toast
import android.content.ClipData
import android.content.ClipboardManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.pastelpaylife1.data.AppDatabase
import com.example.pastelpaylife1.data.AppPrefs
import com.example.pastelpaylife1.data.PaymentTransaction
import com.example.pastelpaylife1.data.VoiceMode
import com.example.pastelpaylife1.service.MonitorForegroundService
import com.example.pastelpaylife1.service.ParsedPayment
import com.example.pastelpaylife1.service.PaymentNotificationListener
import com.example.pastelpaylife1.service.PaymentParser
import com.example.pastelpaylife1.service.SupportedWallets
import com.example.pastelpaylife1.ui.DashboardViewModel
import com.example.pastelpaylife1.ui.HistoryPeriod
import com.example.pastelpaylife1.ui.theme.PaylifeTheme
import com.example.pastelpaylife1.ui.theme.paylifeBackground
import com.example.pastelpaylife1.ui.theme.paylifeSurface
import com.example.pastelpaylife1.ui.theme.paylifeSurfaceContainer
import com.example.pastelpaylife1.ui.theme.paylifeSurfaceContainerHigh
import com.example.pastelpaylife1.ui.theme.paylifePrimary
import com.example.pastelpaylife1.ui.theme.paylifePrimaryContainer
import com.example.pastelpaylife1.ui.theme.paylifeOnPrimaryContainer
import com.example.pastelpaylife1.ui.theme.paylifeSecondary
import com.example.pastelpaylife1.ui.theme.paylifeSecondaryContainer
import com.example.pastelpaylife1.ui.theme.paylifeOnSecondaryContainer
import com.example.pastelpaylife1.ui.theme.paylifeTertiary
import com.example.pastelpaylife1.ui.theme.paylifeTertiaryContainer
import com.example.pastelpaylife1.ui.theme.paylifeOnTertiaryContainer
import com.example.pastelpaylife1.ui.theme.paylifeError
import com.example.pastelpaylife1.ui.theme.paylifeErrorContainer
import com.example.pastelpaylife1.ui.theme.paylifeOnErrorContainer
import com.example.pastelpaylife1.ui.theme.paylifeOnSurface
import com.example.pastelpaylife1.ui.theme.paylifeOnSurfaceVariant
import com.example.pastelpaylife1.ui.theme.paylifeOutline
import com.example.pastelpaylife1.ui.theme.paylifeOutlineVariant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val vm: DashboardViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        startMonitorSafely(this)
        handleSimulationIntent(intent)
        setContent {
            PaylifeTheme {
                AppRoot(vm = vm)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSimulationIntent(intent)
    }

    /** Debug hook: adb shell am start -n com.example.pastelpaylife1/.MainActivity --es sim_amount 50 --es sim_sender "Juan Perez" */
    private fun handleSimulationIntent(intent: Intent?) {
        val amountStr = intent?.getStringExtra("sim_amount") ?: return
        val amount = amountStr.toDoubleOrNull() ?: return
        val sender = intent.getStringExtra("sim_sender") ?: "Cliente"
        val walletCode = intent.getStringExtra("sim_wallet") ?: "YAPE_BO"
        val currency = intent.getStringExtra("sim_currency") ?: "BOB"
        val wallet = SupportedWallets.ALL.find { it.code == walletCode } ?: SupportedWallets.ALL.first()

        val parsed = ParsedPayment(sender = sender, amount = amount, currency = currency)
        val title = "Pago recibido"
        val text = "$sender te envió ${if (currency == "USD") "$" else "Bs"} $amountStr"
        val hash = PaymentParser.buildHash("sim.${wallet.packageName}", title, text, System.currentTimeMillis())
        val tx = PaymentParser.toTransaction(parsed, wallet, title, text, hash)

        CoroutineScope(Dispatchers.IO).launch {
            val rowId = AppDatabase.get(applicationContext).paymentDao().insert(tx)
            if (rowId != -1L) {
                MonitorForegroundService.updateStatus(applicationContext, "Último cobro: $amountStr $currency de $sender (${wallet.displayName})")
                val msg = PaymentParser.speakMessage(parsed, AppPrefs.voiceMode(applicationContext))
                Log.i("SimulatePayment", "Speaking: $msg")
                runOnUiThread { speakMessageNow(applicationContext, msg) }
            }
        }
    }
}

private data class NavItem(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun AppRoot(vm: DashboardViewModel) {
    val items = listOf(
        NavItem("Inicio", Icons.Rounded.Home),
        NavItem("Historial", Icons.Rounded.History),
        NavItem("Billeteras", Icons.Rounded.AccountBalanceWallet),
        NavItem("Ajustes", Icons.Rounded.Settings),
    )
    var selected by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        containerColor = paylifeBackground(),
        bottomBar = {
            NavigationBar(containerColor = paylifeSurface(), tonalElevation = 2.dp) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = paylifeOnSurface(),
                            selectedTextColor = paylifeOnSurface(),
                            indicatorColor = paylifePrimaryContainer(),
                            unselectedIconColor = paylifeOnSurfaceVariant(),
                            unselectedTextColor = paylifeOnSurfaceVariant()
                        )
                    )
                }
            }
        }
    ) { inner ->
        when (selected) {
            0 -> HomeScreen(vm = vm, modifier = Modifier.padding(inner), onGoHistory = { selected = 1 }, onGoSettings = { selected = 3 })
            1 -> HistoryScreen(vm = vm, modifier = Modifier.padding(inner))
            2 -> WalletsScreen(vm = vm, modifier = Modifier.padding(inner))
            3 -> SettingsScreen(vm = vm, modifier = Modifier.padding(inner))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: DashboardViewModel, modifier: Modifier = Modifier, onGoHistory: () -> Unit, onGoSettings: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by vm.uiState.collectAsState()

    var hasNotifPermission by remember { mutableStateOf(isNotificationListenerEnabled(context)) }
    var batteryIgnored by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }
    var postNotifGranted by remember { mutableStateOf(isPostNotificationGranted(context)) }
    var listenerConnected by remember { mutableStateOf(AppPrefs.isListenerConnected(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = isNotificationListenerEnabled(context)
                batteryIgnored = isIgnoringBatteryOptimizations(context)
                postNotifGranted = isPostNotificationGranted(context)
                listenerConnected = AppPrefs.isListenerConnected(context)
                if (hasNotifPermission && AppPrefs.isServiceEnabled(context)) startMonitorSafely(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        modifier = modifier,
        containerColor = paylifeBackground(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(paylifePrimaryContainer()),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = paylifeOnSurface())
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Paylife", fontWeight = FontWeight.ExtraBold, color = paylifeOnSurface(), fontSize = 22.sp)
                            Text("Tus cobros, anunciados al instante", style = MaterialTheme.typography.labelSmall, color = paylifeOnSurfaceVariant())
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = paylifeBackground())
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }
            item { SummaryCard(todayTotal = state.todayTotal, todayCount = state.todayCount) }
            item {
                QuickStatusCard(
                    notifAccess = hasNotifPermission,
                    listenerConnected = listenerConnected,
                    batteryIgnored = batteryIgnored,
                    postNotifGranted = postNotifGranted,
                    onFixPermissions = onGoSettings
                )
            }
            item {
                ControlsCard(
                    ttsEnabled = state.ttsEnabled,
                    serviceEnabled = state.serviceEnabled,
                    onTtsChange = vm::setTtsEnabled,
                    onServiceChange = { enabled ->
                        vm.setServiceEnabled(enabled)
                        if (enabled) startMonitorSafely(context) else MonitorForegroundService.stop(context)
                    },
                    onTestVoice = { speakTest(context) }
                )
            }
            item {
                Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Últimos cobros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = paylifeOnSurface())
                    OutlinedButton(onClick = onGoHistory, shape = RoundedCornerShape(12.dp)) { Text("Ver historial") }
                }
            }
            val recent = state.transactions.take(5)
            if (recent.isEmpty()) item { EmptyStateCard() }
            else items(recent, key = { it.id }) { tx -> TransactionRow(tx) }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(vm: DashboardViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val history by vm.historyState.collectAsState()
    var showTable by rememberSaveable { mutableStateOf(false) }
    var showExport by rememberSaveable { mutableStateOf(false) }
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    var detail by remember { mutableStateOf<PaymentTransaction?>(null) }
    var exportRange by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    val scope = rememberCoroutineScope()

    val createDocLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            val range = exportRange ?: return@rememberLauncherForActivityResult
            scope.launch {
                val txs = vm.transactionsForExport(range.first, range.second)
                val ok = writeCsvToUri(context, uri, txs)
                Toast.makeText(context, if (ok) "CSV guardado" else "No se pudo guardar el CSV", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = paylifeBackground(),
        topBar = {
            TopAppBar(
                title = { Text("Historial de cobros", fontWeight = FontWeight.Bold, color = paylifeOnSurface()) },
                actions = {
                    IconButton(onClick = { showTable = !showTable }) {
                        Icon(
                            imageVector = if (showTable) Icons.Rounded.ViewList else Icons.Rounded.TableChart,
                            contentDescription = if (showTable) "Ver lista" else "Ver tabla",
                            tint = paylifeOnSurfaceVariant()
                        )
                    }
                    IconButton(onClick = { showExport = true }) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = "Exportar", tint = paylifeOnSurfaceVariant())
                    }
                    IconButton(onClick = { confirmClear = true }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Limpiar historial", tint = paylifeOnSurfaceVariant())
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = paylifeBackground())
            )
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }
            item { PeriodFilterChips(selected = history.period, onSelect = { vm.setHistoryPeriod(it) }) }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = paylifePrimaryContainer().copy(alpha = 0.35f)), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${history.period.label}: ${history.count} cobros", color = paylifeOnSurface(), fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))
                        Text(formatAmount(history.total), color = paylifeOnSurface(), fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (history.transactions.isEmpty()) {
                item { EmptyStateCard() }
            } else if (showTable) {
                item { TransactionsTable(history.transactions, onRowClick = { detail = it }) }
            } else {
                items(history.transactions, key = { it.id }) { tx -> TransactionRow(tx, onClick = { detail = tx }) }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    detail?.let { tx -> TransactionDetailDialog(tx, onDismiss = { detail = null }) }

    if (showExport) {
        ExportDialog(
            onDismiss = { showExport = false },
            onSaveFiltered = {
                showExport = false
                exportRange = history.from to history.to
                createDocLauncher.launch(csvFileName())
            },
            onSaveAll = {
                showExport = false
                exportRange = 0L to Long.MAX_VALUE
                createDocLauncher.launch(csvFileName())
            },
            onShareFiltered = {
                showExport = false
                scope.launch {
                    val txs = vm.transactionsForExport(history.from, history.to)
                    shareCsv(context, txs)
                }
            },
            onShareAll = {
                showExport = false
                scope.launch {
                    val txs = vm.transactionsForExport(0L, Long.MAX_VALUE)
                    shareCsv(context, txs)
                }
            }
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("¿Limpiar historial?") },
            text = { Text("Se borrarán todos los cobros guardados en este teléfono. Te sugerimos exportar antes.") },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; vm.clearHistory() }) { Text("Borrar todo") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun PeriodFilterChips(selected: HistoryPeriod, onSelect: (HistoryPeriod) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HistoryPeriod.entries.forEach { period ->
            FilterChip(
                selected = selected == period,
                onClick = { onSelect(period) },
                label = { Text(period.label) },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = paylifeSurface(),
                    selectedContainerColor = paylifePrimaryContainer(),
                    labelColor = paylifeOnSurface(),
                    selectedLabelColor = paylifeOnSurface()
                )
            )
        }
    }
}

@Composable
private fun TransactionsTable(txs: List<PaymentTransaction>, onRowClick: (PaymentTransaction) -> Unit) {
    val scroll = rememberScrollState()
    Card(colors = CardDefaults.cardColors(containerColor = paylifeSurface()), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.horizontalScroll(scroll)) {
            Row(Modifier.background(paylifePrimaryContainer().copy(alpha = 0.45f)).padding(vertical = 8.dp)) {
                TableHeaderCell("Fecha", 92.dp)
                TableHeaderCell("Hora", 62.dp)
                TableHeaderCell("Remitente", 200.dp)
                TableHeaderCell("Monto", 90.dp)
                TableHeaderCell("Moneda", 68.dp)
                TableHeaderCell("Billetera", 150.dp)
            }
            txs.forEach { tx ->
                Row(Modifier.clickable { onRowClick(tx) }.padding(vertical = 6.dp)) {
                    TableCell(formatDate(tx.timestamp), 92.dp)
                    TableCell(formatTimeShort(tx.timestamp), 62.dp)
                    TableCell(tx.sender.ifBlank { "—" }, 200.dp)
                    TableCell(formatAmount(tx.amount), 90.dp)
                    TableCell(tx.currency, 68.dp)
                    TableCell(tx.sourceLabel, 150.dp)
                }
                HorizontalDivider(color = Color(0xFFF0EBF8))
            }
        }
    }
}

@Composable
private fun TableHeaderCell(text: String, width: Dp) {
    Text(
        text = text,
        modifier = Modifier.width(width).padding(horizontal = 10.dp),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = paylifeOnSurface()
    )
}

@Composable
private fun TableCell(text: String, width: Dp) {
    Text(
        text = text,
        modifier = Modifier.width(width).padding(horizontal = 10.dp),
        style = MaterialTheme.typography.bodySmall,
        color = paylifeOnSurface(),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun TransactionDetailDialog(tx: PaymentTransaction, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } },
        title = { Text("Detalle del cobro", fontWeight = FontWeight.SemiBold, color = paylifeOnSurface()) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DetailRow("Remitente", tx.sender.ifBlank { "Desconocido" })
                DetailRow("Monto", "${formatAmount(tx.amount)} ${tx.currency}")
                DetailRow("Billetera", tx.sourceLabel)
                DetailRow("Paquete (app)", tx.sourcePackage)
                DetailRow("Fecha", formatDate(tx.timestamp))
                DetailRow("Hora", formatTimeShort(tx.timestamp))
                DetailRow("Título original", tx.rawTitle.ifBlank { "—" })
                DetailRow("Texto original", tx.rawText.ifBlank { "—" })
            }
        }
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.labelSmall)
        Text(value, color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ExportDialog(
    onDismiss: () -> Unit,
    onSaveFiltered: () -> Unit,
    onSaveAll: () -> Unit,
    onShareFiltered: () -> Unit,
    onShareAll: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        title = { Text("Exportar historial") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("CSV compatible con Excel y Google Sheets.", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = onSaveFiltered, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("Guardar archivo (filtrado)") }
                OutlinedButton(onClick = onSaveAll, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("Guardar archivo (todo)") }
                OutlinedButton(onClick = onShareFiltered, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("Compartir (filtrado)") }
                OutlinedButton(onClick = onShareAll, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("Compartir (todo)") }
            }
        }
    )
}

private fun formatDate(ts: Long): String = SimpleDateFormat("dd/MM/yyyy", Locale("es", "BO")).format(Date(ts))

private fun formatTimeShort(ts: Long): String = SimpleDateFormat("HH:mm", Locale("es", "BO")).format(Date(ts))

private fun csvFileName(): String = "paylife_historial_" + SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date()) + ".csv"

private fun buildCsv(txs: List<PaymentTransaction>): String {
    val sb = StringBuilder()
    sb.append("\uFEFF")
    sb.append("fecha;hora;remitente;monto;moneda;billetera;paquete;titulo;texto;id\r\n")
    for (tx in txs) {
        sb.append(csvEsc(formatDate(tx.timestamp))).append(';')
        sb.append(csvEsc(formatTimeShort(tx.timestamp))).append(';')
        sb.append(csvEsc(tx.sender)).append(';')
        sb.append(csvEsc(String.format(Locale.US, "%.2f", tx.amount))).append(';')
        sb.append(csvEsc(tx.currency)).append(';')
        sb.append(csvEsc(tx.sourceLabel)).append(';')
        sb.append(csvEsc(tx.sourcePackage)).append(';')
        sb.append(csvEsc(tx.rawTitle)).append(';')
        sb.append(csvEsc(tx.rawText)).append(';')
        sb.append(tx.id).append("\r\n")
    }
    return sb.toString()
}

private fun csvEsc(value: String): String {
    val needs = value.contains(';') || value.contains('"') || value.contains('\n') || value.contains('\r')
    return if (needs) '"' + value.replace("\"", "\"\"") + '"' else value
}

private fun writeCsvToUri(context: Context, uri: Uri, txs: List<PaymentTransaction>): Boolean {
    return try {
        val csv = buildCsv(txs)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(csv.toByteArray(Charsets.UTF_8))
        } != null
    } catch (e: Exception) {
        Log.w("Paylife", "No se pudo escribir CSV: ${e.message}")
        false
    }
}

private fun shareCsv(context: Context, txs: List<PaymentTransaction>) {
    try {
        val csv = buildCsv(txs)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Paylife - Historial de cobros")
            putExtra(Intent.EXTRA_TEXT, csv)
        }
        context.startActivity(Intent.createChooser(send, "Compartir historial").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Log.w("Paylife", "No se pudo compartir: ${e.message}")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletsScreen(vm: DashboardViewModel, modifier: Modifier = Modifier) {
    val state by vm.uiState.collectAsState()
    Scaffold(
        modifier = modifier,
        containerColor = paylifeBackground(),
        topBar = { TopAppBar(title = { Text("Billeteras", fontWeight = FontWeight.Bold, color = paylifeOnSurface()) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = paylifeBackground())) }
    ) { inner ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Spacer(Modifier.height(4.dp)) }
            item { Text("Elige qué apps de pago se monitorean. Si una billetera no aparece aquí, dímela y la agrego.", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodyMedium) }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = paylifeSurface()), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        state.wallets.forEachIndexed { index, w ->
                            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.name, color = paylifeOnSurface(), fontWeight = FontWeight.Medium)
                                    Text(if (w.enabled) "Monitoreando" else "Desactivada", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
                                }
                                Switch(checked = w.enabled, onCheckedChange = { vm.setWalletEnabled(w.prefKey, it) }, colors = SwitchDefaults.colors(checkedTrackColor = paylifeSecondary()))
                            }
                            if (index < state.wallets.lastIndex) HorizontalDivider(color = Color(0xFFF0EBF8))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: DashboardViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasNotifPermission by remember { mutableStateOf(isNotificationListenerEnabled(context)) }
    var batteryIgnored by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }
    var postNotifGranted by remember { mutableStateOf(isPostNotificationGranted(context)) }
    var listenerConnected by remember { mutableStateOf(AppPrefs.isListenerConnected(context)) }
    var diag by remember { mutableStateOf(AppPrefs.lastDiagnostic(context)) }
    var voiceMode by remember { mutableStateOf(AppPrefs.voiceMode(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotifPermission = isNotificationListenerEnabled(context)
                batteryIgnored = isIgnoringBatteryOptimizations(context)
                postNotifGranted = isPostNotificationGranted(context)
                listenerConnected = AppPrefs.isListenerConnected(context)
                diag = AppPrefs.lastDiagnostic(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val postNotifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        postNotifGranted = granted
        if (granted && AppPrefs.isServiceEnabled(context)) startMonitorSafely(context)
    }

    var showHelp by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        modifier = modifier,
        containerColor = paylifeBackground(),
        topBar = {
            TopAppBar(
                title = { Text("Ajustes", fontWeight = FontWeight.Bold, color = paylifeOnSurface()) },
                actions = {
                    IconButton(onClick = { showHelp = !showHelp }) {
                        Icon(Icons.Rounded.Info, contentDescription = "Ayuda de permisos", tint = paylifeOnSurfaceVariant())
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = paylifeBackground())
            )
        }
    ) { inner ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Spacer(Modifier.height(4.dp)) }
            if (showHelp) {
                item { PermissionHelpCard(onOpenBattery = { requestIgnoreBatteryOptimizations(context) }, onOpenAppSettings = { MiuiHelper.openAppDetails(context) }, onOpenAutostart = { if (MiuiHelper.isXiaomiDevice()) MiuiHelper.openAutoStart(context) else MiuiHelper.openAppDetails(context) }) }
            }
            item {
                StatusSection(
                    notifAccess = hasNotifPermission,
                    batteryIgnored = batteryIgnored,
                    postNotifGranted = postNotifGranted,
                    listenerConnected = listenerConnected,
                    onOpenNotifAccess = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                    onOpenBattery = { requestIgnoreBatteryOptimizations(context) },
                    onRequestPostNotif = { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) postNotifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                    onRebind = {
                        rebindNotificationListener(context)
                        diag = "Se pidió reconexión. Espera 2-3s y vuelve a entrar, o desactiva/reactiva el permiso manualmente."
                    }
                )
            }
            if (MiuiHelper.isXiaomiDevice()) {
                item { XiaomiTipsCard(onOpenAutostart = { MiuiHelper.openAutoStart(context) }, onOpenAppSettings = { MiuiHelper.openAppDetails(context) }) }
            }
            item { VoiceSettingsCard(voiceMode = voiceMode, onSelect = { voiceMode = it; AppPrefs.setVoiceMode(context, it) }, onTest = { speakTest(context) }) }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = paylifeSurface()), shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Diagnóstico", fontWeight = FontWeight.SemiBold, color = paylifeOnSurface(), modifier = Modifier.weight(1f))
                            IconButton(onClick = { diag = AppPrefs.lastDiagnostic(context); listenerConnected = AppPrefs.isListenerConnected(context) }) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar", tint = paylifeOnSurfaceVariant())
                            }
                        }
                        Text("Última notificación de billetera detectada:", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(6.dp))
                        Surface(color = paylifeBackground(), shape = RoundedCornerShape(12.dp)) {
                            Text(diag, modifier = Modifier.padding(12.dp), color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Si el permiso está activo pero no detecta pagos: usa 'Forzar reconexión'. Si sigue igual, desactiva Paylife en 'Acceso a notificaciones', vuelve a activarlo y regresa a la app (esto obliga a MIUI/Android a re-vincular el lector).", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(12.dp))
                        Text("Reporte técnico (para soporte)", color = paylifeOnSurface(), fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                        Text("Si una billetera no suena o no detecta, copia/comparte este reporte. Incluye paquete y diagnóstico (montos enmascarados).", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { copyDiagnosticReport(context) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) { Text("Copiar reporte") }
                            OutlinedButton(onClick = { shareDiagnosticReport(context) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) { Text("Compartir") }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun QuickStatusCard(notifAccess: Boolean, listenerConnected: Boolean, batteryIgnored: Boolean, postNotifGranted: Boolean, onFixPermissions: () -> Unit) {
    val ok = notifAccess && listenerConnected && batteryIgnored && (postNotifGranted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
    Card(colors = CardDefaults.cardColors(containerColor = if (ok) paylifeSecondaryContainer().copy(alpha = 0.35f) else paylifeTertiaryContainer().copy(alpha = 0.45f)), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber, contentDescription = null, tint = if (ok) paylifeSecondary() else paylifeOnSurface(), modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (ok) "Monitor listo" else "Revisar configuración", fontWeight = FontWeight.SemiBold, color = paylifeOnSurface())
                Text(
                    when {
                        !notifAccess -> "Activa el acceso a notificaciones para leer cobros."
                        notifAccess && !listenerConnected -> "Permiso activo pero el lector no conectó. Usa 'Forzar reconexión' en Ajustes."
                        !batteryIgnored -> "Recomendado: quitar optimización de batería."
                        !postNotifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> "Falta permitir la notificación del servicio."
                        else -> "Escuchando cobros en segundo plano."
                    },
                    color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall
                )
            }
            if (!ok) { Spacer(Modifier.width(8.dp)); OutlinedButton(onClick = onFixPermissions, shape = RoundedCornerShape(12.dp)) { Text("Ver") } }
        }
    }
}

@Composable
fun SummaryCard(todayTotal: Double, todayCount: Int) {
    Card(colors = CardDefaults.cardColors(containerColor = paylifePrimaryContainer()), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Total de hoy", color = paylifeOnSurface().copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Text(text = "Bs ${formatAmount(todayTotal)}", color = paylifeOnSurface(), fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Text(text = "$todayCount cobro${if (todayCount == 1) "" else "s"} detectado${if (todayCount == 1) "" else "s"} hoy", color = paylifeOnSurface().copy(alpha = 0.8f), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun StatusSection(notifAccess: Boolean, batteryIgnored: Boolean, postNotifGranted: Boolean, listenerConnected: Boolean, onOpenNotifAccess: () -> Unit, onOpenBattery: () -> Unit, onRequestPostNotif: () -> Unit, onRebind: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = paylifeSurface()), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Permisos y estado", fontWeight = FontWeight.SemiBold, color = paylifeOnSurface())
            Text("Para que funcione con la pantalla apagada, habilita esto:", style = MaterialTheme.typography.bodySmall, color = paylifeOnSurfaceVariant())
            StatusRow(ok = notifAccess, title = "Acceso a notificaciones", subtitle = if (notifAccess) "Permiso activo en el sistema" else "Requerido para detectar pagos", actionLabel = if (notifAccess) "Abrir" else "Activar", onClick = onOpenNotifAccess, enabled = true)
            StatusRow(ok = listenerConnected, title = "Lector conectado", subtitle = if (listenerConnected) "El servicio está recibiendo notificaciones" else "Permiso activo pero sin conexión: fuerza reconexión", actionLabel = "Reconectar", onClick = onRebind, enabled = true)
            StatusRow(ok = batteryIgnored, title = "Sin optimización de batería", subtitle = if (batteryIgnored) "Excluida: el sistema no la cerrará" else "Evita que Android cierre el monitor", actionLabel = if (batteryIgnored) "Listo" else "Permitir", onClick = onOpenBattery, enabled = !batteryIgnored)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                StatusRow(ok = postNotifGranted, title = "Notificación del servicio", subtitle = if (postNotifGranted) "Permitida" else "Necesaria para mostrar el monitor activo", actionLabel = if (postNotifGranted) "Listo" else "Permitir", onClick = onRequestPostNotif, enabled = !postNotifGranted)
            }
            if (!notifAccess || (notifAccess && !listenerConnected)) {
                Surface(color = paylifeTertiaryContainer().copy(alpha = 0.45f), shape = RoundedCornerShape(12.dp)) {
                    Text("Tip MIUI/Android: si ya diste permiso pero no detecta pagos, pulsa 'Reconectar'. Si sigue igual, desactiva Paylife en 'Acceso a notificaciones', vuelve a activarlo y regresa a la app.", modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, color = paylifeOnSurface())
                }
            }
        }
    }
}

@Composable
private fun PermissionHelpCard(onOpenBattery: () -> Unit, onOpenAppSettings: () -> Unit, onOpenAutostart: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = paylifePrimaryContainer().copy(alpha = 0.25f)), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Ayuda de permisos (para que no la cierren)", fontWeight = FontWeight.SemiBold, color = paylifeOnSurface())
            Text("Esta app necesita escuchar notificaciones de pago todo el tiempo. En algunos teléfonos debes dar permisos extra:", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)

            Text("Xiaomi / Redmi / POCO (MIUI / HyperOS)", fontWeight = FontWeight.Medium, color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)
            Text("1) Inicio automático: ACTIVADO.\n2) Batería: Sin restricciones (Ajustes > Apps > esta app > Ahorro de batería).\n3) En Recientes, mantén presionada la app y toca el candado 🔒.", color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)

            Text("Samsung (One UI)", fontWeight = FontWeight.Medium, color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)
            Text("1) Ajustes > Apps > esta app > Batería > No restringido.\n2) Desactiva 'Pausar actividad si no se usa' si aparece.", color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)

            Text("Motorola / Pixel / Android", fontWeight = FontWeight.Medium, color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)
            Text("1) Info de la app > Uso de batería > Sin restricciones / No restringida.", color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)

            Text("Huawei / Honor / Oppo / Realme", fontWeight = FontWeight.Medium, color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)
            Text("1) Batería / Inicio de apps > desactiva gestión automática y permite Inicio automático, Inicio secundario y Ejecutar en segundo plano.", color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpenBattery, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) { Text("Batería") }
                OutlinedButton(onClick = onOpenAutostart, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) { Text("Inicio automático") }
            }
            OutlinedButton(onClick = onOpenAppSettings, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Abrir ajustes de la app") }
            Text("Consejo: después de configurar, vuelve y confirma que 'Lector conectado' esté en verde.", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun VoiceSettingsCard(voiceMode: VoiceMode, onSelect: (VoiceMode) -> Unit, onTest: () -> Unit) {
    val sample = remember { ParsedPayment(sender = "Kevin Oscar Mamani Laura", amount = 50.0, currency = "BOB") }
    Card(colors = CardDefaults.cardColors(containerColor = paylifeSurface()), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Ajustes de voz", fontWeight = FontWeight.SemiBold, color = paylifeOnSurface())
            Text("Elige qué se anuncia al recibir un cobro.", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(4.dp))
            VoiceOptionRow("Completo", "Monto y nombre del remitente", VoiceMode.FULL, voiceMode, onSelect)
            VoiceOptionRow("Solo monto", "Monto y moneda, sin nombre", VoiceMode.AMOUNT_ONLY, voiceMode, onSelect)
            VoiceOptionRow("Solo nombre", "Nombre del remitente, sin monto", VoiceMode.NAME_ONLY, voiceMode, onSelect)
            VoiceOptionRow("Mínimo", "Solo avisa que llegó un pago", VoiceMode.MINIMAL, voiceMode, onSelect)
            Spacer(Modifier.height(6.dp))
            Surface(color = paylifeBackground(), shape = RoundedCornerShape(12.dp)) {
                Text(
                    text = "Ejemplo: \u201C${PaymentParser.speakMessage(sample, voiceMode)}\u201D",
                    modifier = Modifier.padding(12.dp),
                    color = paylifeOnSurface(),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onTest, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = paylifePrimaryContainer(), contentColor = paylifeOnSurface())) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Probar voz")
            }
        }
    }
}

@Composable
private fun VoiceOptionRow(label: String, description: String, mode: VoiceMode, selected: VoiceMode, onSelect: (VoiceMode) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onSelect(mode) }.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected == mode, onClick = { onSelect(mode) })
        Spacer(Modifier.width(4.dp))
        Column {
            Text(label, color = paylifeOnSurface(), fontWeight = FontWeight.Medium)
            Text(description, color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun XiaomiTipsCard(onOpenAutostart: () -> Unit, onOpenAppSettings: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = paylifeSurface()), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Xiaomi / MIUI / HyperOS", fontWeight = FontWeight.SemiBold, color = paylifeOnSurface())
            Text("En Xiaomi/Redmi/POCO, además de los permisos, activa esto para que no maten el monitor:", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
            Text("1) Inicio automático: ACTIVADO\n2) Ahorro de batería: Sin restricciones\n3) En Recientes, bloquea la app con el candado (🔒)", color = paylifeOnSurface(), style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpenAutostart, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) { Text("Inicio automático") }
                OutlinedButton(onClick = onOpenAppSettings, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) { Text("Ajustes app") }
            }
            Text("Nota: el candado de Recientes no se puede activar por código; debes ponerlo manualmente.", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun StatusRow(ok: Boolean, title: String, subtitle: String, actionLabel: String, onClick: () -> Unit, enabled: Boolean) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(if (ok) paylifeSecondaryContainer() else paylifeErrorContainer().copy(alpha = 0.5f)), contentAlignment = Alignment.Center) {
            Icon(imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber, contentDescription = null, tint = paylifeOnSurface(), modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = paylifeOnSurface(), fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
            Text(subtitle, color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.width(10.dp))
        OutlinedButton(onClick = onClick, enabled = enabled, shape = RoundedCornerShape(12.dp)) { Text(actionLabel) }
    }
}

@Composable
fun ControlsCard(ttsEnabled: Boolean, serviceEnabled: Boolean, onTtsChange: (Boolean) -> Unit, onServiceChange: (Boolean) -> Unit, onTestVoice: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = paylifeSurface()), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Controles rápidos", fontWeight = FontWeight.SemiBold, color = paylifeOnSurface())
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(paylifePrimaryContainer().copy(alpha = 0.35f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = paylifeOnSurface(), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Monitor activo", color = paylifeOnSurface(), fontWeight = FontWeight.Medium)
                    Text("Escuchar notificaciones de pago", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = serviceEnabled, onCheckedChange = onServiceChange, colors = SwitchDefaults.colors(checkedTrackColor = paylifeSecondary()))
            }
            HorizontalDivider(color = Color(0xFFF0EBF8))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(paylifeTertiaryContainer().copy(alpha = 0.45f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = paylifeOnSurface(), modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Voz (TTS)", color = paylifeOnSurface(), fontWeight = FontWeight.Medium)
                    Text("Anunciar el cobro en voz alta", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = ttsEnabled, onCheckedChange = onTtsChange, colors = SwitchDefaults.colors(checkedTrackColor = paylifeSecondary()))
            }
            Spacer(Modifier.height(2.dp))
            Button(onClick = onTestVoice, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = paylifePrimaryContainer(), contentColor = paylifeOnSurface())) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null); Spacer(Modifier.width(8.dp)); Text("Probar voz", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun TransactionRow(tx: PaymentTransaction, onClick: () -> Unit = {}) {
    Card(colors = CardDefaults.cardColors(containerColor = paylifeSurface()), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(paylifeSecondaryContainer().copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                Text(text = tx.sourceLabel.take(1).uppercase(), fontWeight = FontWeight.Bold, color = paylifeOnSurface())
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = tx.sender.ifBlank { "Remitente desconocido" }, fontWeight = FontWeight.SemiBold, color = paylifeOnSurface())
                Text(text = "${tx.sourceLabel} • ${formatTime(tx.timestamp)}", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Text(text = "+ ${formatAmount(tx.amount)} ${tx.currency}", color = paylifeSecondary(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun EmptyStateCard() {
    Card(colors = CardDefaults.cardColors(containerColor = paylifeSurface()), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(paylifeTertiaryContainer().copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = paylifeOnSurface())
            }
            Spacer(Modifier.height(12.dp))
            Text("Aún no hay cobros", fontWeight = FontWeight.SemiBold, color = paylifeOnSurface())
            Spacer(Modifier.height(4.dp))
            Text("Cuando llegue un pago por una billetera activada, aparecerá aquí y se anunciará por voz.", color = paylifeOnSurfaceVariant(), style = MaterialTheme.typography.bodySmall)
        }
    }
}

// ---- Helpers ----

private fun startMonitorSafely(context: Context) {
    try {
        if (AppPrefs.isServiceEnabled(context)) {
            MonitorForegroundService.start(context)
        }
    } catch (e: Exception) {
        Log.e("Paylife", "No se pudo iniciar monitor: ${e.message}", e)
    }
}

private fun isNotificationListenerEnabled(context: Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
    val me = ComponentName(context, PaymentNotificationListener::class.java).flattenToString()
    return enabled.split(":").any { it.equals(me, ignoreCase = true) || it.contains(context.packageName) }
}

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return pm.isIgnoringBatteryOptimizations(context.packageName)
}

private fun requestIgnoreBatteryOptimizations(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }
}

private fun isPostNotificationGranted(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
    } else true
}

private fun rebindNotificationListener(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val cn = ComponentName(context, PaymentNotificationListener::class.java)
            NotificationListenerService.requestRebind(cn)
            Log.i("Paylife", "requestRebind solicitado")
        } else {
            // Pre-N: toggle component to force rebind
            val pm = context.packageManager
            val cn = ComponentName(context, PaymentNotificationListener::class.java)
            pm.setComponentEnabledSetting(cn, android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED, android.content.pm.PackageManager.DONT_KILL_APP)
            pm.setComponentEnabledSetting(cn, android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_ENABLED, android.content.pm.PackageManager.DONT_KILL_APP)
        }
    } catch (e: Exception) {
        Log.w("Paylife", "No se pudo rebind: ${e.message}")
    }
}

private fun formatAmount(amount: Double): String {
    return if (amount == amount.toLong().toDouble()) String.format(Locale("es", "BO"), "%,.0f", amount)
    else String.format(Locale("es", "BO"), "%,.2f", amount)
}

private fun formatTime(ts: Long): String {
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("es", "BO"))
    return sdf.format(Date(ts))
}

private fun speakTest(context: Context) {
    val sample = ParsedPayment(sender = "Kevin Oscar Mamani Laura", amount = 50.0, currency = "BOB")
    val msg = PaymentParser.speakMessage(sample, AppPrefs.voiceMode(context))
    speakMessageNow(context, msg)
}

private fun buildDiagnosticReport(context: Context): String {
    val appVersion = try {
        val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val vName = pInfo.versionName ?: "?"
        val vCode = androidx.core.content.pm.PackageInfoCompat.getLongVersionCode(pInfo)
        "$vName ($vCode)"
    } catch (_: Exception) { "?" }

    val notifAccess = isNotificationListenerEnabled(context)
    val listenerConnected = AppPrefs.isListenerConnected(context)
    val listenerAt = AppPrefs.listenerConnectedAt(context)
    val batteryIgnored = isIgnoringBatteryOptimizations(context)
    val postNotif = isPostNotificationGranted(context)
    val tts = AppPrefs.isTtsEnabled(context)
    val serviceEnabled = AppPrefs.isServiceEnabled(context)

    val enabledWallets = SupportedWallets.ALL.filter { AppPrefs.isWalletEnabled(context, it.prefKey, it.legacyPrefKeys) }
        .joinToString { "${it.displayName} [${it.code}]" }

    val recent = AppPrefs.recentDiagnosticEntries(context)
    val recentBlock = if (recent.isEmpty()) {
        "- (sin eventos registrados)"
    } else {
        recent.take(5).mapIndexed { idx, e ->
            val ago = if (e.at > 0) {
                val mins = ((System.currentTimeMillis() - e.at) / 60000).toInt()
                if (mins < 1) "hace <1 min" else "hace ${mins} min"
            } else "?"
            val masked = AppPrefs.redactSensitive("${e.result} | ${e.text}").replace("\n", " ").take(220)
            "${idx + 1}. ${e.pkg} | $ago | $masked"
        }.joinToString("\n")
    }

    val last = AppPrefs.lastDiagnostic(context).replace("\n", " | ")

    return buildString {
        appendLine("Paylife - Reporte técnico")
        appendLine("App: ${context.packageName} v$appVersion")
        appendLine("Dispositivo: ${Build.MANUFACTURER} ${Build.BRAND} ${Build.MODEL} (${Build.DEVICE})")
        appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
        appendLine("Acceso notificaciones: $notifAccess")
        appendLine("Lector conectado: $listenerConnected (último: ${if (listenerAt > 0) formatTime(listenerAt) else "n/a"})")
        appendLine("Batería sin restricciones: $batteryIgnored")
        appendLine("Permiso notificación (POST_NOTIFICATIONS): $postNotif")
        appendLine("Monitor habilitado: $serviceEnabled")
        appendLine("TTS habilitado: $tts")
        appendLine("Billeteras habilitadas: ${if (enabledWallets.isBlank()) "(ninguna)" else enabledWallets}")
        appendLine("Último diagnóstico: $last")
        appendLine("Últimos eventos (máx 5, montos enmascarados):")
        appendLine(recentBlock)
    }.trim()
}

private fun copyDiagnosticReport(context: Context) {
    try {
        val report = buildDiagnosticReport(context)
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Paylife diagnóstico", report))
        Toast.makeText(context, "Reporte copiado", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "No se pudo copiar el reporte", Toast.LENGTH_SHORT).show()
        Log.w("Paylife", "copy report failed: ${e.message}")
    }
}

private fun shareDiagnosticReport(context: Context) {
    try {
        val report = buildDiagnosticReport(context)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Paylife - Reporte técnico")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        context.startActivity(Intent.createChooser(send, "Compartir reporte técnico").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        Toast.makeText(context, "No se pudo compartir el reporte", Toast.LENGTH_SHORT).show()
        Log.w("Paylife", "share report failed: ${e.message}")
    }
}

private fun speakMessageNow(context: Context, message: String) {
    var tts: TextToSpeech? = null
    tts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("es", "BO"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale("es", "ES"))
            }
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "paylife_test_${System.currentTimeMillis()}")
        } else {
            Log.w("Paylife", "TTS init failed: $status")
        }
    }
    // Note: no shutdown here to avoid cutting speech; TTS instance will be GC'd. For production use a singleton.
}

private object MiuiHelper {
    fun isXiaomiDevice(): Boolean {
        val maker = Build.MANUFACTURER.lowercase(Locale.getDefault())
        val brand = Build.BRAND.lowercase(Locale.getDefault())
        return listOf("xiaomi", "redmi", "poco").any { maker.contains(it) || brand.contains(it) }
    }

    fun openAutoStart(context: Context) {
        val intents = listOf(
            Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")),
            Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")),
            Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.powercenter.PowerSettings"))
        )
        for (intent in intents) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                Toast.makeText(context, "Activa Inicio automático para Paylife", Toast.LENGTH_LONG).show()
                return
            } catch (_: Exception) {
            }
        }
        openAppDetails(context)
        Toast.makeText(context, "No se encontró el menú MIUI. Activa Inicio automático y batería sin restricciones.", Toast.LENGTH_LONG).show()
    }

    fun openAppDetails(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }
}
