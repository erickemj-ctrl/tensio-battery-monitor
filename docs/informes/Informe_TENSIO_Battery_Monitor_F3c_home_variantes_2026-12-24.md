# Informe TENSIO Battery Monitor — F3c: Segunda variante de home

**Fecha:** 2026-12-24 · **Fase:** F3c · **Estado:** ✅ completada
**Base:** segundo mockup del usuario («Monitor de batería») — «segunda
variante que se podrá elegir desde ajustes».

## Objetivo

Añadir una segunda variante del home, seleccionable desde
**Ajustes → Estilo de inicio**, fiel al mockup «Batería», sin romper la
variante «Anillo» existente.

## Cambios

### Variante «Batería» (mockup)

- Cabecera **«Batería / Lecturas del dispositivo»** con botón **‹** que
  vuelve en el momento a la variante **Anillo** (los Ajustes se abren
  desde la pestaña de la barra inferior).
- **Hero**: pill `● Cargando`, porcentaje grande, «Nivel actual»,
  **«USB conectado»** en cian, y **batería vertical** (`BatteryView`)
  con ⚡, relleno cian, **marcas de escala laterales** (5) y % debajo.
- **Rejilla2×2**: Temperatura `34,2°` Celsius · **Corriente `0,5 A`
  Instantánea** (nuevo dato: `BATTERY_PROPERTY_CURRENT_NOW`; si el
  dispositivo no lo expone muestra «—», honesto) · Voltaje `4,2 V`
  Dispositivo · Fuente `USB` Conectado.
- **Tarjeta de estimación**: «Estimación al85% · N min» — se oculta
  sin muestras (misma ETA honesta de la variante Anillo).
- Aviso **«La precisión depende del dispositivo»** + crédito.
- Se mantiene la barra de5 pestañas (necesaria para navegar; el
  mockup no la muestra pero es home).

### Selector en Ajustes

- Nueva sección **«Estilo de inicio»** con chips **Anillo / Batería**
  (mismo patrón que Idioma), persistido en `home_style`
  (defecto `ring`). El home lo aplica en `onResume`.

### Adaptaciones de `BatteryView`

- Color semántico **igual al gauge**: cian cargando (como el mockup),
  verde al100 %, ámbar/coral en niveles bajos, gris descargando.
- Marcas laterales dibujadas a la derecha del cuerpo (la vista se
  mide144 dp para que quepan).
- Glow del rayo ahora cian (coherente con el rayo cian del hero).

### Iconos nuevos (brand kit)

`current.svg`, `clock.svg`, `plug.svg` → vectores Android.

## Archivos afectados

`activity_main.xml` (reescrito con los dos contenedores
`variant_ring`/`variant_battery`), `MainActivity` (bindings de la
variante B, `applyHomeStyle`, corriente instantánea, pills/doles
variantes), `SettingsActivity` (chips de estilo + `paintChip`),
`activity_settings.xml`, `BatteryView.kt`, `Prefs.kt`
(`HOME_STYLE`), cadenas ES/EN, drawables `ic_{current,clock,plug}`.

## Build y pruebas

- `.\gradlew.bat test assembleDebug` → **BUILD SUCCESSFUL** (22 tests
  en verde, sin cambios de lógica del motor).
- Instalación OK; sin crashes en logcat.

## Resultados en dispositivo (Redmi Note9 Pro)

| Prueba | Resultado |
|---|---|
| Chip «Batería» en Ajustes | ✅ tocado → `home_style=battery` en preferencias |
| Home variante Batería | ✅ captura fiel al mockup: hero, rejilla, avisos, nav |
| Corriente real | ✅ `0,5 A` — coincide con la carga USB de500 mA del sistema |
| Selector reversible | ✅ vuelta a «Anillo» → `ring_gauge` visible; se reactiva «Batería» al salir |
| Botón ‹ de la cabecera | ✅ toque → `home_style=ring` y variante Anillo restaurada en pantalla (probado en dispositivo) |
| ETA en variante B | ✅ oculta sin muestras (honestidad); aparecerá al cargar con ritmo observable |
| Variante Anillo sin regresiones | ✅ captura `F3b_home_ES_v3` |

