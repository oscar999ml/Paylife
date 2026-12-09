# 🏗️ Arquitectura Modular Orientada a Eventos y Distribución Omnicanal
**Especificación Técnica del Motor de Notificaciones en Tiempo Real, Resiliencia y Escalabilidad**

---

## 🧠 1. Filosofía Arquitectónica: Monolito Modular vs. Microservicios

Para garantizar un despliegue ágil, bajo consumo de recursos en VPS (1–2 GB RAM / ~\$5 USD mes) y alta velocidad de respuesta (<100ms), **PastelPay Live** implementa un **Monolito Modular Orientado a Eventos (Event-Driven Modular Monolith)** respaldado por **Redis Pub/Sub**.

### ¿Por qué este enfoque?
* **Cero sobrecarga operativa:** Evita la complejidad de red, latencia entre contenedores y alto consumo de memoria de un clúster de microservicios tradicional en etapa MVP.
* **Desacoplamiento estricto:** Cada dominio de negocio reside en su propio módulo aislado con contratos de eventos definidos.
* **Escalabilidad horizontal futura:** Si un módulo (como el *Dispatcher* de WebSockets o el *Emisor de Webhooks*) alcanza alta demanda, puede extraerse a un contenedor o servidor independiente sin reescribir la lógica de negocio.

---

## 🌐 2. Flujo Omnicanal: Alertas en Web, Móvil, OBS y Sistemas Externos

El sistema no limita las notificaciones únicamente a dispositivos que tengan instalada la aplicación Android. Una vez que el dispositivo emisor captura el pago, el **Event Dispatcher** distribuye la alerta simultáneamente a cualquier plataforma donde el usuario o sus verificadores tengan sesión iniciada:

```text
+-------------------------------------------------------------------+

|               1. CAPTURA (EMISOR ANDROID DEL DUEÑO)               |
|  Yape / ZAS / Yasta / Takenos ---> NotificationListenerService    |
|  (Cola local SQLite/WorkManager en caso de caída de red)          |
+---------------------------------+---------------------------------+
                                  | HTTPS POST (TLS 1.3 + JWT)
                                  v
+-------------------------------------------------------------------+

|           2. INGESTA Y VALIDACIÓN (API GATEWAY / FASTIFY)         |
|  - Verifica firma y Token de Workspace                            |
|  - Deduplicación mediante SHA-256 (raw_hash)                      |
|  - Persiste en PostgreSQL y actualiza Metas en Vivo               |
+---------------------------------+---------------------------------+
                                  | Publica Evento: `payment.verified`
                                  v
+-------------------------------------------------------------------+

|                3. EVENT DISPATCHER (REDIS PUB/SUB)                |
+-------+------------------+------------------+------------------+--+

        |                  |                  |                  |
        v                  v                  v                  v
+---------------+  +---------------+  +---------------+  +---------------+

| CANAL WEB/PWA |  | CANAL MÓVIL   |  | CANAL STREAM  |  | CANAL B2B     |
| - Socket.io   |  | - Socket.io   |  | - Overlay URL |  | - Webhooks    |
| - Web Push API|  | - Firebase    |  |   (?id=UUID)  |  |   (HMAC-256)  |
| - Voz Navega- |  |   Cloud Msg   |  | - Barra Metas |  | - Bot Telegram|
|   dor (TTS)   |  |   (FCM Push)  |  | - Ads Engine  |  |   / WhatsApp  |
+---------------+  +---------------+  +---------------+  +---------------+
```

### Detalle de los Canales de Entrega

1. **Panel Web Abierto (PC de Caja, Laptop, Tablet, iPhone):**
   * Al iniciar sesión en `https://tudominio.com`, el navegador establece una conexión persistente por **WebSockets** y se suscribe automáticamente a todas las salas (`rooms`) donde el usuario tenga rol de `OWNER` o `VERIFIER`.
   * Dispara un *toast* visual en tonos pastel y activa la **Caja Parlante Web** mediante la API nativa `window.speechSynthesis` del navegador (ideal para cajeros que trabajan desde una computadora).
2. **Notificaciones Web Push (PWA - Pestaña Cerrada):**
   * Mediante un *Service Worker* estándar (VAPID Keys), los usuarios en Windows, macOS, Linux o iOS (Safari 16.4+) reciben notificaciones nativas del sistema operativo aunque hayan cerrado la pestaña del navegador.
