# Paylife (Android)

App Android nativa (Kotlin + Jetpack Compose) para detectar cobros de billeteras/bancos en Bolivia desde las notificaciones del sistema, anunciar el monto por voz (TTS) y guardar un historial local. Funciona sin backend: todo se procesa y guarda en el teléfono.

> Estado: MVP local-first funcional (sin backend). Probado en **Redmi Note 9 Pro (MIUI / Android 12)**.

## Qué hace

- Escucha notificaciones mediante `NotificationListenerService` (con permiso de “Acceso a notificaciones”).
- Filtra 12 apps de pago/bancos: Yape BO/PE, Altoke, BNB, BCP, Banco Unión, Yasta, ZAS, Tigo Money, Mercado Pago, Takenos y Meru.
- Extrae monto, moneda (BOB/PEN/USD) y nombre/remitente con reglas/regex.
- Anuncia por voz en 5 modos: completo, solo monto, solo nombre, mínimo o texto original de la notificación (TTS en español).
- Reproduce el mensaje original desde el detalle de cada cobro con el botón "Escuchar mensaje original".
- Las pruebas de voz usan nombres de famosos ficticios y se bloquean 2 s entre pulsaciones para evitar repeticiones.
- Guarda transacciones en Room (SQLite) con hash para evitar duplicados.
- Historial con filtros (Hoy, Este mes, Mes anterior, Este año, Año anterior, Todo), vista lista o tabla y detalle en hoja inferior.
- Exporta el historial a **CSV compatible con Excel/Google Sheets** (UTF-8 con BOM) por filtro o completo, guardando o compartiendo.
- Funciona en segundo plano con `ForegroundService` + notificación persistente.
- Diagnóstico local con reporte técnico copiable/compartible para ajustar parsers.

## Arquitectura (local)

- `app/src/main/java/com/example/pastelpaylife1/service/`
  - `PaymentNotificationListener.kt`: captura notificaciones, filtra, parsea, deduplica, guarda y dispara TTS.
  - `PaymentParser.kt`: extracción de monto/moneda/remitente y texto de voz.
  - `SupportedWallets.kt`: catálogo de billeteras/paquetes y toggles.
  - `MonitorForegroundService.kt`: servicio en primer plano para mantener el monitor activo.
  - `MonitorServiceNotifier.kt`: canal/notificación del servicio.
  - `TtsSpeaker.kt`: TTS.
  - `BootReceiver.kt`: reinicia monitor tras boot/actualización (si está habilitado).
- `app/src/main/java/com/example/pastelpaylife1/data/`
  - `AppDatabase.kt`, `PaymentDao.kt`, `PaymentTransaction.kt` (Room).
  - `AppPrefs.kt` (preferencias/estado/diagnóstico).
- `app/src/main/java/com/example/pastelpaylife1/ui/`
  - `DashboardViewModel.kt` + pantallas Compose en `MainActivity.kt`.

## Pantallas (UI)

- **Inicio**: tarjeta hero con el total del día, estado del monitor con semáforo por permiso, controles rápidos (monitor/voz/prueba) y últimos cobros.
- **Historial**: filtros por periodo, resumen del periodo, vista lista/tabla, detalle del cobro en bottom sheet, exportar CSV y limpieza.
- **Billeteras**: resumen de activas y lista agrupada (activadas/disponibles) con paquete y moneda.
- **Ajustes**: permisos/estado real del lector, reconexión, ayuda por fabricante (botón `i`), ajustes de voz y diagnóstico.

## Diseño (Material 3)

- Paleta: violeta `#6D28D9` (primary), teal `#006874` (éxito/BOB), ámbar (avisos/PEN) y crema `#FDFBF7` de fondo.
- Formas unificadas en `Theme.kt` (`8/12/16/20/28 dp`) y tipografía Roboto con títulos SemiBold.
- Componentes reutilizables en `MainActivity.kt`: tarjetas con borde suave, chips de estado, filas con avatar por billetera y montos coloreados por moneda.

