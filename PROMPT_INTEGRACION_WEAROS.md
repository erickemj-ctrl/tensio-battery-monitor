# PROMPT — Integración Wear OS estilo TENSIO (móvil + reloj + instalador)

> **Objetivo de este documento**: describir cómo está hecha la integración Wear OS de
> TENSIO Battery Monitor y servir como *prompt/instrucciones* para replicarla en otro
> sistema (otra app Android) con la misma arquitectura: app de móvil + app de reloj,
> datos en vivo por Data Layer, alertas con pantalla que despierta, instalador del
> reloj sin PC y QA de render por comparación de imágenes.
>
> **Stack**: Kotlin · Android (minSdk 26 / targetSdk 34) · Wear OS 3+ ·
> Wear Watch Face API (Canvas) · Google Data Layer (Wearable) · sin dependencias de red.

---

## 1. Arquitectura general

```
┌─────────────────────────┐        Data Layer (BT/Wi-Fi)       ┌──────────────────────────┐
│  APP MÓVIL (app/)       │  /tensio/battery  (DataMap)        │  APP RELOJ (wear/)       │
│  · Monitor de batería   │ ─────────────────────────────────▶ │  · 54 esferas (Canvas)   │
│  · Alertas / widgets    │   level, charging, tempTenths,     │  · Alertas (2 paquetes)  │
│  · Instalador del reloj │   etaMin, etaTarget, alertStyle,   │  · AOD + hápticos        │
│    (ADB embebido)       │   timestamp                       │  · Fondo #000 AMOLED     │
└─────────────────────────┘                                    └──────────────────────────┘
```

**Decisiones clave (réplicas obligatorias):**

1. **Mismo `applicationId` en móvil y reloj** (p. ej. `com.emjapps.tensio`). Se
   distribuyen como **dos APK distintos** (una por form-factor). ⚠️ Pitfall conocido:
   si instalas el APK del reloj en un teléfono, reemplaza la app móvil (mismo package).
2. **Esferas en Kotlin + Canvas**, NO XML Watch Face Format (WFF): los kits de diseño
   son SMIL/SVG animados y solo el canvas procedural reproduce sus motion specs.
3. **Lienzo de referencia 450×450** con utilidades de escala (§4): toda la geometría se
   define en ese lienzo y se escala al dispositivo.
4. **Un solo canal de datos** (Data Layer) compartido por todas las esferas mediante un
   singleton (`FaceData`), no por esfera.
5. **El instalador vive en la app móvil** (cliente ADB embebido): el usuario instala la
   app del reloj «en un toque» sin PC.

---

## 2. Estructura de proyecto recomendada

```
proyecto/
├── app/                          # app móvil
│   └── src/
│       ├── main/                 # código de producción
│       ├── sideloadDebug/        # variante "sideload": embebe TENSIO-Wear.apk en assets/
│       └── play/                 # variante futura para Play (AAB con wear incluido)
├── wear/                         # app del reloj
│   └── src/
│       ├── main/
│       │   ├── assets/fonts/     # Manrope[wght].ttf (tipografía del kit, licencia OFL)
│       │   └── java/.../wear/    # esferas, alertas, repositorio Data Layer
│       └── debug/                # herramientas QA que exportan PNG (solo debug)
├── keystore/                     # firma local (FUERA de git)
└── docs/                         # web estática (GitHub Pages)
```

**Variantes de build** (`app/build.gradle`):
- `sideload` (debug/release): embeda `assets/TENSIO-Wear.apk` para instalarlo en el
  reloj por red local. Es la variante que se publica en GitHub Releases.
- `play` (futuro): para el bundle de Play Store (el wear viaja en el AAB).

---

## 3. Comunicación móvil → reloj (Data Layer)

### 3.1 Protocolo
- **Path**: `/tensio/battery` (un único DataMap; cambia el path por tu dominio).
- **Campos** (tipos explícitos):

| Campo | Tipo | Significado |
|---|---|---|
| `level` | Int | batería del móvil (0..100, −1 sin dato) |
| `charging` | Boolean | está cargando |
| `tempTenths` | Int | temperatura en décimas (327 = 32,7 °C) |
| `etaMin` | Int | minutos estimados al objetivo (−1 sin dato) |
| `etaTarget` | Int | objetivo de carga (85, 100…) |
| `alertStyle` | String | paquete de alertas elegido (`classic` / `signature`) |
| `ts` | Long | `System.currentTimeMillis()` del envío |

