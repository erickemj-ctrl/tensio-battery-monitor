# Informe IGNIS battery — F2: Motor de alertas

**Fecha:** 2026-12-23 · **Fase:** F2 de 5 · **Estado:** ✅ completada
**Nota:** el proyecto se renombró de *Aurora Charge* a **IGNIS battery**
(`com.emjapps.ignisbattery`) durante esta fase, por decisión del usuario.

## Objetivo

Motor de alertas con tope de carga y mínimo de batería (requisitos
nuevos del usuario), carga completa, conexión/desconexión y temperatura;
notificaciones con canales configurables; sin repeticiones; y
funcionamiento con la app cerrada.

## Hallazgo técnico determinante (y su solución)

**Android 8+ no entrega `ACTION_BATTERY_CHANGED` a receivers declarados
en el manifiesto** (no está en la lista oficial de excepciones de
broadcasts implícitos). Evidencia en el dispositivo: receiver correctamente
declarado (`dumpsys package`), broadcasts emitidos por el sistema
(`dumpsys battery set level` cambió el valor), pero **cero evaluaciones**
en logcat ni con la app en primer plano ni con ella cerrada.

Solución aprobada por el usuario: **servicio en primer plano**
(`BatteryMonitorService`) que registra el receiver en vivo:

- arranca al abrir la app y tras reiniciar (`BootReceiver` +
  `RECEIVE_BOOT_COMPLETED`, en la lista de excepciones);
- notificación permanente de **baja prioridad** (`ignis_service`,
  IMPORTANCE_LOW, sin sonido ni cabezal), honesta y no dismissable;
- `START_STICKY` si el sistema lo mata;
- sin polling: solo reacciona a eventos del sistema.

## Cambios realizados

- **`AlertEngine.kt`** — motor puro (testeable en JVM): tope (cruce
  ascendente), mínimo (cruce descendente), completa, temperatura con
  histéresis de 2 °C, conexión/desconexión por borde real; banderas
  persistidas por ciclo; preferencias desactivadas limpian su bandera.
- **`Prefs.kt`** — claves/defaults (`target_percent`=80,
  `low_percent`=20, `temp_threshold_c`=40, toggles) + interfaz
  `StateStore` para tests.
- **`NotificationHelper.kt`** — 6 canales (`ignis_target`,
  `ignis_low`, `ignis_full`, `ignis_connect`, `ignis_temp` en HIGH/
  DEFAULT según tipo, `ignis_service` en LOW), textos ES/EN con valores,
  respeta `areNotificationsEnabled()` y `POST_NOTIFICATIONS` en 13+,
  IDs fijos por tipo (una notificación por tipo, se actualiza).
- **`BatteryMonitorService.kt`** — servicio en primer plano con receiver
  en vivo + evaluación inicial del estado sticky.
- **`BootReceiver.kt`** — reinicio del servicio tras `BOOT_COMPLETED`.
- **`ic_notification.xml`** — glifo genérico de batería (no es logo de
  marca; el sistema le aplica tinte blanco).
- **Manifiesto** — permisos `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`,
  `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`; servicio con
  `foregroundServiceType="specialUse"` + justificación en
  `PROPERTY_SPECIAL_USE_FGS_SUBTYPE`; receiver de boot; **eliminado** el
  receiver de manifiesto de `BATTERY_CHANGED` (no funciona, ver arriba).
- **`MainActivity`** — arranque del servicio + solicitud de
  `POST_NOTIFICATIONS` en Android 13+.
- **`AlertEngineTest.kt`** — 10 tests JVM (umbrales, anti-repeticiones,
  restablecimiento, bordes, histéresis, toggles, robustez).
- Cadenas ES/EN de canales, notificaciones y servicio; `PRIVACIDAD.md`
  actualizado (permisos + servicio).
- Renombre completo: `applicationId`/namespace `com.emjapps.ignisbattery`,
  paquete de código, tema `Theme.Ignis`, canales `ignis_*`, prefs
  `ignis_battery_prefs`, nombre visible **IGNIS battery** + subtítulo
  **Health, charge alarm**, `rootProject.name`.

## Build y comandos

- `.\gradlew.bat test assembleDebug` → **BUILD SUCCESSFUL**;
  `testDebugUnitTest`: **tests=10 failures=0 errors=0**.
- APK: 2,5 MB, `minSdk 26`, `targetSdk 36`, versionName 0.1.0.
- Instalación en MIUI volvió a requerir «Instalar vía USB» (toggle
  reactivado por el usuario); tras eso, `adb install -r` → Success.

## Dispositivo

Redmi Note 9 Pro (joyeuse), Android 12 (SDK 31), MIUI. Sin Pixel (F5).

## Resultados de las pruebas de dispositivo

Simulación con `dumpsys battery set level/ac` (marcada como
**SIMULADA**); temperatura con umbral bajado a 35 °C y **sensor real**
(38,7 °C) (**REAL**); estado del sistema **restaurado** con
`dumpsys battery reset` y verificado silencioso.