## Permisos necesarios

- **Acceso a notificaciones** (`BIND_NOTIFICATION_LISTENER_SERVICE`): para leer notificaciones de cobro.
- **Notificaciones** (Android 13+ / `POST_NOTIFICATIONS`): para mostrar la notificación del servicio en primer plano.
- **Excluir de optimización de batería** (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` / ajustes del sistema): evita que el SO cierre el monitor.
- **Inicio automático / Sin restricciones (MIUI/Xiaomi)**: recomendado/clave en Xiaomi/Redmi/POCO.

## Compilar e instalar

Requisitos: Android SDK + JDK (el proyecto usa Gradle wrapper).

```powershell
# Compilar
.\gradlew.bat :app:compileDebugKotlin

# Instalar en dispositivo conectado
adb devices -l
.\gradlew.bat :app:installDebug

# Abrir la app
adb -s <DEVICE_ID> shell am start -n com.example.pastelpaylife1/.MainActivity
```

## Problemas que tuvimos y cómo se solucionaron

### 1) No compilaba por versión de `compileSdk`
- **Síntoma:** error al compilar por dependencias AndroidX que requerían API más nueva.
- **Causa:** `compileSdk` estaba en 36.1 y dependencias (core/lifecycle) pedían 37+.
- **Solución:** subir `compileSdk` a **37** en `app/build.gradle.kts`.

### 2) No se pudo ejecutar desde MCP de Android Studio
- **Síntoma:** `tools.jetbrains.execute_run_configuration` falló con error de casting (`RunnerAndConfigurationSettings` null).
- **Solución:** usar fallback confiable por terminal: `gradlew` + `adb install/launch`. (El MCP de JetBrains sí funcionó para consultas del proyecto).

### 3) Llegaba un pago real pero no se detectaba
- **Síntoma:** había notificación en el celular, pero la app no la registraba.
- **Causas probables:** nombre de paquete distinto al esperado y/o formato de notificación diferente (campos en extras).
- **Solución:**
  - ampliar `SupportedWallets` con variantes de `packageName` (Yape/BCP/BNB/Unión/Zas, etc.).
  - leer más campos de la notificación (`title`, `text`, `bigText`, `subText`, `summaryText`, `textLines`, `ticker`, `messages`, etc.).
  - hacer el parser más tolerante.
  - agregar tarjeta de **Diagnóstico** en Ajustes para ver paquete/texto/resultado de la última notificación de billetera.
  - se tomó como referencia el proyecto `B:\laboratorio2026\ViaCrom\MyApplicationpruebaIA` para el enfoque de parsing/escucha.

### 4) Detectaba el pago, pero no decía el nombre
- **Síntoma:** el monto se anunciaba, pero faltaba el remitente.
- **Causa:** patrones de extracción de nombre insuficientes para el formato real de la notificación.
- **Solución (`PaymentParser.kt`):**
  - más patrones (“te envió/transfirió”, “de …”, “Remitente: …”).
  - limpieza de nombres genéricos (banco/app/no-remitente).
  - fallback: si el título parece nombre de persona (y no nombre de app/banco) y el texto parece pago, usar título como remitente.
  - opción en Ajustes “Decir nombre del remitente”.
  - mensaje TTS arma el nombre solo cuando es válido.

### 5) “Tengo el permiso activado, pero no funciona hasta desactivar/activar”
- **Síntoma:** en Ajustes del sistema el acceso a notificaciones aparecía activo, pero no llegaban eventos; al desactivar y volver a activar, empezaba a funcionar.
- **Causa:** en Android/MIUI el `NotificationListenerService` puede quedar **desvinculado** (permission granted pero listener no conectado) tras reinstalar/actualizar, reinicio o gestión agresiva de batería.
- **Solución:**
  - guardar y mostrar estado real de conexión del listener (`AppPrefs.isListenerConnected`, `onListenerConnected/onListenerDestroyed`).
  - mostrar estado “Lector conectado” (no solo “permiso activo”).
  - botón **Reconectar** (`requestRebind()` en Android 7+).
  - guía en UI para el caso MIUI (toggle manual como respaldo cuando el sistema no re-vincula).

### 6) La app se cerraba al dar permisos / al volver de Ajustes
- **Síntoma:** en otro teléfono, al conceder permisos la app se cerraba y no entraba. También se confundió con haber tocado “burbujas de notificación”.
- **Causa real (2 bugs):**
  1. **Ícono de notificación inválido**: `app/src/main/res/drawable/ic_notification.xml` era un SVG (`<svg>`) y Android esperaba un VectorDrawable (`<vector>`). Al iniciar el `ForegroundService` y mostrar la notificación, podía crashear.
  2. **Foreground service sin tipo en API 34+**: el manifest declaraba `android:foregroundServiceType="specialUse"`, pero se llamaba `startForeground(id, notification)` (2 args). En Android 14+ puede lanzar `MissingForegroundServiceTypeException`.
- **Por qué coincidía con “dar permisos”:** la app inicia/actualiza el monitor en `onCreate` y al volver (`onResume`) cuando detecta permiso.
- **Solución:**
  - reemplazar `ic_notification.xml` por un **VectorDrawable** válido (monocromo).
  - en `MonitorForegroundService` usar `startForeground(id, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)` en Android 14+ (API 34+), y compatibilidad para versiones anteriores.
  - envolver arranque del servicio en `try/catch` y centralizar `startMonitorSafely()`.
  - manejar mejor el flujo de `POST_NOTIFICATIONS` (Android 13+).

### 7) MIUI/Xiaomi cerraba o no reactivaba el monitor en segundo plano
- **Síntoma:** en Redmi/Xiaomi la app podía dejar de escuchar si el sistema mataba el proceso.
- **Causa:** MIUI es agresivo con procesos en segundo plano; además `NotificationListenerService` depende de que el sistema mantenga el binding.
- **Solución aplicada en la app:**
  - `ForegroundService` persistente + `START_STICKY`.
  - `BootReceiver` para reinicio.
  - solicitud de exclusión de optimización de batería.
  - `requestRebind()` cuando se desconecta el listener.
  - estado visible de conexión + botón “Reconectar”.
  - tarjeta/botones para Xiaomi (abrir “Inicio automático” de MIUI/HyperOS y ajustes de la app) cuando el dispositivo es Xiaomi/Redmi/POCO.
  - tarjeta de **Ayuda de permisos** (botón `i`) con instrucciones para Xiaomi/Samsung/Motorola-Pixel/Huawei-Oppo-Realme.
- **Pasos manuales recomendados en Xiaomi/Redmi/POCO (importante):**
  1. Activar **Inicio automático** para la app.
  2. Batería: **Sin restricciones**.
  3. En Recientes, bloquear la app con el **candado** 🔒.
  4. Mantener “Acceso a notificaciones” activo y revisar “Lector conectado”.

### 8) La UI estaba desordenada
- **Síntoma:** todo estaba en una sola pantalla.
- **Solución:** rediseño a navegación inferior por secciones (Inicio / Historial / Billeteras / Ajustes) y ayuda de permisos discreta.

## Debug rápido (prueba manual)

Se incluyó un hook de prueba por Intent (para simular un cobro sin notificación real):

```powershell
adb -s <DEVICE_ID> shell am start -n com.example.pastelpaylife1/.MainActivity --es sim_amount 50 --es sim_sender "Juan Perez"
```

## Notas importantes

- Esta app **no** usa WhatsApp/Firebase push para detectar pagos; depende de notificaciones locales del sistema.
- En algunos fabricantes (especialmente MIUI) el usuario debe completar ajustes manuales de batería/autoinicio.
- El diagnóstico de Ajustes ayuda a identificar el `packageName` y el texto real cuando una billetera nueva no parsea bien.
- Proyecto en desarrollo local (sin backend). Para producción: endurecer parser por billetera, pruebas automatizadas, y revisión de políticas de FGS/publicación.