### 3.2 Lado móvil (emisor)
```kotlin
val req = PutDataMapRequest.create("/tensio/battery").apply {
    dataMap.putInt("level", level)
    dataMap.putBoolean("charging", charging)
    dataMap.putInt("tempTenths", tempTenths)
    dataMap.putInt("etaMin", etaMin)
    dataMap.putInt("etaTarget", target)
    dataMap.putString("alertStyle", style)
    dataMap.putLong("ts", System.currentTimeMillis())
}.asPutDataRequest().setUrgent()
Wearable.getDataClient(context).putDataItem(req)
```
- Envía **al cambiar** el estado y además con un **keepalive periódico** (p. ej. cada
  60 s) para que el reloj pueda detectar desconexión (§3.4).

### 3.3 Lado reloj (receptor) — singleton compartido
```kotlin
object FaceData {
    val phone: PhoneBattery? get() = repository?.latest
    @Volatile var lastPhoneDataMs: Long = 0L      // 0 = nunca
    const val STALE_MS = 5 * 60 * 1000L

    fun phoneStale(): Boolean {
        val t = lastPhoneDataMs
        return t == 0L || System.currentTimeMillis() - t > STALE_MS
    }
    // NUNCA "cargando" con dato caducado (bug real de TENSIO, ver §8)
    fun phoneCharging(): Boolean = phone?.charging == true && !phoneStale()

    fun attach(context: Context, onUpdated: () -> Unit) { /* crea el listener UNA vez */ }
    fun detach(onUpdated: () -> Unit) { /* quita callback */ }
}
```
- `PhoneBatteryRepository` escucha `DataClient.onDataChanged` + `onConnected` (para
  datos ya publicados) y notifica a los renderers (`invalidate()` de la esfera).
- **Regla de honestidad**: sin dato → mostrar «-»; dato caducado → última lectura
  marcada como tal (evento STALE), nunca datos inventados.

### 3.4 Detección de desconexión (STALE)
- Si `now - lastPhoneDataMs > 5 min` → el dato está caducado.
- Acciones: (a) lanzar aviso «Última lectura» una vez, (b) `charging = false` efectivo
  en todos los renderers vía `phoneCharging()`, (c) UI con marca de stale.

### 3.5 Eventos del reloj → usuario (nativos, sin móvil)
- **WATCH_LOW**: vigila `ACTION_BATTERY_CHANGED` del propio reloj; alerta al cruzar
  20 % y 10 % (rearmar por encima de 25 %).
- **STALE**: ver arriba. Ambos con háptico diferenciado.

---

## 4. Esferas: motor de render (Canvas)

### 4.1 Base
- `BaseFaceService : WatchFaceService` → `createRenderer()` devuelve tu `FaceRenderer`
  (de `androidx.wear.watchface`), que implementa `drawNormal(ctx)` y `drawAod(ctx)`.
- **Fase de animación por reloj monotónico**: `SystemClock.uptimeMillis()/1000f` (nunca
  `System.currentTimeMillis()`: los saltos de reloj rompen la animación).
- **Ritmo vivo**: multiplicador ×2 sobre los ciclos del motion spec (conservando los
  ratios idle: ondas ×1.8, rotaciones ×2.4; *charging* ×1). Refresco: 30 fps series
  animadas / 20 fps series densas.

### 4.2 Escalado (utilidad `Ctx`)
```kotlin
class Ctx(val canvas: Canvas, val bounds: Rect, val zdt: ZonedDateTime) {
    val s = minOf(bounds.width(), bounds.height()).toFloat()
    val f = s / 450f                       // escala desde el lienzo 450×450
    val cx = bounds.exactCenterX(); val cy = bounds.exactCenterY()
    fun px(v: Float) = v * f               // tamaños/radios
    fun X(v: Float) = cx + (v - 225f) * f  // coordenadas X del lienzo 450
    fun Y(v: Float) = cy + (v - 225f) * f  // coordenadas Y del lienzo 450
}
```
Toda la geometría de los kits (SVG de referencia) se transcribe en coordenadas 450.

### 4.3 Identidad visual (`FaceStyle`)
- Paleta fija (negro, champagne, semánticos de nivel: coral/ámbar/naranja/cian/verde).
- `textPaint(size, color, letterSpacing)` unificado → **tipografía del kit incrustada**:

