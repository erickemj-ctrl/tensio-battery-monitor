# Informe TENSIO Battery Monitor — F3: Interfaz

**Fecha:** 2026-12-24 (inicio 2026-12-23) · **Fase:** F3 de 5 · **Estado:** ✅ completada
**Nota:** durante esta fase el proyecto pasó de *IGNIS battery* a
**TENSIO Battery Monitor** (`com.emjapps.tensio`), con el brand kit
aportado por el usuario (`TENSIO_BRAND_KIT/`).

## Objetivo

Pantalla de ajustes para gobernar el motor de alertas (tope, mínimo,
temperatura e interruptores), resumen de alertas en la pantalla
principal, aviso honesto de permiso de notificaciones, y — encargo
especial del usuario — **toggle de idioma ES/EN dentro de la app** para
no tener que cambiar el idioma del sistema.

## Cambios realizados

### Renombre completo a TENSIO Battery Monitor

- `applicationId`/namespace/paquete: `com.emjapps.tensio`; directorios
  `java/com/emjapps/tensio/` (main y test).
- Nombre visible `TENSIO Battery Monitor` (ES=EN), tagline oficial del
  kit: **«Tu energía bajo control.» / «Energy under control.»**
  (reemplaza a «Health, charge alarm»; decisión del usuario).
- `rootProject.name`, tema `Theme.Tensio`, canales `tensio_*`, prefs
  `tensio_prefs`, logcat `TensioBattery`, textos de privacidad/notificación.
- Desinstalada la app `com.emjapps.ignisbattery` del dispositivo e
  instalada la nueva (preferencias arrancan limpias, en defaults).

### Identidad visual del brand kit

- **Acento de marca** `brand_orange` **#FF7A24 (Voltage Orange)** en
  títulos, secciones, valores, SeekBars, interruptores, chips y botones
  (antes teal). Los colores semánticos de la batería **no cambian**:
  Power Green `#19D3A2` (cargando), Energy Cyan `#00B8D9`,
  Electric Amber `#FFB547`, Electric Coral `#FF5C68` — tal cual define
  el kit («acentos semánticos»).
- **Icono adaptativo** convertido de los SVG del kit
  (`android/adaptive_icon/*`): fondo negro AMOLED + T angular con
  degradado ámbar→naranja (`ic_launcher_background/foreground`), capa
  monocroma para iconos temáticos API 33+ (`mipmap-anydpi-v33`).
  `android:icon`/`roundIcon` añadidos al manifiesto. **Queda resuelta
  la decisión pendiente del icono** (recurso suministrado por el
  usuario; no se ha inventado ningún logo).

### Pantalla de ajustes (segunda pantalla, `SettingsActivity`)

- **Tope de carga** SeekBar 50–100 % (default 80), **Mínimo** 5–50 %
  (default 20), **Umbral de temperatura** 35–50 °C (default 40), con
  auto-guardado y **relación tope ≥ mínimo +5** (si un movimiento la
  rompe, se ajusta el otro control y su etiqueta).
- **6 interruptores** (tope, mínimo, completa, conectar, desconectar,
  temperatura) que gobiernan directamente el motor F2.
- **Sección Idioma:** chips ES/EN (el seleccionado en Voltage Orange).
- Cabecera «‹ Atrás», crédito `Designed by EMJ Apps`.

### Toggle de idioma ES/EN (sin tocar el sistema)

- `LocaleHelper`: guarda `app_language` ("es"/"en"; nulo = seguir al
  sistema) y envuelve el Context con `createConfigurationContext` en
  `attachBaseContext` de **MainActivity, SettingsActivity y
  BatteryMonitorService** (así las notificaciones también siguen el
  idioma de la app; sin AppCompat ni dependencias nuevas).
- Al tocar un chip: guarda la elección y `recreate()`.
  `MainActivity.onResume` detecta cambios de idioma y se recrea solo
  (sin bucle).
- Sin elección previa, la app sigue al idioma del sistema.

### Pantalla principal

- **Resumen de alertas** (se actualiza al volver de ajustes): umbrales
  vigentes + «Todas las alertas activas» o la lista de desactivadas.
- Accesos **Ajustes** y **Privacidad** (diálogo con el texto de
  privacidad).
- **Aviso de permiso** (solo Android 13+ sin `POST_NOTIFICATIONS`):
  explica que los avisos están desactivados y ofrece «Permitir avisos»
  (solicitud) o «Abrir ajustes de la app» tras la primera denegación
  (bandera `notif_asked`). Oculto en Android ≤12.

## Archivos afectados

Nuevos: `SettingsActivity.kt`, `LocaleHelper.kt`,
`drawable/bg_chip_selected.xml`, `drawable/ic_launcher_{background,foreground,monochrome}.xml`,
`mipmap-anydpi-v26/ic_launcher{,_round}.xml`,
`mipmap-anydpi-v33/ic_launcher{,_round}.xml`,
`layout/activity_settings.xml`.

Modificados: `build.gradle.kts`, `settings.gradle.kts`,
`AndroidManifest.xml`, `MainActivity.kt`, `BatteryMonitorService.kt`,
`NotificationHelper.kt`, `Prefs.kt` (+`APP_LANGUAGE`), `BatteryView.kt`,
`AlertEngine.kt`, `BootReceiver.kt`, `AlertEngineTest.kt`,
`activity_main.xml`, `colors.xml` (+`brand_orange`), `themes.xml`,
`strings.xml`/`strings-en.xml` (renombre + tagline + idioma),
`libs.versions.toml`, `README.md`, `docs/PRIVACIDAD.md`.

## Build y comandos

- `.\gradlew.bat test assembleDebug` → **BUILD SUCCESSFUL** (10/10
  tests unitarios del motor, sin cambios en su lógica).
