package com.example.pastelpaylife1.data

/**
 * Qué debe anunciar la voz al detectar un cobro.
 */
enum class VoiceMode {
    /** Nombre del remitente + monto y moneda. */
    FULL,

    /** Solo monto y moneda (sin nombre). */
    AMOUNT_ONLY,

    /** Solo nombre del remitente (sin monto). */
    NAME_ONLY,

    /** Solo avisa que llegó un pago (sin nombre ni monto). */
    MINIMAL,

    /** Lee el texto original de la notificación, tal como llegó. */
    ORIGINAL
}
