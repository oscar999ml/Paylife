package com.example.pastelpaylife1.service

import com.example.pastelpaylife1.data.PaymentTransaction
import com.example.pastelpaylife1.data.VoiceMode
import java.security.MessageDigest
import java.util.Locale

data class ParsedPayment(
    val sender: String,
    val amount: Double,
    val currency: String
)

object PaymentParser {

    // Matches: Bs 25.50 | Bs. 25,50 | BOB 25 | $ 10.00 | USD 10 | S/ 10
    private val amountRegex = Regex(
        """(?i)(?:bs\.?|bob|usd|us\$|\$|s/)\s*([0-9]{1,3}(?:[.,][0-9]{3})*(?:[.,][0-9]{1,2})?|[0-9]+(?:[.,][0-9]{1,2})?)"""
    )
    private val amountWithCurrency = Regex(
        """(?i)(?:Bs\.?|BOB|S/|PEN|USD|\$)\s*([0-9]{1,3}(?:[.,][0-9]{3})*(?:[.,][0-9]{1,2})?|[0-9]+(?:[.,][0-9]{1,2})?)|([0-9]{1,3}(?:[.,][0-9]{3})*(?:[.,][0-9]{1,2})?|[0-9]+(?:[.,][0-9]{1,2})?)\s*(?:Bs\.?|BOB|S/|PEN|USD)"""
    )

    // Nombre: acepta letras Unicode (acentos, ñ), espacios, puntos, apóstrofes y guiones.
    // No limitamos a 6 palabras: los nombres completos pueden ser largos.
    private val nameStart = """[\p{L}]"""
    private val nameBody = """[\p{L}\p{M}\s'.-]{2,120}?"""

    // Common sender patterns (Spanish notifications). Ordered by specificity.
    private val senderPatterns = listOf(
        // "Juan Perez te envió Bs 50" / "te transfirió"
        Regex("""(?i)^\s*($nameStart$nameBody)\s+(?:te\s+)?(?:envi[oó]|transfiri[oó]|deposit[oó]|pag[oó]|acredit[oó])\b"""),
        // "Recibiste ... de Juan Perez"
        Regex("""(?i)(?:recibiste|recibido|recib[ií]|has\s+recibido)\b[\s\S]{0,80}?\b(?:de|desde)\s*:?\s*($nameStart$nameBody)(?=\s*(?:\.|,|$|\bpor\b|\bcon\b|\bmediante\b|\bal\b|\ba\s+tu\b|\ben\s+tu\b|\bpara\b|\bel\b|\bref\b))"""),
        // Generic "de <name>" near amount/payment context (fallback)
        Regex("""(?i)\b(?:de|desde)\s*:?\s*($nameStart$nameBody)(?=\s*(?:\.|,|$|\bpor\b|\bcon\b|\bmediante\b|\bal\b|\ba\s+tu\b|\ben\s+tu\b|\bpara\b|\bel\b|\bref\b|\bnota\b))"""),
        // "Remitente: Juan Perez" / "Origen: ..."
        Regex("""(?i)\b(?:remitente|origen|enviado\s+por|pagado\s+por)\s*:\s*($nameStart$nameBody)(?=\s*(?:\.|,|$|\bpor\b|\bcon\b))"""),
    )

    private val paymentKeywords = listOf(
        "recibiste", "recibido", "te envió", "te envio", "pago", "transferencia",
        "depósito", "deposito", "acreditado", "ingresó", "ingreso", "cobraste",
        "te pagó", "te pago", "abono", "qr", "enviado", "transfirió", "transfirio"
    )

    private val incomingWords = Regex(
        """(?i)\b(recib|transfer|pago|abono|acredit|env[ií]o|enviaste|deposit|dep[oó]sit|transacci[oó]n|ingres|cobr)\w*"""
    )
    private val genericSender = Regex(
        """(?i)^(?:altoke|banco\s*sol|bancosol|banco\s*bnb|bnb|bcp|yape|yasta|zas|banco\s*uni[oó]n|notificaci[oó]n|aviso|pago|transferencia|transacci[oó]n|comprobante|operaci[oó]n|recibiste|mercado\s*pago|qr|dinero|un\s+pago|una\s+transferencia)(?:\s+.*)?$"""
    )
    private val actionWords = Regex(
        """(?i)\b(?:recibiste|recibido|envi[oó]|pago|transferencia|dep[oó]sito|acreditado|ingres[oó]|cobr[oó])\b"""
    )

    fun looksLikePayment(title: String, text: String): Boolean {
        val blob = "$title $text".lowercase(Locale.getDefault())
        return paymentKeywords.any { blob.contains(it) } && amountRegex.containsMatchIn(blob)
    }

