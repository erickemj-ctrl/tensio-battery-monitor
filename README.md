# IGNIS battery

**Alertas de carga sencillas, privadas y personalizables.**

Aplicación Android de EMJ Apps: muestra el estado de la batería que
Android expone al sistema y emite alertas configurables por tope de
carga, mínimo de batería, carga completa, conexión/desconexión y
temperatura — también con la app cerrada.

- **Tagline:** `Your battery, your way.`
- **Crédito:** `Designed by EMJ Apps`
- **Estado:** F2 (motor de alertas) completada. Sin publicar.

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

> IGNIS battery informa y alerta; **no** controla el circuito de carga ni
> promete protección física de la batería.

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
app/src/main/java/com/emjapps/ignisbattery/   Código Kotlin (F1/F2)
app/src/main/res/values/                      Cadenas ES (idioma por defecto)
app/src/main/res/values-en/                   Cadenas EN
docs/PRIVACIDAD.md                            Permisos y privacidad
docs/informes/                                Informes de fase
evidencias/                                   Capturas y pruebas locales (no publicar)
```

## Decisiones de la F1

| Decisión | Valor |
|---|---|
| `applicationId` | `com.emjapps.ignisbattery` (nombre visible: **IGNIS battery**; antes Aurora Charge) |
| `minSdk` | 26 (Android 8.0) |
| `targetSdk` | 36 |
| `compileSdk` | 37 |
| UI | Activities + XML (sin Compose) |
| Permisos | Sin `INTERNET`; F2 añade `POST_NOTIFICATIONS` (runtime en 13+), `RECEIVE_BOOT_COMPLETED` y los del servicio en primer plano |
| Icono | Pendiente: se usará el recurso original aprobado por el usuario |

## Estado de la pantalla

Pantalla única con la batería animada del spec `ChargingBattery v1.0`
(vista `BatteryView`): relleno con el porcentaje real del sistema, rayo
con glow solo al cargar, estado completo en verde al 100 %, porcentaje
(42 sp), estado y fuente, tarjeta de datos del sensor (temperatura,
salud, voltaje, tecnología), aviso honesto y crédito.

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
- **F3 — Interfaz:** pantalla de ajustes para tope, mínimo, temperatura
  y toggles de alerta (los defaults ya gobiernan el motor), integración
  con el diseño existente y capturas ES/EN.
- **F4 — Personalización:** sonidos, vibración, preferencias y
  evaluación de voz/historial (solo lo aprobado).
- **F5 — QA y release candidata:** pruebas en Pixel y Xiaomi, consumo,
  accesibilidad, traducciones y documentación.

## Licencia

Apache-2.0 — ver `LICENSE`.