| # | Escenario | Resultado (log `IgnisBattery`) |
|---|---|---|
| T1 | Nivel 85 (umbral 80) | ✅ `ALERTAS: [TARGET(80)]` |
| T2 | Nivel 86 (sigue sobre umbral) | ✅ `[]` — sin repetir |
| T3 | Nivel 79 (baja del umbral) | ✅ `[]` — reset silencioso |
| T4 | Nivel 85 (nuevo ciclo) | ✅ `TARGET(80)` de nuevo |
| T5 | Nivel 15 (mínimo 20) | ✅ `LOW(20)` |
| T6 | Nivel 25 (sube del mínimo) | ✅ `[]` — reset |
| T7 | Nivel 15 | ✅ `LOW(20)` otra vez |
| T8 | Nivel 100 | ✅ `[TARGET(80), FULL(100)]` |
| T9 | Nivel 99 | ✅ `[]` — reset de completa |
| T10 | Nivel 100 | ✅ `FULL(100)` sin repetir tope |
| T11 | Fuente AC → 0 | ✅ `UNPLUGGED` |
| T12 | Fuente 0 → AC | ✅ `PLUGGED` |
| T13 | HOME + `am kill` | ✅ PID 32616 **sobrevive** (FGS) |
| T14 | Nivel 15 **con app cerrada** | ✅ `LOW(20)` |
| T15 | Nivel 85 **con app cerrada** | ✅ `TARGET(80)` |
| TEMP-A | Umbral 35 °C, sensor real 38,7 °C | ✅ `TEMP(387)` con dato real |
| TEMP-B | Umbral restaurado a 40 | ✅ `[]` — sin alertas |
| Reset | `dumpsys battery reset` (estado real) | ✅ `[]` — todos los resets silenciosos |
| Unit | `gradlew test` | ✅ 10/10 |

Supervivencia de preferencias entre reinicios de proceso: ✅ (el archivo
`ignis_battery_prefs.xml` conservó banderas y fuente tras force-stop).

## Evidencias (`evidencias/`)

- `F2_notificaciones_panel_2026-12-23.png` — panel con el grupo
  **IGNIS battery**: «Cargador conectado», «Cargador desconectado»,
  «Tope de carga alcanzado» y la notificación permanente del servicio.
- `F2_app_ignis_renombrada_2026-12-23.png` — pantalla con **IGNIS
  battery** / **Health, charge alarm** y estado coincidente con el
  sistema.
- Logcat completo de las secuencias T1–T15 y TEMP (transcripción en este
  informe).

## Problemas conocidos y observaciones

1. **Crash corregido en fase:** `startForeground` falló con
   `SecurityException: requires android.permission.FOREGROUND_SERVICE`
   (faltaba el permiso base). Añadido; también se creó el canal
   `ignis_service` que no se estaba generando. Verificado: sin FATAL
   tras el arreglo. En el móvil puede quedar un diálogo de error
   antiguo del crash previo: se descarta con Atrás.
2. **`force-stop` borra las notificaciones de la app** (comportamiento
   de Android): explica por qué solo quedaba la del servicio tras las
   pruebas de temperatura.
3. **Android 12 no permite `dumpsys battery set temperature`** → la
   temperatura se probó con umbral real bajo + sensor real.
4. **Límites OEM (documentados, pendientes de QA en F5):** MIUI puede
   restringir el «Inicio automático» y matar servicios; el arranque tras
   reinicio (`BootReceiver`) no está probado (requiere reiniciar el
   móvil). Si MIUI bloquea el servicio, las alertas no llegarán: se
   documentará al usuario con instrucciones de whitelist.
5. **`screencap` de MIUI** siguió devolviendo frames obsoletos en
   ocasiones: toda evidencia se verificó contra reloj del frame,
   `mCurrentFocus` y `dumpsys battery`.
6. **Pendiente de dispositivo Android 13+:** solicitud y denegación de
   `POST_NOTIFICATIONS` (prueba de aceptación 8).
7. **Pendiente de carga real al 100 %:** la alerta de completa se probó
   simulada; la real se verificará cuando el móvil llegue a 100 % (F5).
8. **Icono de la app:** sigue sin definirse (se usa el del sistema);
   decisión pendiente del usuario.
9. Interfaz de configuración de tope/mínimo: los valores existen en
   preferencias con defaults (80/20/40); **la UI llega en F3**.

## Decisiones de fase

Servicio en primer plano aprobado por el usuario (con justificación y
notificación permanente de baja prioridad) · renombre a IGNIS battery ·
MVP sin extras · defaults 80 % / 20 % / 40 °C.

## Siguiente paso

**F3 — Interfaz:** pantalla de ajustes para tope de carga, mínimo,
temperatura y toggles de cada alerta (los defaults ya gobiernan el
motor), integración con el diseño existente y capturas ES/EN. Requiere
aprobación del usuario.

## Autorizaciones

- ✅ F2 iniciada: concedida por el usuario.
- ✅ Servicio en primer plano: concedida explícitamente.
- ✅ Commit local de F1: `213cfc5`.
- ❌ Commit de F2: pendiente de confirmación.
- ❌ Push, releases, web, publicación: **no** autorizados (prohibidos).