- Instalación MIUI: primer intento `INSTALL_FAILED_USER_RESTRICTED`
  (toggle «Instalar vía USB» se reactiva por sesión USB); reintento →
  Success. `aapt dump badging`: `com.emjapps.tensio`,
  icono `res/mipmap-anydpi-v33/ic_launcher.xml`.

## Dispositivo

Redmi Note 9 Pro, Android 12, MIUI. Idioma del sistema: **EN**
(temporal, para las pruebas; la app quedó en `app_language=es`, su
elección propia — el usuario puede cambiarla en Ajustes → Idioma).

## Resultados de pruebas

| Prueba | Resultado |
|---|---|
| Navegación Principal → Ajustes (botón) | ✅ `SettingsActivity` en foco |
| SeekBars guardan valores (80/20/40) | ✅ verificado en `tensio_prefs.xml` |
| Relación tope ≥ mínimo+5 (clamps) | ✅ implementada; ajuste mutuo en los límites |
| Interruptores → motor | ✅ en F3 temprano (pre-renombre): tope apagado → `[]` a 85 %; reencendido → `TARGET(81)` con el valor venido de la UI |
| Toggle idioma EN→ES | ✅ chip tocado → `app_language=es` → UI recreada en español (árbol de accesibilidad: «‹ Atrás», «80 %»; captura en paisaje: «Ajustes», «Umbrales») |
| Toggle respeta elección propia vs sistema | ✅ con elección guardada, la app no sigue cambios del sistema |
| Resumen en principal (ES y EN) | ✅ «Tope80 % · Mínimo20 % · Temp40 °C / Todas las alertas activas» y «Limit80% · Low20% · Temp40 °C / All alerts enabled» |
| Aviso de permiso | ✅ oculto en Android 12 (no aplica); código listo para13+ |
| Icono adaptativo | ✅ en el cajón de apps: T naranja sobre negro, etiqueta «TENSIO Battery M...» |
| Alerta real al instalar | ✅ `ALERTAS: [TARGET(80)]` en el primer eval (batería real ~89 % >80 con preferencias limpias) — comportamiento esperado del motor |
| Servicio FGS | ✅ `isForeground=true`, canal `tensio_service` |
| Arranque tras reinicio | ⏳ código listo (`BootReceiver`), probar en F5 |

## Evidencias (`evidencias/`)

| Archivo | Contenido |
|---|---|
| `F3_main_EN_2026-12-23.png` | Principal en inglés: «Energy under control.», resumen EN, botones Settings/Privacy (reloj 23:46 = captura) |
| `F3_settings_EN_2026-12-23.png` | Ajustes en inglés con chip **English** seleccionado (23:46) |
| `F3_main_ES_v2_2026-12-24.png` | Principal en español a las 0:04 (fresca) |
| `F3_settings_ES_landscape_2026-12-24.png` | Ajustes en español («Atrás», «Umbrales», chips Idioma) — captura en paisaje, fresca (0:02) |
| `F3_icono_launcher_2026-12-23.png` | Icono TENSIO en el cajón de apps |
| `F3_ajustes_ES_2026-12-23.png`, `F3_ajustes_restaurados_ES_2026-12-23.png`, `F3_pantalla_principal_ES_2026-12-23.png` | Pantallas F3 de la etapa IGNIS (históricas) |

Se eliminaron capturas obsoletas mal etiquetadas (ver problemas 1).

## Problemas conocidos y observaciones

1. **`screencap` de MIUI devuelve frames congelados** (incluso con
   pantalla encendida y reloj del sistema desactualizado en el frame).
   Trabajo aplicado: verificar cada evidencia contra **reloj del frame +
   `mCurrentFocus` + árbol de accesibilidad (uiautomator)**; la
   **rotación forzada** desbloquea la composición (evidencia del
   ajuste ES en paisaje). Se purgaron capturas engañosas.
2. **Posible congelación visual tras `recreate()` de idioma en MIUI:**
   en un momento la ventana reportaba dibujada pero los píxeles
   mostraban la pantalla anterior; se resolvió con force-stop. Vigilar
   en F5 con prueba manual de usuario (cambiar idioma y comprobar que
   la pantalla responde al instante); si se confirma, sustituir
   `recreate()` por `finish()+startActivity()`.
3. **Nombres de canales congelados en su locale de creación**
   (limitación de Android): se crearon en español. Los textos de las
   notificaciones sí cambian de idioma con la app.
4. **Preferencias limpias tras el renombre:** la alerta de tope se
   disparó una vez al instalar (batería real sobre80 %) — esperado.
5. **Pendiente:** prueba de `POST_NOTIFICATIONS` en Android 13+
   (dispositivo no disponible), arranque tras reinicio, y carga real
   al100 %.
6. El **sistema del móvil sigue en inglés** (se cambió para las
   pruebas); la app usa su propia elección (es). Volver el sistema a
   español cuando quieras.

## Decisiones de fase (usuario)

Nombre **TENSIO Battery Monitor** · `applicationId`
`com.emjapps.tensio` · tagline del kit · identidad visual del kit
(acentos semánticos + icono adaptativo) · ajustes en segunda pantalla ·
toggle ES/EN dentro de la app.

## Siguiente paso

**F4 — Personalización:** sonidos/vibración por canal, voz e historial
local (solo funciones aprobadas), preferencias avanzadas. Requiere
aprobación del usuario.

## Autorizaciones

- ✅ F3 iniciada, renombre, tagline, brand kit: concedidos.
- ✅ Commits F1 (`213cfc5`) y F2 (`4726bee`).
- ❌ Commit de F3: pendiente de confirmación.
- ❌ Push, releases, web, publicación: **no** autorizados (prohibidos).
