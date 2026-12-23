# Informe Aurora Charge — F1: Base técnica

> **Nota posterior (mismo día):** el producto pasó a llamarse
> **IGNIS battery** (`applicationId` `com.emjapps.ignisbattery`,
> subtítulo `Health, charge alarm`) por decisión del usuario. Este
> informe conserva los nombres tal como estaban cuando se ejecutó la F1.
> El cambio completo está documentado en el informe de F2.

**Fecha:** 2026-12-23 · **Fase:** F1 de 5 · **Estado:** ✅ completada

## Objetivo

Crear la estructura del proyecto Android, configuración Gradle, recursos
ES/EN, manifiesto mínimo sin permisos y lectura del estado de batería,
con evidencia de valores reales en un dispositivo físico.

## Cambios realizados

- Nuevo proyecto en `C:\Users\erick\Desktop\Aurora battery charger`
  (nombre de carpeta indicado por el usuario; `rootProject.name` =
  `Aurora Charge`).
- Stack idéntico al verificado en la familia Aurora: AGP 9.5.3,
  Kotlin 2.4.21, Gradle 9.6.0 (wrapper), JDK 21, core-ktx 1.19.1.
- `applicationId`/namespace: `com.emjapps.auroracharge` (cambiable antes
  de publicar; propuesta no objetada por el usuario).
- `minSdk 26`, `targetSdk 36`, `compileSdk 37` (decisiones del usuario).
- UI clásica Activities + XML (decisión del usuario; sin Compose).
- Pantalla única oscura estilo aurora: porcentaje grande, estado,
  fuente, temperatura, salud, voltaje, tecnología, aviso honesto de
  origen del dato y crédito `Designed by EMJ Apps`.
- Receiver de `ACTION_BATTERY_CHANGED` registrado en `onStart` y
  desregistrado en `onStop` (eventos del sistema, sin polling, sin
  servicios en segundo plano).
- Cadenas completas en ES (`values/`) e EN (`values-en/`).
- Sin `android:icon` a propósito: el icono es decisión pendiente 6 del
  usuario (no se inventa ni redibuja ningún logo).
- Documentación: `README.md`, `LICENSE` (Apache-2.0 copiado y
  verificado), `docs/PRIVACIDAD.md`.

## Archivos afectados

```
settings.gradle.kts, build.gradle.kts, gradle.properties, .gitignore,
local.properties, gradle/libs.versions.toml, gradle/wrapper/*, gradlew*,
LICENSE, README.md, docs/PRIVACIDAD.md,
app/build.gradle.kts, app/proguard-rules.pro,
app/src/main/AndroidManifest.xml,
app/src/main/java/com/emjapps/auroracharge/MainActivity.kt,
app/src/main/res/layout/activity_main.xml,
app/src/main/res/values/{strings,colors,themes}.xml,
app/src/main/res/values-en/strings.xml
```

No se ha modificado ningún archivo de Aurora Ring, Aurora NotiVault ni
Aurora Notificaciones.

## Build y comandos

- `.\gradlew.bat assembleDebug` → **BUILD SUCCESSFUL** (1m 32s).
  Warnings AGP 10 (builtInKotlin/newDsl) documentados, iguales a los de
  la familia Aurora.
- APK: `app\build\outputs\apk\debug\app-debug.apk`, 2511,3 KB.
- `aapt dump permissions` → **sin permisos de usuario**; único
  `uses-permission` es `com.emjapps.auroracharge.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`
  (permiso interno generado por androidx para el receiver registrado en
  runtime). **No se declara `INTERNET`.**
- `aapt dump badging` → `minSdk 26`, `targetSdk 36`, versionName 0.1.0,
  label `Aurora Charge`.
- `adb install -r` → éxito (tras activar «Instalar vía USB» en MIUI;
  primer intento falló con `INSTALL_FAILED_USER_RESTRICTED`).

## Dispositivo

