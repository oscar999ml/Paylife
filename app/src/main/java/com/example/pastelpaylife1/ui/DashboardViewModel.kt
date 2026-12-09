package com.example.pastelpaylife1.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pastelpaylife1.data.AppDatabase
import com.example.pastelpaylife1.data.AppPrefs
import com.example.pastelpaylife1.data.PaymentTransaction
import com.example.pastelpaylife1.service.SupportedWallets
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class HistoryPeriod(val label: String) {
    TODAY("Hoy"),
    THIS_MONTH("Este mes"),
    LAST_MONTH("Mes anterior"),
    THIS_YEAR("Este año"),
    LAST_YEAR("Año anterior"),
    ALL("Todo")
}

data class HistoryUiState(
    val period: HistoryPeriod = HistoryPeriod.ALL,
    val from: Long = 0L,
    val to: Long = Long.MAX_VALUE,
    val transactions: List<PaymentTransaction> = emptyList(),
    val total: Double = 0.0,
    val count: Int = 0
)

data class WalletToggleUi(
    val code: String,
    val name: String,
    val prefKey: String,
    val enabled: Boolean,
    val packageName: String = "",
    val currency: String = "BOB"
)

data class DashboardUiState(
    val transactions: List<PaymentTransaction> = emptyList(),
    val todayTotal: Double = 0.0,
    val todayCount: Int = 0,
    val ttsEnabled: Boolean = true,
    val serviceEnabled: Boolean = true,
    val wallets: List<WalletToggleUi> = emptyList()
)

class DashboardViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).paymentDao()
    private val prefs = AppPrefs.prefs(app)

    private val toggles = MutableStateFlow(loadToggles())
    private val ttsEnabled = MutableStateFlow(AppPrefs.isTtsEnabled(app))
    private val serviceEnabled = MutableStateFlow(AppPrefs.isServiceEnabled(app))

    private val startOfDay: Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val uiState: StateFlow<DashboardUiState> = combine(
        dao.observeRecent(100),
        dao.observeTotalSince(startOfDay),
        dao.observeCountSince(startOfDay),
        ttsEnabled,
        serviceEnabled,
        toggles
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val txs = values[0] as List<PaymentTransaction>
        val total = values[1] as Double
        val count = values[2] as Int
        val tts = values[3] as Boolean
        val svc = values[4] as Boolean
        val walletToggles = values[5] as List<WalletToggleUi>
        DashboardUiState(
            transactions = txs,
            todayTotal = total,
            todayCount = count,
            ttsEnabled = tts,
            serviceEnabled = svc,
            wallets = walletToggles
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState(wallets = loadToggles()))

    private val historyPeriod = MutableStateFlow(HistoryPeriod.ALL)

    @OptIn(ExperimentalCoroutinesApi::class)
    val historyState: StateFlow<HistoryUiState> = historyPeriod
        .flatMapLatest { period ->
            val (from, to) = periodRange(period)
            dao.observeRange(from, to).map { txs ->
                HistoryUiState(
                    period = period,
                    from = from,
                    to = to,
                    transactions = txs,
                    total = txs.sumOf { it.amount },
                    count = txs.size
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setHistoryPeriod(period: HistoryPeriod) {
        historyPeriod.value = period
    }

    suspend fun transactionsForExport(from: Long, to: Long): List<PaymentTransaction> =
        dao.getRangeOnce(from, to)

    private fun periodRange(period: HistoryPeriod): Pair<Long, Long> {
        val now = System.currentTimeMillis()

        fun startOfDay(c: Calendar): Long {
            c.set(Calendar.HOUR_OF_DAY, 0)
            c.set(Calendar.MINUTE, 0)
            c.set(Calendar.SECOND, 0)
            c.set(Calendar.MILLISECOND, 0)
            return c.timeInMillis
        }

        fun startOfMonth(c: Calendar): Long {
            c.set(Calendar.DAY_OF_MONTH, 1)
            return startOfDay(c)
        }

        fun startOfYear(c: Calendar): Long {
            c.set(Calendar.MONTH, Calendar.JANUARY)
            c.set(Calendar.DAY_OF_MONTH, 1)
            return startOfDay(c)
        }

        return when (period) {
            HistoryPeriod.TODAY -> startOfDay(Calendar.getInstance()) to now
            HistoryPeriod.THIS_MONTH -> startOfMonth(Calendar.getInstance()) to now
            HistoryPeriod.LAST_MONTH -> {
                val c = Calendar.getInstance()
                val to = startOfMonth(c)
                c.add(Calendar.MONTH, -1)
                startOfMonth(c) to to
            }
            HistoryPeriod.THIS_YEAR -> startOfYear(Calendar.getInstance()) to now
            HistoryPeriod.LAST_YEAR -> {
                val c = Calendar.getInstance()
                val to = startOfYear(c)
                c.add(Calendar.YEAR, -1)
                startOfYear(c) to to
            }
            HistoryPeriod.ALL -> 0L to Long.MAX_VALUE
        }
    }

    fun setTtsEnabled(enabled: Boolean) {
        AppPrefs.setTtsEnabled(getApplication(), enabled)
        ttsEnabled.value = enabled
    }

    fun setServiceEnabled(enabled: Boolean) {
        AppPrefs.setServiceEnabled(getApplication(), enabled)
        serviceEnabled.value = enabled
    }

    fun setWalletEnabled(prefKey: String, enabled: Boolean) {
        AppPrefs.setWalletEnabled(getApplication(), prefKey, enabled)
        toggles.value = loadToggles()
    }

    fun clearHistory() {
        viewModelScope.launch { dao.clearAll() }
    }

    private fun loadToggles(): List<WalletToggleUi> {
        val ctx = getApplication<Application>()
        return SupportedWallets.ALL.map {
            WalletToggleUi(
                code = it.code,
                name = it.displayName,
                prefKey = it.prefKey,
                enabled = AppPrefs.isWalletEnabled(ctx, it.prefKey, it.legacyPrefKeys),
                packageName = it.packageName,
                currency = it.defaultCurrency
            )
        }
    }
}
