# Aurora Charge

**Alertas de carga sencillas, privadas y personalizables.**

Aplicación Android de EMJ Apps: muestra el estado de la batería que
Android expone al sistema y (en fases posteriores) emite alertas
configurables por porcentaje, carga completa, batería baja,
conexión/desconexión y temperatura.

- **Tagline:** `Your battery, your way.`
- **Crédito:** `Designed by EMJ Apps`
- **Estado:** F1 (base técnica) en desarrollo. Sin publicar.

## Principios

1. **Privacidad primero:** datos y preferencias en el dispositivo.
2. **Sin conexión por defecto:** el MVP no declara `INTERNET`.
3. **Sin cuentas, backend, anuncios ni telemetría.**
4. **Alertas honestas:** se explica qué detecta Android y qué depende
   del fabricante o del sistema.
5. **Consumo moderado:** eventos del sistema, sin sondeos frecuentes.
6. **Accesibilidad:** contraste, texto adaptable y TalkBack.
7. **Bilingüe:** ES/EN en todas las cadenas visibles.
8. **Código abierto:** Apache-2.0 (ver `LICENSE`).

> Aurora Charge informa y alerta; **no** controla el circuito de carga ni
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
app/src/main/java/com/emjapps/auroracharge/   Código Kotlin (F1: MainActivity)
app/src/main/res/values/                      Cadenas ES (idioma por defecto)
app/src/main/res/values-en/                   Cadenas EN
docs/PRIVACIDAD.md                            Permisos y privacidad
docs/informes/                                Informes de fase
evidencias/                                   Capturas y pruebas locales (no publicar)
```

## Decisiones de la F1

| Decisión | Valor |
|---|---|
| `applicationId` | `com.emjapps.auroracharge` (cambiable antes de publicar) |
| `minSdk` | 26 (Android 8.0) |
| `targetSdk` | 36 |
| `compileSdk` | 37 |
| UI | Activities + XML (sin Compose) |
| Permisos | Ninguno (sin `INTERNET`) |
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
- **F2 — Motor de alertas:** umbrales —incluidos el **tope de carga** y
  el **mínimo de batería** con recordatorios (requisitos del usuario)—,
  conexión/desconexión, carga completa, temperatura, notificaciones y
  canales.
- **F3 — Interfaz:** pantalla principal, estado de carga, controles de
  alertas (objetivo por defecto 80 %) y diseño adaptable.
- **F4 — Personalización:** sonidos, vibración, preferencias y
  evaluación de voz/historial (solo lo aprobado).
- **F5 — QA y release candidata:** pruebas en Pixel y Xiaomi, consumo,
  accesibilidad, traducciones y documentación.

## Licencia

Apache-2.0 — ver `LICENSE`.