- **Redmi Note 9 Pro** (joyeuse), Android 12 (SDK 31), MIUI.
- Sin Pixel disponible en esta fase (QA multi-dispositivo queda para F5).

## Resultados y evidencias

Evidencias en `evidencias/` (carpeta ignorada por git, no publicar):

| Prueba | Resultado | Evidencia |
|---|---|---|
| Valores reales coinciden con el sistema | ✅ Ejecutada | `F1_estado_real_2026-12-23.png`: 33 %, Cargando, AC, 36,2 °C, Buena, 3596 mV, Li-poly = `dumpsys battery` |
| Cotejo app ↔ sistema (17:50) | ✅ Ejecutada | `F1_cotejo_sistema_vs_app_2026-12-23.png`: 31 %, Charging, AC charger, 34,8 °C, Good, 3753 mV, Li-poly = `dumpsys battery` exacto |
| Idioma EN | ✅ Ejecutada | `F1_estado_EN_2026-12-23.png`: UI completa en inglés con sistema `en-US` |
| Idioma ES | ✅ Ejecutada | `F1_estado_real_2026-12-23.png` (ES por defecto) |
| Reversión ES tras prueba EN | ✅ Ejecutada | `F1_estado_ES_reversion_2026-12-23.png`: UI en español, 31 %, 36,3 °C, 3839 mV = `dumpsys battery` exacto (reloj 17:55 coincide con el dispositivo) |
| Batería animada (spec ChargingBattery v1.0) | ✅ Ejecutada | `F1_bateria_spec_v1_2026-12-23.png`: relleno al 32 % = level 32, 33,9 °C = 339, 3836 mV = `dumpsys battery` exacto; rayo + glow visibles |
| Entrada/salida sin excepciones | ✅ Ejecutada | logcat sin `FATAL`/`AndroidRuntime` al abrir, salir (HOME) y relanzar |
| Desconexión/conexión de cargador | ✅ Ejecutada (observación del usuario) | El usuario desconectó y reconectó el alimentador con la app abierta y confirmó que el estado cambió en pantalla. No quedó registro automático: al ser un cable único, al desenchufarlo cae adb y el monitor perdió la transición. |
| Actualización en vivo sin reiniciar | ✅ Ejecutada | Entre capturas consecutivas la app pasó de 33 %/36,2 °C a 30 %/38,2 °C y luego 31 %/34,8 °C sin reiniciar el proceso |
| Cero permisos de usuario | ✅ Ejecutada | `aapt dump permissions` + `dumpsys package` |
| Instalación/lanzamiento en MIUI | ✅ Ejecutada | Instalada, icono en launcher, arranque correcto |

## Problemas conocidos y observaciones

1. **MIUI `INSTALL_FAILED_USER_RESTRICTED`:** requiere activar
   «Instalar vía USB» (Opciones para desarrollador). Documentado para
   futuras instalaciones.
2. **Prueba de cargador no automatizable:** con un solo cable USB, la
   desconexión corta adb. En F2 se repetirá la prueba con transiciones
   registradas desde la propia app (logs locales de eventos) o con el
   cargador de pared independiente del cable de datos.
3. **Sobrescritura de foco:** mientras se probaba, el usuario usaba
   NotiVault en el mismo dispositivo; varias capturas recogieron su
   pantalla. Las capturas válidas de Aurora Charge están verificadas
   contra `mCurrentFocus` y `dumpsys battery`.
4. **NotiVault crasheado:** se observó diálogo «Application Error:
   com.auroranotification.notivault» (prueba del usuario, ajeno a este
   proyecto; no se modificó NotiVault).
5. **Ventana flotante de Aurora Ring** (`com.auroranotification.ring`)
   visible sobre la pantalla: ajena a Aurora Charge.
6. **Warnings de deprecación AGP 10** (`android.builtInKotlin=false`,
   `android.newDsl=false`): mismos que la familia Aurora; revisar al
   migrar a AGP 10.
7. **Sin icono propio:** el launcher muestra el icono por defecto del
   sistema hasta que el usuario apruebe el recurso original.