```kotlin
// wear/src/main/assets/fonts/Manrope.ttf  (OFL, ~160 KB variable)
fun initTypeface(context: Context) {
    kitType = runCatching { Typeface.createFromAsset(context.assets, "fonts/Manrope.ttf") }.getOrNull()
}
val TYPE: Typeface get() = kitType ?: Typeface.create("sans-serif", Typeface.NORMAL)
```
- Se inicializa en `FaceData.attach()` (todas las esferas) y en las herramientas QA.
- **Lección TENSIO**: el 80 % de la diferencia «no se parece a la imagen» era la
  tipografía (Manrope vs sans del sistema). Incrusta SIEMPRE la fuente del kit.

### 4.4 Técnicas de material (para que «se parezcan a las imágenes»)
| Efecto | Técnica |
|---|---|
| Metal bruñido con luz direccional | `SweepGradient` (9 paradas: champán arriba-izq → bronce abajo-der) |
| Bisel cóncavo | `RadialGradient` con bordes en sombra (alpha ~0x77 → 0 → 0x66) |
| Cepillado | trazos radiales con alpha modulado por `cos(ángulo − ángulo de luz)` |
| Cristal facetado | teselado de triángulos alternos (grandes al centro + pequeños hacia fuera) + aristas claras |
| Cromo | bandas de especular blancas (arcos con `LinearGradient` transparente→blanco) + costuras oscuras |
| Fluido profundo | degradado base→accento que llega al oscuro al 62 % + cresta clara + velo de legibilidad |
| Volúmenes de mecanismos | degradados por elemento (raíz clara → punta oscura), doble línea en vastagos, bujes con `RadialGradient` |

### 4.5 Super AMOLED
- Todo fondo y disco a **`#000000` puro** (píxeles apagados = ahorro real).
- En AOD: máx. 3 colores (negro/blanco/semántico) según la rubrica del proyecto.

---

## 5. Alertas en el reloj + pantalla que despierta

### 5.1 Estructura
- `FaceAlert` (singleton): `trigger(context, type, value, percent)` dibuja el overlay
  sobre la esfera activa (550 ms de entrada), vibra según el evento y llama a
  `wakeScreen()`.
- **Paquetes de diseño** (elegibles desde el móvil, campo `alertStyle`):
  - `classic` → `SmartAlertRenderer` (6 avisos).
  - `signature` → `SignatureAlerts` (8 diseños premium).

### 5.2 Encendido de pantalla — EL PATRÓN CORRECTO (aprendido a fuego)
1. ❌ `startActivity()` desde segundo plano: Android lo bloquea (restricción BAL).
2. ❌ `WakeLock SCREEN_BRIGHT_WAKE_LOCK or ACQUIRE_CAUSES_WAKEUP`: requiere permiso de
   sistema; no enciende la pantalla en dispositivos modernos.
3. ✅ **Notificación con `setFullScreenIntent(pi, true)`** (patrón de despertadores):
   el sistema enciende la pantalla y lanza tu actividad aunque la app esté en segundo
   plano.

**Requisitos (aquí estuvo el bug real de TENSIO):**
```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.USE_FULL_SCREEN_INTENT" />
```
> ⚠️ **Android 13+ descarta en silencio las notificaciones sin `POST_NOTIFICATIONS`**:
> la vibración llega (va por `Vibrator`) pero el full-screen intent NUNCA se dispara y
> la pantalla no se enciende. Sin este permiso el mecanismo completo está muerto.

**Implementación:**
```kotlin
val pi = PendingIntent.getActivity(context, 0,
    Intent(context, AlertWakeupActivity::class.java).addFlags(FLAG_ACTIVITY_NEW_TASK),
    FLAG_UPDATE_CURRENT or FLAG_IMMUTABLE)
val ch = NotificationChannel(WAKE_CHANNEL, "…", IMPORTANCE_HIGH).apply {
    setSound(null, null); enableVibration(false)   // el sonido/vibración los pone tu lógica
}
nm.createNotificationChannel(ch)
nm.notify(ID, Notification.Builder(context, WAKE_CHANNEL)
    .setSmallIcon(R.drawable.ic_alert)
    .setCategory(Notification.CATEGORY_ALARM)
    .setFullScreenIntent(pi, true)
    .setAutoCancel(true).build())
```
`AlertWakeupActivity` (cierra al tocar o a los ~9.5 s):
```kotlin
setTurnScreenOn(true); setShowWhenLocked(true)
window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
```
La notificación se retira al cerrar la alerta (`nm.cancel(ID)`).

---

## 6. Instalador del reloj desde el móvil (sin PC)

### 6.1 Piezas
- **Cliente ADB embebido** en la app móvil (`libadb.so` vía JNI + protobuf). Expone
  `runAdb(context, args: List<String>): String`.