## Evidencias

- `F3c_home_bateria_ES_2026-12-24.png` — variante Batería completa.
- `F3b_ajustes_estilo_2026-12-24.png` — Ajustes con chips de estilo.
- `F3b_home_ES_v3_2026-12-24.png` — variante Anillo tras el cambio.
- `F3d_historial_ES_2026-12-24.png` — pestaña Historial (mockup
  premium `05_history.svg`): resumen «Últimos7 días», sesiones con
  anillo de progreso y datos reales (48 min,87→88 %,33,8 °C).
- `F3e_pill_descargando_2026-12-24.png` — pill «Discharging» corregido.
- `F3g_hist_datepicker_2026-12-24.png` — botón calendario → selector de
  fecha del sistema sobre Historial.
- `F3g_hist_filtro_dia_2026-12-24.png` — filtro por día aplicado: chip
  «Day: 24 Dec», «Clear filter» y solo las sesiones de ese día.
- `F3g_hist_gantt_7d_2026-12-24.png` — **Gantt de7 días**: barras por
  sesión sobre el eje0–24 h con duración y temperatura.
- `F3g_hist_gantt_dia_2026-12-24.png` — **Gantt del día seleccionado**
  (etiquetas HH:mm, solo las sesiones de ese día).

## Filtro por fecha del botón calendario (mejora)

El botón calendario de Historial abre un `DatePickerDialog`; al elegir
un día, la lista y el resumen muestran **solo las sesiones de ese día**
(etiqueta «Día seleccionado») y aparece un chip con «Quitar filtro».
Verificado en dispositivo con datos reales (5 sesiones el24/12).

## Gantt de carga (mejora)

El nuevo **gráfico tipo Gantt** (`DayGanttView`, «Charging timeline /
Charging and temperature per session») muestra una fila por sesión
visible con la **barra posicionada sobre un eje de24 horas**
(inicio→fin real), horario a la izquierda (fecha+hora en7 días; solo
hora con día seleccionado), **duración + temperatura** (+`pp` si hay
ganancia) a la derecha, y color semántico por % final (verde100 %,
ámbar ≥80 %, cian resto), coherente con los anillos. Sin filtro →
sesiones de los últimos7 días; con día seleccionado → sesiones de ese
día. Verificado con datos reales: la sesión de383 min (01:27→07:50)
aparece como barra que abarca exactamente ese tramo.

## Decisiones y desviaciones

1. El mockup no muestra barra inferior ni botón «atrás»: se mantiene
   la **barra de5 pestañas** (navegación) y se omite el botón atrás
   (es home).
2. «Corriente» depende del hardware: en esta Redmi expone
   `CURRENT_NOW` (validado); en dispositivos que no lo hagan se
   mostrará «—».
3. El home quedó dejado en la variante **Batería** para que el usuario
   la vea; cambiar en Ajustes → Estilo de inicio.

## Corrección de bug (reporte del usuario)

**«Al desconectar el cargador sigue diciendo Cargando en lugar de
Descargando»** — el pill decidía por el campo `status` del sistema, que
MIUI puede dejar en `CHARGING` con la fuente desconectada. Corregido:

- El estado visible se decide por **si hay fuente conectada**
  (`EXTRA_PLUGGED`, señal fiable).
- Sin fuente: pill **«Descargando»** (antes «No está cargando»),
  gauge en gris, y próximo aviso cambia al umbral mínimo.

Verificado en dispositivo: sin fuente → «Discharging»/«Descargando» +
«Not charging» + arco gris + «20% battery»; conectado real →
«Charging» + «USB charger» (captura `F3e_pill_descargando_2026-12-24.png`).

## Siguiente paso

Página siguiente del proyecto (una a una): Historial, Alertas o Datos.

## Autorizaciones

- ✅ Segunda variante + selector en ajustes: concedido.
- ❌ Commit: pendiente (F3+F3b+F3c acumulados).
- ❌ Push, releases, web, publicación: **no** autorizados (prohibidos).