8. **`screencap` devolvió frames obsoletos** en varias capturas de MIUI
   (p. ej. un frame anterior al cambio de idioma). Las evidencias
   válidas se verificaron contrastando reloj del frame, `mCurrentFocus`
   y valores de `dumpsys battery` en el mismo comando. Repetir esta
   verificación en fases futuras.

## Decisiones confirmadas en esta fase

minSdk 26 · MVP esencial sin extras (sin historial, sin voz, sin tiempo
restante) · objetivo por defecto 80 % (se configura en F2/F3) · UI XML
clásica · carpeta `Desktop\Aurora battery charger`.

## Ampliación autorizada por el usuario: batería `ChargingBattery v1.0`

El usuario aprobó la F1 y aportó un spec JSON de batería animada para la
pantalla. Implementado en `BatteryView.kt` (vista personalizada):

- Cuerpo 112×190 dp, radio 22, borde 4 dp `#30343B`, terminal superior
  34×10 dp; interior `#15191D`.
- Relleno bottom→top con el **porcentaje real** del sistema
  (`fill_level_source: actual_battery_percentage`). *Interpretación:* los
  valores `start_level: 15 / end_level: 85` del bloque de animación se
  descartan como mockup decorativo — dibujar un nivel distinto del real
  violaría el principio 4 (alertas honestas).
- `smooth_fill`: 1800 ms ease-in-out hacia el nivel real; sin animación
  de relleno cuando no carga (`animate_only_when_charging`).
- Rayo blanco de 48 dp con glow `#19D3A2` (intensity 0.25) y pulso de
  2200 ms **solo mientras carga**; oculto al 100 % o sin cargar.
- Estado completo: relleno `#42D66B` al 100 % o `BATTERY_STATUS_FULL`.
- Palette de bajo nivel: ≤20 % `#FFB547`, ≤10 % `#FF5C68`;
  descargando `#00B8D9`.
- Texto: porcentaje 42 sp bold blanco formato `{percentage}%`, estado
  15 sp `#A0A7B0` con los 3 textos del spec (ES/EN).
- Fondo de pantalla `#000000` (AMOLED) y tarjeta `#15191D` según spec.
- Accesibilidad: `contentDescription` con porcentaje en tres variantes
  (cargando/completa/no cargando), textos en sp (escala de fuente
  respetada), contraste AA.
- Consumo: animaciones pausadas con `onWindowVisibilityChanged` cuando
  la ventana no es visible; canceladas al desacoplar la vista.

Pendiente de verificación (sin forma de simular en esta fase): colores
de bajo nivel (≤20/≤10 %), estado al 100 % y pulso en movimiento — el
pulso y el glow son observables en vivo en el dispositivo; los umbrales
se verificarán en F2/F5 con niveles reales o en las pruebas de alertas.

## Requisitos nuevos recibidos del usuario (para F2)

1. **Tope de carga:** el usuario fija un porcentaje máximo (p. ej.
   80 %); al alcanzarlo, la app le recordará que ya llegó al tope.
2. **Mínimo de batería:** el usuario fija un porcentaje mínimo (p. ej.
   20 %); al alcanzarlo, la app le recordará que debe cargar.

Ambos encajan con las funciones «alerta objetivo» y «batería baja» del
MVP y se implementarán en el motor de alertas de F2, sujetos a su
aprobación explícita.

## Siguiente paso

**F2 — Motor de alertas:** umbrales (objetivo 80 % por defecto, batería
baja, temperatura), conexión/desconexión, carga completa, prevención de
alertas repetidas, notificaciones con canales y permiso
`POST_NOTIFICATIONS` (Android 13+). Requiere aprobación del usuario para
iniciar.

## Autorizaciones

- ✅ Crear proyecto y escribir F1: concedida por el usuario.
- ❌ Git init/commit: **no** autorizado aún.
- ❌ Push, releases, web, publicación: **no** autorizados (prohibidos).
