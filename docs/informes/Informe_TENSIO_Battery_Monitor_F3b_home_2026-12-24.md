# Informe TENSIO Battery Monitor — F3b: Rediseño del home

**Fecha:** 2026-12-24 · **Fase:** F3b de5 (rediseño por fases página a
página, decisión del usuario) · **Estado:** ✅ completada
**Base:** mockup «Inicio» del brand kit TENSIO («este será la línea de
diseño que seguiremos» — el home debe ser así con todo lo que tiene).

## Objetivo

Convertir la pantalla principal en el home del mockup TENSIO, con todos
sus elementos, manteniendo el motor F2 y las reglas del proyecto (datos
reales, sin red, honestidad).

## Componentes construidos (mockup → app)

| Mockup | Implementación |
|---|---|
| Símbolo T + wordmark + botón ajustes | `ic_symbol.svg`→vector con degradado, `TENSIO` con letter-spacing, botón circular → `SettingsActivity` |
| Pill `● Cargando` | Punto tintado en vivo + texto con color semántico (cian cargando / verde completa / gris resto) sobre `bg_pill` |
| Fuente (debajo del pill) | Línea discreta «Cargador USB» (dato obligatorio del MVP) |
| Gauge circular con escala | **`RingGaugeView`**:60 marcas, pista `#1F252B`, arco con tapas redondeadas y halo, disco interior, animación suave800 ms. Color semántico: **cian** al cargar (mockup), verde al100 %, ámbar/coral en niveles bajos, gris descargando |
| ⚡ + `75%` + «Nivel actual» | Superpuesto al gauge; rayo visible solo al cargar; porcentaje real del sistema; `contentDescription` accesible |
| «18 min estimados al85%» | **ETA nueva**: muestras (hora,%) de los últimos30 min mientras carga; ritmo observado → minutos hasta el objetivo (tope, o100 % si ya se pasó el tope). **Se oculta sin muestras suficientes** + subtítulo honesto «Según el ritmo de carga observado» |
| Tarjetas Temperatura/Voltaje | Iconos del kit (`temperature.svg`, `voltage.svg`), valores reales formateados `34,6°`/`4,2 V` + subtítulos |
| «Próximo aviso85% de batería» | `SessionTracker.nextAlert`: al cargar → tope (o100 % si el tope ya pasó); al descargar → mínimo; con toggle respetado. Chevron del kit; página Alertas pendiente |
| «Sesión actual38 min · +30 puntos» + Ver detalle | **Sesión nueva**: inicia al conectar, cierra al desconectar; minutos + puntos porcentuales ganados; persistida en preferencias (también historial local de hasta50 sesiones listo para la pestaña Historial). Refresco cada30 s |
| Bottom nav5 pestañas | `view_bottom_nav.xml` con iconos del kit (home/history/alerts/statistics/settings), activo en naranja con resaltado. **Inicio** activo; **Ajustes** → `SettingsActivity` real; **Historial/Alertas/Datos** → «Próximamente» (páginas siguientes, una a una) |

Extras de honestidad mantenidos: aviso del sensor, crédito
`Designed by EMJ Apps`, banner de permiso13+ (oculto en este equipo).
«Privacidad» se movió a Ajustes (nueva fila con icono del kit).

## Archivos nuevos/importantes

- `RingGaugeView.kt` — gauge circular animado.
- `SessionTracker.kt` — sesiones, muestras ETA, próximo aviso
  (funciones puras testeables + persistencia local).
- `SessionTrackerTest.kt` — **12 tests nuevos** (ETA: sin muestras,
  ritmo real, sin ritmo, muestras viejas, objetivo alcanzado; sesión:
  resumen y no-negativo; próximo aviso: cargar/descargar/toggles;
  ida y vuelta de muestras).
- `view_bottom_nav.xml`, rediseño completo de `activity_main.xml`,
  `MainActivity` reescrito (pill, gauge, ETA, tarjetas, sesión, nav,
  ticker de30 s).
- Drawables del kit: `ic_symbol`, `ic_tab_{home,history,alerts,data}`,
  `ic_settings`, `ic_temperature`, `ic_voltage`, `ic_chevron`,
  `ic_privacy` (escudo con check del kit), `ic_bolt`, `bg_{pill,card,nav,nav_active,dot}`.
- Cadenas ES/EN nuevas (ETA, sesión, próximo aviso, pestañas, etc.).
- `SettingsActivity`: fila Privacidad con diálogo.

## Build y pruebas

- `.\gradlew.bat test assembleDebug` → **BUILD SUCCESSFUL**;
  **22 tests** (10 motor +12 sesión/ETA) en verde.
- Instalación MIUI OK; servicio FGS activo; motor evaluando
  (`p=87 st=2 plugged=2 → []`).

## Resultados en dispositivo (Redmi Note 9 Pro, Android12)

| Prueba | Resultado |
|---|---|
| Home fiel al mockup (ES) | ✅ ver captura: cabecera, pill, gauge87 % cian, tarjetas, próximo aviso100 %, sesión, nav |
| Home EN (toggle interno) | ✅ «Charging», «Current level», «Next alert100% battery», «Current session4 min · +0 points», nav Home/History/Alerts/Data/Settings |
| Sesión en vivo | ✅ prefs `session_active=true`, tarjeta «3 min · +0 puntos» (arrancó en87 % → +0 es honesto; subirá al88 %) |
| Muestras ETA | ✅ `eta_samples` con primera muestra; la línea ETA aparecerá con la2ª muestra (oculta antes, por diseño) |
| Próximo aviso | ✅ con tope80 ya superado, ofrece `100% de batería` (correcto) |
| Navegación Ajustes | ✅ toque en pestaña → `SettingsActivity` |
| Navegación pendientes | ✅ Historial/Alertas/Datos → «Próximamente» |
| Volver a ES | ✅ `app_language=es` restaurado |
| Pestaña Inicio activa | ✅ resaltado naranja + pill |

## Evidencias (`evidencias/`)

- `F3b_home_ES_2026-12-24.png` — home completo ES (reloj = captura).
- `F3b_home_ES_sesion_2026-12-24.png` — home con tarjeta de sesión.
- `F3b_home_EN_2026-12-24.png` — home completo EN.

## Problemas conocidos y observaciones

1. **ETA pendiente de muestras reales** en la captura (honestidad:
   oculta hasta tener2 puntos con subida de %). Se verá en uso normal
   mientras carga.
2. **`+0 puntos` en la sesión**: la sesión arrancó en87 % y el nivel
   aún no ha subido; es el dato real.
3. **`screencap` de MIUI** siguió devolviendo frames obsoletos en
   ocasiones: verificación por reloj + foco (método ya establecido).
4. **Pestañas pendientes** (páginas siguientes): Historial (el
   almacenamiento ya está listo en `SessionTracker.history()`),
   Alertas y Datos.
5. El vertical `BatteryView` (spec ChargingBattery) queda fuera del
   home nuevo; puede reubicarse en Datos cuando esa página se construya.

## Siguiente paso (página a página)

Elegir la siguiente página: **Historial** (sesiones ya almacenadas),
**Alertas** (umbrales + estados + próximo aviso) o **Datos**.

## Autorizaciones

- ✅ Rediseño del home con el mockup: concedido por el usuario.
- ❌ Commit de F3+F3b: pendiente (el usuario pospuso el commit de F3;
  ambos cambios quedarán juntos cuando autorice).
- ❌ Push, releases, web, publicación: **no** autorizados (prohibidos).