3. **App Móvil (Android - Segundo Plano):**
   * Si el verificador tiene la app cerrada o el teléfono bloqueado, el servidor envía una notificación de alta prioridad vía **Firebase Cloud Messaging (FCM)** que despierta el servicio de audio y anuncia el cobro por voz.
4. **Overlays de Streaming (OBS Studio / TikTok LIVE Studio):**
   * Reciben el evento a través del identificador público de overlay (`?id=OVERLAY_TOKEN`), ejecutando animaciones CSS pastel, sonidos personalizados y actualización de barras de metas acumulativas.
5. **Integraciones Externas (API & Webhooks):**
   * Dispara peticiones `POST` asíncronas con reintentos exponenciales (*Exponential Backoff*) y firma criptográfica `HMAC-SHA256` hacia los servidores de clientes empresariales.

---

## 🛡️ 3. Resiliencia, Tolerancia a Fallos y Mantenimiento Dinámico

Para garantizar que ningún pago se pierda en entornos reales (tiendas con Wi-Fi inestable o actualizaciones repentinas de apps bancarias), el sistema incorpora tres mecanismos clave:

### A. Parsers Dinámicos Remotos (`parsers_config.json`)
* **Problema:** Si Banco Unión (ZAS) o Yape actualizan su aplicación y modifican la redacción de sus notificaciones, una expresión regular fija dentro del código Android dejaría de funcionar hasta publicar una actualización en Google Play.
* **Solución:** La app Android consulta el endpoint `GET /api/v1/config/parsers` al iniciar y cada 12 horas, almacenando en caché local las expresiones regulares más recientes. Cualquier cambio bancario se corrige desde el servidor en minutos.

```json
{
  "version": "2026.12.01",
  "wallets": {
    "YAPE_BO": {
      "package": "com.bcp.bo.yape",
      "regex": "^(?<sender>.+?)\\s+te envió\\s+(?<currency>Bs\\.?|BOB)\\s*(?<amount>\\d+(?:[.,]\\d{1,2})?)",
      "default_currency": "BOB"
    },
    "ZAS_UNION": {
      "package": "bo.com.bancounion.uninetplus",
      "regex": "Recibiste\\s+(?<currency>Bs\\.?|BOB)\\s*(?<amount>\\d+(?:[.,]\\d{1,2})?)\\s+de\\s+(?<sender>.+)",
      "default_currency": "BOB"
    },
    "TAKENOS_USD": {
      "package": "com.takenos.app",
      "regex": "Recibiste\\s+(?<currency>\\$|USD)\\s*(?<amount>\\d+(?:[.,]\\d{1,2})?)\\s+de\\s+(?<sender>.+)",
      "default_currency": "USD"
    }
  }
}
```

### B. Cola Offline en Android (Resiliencia de Red)
* Si el teléfono del dueño pierde conexión a internet al momento de recibir un pago, el `NotificationListenerService` guarda el evento encriptado en una base de datos local **Room (SQLite)** y programa una tarea con **WorkManager** (`NetworkType.CONNECTED`). Apenas regresa la señal móvil o Wi-Fi, se sincronizan los pagos pendientes manteniendo su marca de tiempo original.

### C. Aislamiento Multi-Tenant Estricto
* Cada conexión WebSocket pasa por un *handshake* de autenticación JWT. El servidor consulta la tabla `workspace_members` y une el socket **únicamente** a los canales autorizados (`workspace:{uuid}`). Un verificador jamás recibe tokens administrativos ni puede emitir eventos hacia el canal.

---

## 📁 4. Estructura del Repositorio (Monorepo)

```text
pastelpay-live/
├── apps/
│   ├── android-client/          # Kotlin + Jetpack Compose + Room + WorkManager
│   ├── backend-core/            # Node.js + Fastify + Socket.io + Redis + Prisma/SQL
│   └── web-dashboard/           # Next.js + Tailwind CSS (Pastel UI + PWA + Overlays)
├── packages/
│   └── shared-types/            # Interfaces TypeScript compartidas (Eventos, DTOs)
├── infrastructure/
│   ├── nginx/                   # Reverse Proxy con soporte WebSockets (Upgrade headers)
│   └── docker-compose.yml       # PostgreSQL + Redis + Backend + Web
└── docs/
    ├── README.md                # Visión general, código base y Política de Privacidad
    ├── FINANCIAL_AND_GROWTH.md  # Planilla de costos, punto de equilibrio y marketing
    └── ARCHITECTURE.md          # Este documento técnico
```
