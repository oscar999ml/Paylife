package com.example.pastelpaylife1.service

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.pastelpaylife1.data.AppDatabase
import com.example.pastelpaylife1.data.AppPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class PaymentNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tts: TtsSpeaker? = null
    private lateinit var db: AppDatabase

    override fun onCreate() {
        super.onCreate()
        db = AppDatabase.get(this)
        tts = TtsSpeaker(this)
        MonitorForegroundService.start(this, "Escuchando notificaciones de pago…")
        Log.i(TAG, "PaymentNotificationListener created")
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        AppPrefs.setListenerConnected(this, true)
        MonitorForegroundService.start(this, "Conectado. Escuchando cobros en tiempo real…")
        Log.i(TAG, "Listener connected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn ?: return
        if (!AppPrefs.isServiceEnabled(this)) return

        val packageName = notification.packageName ?: return
        // Ignore our own notifications
        if (packageName == this.packageName) return

        val extras = notification.notification?.extras ?: return
        val title = extras.getCharSequence("android.title")?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence("android.text")?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence("android.bigText")?.toString()?.trim().orEmpty()
        val subText = extras.getCharSequence("android.subText")?.toString()?.trim().orEmpty()
        val summaryText = extras.getCharSequence("android.summaryText")?.toString()?.trim().orEmpty()
        val titleBig = extras.getCharSequence("android.title.big")?.toString()?.trim().orEmpty()

        // Collect text lines (messaging-style notifications)
        val textLines = try {
            val lines = extras.getCharSequenceArray("android.textLines")
            lines?.joinToString(" ") { it.toString() } ?: ""
        } catch (_: Exception) { "" }

        val ticker = try { notification.notification?.tickerText?.toString()?.trim().orEmpty() } catch (_: Exception) { "" }

        // MessagingStyle extras (some banking apps use this)
        val messagesText = try {
            val arr = extras.getParcelableArray("android.messages")
            arr?.mapNotNull { item ->
                val b = item as? android.os.Bundle
                b?.getCharSequence("text")?.toString()
                    ?: b?.getString("text")
            }?.joinToString(" ") ?: ""
        } catch (_: Exception) { "" }

        val combinedText = listOf(bigText, text, textLines, messagesText, summaryText, subText, titleBig, ticker, title)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(" ")
            .trim()

        Log.d(TAG, "Notif from $packageName | title='$title' | text='$combinedText'")

        val wallet = SupportedWallets.byPackage(packageName)
        if (wallet == null) {
            // Not a known wallet. If it looks like a payment, record diagnostic so we can add the package.
            val blob = "$title $combinedText".lowercase()
            val hasMoney = listOf("bs", "bob", "usd", "$", "s/").any { blob.contains(it) }
            val hasAction = listOf("recib", "envi", "pago", "deposit", "depósit", "acredit", "ingres", "abono", "transfer", "cobr").any { blob.contains(it) }
            if (hasMoney && hasAction) {
                AppPrefs.recordDiagnostic(this, packageName, "$title | $combinedText", "paquete no soportado (avísame este nombre)")
                Log.i(TAG, "Payment-like notification from UNSUPPORTED package: $packageName")
            } else {
                Log.d(TAG, "Ignoring package (not a supported wallet): $packageName")
            }
            return
        }

        AppPrefs.recordDiagnostic(this, packageName, "$title | $combinedText", "recibida")
        AppPrefs.setListenerConnected(this, true)

        if (!AppPrefs.isWalletEnabled(this, wallet.prefKey)) {
            AppPrefs.recordDiagnostic(this, packageName, "$title | $combinedText", "billetera desactivada")
            return
        }

        // Skip group summaries / low-signal notifications
        if ((notification.notification?.flags ?: 0) and android.app.Notification.FLAG_GROUP_SUMMARY != 0) {
            AppPrefs.recordDiagnostic(this, packageName, "$title | $combinedText", "ignorada (resumen grupo)")
            return
        }

        if (combinedText.isBlank() && title.isBlank()) return

        // Try to parse. Be permissive: if it has money+action, attempt parse even if looksLikePayment misses.
        val looksLike = PaymentParser.looksLikePayment(title, combinedText)
        val blob = "$title $combinedText".lowercase()
        val hasMoneyWord = listOf("bs", "bob", "usd", "$", "s/").any { blob.contains(it) }
        val hasActionWord = listOf("recib", "envi", "pago", "deposit", "depósit", "acredit", "ingres", "abono", "transfer", "cobr").any { blob.contains(it) }
        if (!looksLike && !(hasMoneyWord && hasActionWord)) {
            AppPrefs.recordDiagnostic(this, packageName, "$title | $combinedText", "no parece pago")
            return
        }

        val parsed = PaymentParser.parse(title, combinedText, wallet.defaultCurrency)
        if (parsed == null) {
            Log.w(TAG, "Could not parse payment from $packageName: title='$title' text='$combinedText'")
            AppPrefs.recordDiagnostic(this, packageName, "$title | $combinedText", "no se pudo parsear")
            return
        }
        val hash = PaymentParser.buildHash(packageName, title, combinedText, notification.postTime)
        val tx = PaymentParser.toTransaction(parsed, wallet, title, combinedText, hash)

        scope.launch {
            try {
                val rowId = db.paymentDao().insert(tx)
                if (rowId == -1L) {
                    Log.d(TAG, "Duplicate payment ignored: $hash")
                    AppPrefs.recordDiagnostic(this@PaymentNotificationListener, packageName, "$title | $combinedText", "duplicada")
                    return@launch
                }
                Log.i(TAG, "Payment saved: ${parsed.amount} ${parsed.currency} from ${parsed.sender} (${wallet.code})")
                AppPrefs.recordDiagnostic(this@PaymentNotificationListener, packageName, "$title | $combinedText", "GUARDADO ${parsed.amount} ${parsed.currency}")

                val amountText = if (parsed.amount == parsed.amount.toLong().toDouble()) {
                    parsed.amount.toLong().toString()
                } else {
                    String.format(java.util.Locale.US, "%.2f", parsed.amount)
                }
                MonitorForegroundService.updateStatus(
                    this@PaymentNotificationListener,
                    "Último cobro: $amountText ${parsed.currency} de ${parsed.sender} (${wallet.displayName})"
                )

                if (AppPrefs.isTtsEnabled(this@PaymentNotificationListener)) {
                    val message = PaymentParser.speakMessage(
                        parsed,
                        AppPrefs.voiceMode(this@PaymentNotificationListener),
                        title,
                        combinedText
                    )
                    tts?.speak(message)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error saving/speaking payment", e)
            }
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        // Ask system to rebind
        try {
            requestRebind(android.content.ComponentName(this, PaymentNotificationListener::class.java))
        } catch (e: Exception) {
            Log.w(TAG, "requestRebind failed: ${e.message}")
        }
        Log.w(TAG, "Listener disconnected, requested rebind")
    }

    override fun onDestroy() {
        AppPrefs.setListenerConnected(this, false)
        scope.cancel()
        tts?.shutdown()
        tts = null
        Log.i(TAG, "PaymentNotificationListener destroyed")
        super.onDestroy()
    }

    companion object {
        private const val TAG = "PaymentNotifListener"
    }
}


