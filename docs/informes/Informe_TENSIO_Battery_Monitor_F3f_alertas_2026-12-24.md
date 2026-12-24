# Informe TENSIO Battery Monitor — F3f: Pestaña Alertas

**Fecha:** 2026-12-24 · **Fase:** F3f · **Estado:** ✅ completada
**Base:** mockup premium «Smart Alerts» + encargo del usuario:
**«llevarlo de10 en10, desde10 % hasta el100 %»**.

## Objetivo

Pantalla Alertas con diez alertas de porcentaje independientes
(10 %, 20 %, … 100 %), tarjeta de próximo aviso con estado, y sonido/
vibración de los avisos — todo real, local y conectado al motor.

## Cambios

### Nuevo modelo de alertas de porcentaje (sustituye a tope/mínimo)

- **Diez niveles** del10 % al100 % de10 en10, cada uno con su
  interruptor (pedido explícito del usuario).
- Un nivel avisa al **cruzarlo en cualquier dirección** (al subir o al
  bajar), una sola vez por cruce — sin banderas por ciclo.
- El nivel **100 %** controla además el aviso de «carga completa».
- Activados por defecto: **20 %, 80 % y100 %** (equivale al antiguo
  mínimo/tope/completa); el resto los activa el usuario.
- El motor `AlertEngine` se reescribió al nuevo modelo (tipo
  `LEVEL`); `SessionTracker.nextLevel` calcula el próximo nivel en la
  dirección del movimiento (ETA y «próximo aviso»).
- Se eliminaron los umbrales tope/mínimo de Ajustes (ahora los niveles
  viven en esta página); quedan temperatura, conexión/desconexión,
  idioma, estilo y privacidad.

### Pantalla (mockup)

- Cabecera «Alertas / Tu energía, tus umbrales».
- **Tarjeta «Próximo aviso»** con valor grande y estado **Activo/**
  **Inactivo** en champagne; al tocarla ya no navega a esta misma página.
- Sección «Alertas de porcentaje» con10 filas (interruptores
  champagne activo / gris inactivo, estilo premium).
- Tarjeta **Sonido del aviso** y **Vibración** con iconos del kit
  (`sound.svg`, `vibration.svg`); aplican su ajuste a los canales de
  notificación reales (sonido por defecto / silencio; vibración con
  patrón on/off).
- `item_alert_level.xml` inflado por nivel con divisores; navegación
  inferior con **Alertas** activa (champagne).

## Archivos

Nuevos: `AlertsActivity.kt`, `activity_alerts.xml`,
`item_alert_level.xml`, `ic_sound.xml`, `ic_vibration.xml`,
`res/color/switch_thumb.xml`, `res/color/switch_track.xml`.
Reescritos: `AlertEngine.kt` (modelo de niveles),
`AlertEngineTest.kt`, `SessionTrackerTest.kt`.
Modificados: `Prefs.kt` (`levelKey()`, `DEFAULT_LEVELS`,
`ALERT_SOUND/VIBRATE`, `LAST_PERCENT`), `SessionTracker.kt`
(`nextLevel`), `NotificationHelper.kt` (canal `tensio_levels`, tipo
`LEVEL`, `applyFeedback`), `MainActivity.kt` (próximo aviso/ETA por
niveles; tarjeta → Alertas), `SettingsActivity.kt` (sin tope/mínimo),
`BottomNav.kt` (Alertas real), manifiesto, cadenas ES/EN.

## Build y pruebas

- `.\gradlew.bat test assembleDebug` → **BUILD SUCCESSFUL**;
  **26 tests** en verde (12 motor +14 sesión/ETA/resúmenes).

## Resultados en dispositivo (Redmi Note9 Pro, Android12)

| Prueba | Resultado |
|---|---|
| Página Alertas fiel al mockup | ✅ capturas `F3f_alertas_EN` y `F3f_alertas_scroll_EN`:10 filas 10→100, oro en activas, sonido/vibración |
| Navegación desde la barra | ✅ `AlertsActivity` en foco |
| Cruce de nivel avisa | ✅ `75→82`: `ALERTAS: [LEVEL(80)]` + notificación id=2080 en canal `tensio_levels` (HIGH) |
| Interruptor apagado suprime el aviso | ✅ apagado80 % → cruce `75→82` → `[]`; reencendido → `alert_level_80=true` |
| Sin cruce no avisa | ✅ `p=75 → []` |
| Próximo aviso consistente | ✅ «Next alert80% battery · Active» (nivel80 activo por encima del actual) |
| Niveles por defecto | ✅ 20/80/100 activos (equivalente al antiguo tope/mínimo/completa) |

## Evidencias (`evidencias/`)

- `F3f_alertas_EN_2026-12-24.png` — página Alertas (cabecera, próximo
  aviso, niveles 10–90).
- `F3f_alertas_scroll_EN_2026-12-24.png` — niveles 10–100 completos +
  sonido/vibración.
- `F3d_historial_ES_2026-12-24.png` — pestaña Historial (informe F3c).
- `F3e_pill_descargando_2026-12-24.png` — fix «Descargando» (F3c).

## Problemas conocidos y observaciones

1. **Cruces múltiples:** si el nivel salta varios escalones (p. ej.
   50→70), se avisa cada nivel activado cruzado (60 y70). En saltos
   reales el sistema cambia1 % por evento; si se prefiere un solo
   aviso por salto, se coalescen en F4.
2. **Avisos heredados:** las preferencias antiguas de tope/mínimo
   (`target_percent`/`low_percent`) quedan sin uso; no se migran (los
   niveles20/80/100 las reproducen).
3. Sonido/vibración afectan a los **canales** de notificación; si el
   usuario silencia un canal desde Android, su ajuste de sistema
   manda (documentado, se explica al usuario).
4. La captura usa eventos de batería para forzar composición (el bug
   de capturas congeladas de MIUI persiste, ver informe F3b).

## Siguiente paso

Última página pendiente: **Datos** (agregados + lecturas detalladas).

## Autorizaciones

- ✅ Página Alertas + niveles de10 en10: encargo del usuario.
- ❌ Commit: pendiente (acumulado: F3+F3b+F3c+Historial+fix pill+Alertas).
- ❌ Push, releases, web, publicación: **no** autorizados (prohibidos).
