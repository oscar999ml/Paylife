package com.example.pastelpaylife1.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

object AppPrefs {
    private const val FILE = "pastelpay_prefs"
    const val KEY_TTS_ENABLED = "tts_enabled"
    const val KEY_SERVICE_ENABLED = "service_enabled"
    const val KEY_SAY_SENDER_NAME = "say_sender_name"
    const val KEY_VOICE_MODE = "voice_mode"

    // Debug/diagnostic
    const val KEY_LAST_SEEN_PACKAGE = "last_seen_package"
    const val KEY_LAST_SEEN_TEXT = "last_seen_text"
    const val KEY_LAST_SEEN_RESULT = "last_seen_result"
    const val KEY_LAST_SEEN_AT = "last_seen_at"
    const val KEY_LISTENER_CONNECTED = "listener_connected"
    const val KEY_LISTENER_CONNECTED_AT = "listener_connected_at"
    private const val KEY_DIAG_LOG = "diag_log_v1"
    private const val DIAG_LOG_MAX = 5

    // Wallet toggles (default true)
    const val KEY_WALLET_YAPE_BO = "wallet_YAPE_BO"
    const val KEY_WALLET_ALTOKE_SOL = "wallet_ALTOKE_SOL"
    const val KEY_WALLET_ALTOKE_LEGACY = "wallet_ALTOKE"
    const val KEY_WALLET_BCP = "wallet_BCP"
    const val KEY_WALLET_BNB = "wallet_BNB"
    const val KEY_WALLET_UNION_UNIMOVIL = "wallet_UNION_UNIMOVIL"
    const val KEY_WALLET_UNION_ZAS_LEGACY = "wallet_UNION_ZAS"
    const val KEY_WALLET_YASTA = "wallet_YASTA"
    const val KEY_WALLET_ZAS_ECO = "wallet_ZAS_ECO"
    const val KEY_WALLET_TIGO_MONEY = "wallet_TIGO_MONEY"
    const val KEY_WALLET_MERCADOPAGO = "wallet_MERCADOPAGO"
    const val KEY_WALLET_YAPE_PE = "wallet_YAPE_PE"
    const val KEY_WALLET_TAKENOS = "wallet_TAKENOS"
    const val KEY_WALLET_MERU = "wallet_MERU"

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun isTtsEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_TTS_ENABLED, true)
    fun setTtsEnabled(context: Context, enabled: Boolean) { prefs(context).edit().putBoolean(KEY_TTS_ENABLED, enabled).apply() }

    fun isServiceEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_SERVICE_ENABLED, true)
    fun setServiceEnabled(context: Context, enabled: Boolean) { prefs(context).edit().putBoolean(KEY_SERVICE_ENABLED, enabled).apply() }

    fun voiceMode(context: Context): VoiceMode {
        val p = prefs(context)
        val raw = p.getString(KEY_VOICE_MODE, null)
        if (raw != null) {
            return runCatching { VoiceMode.valueOf(raw) }.getOrDefault(VoiceMode.FULL)
        }
        // Compatibilidad con el interruptor antiguo "decir nombre del remitente".
        return if (p.getBoolean(KEY_SAY_SENDER_NAME, true)) VoiceMode.FULL else VoiceMode.AMOUNT_ONLY
    }

    fun setVoiceMode(context: Context, mode: VoiceMode) {
        prefs(context).edit()
            .putString(KEY_VOICE_MODE, mode.name)
            .putBoolean(KEY_SAY_SENDER_NAME, mode == VoiceMode.FULL || mode == VoiceMode.NAME_ONLY)
            .apply()
    }

    fun saySenderName(context: Context): Boolean {
        val mode = voiceMode(context)
        return mode == VoiceMode.FULL || mode == VoiceMode.NAME_ONLY
    }

    fun setSaySenderName(context: Context, enabled: Boolean) {
        // Interruptor legado: equivalía a "nombre + monto" o "solo monto".
        setVoiceMode(context, if (enabled) VoiceMode.FULL else VoiceMode.AMOUNT_ONLY)
    }

    fun isWalletEnabled(context: Context, key: String, legacyKeys: List<String> = emptyList()): Boolean {
        val p = prefs(context)
        if (p.contains(key)) return p.getBoolean(key, true)
        for (legacy in legacyKeys) {
            if (p.contains(legacy)) return p.getBoolean(legacy, true)
        }
        return true
    }

    fun setWalletEnabled(context: Context, key: String, enabled: Boolean) {
        prefs(context).edit().putBoolean(key, enabled).apply()
    }

    fun setListenerConnected(context: Context, connected: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_LISTENER_CONNECTED, connected)
            .putLong(KEY_LISTENER_CONNECTED_AT, System.currentTimeMillis())
            .apply()
    }
    fun isListenerConnected(context: Context): Boolean = prefs(context).getBoolean(KEY_LISTENER_CONNECTED, false)
    fun listenerConnectedAt(context: Context): Long = prefs(context).getLong(KEY_LISTENER_CONNECTED_AT, 0L)

    fun recordDiagnostic(context: Context, pkg: String, text: String, result: String) {
        val now = System.currentTimeMillis()
        val p = prefs(context)
        val safeText = text.take(500)
        p.edit()
            .putString(KEY_LAST_SEEN_PACKAGE, pkg)
            .putString(KEY_LAST_SEEN_TEXT, safeText)
            .putString(KEY_LAST_SEEN_RESULT, result)
            .putLong(KEY_LAST_SEEN_AT, now)
            .apply()
        appendDiagnosticLog(p, now, pkg, result, safeText)
    }

    fun lastDiagnostic(context: Context): String {
        val p = prefs(context)
        val pkg = p.getString(KEY_LAST_SEEN_PACKAGE, null) ?: return "Sin notificaciones de billeteras detectadas aún."
        val result = p.getString(KEY_LAST_SEEN_RESULT, "") ?: ""
        val at = p.getLong(KEY_LAST_SEEN_AT, 0L)
        val text = p.getString(KEY_LAST_SEEN_TEXT, "") ?: ""
        val ago = if (at > 0) {
            val mins = ((System.currentTimeMillis() - at) / 60000).toInt()
            if (mins < 1) "hace <1 min" else "hace ${mins} min"
        } else ""
        return "[$result] $pkg $ago\n$text"
    }

    fun recentDiagnosticEntries(context: Context): List<DiagEntry> {
        val raw = prefs(context).getString(KEY_DIAG_LOG, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        DiagEntry(
                            at = o.optLong("at", 0L),
                            pkg = o.optString("pkg", ""),
                            result = o.optString("result", ""),
                            text = o.optString("text", "")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun appendDiagnosticLog(p: SharedPreferences, at: Long, pkg: String, result: String, text: String) {
        try {
            val existing = p.getString(KEY_DIAG_LOG, null)
            val arr = if (existing.isNullOrBlank()) JSONArray() else JSONArray(existing)
            val next = JSONArray()
            next.put(JSONObject().apply {
                put("at", at)
                put("pkg", pkg)
                put("result", result)
                put("text", redactSensitive(text).take(300))
            })
            val limit = (DIAG_LOG_MAX - 1).coerceAtLeast(0)
            for (i in 0 until minOf(arr.length(), limit)) {
                next.put(arr.optJSONObject(i) ?: continue)
            }
            p.edit().putString(KEY_DIAG_LOG, next.toString()).apply()
        } catch (_: Exception) {
            // ignore diagnostic log failures
        }
    }

    fun redactSensitive(text: String): String {
        // Mask amount-like numbers to avoid sharing full payment amounts in reports.
        return text
            .replace(Regex("""\b\d{1,3}(?:[.,]\d{3})+(?:[.,]\d{2})\b"""), "###")
            .replace(Regex("""\b\d+(?:[.,]\d{1,2})\b"""), "###")
            .replace(Regex("""\b\d{4,}\b"""), "###")
    }

    data class DiagEntry(
        val at: Long,
        val pkg: String,
        val result: String,
        val text: String
    )
}