- El APK del reloj viaja embebido en `assets/TENSIO-Wear.apk` (variante sideload).
- **UI de un toque**: campos «IP» (persistida) + «Puerto» (cambia por sesión) +
  «Puerto de pareo + código de 6 dígitos» (solo la primera vez). Todo persistido en
  `SharedPreferences` con migración de formatos antiguos.

### 6.2 Cadena del botón «Parear e instalar»
```
1. adb pair   IP:PUERTO_PAREO  CODIGO        (solo si hay código; el código caduca rápido)
2. adb connect IP:PUERTO_CONEXION
3. adb -s IP:PUERTO install -r <apk extraído de assets>
4. auto-reparación: si UPDATE_INCOMPATIBLE / INSTALL_FAILED_VERSION_DOWNGRADE
   → adb uninstall + install de nuevo (cambio de firma debug↔release)
5. permisos automáticos:
   adb shell pm grant <pkg> android.permission.POST_NOTIFICATIONS
   adb shell cmd appops set <pkg> USE_FULL_SCREEN_INTENT allow
6. prueba de encendido:
   adb shell am start -n <pkg>/.AlertWakeupActivity
   adb shell "dumpsys power | grep mWakefulness"      → debe decir Awake
```
> Nota: Wear OS moderno usa **dos puertos distintos** (pareo ≠ conexión) y el código de
> pareo caduca en segundos. Si `pair` da timeout pero `connect` funciona, es que ya
> estaba pareado: continuar igualmente.

### 6.3 Distribución
- GitHub Releases con APK firmados + **SHA-256 publicado** en la descripción.
- La app móvil puede «Guardar APK del reloj en Descargas» (MediaStore) para
  transferencias manuales.

---

## 7. QA: verificación por render y comparación

### 7.1 Herramientas (módulo `debug` del wear)
- `FacesPreviewActivity`: renderiza cada esfera con **datos congelados** (75 % móvil /
  68 % reloj / hora del kit / t = 3,5 s) en un bitmap 450×450 y exporta PNG a
  `getExternalFilesDir()/faces/`.
- `AlertsPreviewActivity`: exporta los diseños de alerta (`classic_*` y `sig_*`).
- `WearVerifyActivity` / `WidgetPreviewActivity`: diagnóstico y widgets.

### 7.2 Pipeline de comparación («cara por cara»)
1. Renderizar en dispositivo real (el canvas de escritorio no reproduce el pipeline).
2. `adb pull` de los PNG.
3. Montaje **referencia | render** lado a lado (basta con System.Drawing/ffmpeg/ImageMagick).
4. Revisar MATERIAL primero (color, luz, sombras, textura), tipografía después.
5. Ajustar parámetros → re-render → comparar. Documentar el techo cuando la referencia
   sea un render artístico (la metrica SSIM tiene techo por tipografía: 0,85–0,94).
6. La comparación se guarda como **evidencia versionada** (p. ej. `evidencias/`).

### 7.3 Trucos de automatización (sin UI en el móvil)
- Disparar estados: `adb shell dumpsys battery set ac/level/status/temp` + `reset`.
- Navegar con `uiautomator dump` + `input tap` sobre coordenadas del árbol.
- Preferencias: `run-as <pkg>` sobre `shared_prefs/*.xml` (ojo: `-replace` de PowerShell
  es case-insensitive; usar `.Replace()` de .NET).
- El teléfono pierde el foco/bloquea: `input keyevent KEYCODE_WAKEUP` +
  `wm dismiss-keyguard` (si hay PIN, hace falta interacción humana).

---

## 8. Pitfalls documentados (no cometerlos)

1. **`POST_NOTIFICATIONS` obligatorio** desde Android 13 o el full-screen intent muere en
   silencio (síntoma: vibra pero no enciende). *Este fue el bug nº 1 de TENSIO.*
2. **BAL**: no se pueden lanzar actividades desde segundo plano; usa full-screen intent.
3. **Mismo package en móvil y reloj**: el APK del reloj instalado en un teléfono
   reemplaza la app móvil (y viceversa durante el QA).
4. **`charging` congelado**: al desconectar el móvil, el último dato se queda «cargando»
   para siempre. Usa `phoneStale()` en TODOS los pintores de estado (TENSIO tenía
   esferas que dibujaban «CARGANDO» incondicionalmente).