    fun parse(title: String, text: String, defaultCurrency: String): ParsedPayment? {
        val combined = "$title $text".trim()
        val amountMatch = amountRegex.find(combined) ?: amountWithCurrency.find(combined) ?: return null
        val rawAmount = amountMatch.groupValues.getOrNull(1)?.takeIf { it.isNotBlank() }
            ?: amountMatch.groupValues.getOrNull(2)?.takeIf { it.isNotBlank() }
            ?: return null
        val amount = normalizeAmount(rawAmount) ?: return null
        if (amount <= 0.0) return null

        val currencyToken = amountMatch.value.lowercase(Locale.getDefault())
        val currency = when {
            currencyToken.contains("usd") || currencyToken.contains("us$") || currencyToken.contains("$") -> "USD"
            currencyToken.contains("s/") || currencyToken.contains("pen") -> "PEN"
            currencyToken.contains("bs") || currencyToken.contains("bob") -> "BOB"
            else -> defaultCurrency
        }

        val sender = extractSender(title, text, combined)
        return ParsedPayment(sender = sender, amount = amount, currency = currency)
    }

    private fun extractSender(title: String, text: String, combined: String): String {
        val hasIncomingPayment = incomingWords.containsMatchIn(combined) && amountRegex.containsMatchIn(combined)
        val sources = listOf(text, combined, title)

        // 1) Patrones específicos: "te envió", "recibiste de", "Remitente:".
        val strong = mutableListOf<String>()
        val strongPatterns = listOf(senderPatterns[0], senderPatterns[1], senderPatterns[3])
        for (src in sources) {
            for (pattern in strongPatterns) {
                pattern.findAll(src).forEach { m ->
                    cleanSender(m.groupValues.getOrNull(1) ?: return@forEach)?.let { strong.add(it) }
                }
            }
        }

        // 2) En Altoke/BNB el título suele ser el nombre del remitente.
        if (hasIncomingPayment && !genericSender.matches(title.trim()) && !looksLikeBankAppTitle(title)) {
            cleanSender(title)?.let { strong.add(it) }
        }

        // Elegimos el nombre más completo (más palabras y luego más largo),
        // para preferir "Nombre Completo Apellido" antes que "Nombre Co".
        pickBestName(strong)?.let { return it }

        // 3) Fallbacks más laxos.
        val weak = mutableListOf<String>()
        val genericPattern = senderPatterns[2]
        for (src in sources) {
            genericPattern.findAll(src).forEach { m ->
                cleanSender(m.groupValues.getOrNull(1) ?: return@forEach)?.let { weak.add(it) }
            }
        }

        if (hasIncomingPayment) {
            val segments = text.split("\n", " - ", " | ", "•").map { it.trim() }
            for (seg in segments) {
                val c = cleanSender(seg) ?: continue
                if (!genericSender.matches(seg) && !incomingWords.containsMatchIn(seg) && !amountRegex.containsMatchIn(seg)) {
                    weak.add(c)
                }
            }

            val beforeAmount = amountRegex.find(combined)?.range?.first?.let { combined.substring(0, it) } ?: combined
            Regex("""(?i)(?:de\s+)($nameStart$nameBody)""").findAll(beforeAmount).forEach { m ->
                cleanSender(m.groupValues.getOrNull(1) ?: return@forEach)?.let { weak.add(it) }
            }
        }

        return pickBestName(weak) ?: "Alguien"
    }

    private fun pickBestName(candidates: List<String>): String? =
        candidates
            .distinct()
            .maxWithOrNull(
                compareBy<String> { name ->
                    name.split(Regex("""\s+""")).count { it.length > 1 }
                }.thenBy { it.length }
            )

    private fun looksLikeBankAppTitle(title: String): Boolean {
        val lower = title.lowercase(Locale.getDefault()).trim()
        val bankWords = listOf(
            "yape", "altoke", "bnb", "bcp", "zas", "yasta", "banco", "unión", "union",
            "mercado pago", "takenos", "meru"
        )
        return bankWords.any { lower == it || lower.startsWith("$it ") || lower.startsWith("$it:") }
    }

