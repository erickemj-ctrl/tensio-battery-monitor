# TENSIO Battery Monitor — Tu energía bajo control

[![Web](https://img.shields.io/badge/Web-TENSIO%20Oficial-e79b77?style=flat-square)](https://erickemj-ctrl.github.io/tensio-battery-monitor/)
[![Descargar APK](https://img.shields.io/badge/Descargar-APK%20v2.0-ff6b00?style=flat-square)](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases/download/v2.0/TENSIO-v2.0.apk)
[![Descargas](https://img.shields.io/github/downloads/erickemj-ctrl/tensio-battery-monitor/total?style=flat-square&label=Descargas&color=42d66b)](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases)
[![Ko-fi](https://img.shields.io/badge/Ko--fi-Support%20Us-29b6d8?style=flat-square)](https://ko-fi.com/emjapps)
[![Tests](https://img.shields.io/badge/Tests-38%20en%20verde-42d66b?style=flat-square)](docs/informes)
[![License](https://img.shields.io/badge/License-Apache%202.0-282d30?style=flat-square)](LICENSE)

**Web oficial:** https://erickemj-ctrl.github.io/tensio-battery-monitor/ · **Feedback:** https://t.me/+aqNAxPRv4L0wZWIx · **Apoya:** https://ko-fi.com/emjapps

**Tu energía bajo control.**

Aplicación Android de EMJ Apps: muestra el estado de la batería que
Android expone al sistema y emite alertas configurables por tope de
carga, mínimo de batería, carga completa, conexión/desconexión y
temperatura — también con la app cerrada.

- **Tagline:** `Tu energía bajo control.` / `Energy under control.`
- **Identidad:** brand kit TENSIO (Voltage Orange `#FF7A24` +
  acentos semánticos; icono adaptativo de la T angular)
- **Crédito:** `Designed by EMJ Apps`
- **Estado:** Publicado — repo público, web oficial en GitHub Pages y
  APK v1.0 firmado en Releases (24 dic 2026).
- **Historia del nombre:** Aurora Charge → IGNIS battery → **TENSIO
  Battery Monitor** (decisiones del usuario; `applicationId`
  `com.emjapps.tensio`).
- **Diseño:** línea visual del brand kit TENSIO; el home sigue el
  mockup «Inicio» (gauge circular, pill, ETA, tarjetas, próximo aviso,
  sesión, barra de5 pestañas). Resto de páginas: una a una.

## ⬇️ Descarga — APK v2.0 (móvil + reloj)

**[Descargar TENSIO-v2.0.apk](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases/download/v2.0/TENSIO-v2.0.apk)** (móvil) · **[TENSIO-Wear-v2.0.apk](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases/download/v2.0/TENSIO-Wear-v2.0.apk)** (reloj)
· [Notas de la release](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases/tag/v1.0)
· [Todas las releases](https://github.com/erickemj-ctrl/tensio-battery-monitor/releases)

| | |
|---|---|
| Versión | 2.0 (24 dic 2026) — móvil + reloj |
| Tamaño | 9,6 MB (móvil) · 5,1 MB (reloj) |
| Requisitos | Android 8.0+ · Wear OS 3+ (Galaxy Watch 4) |
| Firma | EMJ Apps (keystore de release local) |
| SHA-256 | `4a5b1362258157f00697cd11f2cffd28cd64c24a1ff5f177f85fabf7bac18595 (móvil) · 8680c6a1c2424e813a21befc116cc3bf3c9b04421950a1b66c94c1e34c1e8563 (reloj)` |

**Instalación:** descarga el APK y ábrelo; permite la instalación de
orígenes desconocidos (Ajustes → Aplicaciones → Acceso especial →
Instalar apps desconocidas) y vuelve a desactivarla después.
Verificable con Play Protect o VirusTotal — la app **no pide permiso
de red**.

## Principios

1. **Privacidad primero:** datos y preferencias en el dispositivo.
2. **Sin conexión por defecto:** la app no declara `INTERNET`.
3. **Sin cuentas, backend, anuncios ni telemetría.**
4. **Alertas honestas:** se explica qué detecta Android y qué depende
   del fabricante o del sistema.
5. **Consumo moderado:** eventos del sistema, sin sondeos frecuentes.
6. **Accesibilidad:** contraste, texto adaptable y TalkBack.
7. **Bilingüe:** ES/EN en todas las cadenas visibles.
8. **Código abierto:** Apache-2.0 (ver `LICENSE`).

> TENSIO Battery Monitor informa y alerta; **no** controla el circuito
> de carga ni promete protección física de la batería.

## Compilación

Requisitos: JDK 21, Android SDK (compileSdk 37), `local.properties` con
`sdk.dir`.

```powershell
.\gradlew.bat assembleDebug
```

APK resultante: `app\build\outputs\apk\debug\app-debug.apk`

Instalar con el dispositivo conectado (depuración USB activa):

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Estructura

```
app/src/main/java/com/emjapps/tensio/       Código Kotlin (F1–F3)
app/src/main/res/values/                      Cadenas ES (idioma por defecto)
app/src/main/res/values-en/                   Cadenas EN
docs/PRIVACIDAD.md                            Permisos y privacidad
docs/informes/                                Informes de fase
evidencias/                                   Capturas y pruebas locales (no publicar)
```

## Decisiones de la F1

| Decisión | Valor |
|---|---|
| `applicationId` | `com.emjapps.tensio` (nombre visible: **TENSIO Battery Monitor**) |
| `minSdk` | 26 (Android 8.0) |
| `targetSdk` | 36 |
| `compileSdk` | 37 |
| UI | Activities + XML (sin Compose) |
| Permisos | Sin `INTERNET`; F2 añade `POST_NOTIFICATIONS` (runtime en 13+), `RECEIVE_BOOT_COMPLETED` y los del servicio en primer plano |
| Icono | ✅ Icono adaptativo del brand kit (T angular, `mipmap-anydpi-v26/v33`) |

## Estado de la pantalla

Pantalla única con la batería animada del spec `ChargingBattery v1.0`
(vista `BatteryView`): relleno con el porcentaje real del sistema, rayo
con glow solo al cargar, estado completo en verde al 100 %, porcentaje
(42 sp), estado y fuente, tarjeta de datos del sensor (temperatura,
salud, voltaje, tecnología), **resumen de alertas activas**, accesos a
Ajustes y Privacidad, aviso honesto y crédito.

## Ajustes (F3)

Segunda pantalla con SeekBars de tope (50–100 %, default80), mínimo
(5–50 %, default20) y temperatura (35–50 °C, default40), 6
interruptores de alerta, **selector de idioma ES/EN** (la app tiene su
propio idioma; no hay que cambiar el sistema) y auto-guardado.

## Fases

- **F1 — Base técnica** ✅ estructura, Gradle, recursos ES/EN, manifiesto
  mínimo, lectura del estado de batería y batería animada (spec
  ChargingBattery v1.0).
- **F2 — Motor de alertas** ✅ tope de carga (80 % por defecto), mínimo
  de batería (20 %), carga completa, conexión/desconexión, temperatura
  (40 °C), anti-repeticiones, 6 canales de notificación ES/EN y
  **servicio en primer plano** (`BatteryMonitorService`) para que las
  alertas funcionen con la app cerrada — Android 8+ no entrega
  `BATTERY_CHANGED` a receivers del manifiesto. 10 tests unitarios +
  batería de pruebas en dispositivo (ver informe F2).
- **F3 — Interfaz** ✅ pantalla de ajustes (umbrales + interruptores +
  idioma), resumen de alertas, accesos Ajustes/Privacidad, aviso de
  permiso 13+, **renombre a TENSIO Battery Monitor**, identidad del
  brand kit (Voltage Orange + icono adaptativo) y toggle ES/EN interno
  (ver informe F3).
- **F3b — Rediseño del home** ✅ home fiel al mockup TENSIO:
  `RingGaugeView` (escala + arco semántico), pill de estado, ETA con
  ritmo observado, tarjetas de temperatura/voltaje, próximo aviso,
  sesión actual con historial local listo, y barra de5 pestañas
  (Inicio/Ajustes reales; Historial/Alertas/Datos «próximamente»).
 12 tests nuevos de SessionTracker (ver informe F3b).
- **F3c — Segunda variante de home** ✅ variante «Batería»
  (hero con batería vertical + marcas, rejilla con **corriente
  instantánea**, fuente y tarjeta de estimación) seleccionable desde
  **Ajustes → Estilo de inicio** (Anillo/Batería) — ver informe F3c.
- **Páginas del proyecto (una a una)** ✅ **Historial** (mockup
  premium `05_history.svg`: resumen semanal + sesiones con anillo de
  progreso; **filtro por día** con el botón calendario: selector de
  fecha, chip «Día: N» y «Quitar filtro»; **Gantt de carga** con línea
  de tiempo0–24 h por sesión: horario, duración, temperatura y color
  por % final), **Alertas** (mockup premium «Smart Alerts»: **10 niveles
  del10 % al100 % de10 en10**, próximo aviso, sonido/vibración) y
  **Datos** (mockup premium «Charging Insights»: periodo7/30/90 días,
  gráfica de duración de carga con barra destacada, incremento medio)
  — ver informes F3c/F3f/F3g. El motor de alertas evolucionó de
  tope/mínimo al modelo de niveles por cruce. **Las5 pestañas están
  completas.**
- **F4 — Personalización** ✅ pantalla **Configuración** completa
  (mockup premium): Idioma, **Modo nocturno** (alertas silenciosas),
  **Aviso por voz** con **selector Femenina/Masculina** (56 MP3 del
  `TENSIO_VOICE_KIT` integrados), Widgets/estilos, **Exportar CSV**,
  Borrar historial, Privacidad y Acerca de. Sonidos del
  `TENSIO_SOUND_KIT` por evento + separadores en Alertas — ver
  informe F4.
- **F4b — Pantallas de detalle** ✅ **Charging Screen** (batería con
  halo ámbar, ETA, temperatura/duración, estado Cargando/Completa/
  Descargando según lectura real) y **Temperatura** (dial, evolución
  con `LineChartView` con máx/mín + hora del pico, alerta con umbral)
  — abribles desde el home; ver informe F4b. Escala de alertas con
  **campanas tocables** (vibración sutil + abren Alertas) en cada
  nivel. **Voces de asistente Sarah/James** (intro + welcome al
  conectar el cargador) con **selector moderno de tarjetas** en
  Configuración. Pantalla **Acerca de TENSIO** premium con logo
  **EMJ Apps** orbital (degradado cian/púrpura).
- **F5 — Animaciones y Timeline** ✅ transiciones de color + destello
  al conectar/desconectar y pulso del pill; **Timeline** en pantalla
  propia con barras por sesión (sustituye al Gantt) y navegación por
  día; **dial de Temperatura vivo** (arco temp/umbral + anillo
  rotatorio). **Saludo al configurable** (Introducción/Bienvenida/
  Ninguno, solo uno suena al conectar) y barras del Timeline con
  animación de entrada. **Pico marcado en el dial** de Temperatura,
  **sonidos UI** en chips/switches y pantalla **Apps y salud**
  (ciclos de carga + apps más activas por tiempo en pantalla).
  **Estilos animados**: anillo Clásico/Neón/Segmentado/Fluido y
  batería Clásica/Fluido (oleaje + burbujas), con **colores por
  estado** (azul cargando, verde >60 %, ámbar 30–59 %, rojo ≤29 %) y
  **selectores premium** en Configuración. **Widgets de inicio** (8
  formatos del brand kit: dial 2x2, vertical 2x2, capsule 2x2, fluid
  circle 2x2, level 4x1, fluid capsule 4x1, temperature 4x1,
  charging 4x2) con datos reales, actualización en vivo, **vista
  previa** en el selector del launcher y **redimensionables** —
  galería en Configuración → «Widgets de inicio». **4 estilos de
  indicador en el home** (Anillo, Batería, Cápsula segmentada y
  Círculo líquido) según el mockup «Estados de carga». **Splash de
  marca** (mockup 01) con sonido de inicio, **detalle de sesión** con
  borrado en el Historial y **probador de sonidos y vibración**.
- **F4 — Personalización:** sonidos, vibración, preferencias y
  evaluación de voz/historial (solo lo aprobado).
- **F5 — QA y release candidata:** pruebas en Pixel y Xiaomi, consumo,
  accesibilidad, traducciones y documentación.

## Licencia

Apache-2.0 — ver `LICENSE`.