5. **Tipografía**: sin la fuente del kit, nada se parece a las imágenes. Incrústala.
6. **Fondos**: los negros «casi negros» (0x04-0x0A) no son AMOLED; usa `#000000`.
7. **Gradientes SweepGradient**: el constructor con arrays NO acepta `TileMode`
   (solo el de dos colores); los literales hex > 0x7FFFFFFF son `Long` en Kotlin
   (añadir `.toInt()`).
8. **Robolectric NATIVE no funciona en Windows** para este QA: renderiza en dispositivo.
9. **Tipos de datos del DataMap**: usa tipos explícitos (`putInt` vs `putLong`) y
   versiona tus campos; los `DataMap` vacíos/erróneos generan defaults silenciosos.
10. **Wear OS 3+ (API 28+)**: `setBitmap(bitmap, crop, allowBackup, which)` para
    wallpapers; `WallpaperManager` necesita permiso `SET_WALLPAPER` declarado.

---

## 9. Checklist de réplica paso a paso

- [ ] **1. Proyecto**: módulos `app` + `wear`, mismo `applicationId`, variantes
      `sideload` (embed `TENSIO-Wear.apk` en assets) y `play`.
- [ ] **2. Data Layer**: path propio, DataMap con schema versionado, emisor en el móvil
      (cambio + keepalive 60 s), singleton receptor en el wear con `STALE_MS = 5 min`.
- [ ] **3. Motor de esferas**: `BaseFaceService` + `FaceRenderer` (drawNormal/drawAod),
      `Ctx` de escala 450, tiempo monotónico, fps 20–30, paleta `FaceStyle`.
- [ ] **4. Fuente del kit**: `assets/fonts/*.ttf` + `initTypeface()` en `attach()`.
- [ ] **5. Diseños**: transcribe la geometría de los SVG en coords 450; materiales con
      SweepGradient/RadialGradient/trazos modulados (§4.4).
- [ ] **6. Super AMOLED**: fondos `#000000`; AOD con ≤3 colores.
- [ ] **7. Alertas**: singleton `trigger(type, value, pct)` + overlays por paquete +
      hápticos por evento + eventos WATCH_LOW/STALE.
- [ ] **8. Wake**: `POST_NOTIFICATIONS` + `USE_FULL_SCREEN_INTENT` en el manifest,
      notificación `CATEGORY_ALARM` + `setFullScreenIntent`, `AlertWakeupActivity`
      (turn-screen-on + show-when-locked), cancelar notificación al cerrar.
- [ ] **9. Instalador**: cliente ADB embebido, UI IP/puerto/código persistida, cadena
      pair→connect→install→auto-repair→`pm grant`→`appops`→prueba de encendido.
- [ ] **10. QA**: previews que exportan PNG con datos congelados, pipeline
      referencia|render, evidencias versionadas, techo SSIM documentado.
- [ ] **11. Limpieza**: R8 en release, assets comprimidos (voces 64 kbps), APKs
      firmados con SHA-256 publicado.
- [ ] **12. Copy honesto**: «-» sin dato, ETA «-» sin estimación, porcentajes/claims
      siempre verificables.

---

## 10. Mapa de código de referencia (TENSIO)

| Archivo | Rol |
|---|---|
| `wear/.../FaceCommon.kt` | `FaceData` (datos + stale) y `FaceStyle` (paleta, tipografía, `Ctx`) |
| `wear/.../PhoneBatteryRepository.kt` | receptor Data Layer |
| `wear/.../TensioWatchFaceService.kt` | `BaseFaceService` (helpers `timeText`, paints) |
| `wear/.../TensioFaces*.kt` | las 54 esferas por colección |
| `wear/.../RealFluid.kt` | motor de fluidos compartido (`FluidData`, materiales) |
| `wear/.../FaceAlert.kt` | trigger + hápticos + `wakeScreen()` + eventos |
| `wear/.../AlertWakeupActivity.kt` | pantalla que despierta |
| `wear/.../SmartAlertRenderer.kt` / `SignatureAlerts.kt` | paquetes de alerta |
| `wear/src/debug/.../FacesPreviewActivity.kt` | QA: render → PNG |
| `app/.../WatchSync.kt` | emisor Data Layer (incluye `alertStyle`) |
| `app/.../WatchActivity.kt` + `WatchInstaller` | instalador un-toque (ADB embebido) |
| `app/.../AlertsActivity.kt` | menús (popup, animación, paquete de alertas del reloj) |

---

*Documento generado a partir de la implementación real de TENSIO (v2.3, dic-2026),
verificada en Pixel 7 Pro + Galaxy Watch 4 (Wear OS). Úsalo como prompt para replicar
la integración en otro sistema ajustando paths, package y paleta.*
