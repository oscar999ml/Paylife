# 💜 PastelPay Live (Nombre Sugerido)
**Plataforma SaaS Multi-Billetera para Verificación de Pagos en Tiempo Real, Overlays de Streaming y Control de Caja en Comercios.**

![Version](https://shields.io)
![Platform](https://shields.io)
![Backend](https://shields.io)
![License](https://shields.io)

---

## 📋 1. Contexto y Problema
En Latinoamérica (especialmente en Bolivia, Perú y países vecinos), los pagos mediante billeteras móviles y transferencias por QR (**Yape, ZAS de Banco Unión, Yasta, Altoke, Plin, Takenos, Meru**) han reemplazado al efectivo. Sin embargo, existen dos problemas críticos:
1. **En Comercios Físicos:** Los negocios sufren estafas mediante comprobantes falsos ("Yape falso") y los cajeros dependen del teléfono personal del dueño para confirmar cobros.
2. **En Creadores de Contenido (Streamers):** Plataformas globales como StreamElements cobran altas comisiones mediante PayPal/tarjetas y no soportan billeteras locales. Además, plataformas como TikTok LIVE sancionan el mostrar códigos QR o números de teléfono directamente en pantalla.

**PastelPay Live** resuelve ambos escenarios mediante una aplicación móvil que intercepta notificaciones de pago aprobadas en tiempo real, las procesa de forma segura y las distribuye hacia **overlays personalizables en tonos pastel**, **cajas parlantes (TTS)**, **páginas públicas de QR (`https://tudominio.com`)** y una **API REST/Webhooks** para sistemas externos.

---

## 🎯 2. Alcances del Proyecto (MVP y Escalabilidad)

### Funcionalidades Core
* **Soporte Multi-Billetera Seleccionable:** El usuario activa/desactiva qué apps desea escuchar:
  * **Bolivia:** Yape Bolivia (`com.bcp.bo.yape`), ZAS / UNInet Plus (`bo.com.bancounion.uninetplus`), Yasta (`bo.com.bancounion.yasta`), Altoke (`com.bnb.altoke`).
  * **Perú / Latam:** Yape Perú (`com.bcp.innovacxion.yapeapp`), Plin, Nequi, Mercado Pago.
  * **Internacional / USD (Sin altas comisiones):** Takenos, Meru, Binance Pay.
* **Arquitectura de Roles Duales Simultáneos (Workspace Multi-Tenant):**
  * Un mismo usuario puede actuar simultáneamente como **Dueño (`OWNER`)** de su propio negocio/stream (capturando notificaciones) y como **Verificador (`VERIFIER`)** en uno o varios comercios de terceros (recibiendo alertas visuales y por voz sin acceso a datos bancarios ni configuraciones).
* **Página Pública de QR (`https://tudominio.com`):**
  * Perfil web público donde el usuario aloja sus códigos QR para que sus clientes o seguidores de TikTok puedan escanearlos desde el enlace de su biografía, evitando bloqueos en transmisiones en vivo.
* **Modo Streamer (OBS Studio / TikTok LIVE Studio):**
  * **Alertas en Vivo (`?id=UUID`):** Fuente de navegador transparente con animaciones, colores pastel personalizables y Texto a Voz (TTS) con filtro de palabras ofensivas.
  * **Acumulador de Metas en Vivo:** Widget con barra de progreso en tiempo real que suma donaciones hasta alcanzar un objetivo configurado (con conversión automática USD/Bs).
  * **Modo Privacidad:** Censura parcial automática de nombres en pantalla (ej. `Carlos M***`).
* **Modo Comercio (Caja Parlante Digital):**
  * Lectura por voz en el celular del dueño y/o verificadores (*"Pago recibido de 50 bolivianos"*).
  * Cuadre de caja diario exportable a CSV/Excel.
* **API Segura para Desarrolladores (B2B):**
  * Endpoints REST protegidos por API Key con hash SHA-256 y Webhooks firmados con `HMAC-SHA256`.
* **Módulo de Publicidad y Patrocinios:**
  * Gestión de banners en la app/panel y marca de agua o menciones patrocinadas rotativas en los *overlays* del plan gratuito (eliminables en el plan Pro).

---

## ⚠️ 3. Observaciones Técnicas y Cumplimiento Normativo
1. **Políticas de TikTok LIVE:** Mostrar códigos QR o números de teléfono estáticos sobre el video puede causar suspensión del directo. Se instruye al usuario a colocar su enlace `https://tudominio.com` en la biografía de su perfil y utilizar únicamente las alertas dinámicas en OBS/TikTok Studio.
2. **Restricciones de Android (Segundo Plano):** Capas como MIUI (Xiaomi) o OneUI (Samsung) cierran servicios en segundo plano. La app implementa un `ForegroundService` con notificación persistente y guía al usuario para excluir la app de la optimización de batería.
3. **Políticas de Google Play Store:** El permiso `BIND_NOTIFICATION_LISTENER_SERVICE` requiere una **Divulgación Destacada (*Prominent Disclosure*)** antes de solicitar el permiso, además de un video demostrativo en Play Console. (El envío automático de SMS se omite en Play Store para evitar rechazos, reemplazándose por notificaciones Push/WebSockets y Webhooks).
4. **Exclusividad Android:** Por arquitectura de seguridad de iOS, el módulo emisor (lectura de notificaciones) funciona exclusivamente en Android 7.0+. El panel web, overlays y modo verificador funcionan en cualquier dispositivo (Android, iOS, Windows, macOS, Linux).

---

## 🎨 4. Identidad Visual (Pastel UI System)
Toda la interfaz móvil, web y de *overlays* utiliza una paleta de colores pastel moderna con alto contraste de lectura:
* **Fondo Principal (Crema Suave):** `#FDFBF7`
* **Superficies / Tarjetas:** `#FFFFFF` con bordes `#F0EBF8`
* **Primario (Lavanda Pastel):** `#B8C0FF` / Hover: `#9FA8FF`
* **Secundario / Éxito (Menta Suave):** `#B7E4C7`
* **Acento / Alertas (Durazno / Rosa Pastel):** `#FFD6A5` / `#FFADAD`
* **Texto Principal (Gris Carbón):** `#2D3142`
* **Personalización:** El usuario puede elegir el tema de sus notificaciones y *overlays* entre presets pastel (*Lavanda, Menta, Durazno, Cielo*) o definir su propio código HEX.

---

## 🛠️ 5. Stack Tecnológico Recomendado

| Capa | Tecnología | Justificación |
| :--- | :--- | :--- |
| **App Móvil (Emisor/Receptor)** | **Kotlin** (Android Nativo + Jetpack Compose) | Acceso directo y estable a `NotificationListenerService`, `ForegroundService` y `TextToSpeech` nativo sin sobrecarga. |
| **Backend & Tiempo Real** | **Node.js (TypeScript) + Fastify + Socket.io** | Alto rendimiento en conexiones concurrentes ligeras por WebSockets y bajo consumo de RAM. |
| **Base de Datos & Caché** | **PostgreSQL + Redis** | PostgreSQL para integridad relacional (workspaces, transacciones, API keys) y Redis para *Rate Limiting* y colas en tiempo real. |
| **Frontend Web & Overlays** | **Next.js / React + Tailwind CSS** | Renderizado rápido para páginas públicas (`/@alias`), panel administrativo y widgets ligeros para OBS. |
| **Infraestructura (VPS)** | **Ubuntu 24.04 LTS (1 vCPU, 1-2 GB RAM) + Nginx + Certbot SSL** | Soporta +1,000 conexiones WebSocket simultáneas por ~$5 USD/mes. |

---

## 🏗️ 6. Arquitectura del Sistema

```text
+-----------------------------------------------------------------------+

|                       DISPOSITIVO ANDROID (DUEÑO)                     |
|  [App Billetera: Yape/ZAS/Takenos] ---> (Notificación Push)           |
|                 |                                                     |
|                 v                                                     |
|  [NotificationListenerService] -> Filtra packageName & aplica Regex   |
|                 | (HTTPS POST + Bearer JWT + HMAC)                    |
+-----------------|-----------------------------------------------------+
                  |
                  v
+-----------------------------------------------------------------------+

|                     SERVIDOR BACKEND (VPS / CLOUD)                    |
|  [API Gateway / Fastify]                                              |
|     ├──> Valida Token y Aislamiento de Workspace (Tenant Isolation)   |
|     ├──> Guarda Transacción en PostgreSQL & Actualiza Meta en Vivo    |
|     ├──> Dispara Webhooks externos firmados (HMAC-SHA256)             |
|     └──> Publica evento en Redis / Socket.io                          |
+-----------------|-----------------------|-----------------------------+

                  |                       |
        (WSS: room_workspace_id)   (WSS: room_verifier_id)

                  |                       |
                  v                       v
+-------------------------------+ +-------------------------------------+

|   OVERLAY STREAMER (OBS/PC)   | |  APP MÓVIL / WEB (MODO VERIFICADOR) |
| - /overlay/alert?id=UUID      | | - Recibe alerta en tiempo real      |
| - /overlay/goal?id=UUID       | | - Activa Caja Parlante (TTS Voz)    |
| - Renderiza animación pastel  | | - Sin acceso a datos bancarios      |
| - Muestra Ads si es Plan Free | |   ni configuraciones del dueño      |
+-------------------------------+ +-------------------------------------+
```

---

## 🗄️ 7. Diseño de Base de Datos (Esquema Core)

```sql
-- Usuarios del sistema
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash TEXT NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    plan_type VARCHAR(20) DEFAULT 'FREE', -- 'FREE', 'PRO'
    created_at TIMESTAMP DEFAULT NOW()
);

-- Espacios de trabajo (Cada usuario tiene el suyo por defecto)
CREATE TABLE workspaces (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id UUID REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    public_alias VARCHAR(50) UNIQUE NOT NULL, -- Para https://tudominio.com
    overlay_token UUID UNIQUE DEFAULT gen_random_uuid(), -- Para ?id=...
    theme_color VARCHAR(7) DEFAULT '#B8C0FF',
    privacy_mode BOOLEAN DEFAULT TRUE, -- Censura apellidos en vivo
    tts_enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT NOW()
);

-- Roles Duales: Permite que un usuario sea Dueño en su espacio y Verificador en otros
CREATE TABLE workspace_members (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
workspace_id UUID REFERENCES workspaces(id) ON DELETE CASCADE,
user_id UUID REFERENCES users(id) ON DELETE CASCADE,
role VARCHAR(20) NOT NULL, -- 'OWNER', 'VERIFIER'
status VARCHAR(20) DEFAULT 'ACTIVE',
UNIQUE(workspace_id, user_id)
);
-- Códigos QR públicos del usuario
CREATE TABLE public_qrs (
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
workspace_id UUID REFERENCES workspaces(id) ON DELETE CASCADE,
wallet_name VARCHAR(50) NOT NULL, -- 'Yape', 'ZAS', 'Takenos'
qr_image_url TEXT NOT NULL,
account_label VARCHAR(100)
);
-- Metas acumulativas para Streamers
CREATE TABLE donation_goals (
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
workspace_id UUID REFERENCES workspaces(id) ON DELETE CASCADE,
title VARCHAR(120) NOT NULL,
target_amount DECIMAL(10, 2) NOT NULL,
current_amount DECIMAL(10, 2) DEFAULT 0.00,
currency VARCHAR(10) DEFAULT 'BOB',
is_active BOOLEAN DEFAULT TRUE
);
-- Historial de transacciones capturadas
CREATE TABLE transactions (
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
workspace_id UUID REFERENCES workspaces(id) ON DELETE CASCADE,
wallet_source VARCHAR(50) NOT NULL,
sender_name VARCHAR(150),
amount DECIMAL(10, 2) NOT NULL,
currency VARCHAR(10) NOT NULL,
raw_hash VARCHAR(64) UNIQUE NOT NULL, -- Evita duplicados
created_at TIMESTAMP DEFAULT NOW()
);
-- API Keys seguras para integraciones externas
CREATE TABLE api_keys (
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
workspace_id UUID REFERENCES workspaces(id) ON DELETE CASCADE,
key_prefix VARCHAR(12) NOT NULL, -- ej: 'pk_live_98a1'
key_hash VARCHAR(64) UNIQUE NOT NULL, -- SHA-256 del token real
webhook_url TEXT,
webhook_secret VARCHAR(64) NOT NULL, -- Para firma HMAC
is_active BOOLEAN DEFAULT TRUE,
created_at TIMESTAMP DEFAULT NOW()
);
-- Módulo de Publicidad y Patrocinios
CREATE TABLE ad_campaigns (
id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
sponsor_name VARCHAR(100) NOT NULL,
banner_text VARCHAR(255) NOT NULL,
image_url TEXT,
target_url TEXT,
placement VARCHAR(30) NOT NULL, -- 'APP_BANNER', 'OVERLAY_WATERMARK'
is_active BOOLEAN DEFAULT TRUE
);
```

💻 8. Código Base Android (Kotlin) - Captura Multi-Billetera


PaymentNotificationListener.kt

```kotlin
package com.pastelpay.live.services
import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import java.security.MessageDigest
import java.util.regex.Pattern
class PaymentNotificationListener : NotificationListenerService() {
// Mapa de paquetes soportados (configurable dinámicamente desde SharedPreferences)
private val supportedWallets = mapOf(
"com.bcp.bo.yape" to "YAPE_BO",
"com.bcp.innovacxion.yapeapp" to "YAPE_PE",
"bo.com.bancounion.uninetplus" to "ZAS_UNION",
"bo.com.bancounion.yasta" to "YASTA_BO",
"com.bnb.altoke" to "ALTOKE_BO",
"com.takenos.app" to "TAKENOS_USD",
"com.meru.app" to "MERU_USD"
)
override fun onNotificationPosted(sbn: StatusBarNotification?) {
val packageName = sbn?.packageName ?: return
val walletCode = supportedWallets[packageName] ?: return
// Verificar si el usuario tiene activada esta billetera en su configuración
if (!isWalletEnabledByUser(walletCode)) return
val extras = sbn.notification.extras
val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
if (text.isBlank()) return
val parsedPayment = parsePaymentText(walletCode, title, text)
if (parsedPayment != null) {
// Generar hash único para evitar procesar la misma notificación dos veces
val uniqueHash = sha256("$walletCode|$title|$text|${sbn.postTime / 10000}")
sendPaymentToBackend(parsedPayment, uniqueHash)
}
}
private fun parsePaymentText(wallet: String, title: String, text: String): PaymentEvent? {
// Ejemplo Regex genérico para formatos: "Juan Perez te envió Bs 25.50" o "Recibiste $ 10.00 de Maria"
val amountPattern = Pattern.compile("(?:Bs\.?|S/|$|USD)\s*(\d+(?:[.,]\d{1,2})?)", Pattern.CASE_INSENSITIVE)
val matcher = amountPattern.matcher(text)
if (matcher.find()) {
val rawAmount = matcher.group(1)?.replace(",", ".")?.toDoubleOrNull() ?: return null
val currency = when {
text.contains("Bs", ignoreCase = true) -> "BOB"
text.contains("S/", ignoreCase = true) -> "PEN"
else -> "USD"
}
// Extracción básica de remitente (ajustar según estructura exacta de cada banco)
val sender = text.substringBefore("te envió", "")
.ifBlank { text.substringAfter("de ", "Cliente") }
.trim()
return PaymentEvent(
wallet = wallet,
sender = sender,
amount = rawAmount,
currency = currency
)
}
return null
}
private fun isWalletEnabledByUser(walletCode: String): Boolean {
val prefs = getSharedPreferences("pastelpay_prefs", MODE_PRIVATE)
return prefs.getBoolean("wallet_$walletCode", true)
}
private fun sendPaymentToBackend(event: PaymentEvent, hash: String) {
// TODO: Ejecutar petición Retrofit/OkHttp en corrutina hacia POST /api/v1/ingest
Log.d("PastelPay", "Pago detectado: $event | Hash: $hash")
}
private fun sha256(input: String): String {
val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
return bytes.joinToString("") { "%02x".format(it) }
}
}
data class PaymentEvent(
val wallet: String,
val sender: String,
val amount: Double,
val currency: String
)
```

🔐 9. Seguridad de la API Pública (B2B)

Para los clientes que integren PastelPay en sus propios sistemas (tiendas e-commerce, bots, ERPs):
1. Autenticación por Bearer Token:
   http GET /api/v1/transactions Authorization: Bearer pk_live_8f92a1b4c5d6e7f8...    
El backend calcula SHA256(token) y busca el workspace_id asociado. Nunca se acepta workspace_id por parámetro de consulta, impidiendo acceso horizontal a cuentas de terceros (IDOR).
2. Verificación de Webhooks (HMAC-SHA256):
Cada vez que llega un pago, nuestro servidor envía un POST al endpoint del cliente con la cabecera X-PastelPay-Signature:
   ```javascript
// Ejemplo de validación en el servidor del cliente
const crypto = require('crypto');
const expectedSignature = crypto
.createHmac('sha256', process.env.WEBHOOK_SECRET)
.update(JSON.stringify(req.body))
.digest('hex');if (req.headers['x-pastelpay-signature'] !== expectedSignature) {
return res.status(401).send('Firma inválida');
}
   ```

📜 10. Política de Privacidad (Plantilla para Google Play Store)

Instrucciones: Alojar este texto en https://tudominio.com y enlazarlo tanto en Google Play Console como dentro de la app.
Política de Privacidad de PastelPay Live
Última actualización: Diciembre de 2026
1. Permisos Sensibles y Recopilación de Datos (BIND_NOTIFICATION_LISTENER_SERVICE)
PastelPay Live solicita acceso a las notificaciones del sistema Android exclusivamente para detectar confirmaciones de pago entrantes de las billeteras digitales que el usuario seleccione explícitamente en la aplicación (como Yape, ZAS, Yasta, Altoke, Takenos o Meru).
• Filtrado estricto: La aplicación ignora y descarta automáticamente cualquier notificación personal (chats, correos, redes sociales, SMS personales).
• Datos extraídos: Únicamente se procesa el nombre del remitente, el monto, la moneda y la billetera de origen. Nunca accedemos a contraseñas, PINs, saldos totales ni credenciales bancarias.
2. Uso de la Información
Los datos extraídos se utilizan exclusivamente para:
• Mostrar alertas visuales en tiempo real en los enlaces Overlay del usuario (OBS/TikTok Studio).
• Reproducir confirmaciones por voz (Caja Parlante) al dueño y a los verificadores autorizados por él.
• Actualizar metas de recaudación y enviar notificaciones a los Webhooks configurados por el usuario.
PastelPay Live NO vende, alquila ni comparte datos de notificaciones con terceros o redes publicitarias.
3. Seguridad y Retención
Toda transmisión entre el dispositivo móvil, nuestros servidores y los navegadores se cifra mediante HTTPS/WSS (TLS 1.3). El usuario puede censurar parcialmente los nombres en pantalla mediante el Modo Privacidad.
4. Control del Usuario y Eliminación de Datos
El usuario puede revocar el permiso de lectura de notificaciones en cualquier momento desde Ajustes de Android > Acceso a notificaciones, o eliminar permanentemente su cuenta e historial desde la sección Perfil > Eliminar cuenta dentro de la aplicación, o escribiendo a soporte@tudominio.com.

🚀 11. Hoja de Ruta (Roadmap de Lanzamiento)

• Fase 1 (Semanas 1-2): Desarrollo del backend en Node.js + WebSockets, base de datos PostgreSQL y página de Overlay dinámico (?id=UUID).
• Fase 2 (Semanas 3-4): App Android en Kotlin con NotificationListenerService, filtros multi-billetera y pantalla de Divulgación Destacada para Google Play.
• Fase 3 (Semana 5): Panel web en tonos pastel, página pública https://tudominio.com para QR, acumulador de metas y roles duales (Dueño/Verificador).
• Fase 4 (Semana 6): Prueba cerrada con 12 testers durante 14 días en Google Play Console, implementación de API Keys/Webhooks y lanzamiento oficial.

---

<FollowUp>
Cuando empieces a programar, dime por qué módulo prefieres arrancar y te preparo el código específico:
* El **servidor completo en Node.js + Socket.io** listo para desplegar en tu VPS
* El **código HTML/CSS/JS del Overlay y la barra de metas** en tonos pastel
* La **pantalla de Divulgación Destacada en Jetpack Compose** para pasar la revisión de Google Play
</FollowUp>