    private fun cleanSender(raw: String): String? {
        var cleaned = raw.trim()
            .trim(',', '.', '-', ':', ';', '!', '?', '(', ')', '[', ']')
            .replace(Regex("""\s+"""), " ")
        if (cleaned.isBlank()) return null
        cleaned = cleaned.replace(Regex("""(?i)^(de|desde|remitente|origen)\s*:?\s+"""), "").trim()
        if (cleaned.length < 3) return null
        if (cleaned.length > 120) return null
        val lower = cleaned.lowercase(Locale.getDefault())
        val banned = listOf(
            "un pago", "una transferencia", "dinero", "tu cuenta", "tu billetera",
            "bolivianos", "dólares", "dolares", "soles", "alguien", "pago qr",
            "transferencia qr", "una cuenta", "cuenta", "banco"
        )
        if (banned.any { lower == it || lower.startsWith(it + " ") }) return null
        if (genericSender.matches(cleaned)) return null
        if (!cleaned.any { it.isLetter() }) return null
        if (amountRegex.containsMatchIn(cleaned)) return null
        val words = cleaned.split(" ").filter { it.isNotBlank() }
        if (words.isEmpty() || words.size > 12) return null
        if (actionWords.containsMatchIn(cleaned)) return null
        return words.joinToString(" ") { w ->
            if (w.length <= 3 && w == w.uppercase(Locale.getDefault())) w
            else w.lowercase(Locale("es", "BO")).replaceFirstChar { c ->
                if (c.isLowerCase()) c.titlecase(Locale("es", "BO")) else c.toString()
            }
        }.trim()
    }

    private fun normalizeAmount(raw: String): Double? {
        var s = raw.trim()
        val lastDot = s.lastIndexOf('.')
        val lastComma = s.lastIndexOf(',')
        s = when {
            lastDot >= 0 && lastComma >= 0 -> {
                if (lastDot > lastComma) s.replace(",", "") else s.replace(".", "").replace(",", ".")
            }
            lastComma >= 0 -> {
                val decimals = s.length - lastComma - 1
                if (decimals in 1..2) s.replace(",", ".") else s.replace(",", "")
            }
            else -> s
        }
        return s.toDoubleOrNull()
    }

    fun buildHash(pkg: String, title: String, text: String, postTime: Long): String {
        val bucket = postTime / 10_000L
        val input = "$pkg|$title|$text|$bucket"
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun toTransaction(
        parsed: ParsedPayment,
        wallet: WalletConfig,
        rawTitle: String,
        rawText: String,
        hash: String
    ): PaymentTransaction = PaymentTransaction(
        sourcePackage = wallet.packageName,
        sourceLabel = wallet.displayName,
        sender = parsed.sender,
        amount = parsed.amount,
        currency = parsed.currency,
        rawTitle = rawTitle,
        rawText = rawText,
        hash = hash
    )

    /**
     * Construye el mensaje de voz según lo que el usuario eligió en Ajustes > Voz.
     */
    fun speakMessage(
        parsed: ParsedPayment,
        mode: VoiceMode = VoiceMode.FULL,
        rawTitle: String = "",
        rawText: String = ""
    ): String {
        val amountText = formatAmountForSpeech(parsed.amount)
        val currencyText = when (parsed.currency) {
            "USD" -> if (parsed.amount == 1.0) "dólar" else "dólares"
            "PEN" -> if (parsed.amount == 1.0) "sol" else "soles"
            else -> if (parsed.amount == 1.0) "boliviano" else "bolivianos"
        }
        val sender = parsed.sender.trim()
        val knownSender = sender.isNotBlank() && !sender.equals("Alguien", ignoreCase = true)
        val amountPart = "$amountText $currencyText"
        return when (mode) {
            VoiceMode.MINIMAL -> "Pago recibido"
            VoiceMode.AMOUNT_ONLY -> "Pago recibido de $amountPart"
            VoiceMode.NAME_ONLY -> if (knownSender) "Pago recibido de $sender" else "Pago recibido"
            VoiceMode.FULL -> if (knownSender) {
                "Pago recibido de $amountPart de $sender"
            } else {
                "Pago recibido de $amountPart"
            }
            VoiceMode.ORIGINAL -> {
                val original = buildOriginalSpeech(rawTitle, rawText)
                if (original.isNotBlank()) original else "Pago recibido de $amountPart"
            }
        }
    }

    /** Prepara el texto crudo de la notificación para leerlo en voz alta sin URLs ni saltos raros. */
    private fun buildOriginalSpeech(rawTitle: String, rawText: String): String {
        val title = rawTitle.replace(Regex("\\s+"), " ").trim()
        val body = rawText.replace(Regex("\\s+"), " ").trim()
        val combined = when {
            title.isBlank() -> body
            body.isBlank() -> title
            body.contains(title, ignoreCase = true) -> body
            title.contains(body, ignoreCase = true) -> title
            else -> "$title. $body"
        }
        return combined
            .replace(Regex("https?://\\S+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(280)
    }

    private fun formatAmountForSpeech(amount: Double): String {
        val asLong = amount.toLong()
        return if (amount == asLong.toDouble()) {
            asLong.toString()
        } else {
            val cents = ((amount - asLong) * 100).toInt().coerceIn(0, 99)
            if (cents == 0) asLong.toString()
            else "$asLong con $cents centavos"
        }
    }
}
