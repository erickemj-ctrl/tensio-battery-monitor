# Informe TENSIO Battery Monitor — F4b: Charging Screen y Temperatura

**Fecha:** 2026-12-24 · **Fase:** F4b (pantallas nuevas antes de F5) ·
**Estado:** ✅ completada
**Base:** mockups premium «Charging Screen» y «Temperatura».

## Objetivo

Dos pantallas de detalle nuevas, abribles desde el home:

- **Charging Screen** («Cargando / Sesión en curso»): tocando la batería
  del home (cualquiera de las dos variantes).
- **Temperatura** («Lectura del dispositivo»): tocando la tarjeta de
  temperatura del home (y desde la propia Charging Screen).

## Cambios

### Charging Screen (`ChargingActivity`)

- Cabecera con botón ‹, «Cargando / Sesión en curso».
- Pill `● USB conectado` (fuente real, cian).
- **Batería vertical con halo ámbar** (`bg_glow`, radial
  `#33FFB547`→transparente) — reutiliza `BatteryView` con ticks y
  color semántico; «80%» + «Nivel de batería».
- Separador + **ETA**: «18 min» / «Estimados hasta el N %» (nivel
  objetivo = siguiente nivel activado; se oculta sin muestras, con el
  subtítulo honesto).
- Tarjeta **Temperatura · Duración**: valores reales; la temperatura
  abre la pantalla Temperatura.

### Temperatura (`TemperatureActivity`)

- Cabecera ‹ + «Temperatura / Lectura del dispositivo».
- **Dial** (`bg_dial`) con termómetro ámbar, valor grande `32.0°`,
  «Celsius» y «Lectura actual».
- **«Evolución de temperatura»** (`LineChartView`): línea ámbar con
  área degradada, punto final, rejilla de3 valores y etiquetas de hora
  (inicio/mitad/fin) — datos reales de las **muestras de temperatura**
  nuevas (`temp_samples`, ventana de2 h, registradas por el servicio).
- **«Alerta de temperatura»**: umbral elegido (40 °C), toggle (misma
  preferencia que en Alertas) y nota «La alerta es informativa».

### Datos y entradas

- `SessionTracker`: muestras de temperatura (solo cuando cambia el
  sensor; máx.120 /2 h) + acceso `tempSamples()`.
- Entradas desde el home: `hero_ring` y `battery_view` → Charging;
  `card_temp` y `card_temp_b` → Temperatura.
- Manifiesto: dos actividades nuevas (detalle, sin barra inferior,
  con botón atrás).

## Build y pruebas

- `.\gradlew.bat test assembleDebug` → **BUILD SUCCESSFUL**; 30 tests.

## Resultados en dispositivo (Redmi Note9 Pro)

| Prueba | Resultado |
|---|---|
| Home → tocar batería | ✅ abre `ChargingActivity` |
| Charging Screen | ✅ captura `F5_charging_EN`: pill USB connected, batería con halo ámbar, 80 %, tarjeta 32,0 °C ·74 min (datos reales de la sesión) |
| Home → tocar temperatura | ✅ abre `TemperatureActivity` |
| Temperatura | ✅ captura `F5_temperatura_EN`: dial32,0 °C, gráfica con rejilla31–33 y horas, alerta40 °C con toggle |
| ETA en Charging | ✅ oculta sin2 muestras de ritmo (se mostrará sola al cargar con muestras) |

## Evidencias

- `F5_charging_EN_2026-12-24.png` — Charging Screen (sesión real).
- `F5_temperatura_EN_2026-12-24.png` — Temperatura (dial + gráfica).

## Observaciones

1. **Gráfica de temperatura plana**: el sensor estuvo estable (32,0 °C)
   durante la prueba; el trazo ámbar se apreciará con variación real.
   Las muestras se acumulan automáticamente (solo al cambiar el valor).
2. La ETA de Charging Screen usa el mismo motor honesto del home:
   aparece con al menos2 muestras de ritmo ascendente.
3. Pantallas de detalle sin barra inferior (con ‹), según los mockups.

## Mejoras posteriores (encargo del usuario)

1. **Escala de alertas junto a la batería**: las marcas laterales ya no
   son decorativas — cada **nivel activado** tiene su marca con su
   porcentaje; el **próximo aviso** se resalta en ámbar y se dibuja una
   **campana** en el margen elegido **más alto y más bajo** (p. ej.
   100 % y 20 % con los niveles por defecto). Si no hay niveles
   activados, se muestra la escala clásica de5 marcas.
1b. **Ajuste de posición (feedback del usuario)**: las campanas del
   anillo se dibujan **por fuera, sobre las marcas de la escala**, sin
   solapar el arco cian (antes pisaban la barra). Ver captura
   `F5_home_campanas_fuera_EN_2026-12-24.png` (100 % arriba y 20 % a
   la derecha, próximo aviso 80 % en ámbar; ETA real «23 min to 80 %»).
1c. **Segundo ajuste (feedback del usuario)**: campana en **cada marca**
   de alerta (no solo los extremos) y **un poco por fuera/encima de la
   línea** (holgura de 2–3 dp; nunca solapada). Además fix de recorte:
   la vista de la batería del home medía 144 dp y cortaba campanas y
   labels (ahora 172 dp). Ver `F5_anillo_campanas_todas_EN` y
   `F5_bateria_campanas_todas_EN` (3 campanas: 100 %, 80 %, 20 %).
1d. **Campanas tocables + máx/mín en gráfica (encargo del usuario)**:
   - Tocar cualquier campana de la escala (home, Charging) abre la
   pestaña **Alertas**; tocar la batería fuera de las campanas sigue
   abriendo Charging Screen (verificado con `mCurrentFocus`).
   - `LineChartView` marca el **máximo y el mínimo** reales de la serie
   con punto y etiqueta (`35.5°` / `31.9°`); si la serie está plana se
   omiten. Ver `F5_temp_maxmin_EN_2026-12-24.png`.
   - Charging Screen verificada al **100 % (estado Full)**: batería
   verde completa, «Next alert · No upcoming alerts · Inactive» y ETA
   oculta. Ver `F5_charging_full_100_EN_2026-12-24.png`.
   - Descubierto: `dumpsys battery set temp NNN` **sí simula** la
   temperatura (útil para QA).
1e. **Pulido de experiencia (encargo del usuario)**:
   - **Vibración sutil** (25 ms, permiso `VIBRATE`) al tocar campanas —
   respeta el modo nocturno (silencio total).
   - **Hora del pico/valle** en la gráfica de Temperatura: etiquetas
   `36.5° · 10:30` / `31.9° · 9:08` (extremo + hora real), recortadas
   dentro del área para no solapar ejes. Ver `F5_temp_pico_hora_EN`.
   - **Estado «Descargando» en Charging Screen**: título y subtítulo
   dinámicos («Cargando/Sesión en curso», «Carga completa…»,
   «Descargando/Sin sesión de carga») según el estado real. Ver
   `F5_charging_descargando_EN`.
   - **Voces de asistente (Sarah/James)**: 8 MP3 nuevos del kit
   (`intro` + `welcome` × ES/EN × Femenina/Masculina) copiados a
   `assets/voices/`. Al **conectar el cargador** suena la presentación
   encadenada `intro → welcome`; `VoicePlayer` ahora soporta secuencias
   y reproducción con voz concreta (muestras).
   - **Selector de voces moderno** en Configuración: tarjetas
   **Sarah (Femenina)** / **James (Masculina)** con estado
   «Seleccionada» + borde champagne y botón **Probar** por voz (muestran
   `welcome` de esa voz). Ver `F5_selector_sarah_OK_EN`.
   - **Fix**: `nextLevel` en descarga devolvía null si el nivel inferior
   inmediato estaba desactivado («No upcoming alerts» con 20 % activo);
   ahora busca el mayor activado por debajo. Test de regresión añadido
   (31 tests).
1f. **Pantalla «Acerca de TENSIO» (mockup 10_about + encargo)**:
   - Nueva `AboutActivity` premium: logo TENSIO con halo, «TENSIO»
   espaciado, tagline, «VERSION 1.0», tarjetas «Privacy by design» y
   «Monitoring, not physical control» (alcance honesto), y crédito
   **«Designed by EMJ Apps» con el logo orbital de EMJ Apps** en
   degradado cian/púrpura (`01_EMJ_Apps_Concepto_original.png` →
   `ic_emj_apps.jpg`, 900×600, 37 KB). Abre desde Configuración
   (sustituye al diálogo antiguo). Ver `F5_about_emj_degradado_EN`.
   - Prueba de voz con volumen al máximo simulando desconexión/conexión:
   MediaPlayer reproduce `unplug` + `intro` + `welcome` (3 instancias
   en logcat).
1g. **Animaciones + Timeline propia + dial vivo (encargo del usuario)**:
   - **Animaciones al conectar/desconectar**: transición de color suave
   (450 ms, `ArgbEvaluator`) en el arco del anillo y el relleno de la
   batería al cambiar de estado; **destello del halo** al conectar;
   **pulso del pill** (escala + alfa) en las dos variantes del home.
   - **Línea de tiempo → pantalla propia** (`TimelineActivity`): el
   Gantt se sustituye por **barras verticales por sesión**
   (`SessionBarsView`): duración real con degradado champagne, sesión
   activa en cian, etiquetas que se omiten si no caben (sin solapes),
   navegación por día (‹ › + DatePicker) y resumen (Sesiones · Total ·
   Carga ganada). Historial deja una entrada con chevron; `DayGanttView`
   eliminado. Ver `F5_timeline_barras_EN`.
   - **Dial de Temperatura vivo** (`TempDialView`): arco ámbar con el
   **ratio real temperatura/umbral**, anillo de marcas que rota
   (24 s/vuelta) y halo que respira. Ver `F5_dial_animado_EN` (35,5 °C
   / 40 °C → 89 % del arco).
1h. **Selector de saludo al conectar (encargo del usuario)**: antes
   sonaban los dos audios encadenados (`intro` → `welcome`); ahora
   Configuración ofrece dos chips — **Introducción** / **Bienvenida** —
   y suena SOLO el elegido al conectar el cargador (`Prefs.GREETING`).
   El chip tocado reproduce su muestra. Verificado con `run-as` (pref
   guardada) y logcat (un MediaPlayer por plug, antes dos). Ver
   `F5_saludo_welcome_sel_EN`.
1i. **Chip «Ninguno» + animación del Timeline (encargo del usuario)**:
   - Tercer chip **Introducción / Bienvenida / Ninguno**: con «Ninguno»
   el conectado NO suena voz (solo siguen los avisos por nivel). Chip
   tocado = preferencia guardada + muestra («Ninguno» silencia y para
   el reproductor). Verificado con `run-as` (`greeting_key=none`) y
   logcat (0 audios de saludo al conectar). Ver `F5_saludo_ninguno_EN`.
   - **Animación de entrada en el Timeline**: las barras crecen desde
   la base escalonadas (120 ms de desfase, ≤900 ms total) cada vez que
   se carga el día. Ver `F5_timeline_anim_entrada_EN`.
1j. **Pico en dial + sonidos UI + Apps y salud (encargo del usuario)**:
   - **Pico de temperatura en el dial**: punto marcado sobre el anillo
   en el ángulo del pico (ratio pico/umbral) + etiqueta «Peak 36.5° ·
   10:30». Ver `F5_dial_pico_EN`.
   - **Sonidos UI** (`UiSounds` con los WAV del SOUND_KIT:
   toggle_on/off, confirm) en switches y chips de Configuración;
   volumen bajo y silencio en modo nocturno.
   - **Pantalla «Apps y salud»** (`HealthActivity`, entrada en Datos):
   *Salud de la batería por ciclos* (lectura del dispositivo vía
   `EXTRA_CYCLE_COUNT` si la ofrece; si no, estimación local por
   sesiones; bandas etiquetadas + nota honesta) y *Apps más activas*
   (tiempo en pantalla real de 24 h con `UsageStatsManager`, agregado
   por paquete, permiso de acceso a uso con botón de concesión).
   Nota honesta: Android no expone el consumo exacto por app. Ver
   `F5_apps_salud_EN`.
1k. **Fix pill verde del home (feedback del usuario)**: el pill detrás
   de «Charging» se teñía de verde tras visitar *Apps y salud* —
   bug clásico de Android: `setTint()` sin `mutate()` comparte el
   estado del drawable entre todas las vistas que usan `bg_pill`/`bg_dot`
   y el tinte de la barra de salud se colaba en el pill. Añadido
   `mutate()` en los 3 puntos de tinte (pill, barra de salud, barras
   de app). Ver `F5_home_pill_neutro_EN`.
1l. **Estilos animados del anillo y la batería (encargo del usuario)**:
   - **Anillo**: *Clásico* · **Neón** (halo reforzado + destello
   viajero por el arco) · **Segmentado** (10 bloques tipo gauge, el
   parcial se rellena a su fracción). Ver `F5_estilo_neon_EN` y
   `F5_estilo_segmentado_EN`.
   - **Batería**: *Clásico* · **Fluido** (oleaje senoidal animado con
   crestas claras + burbujas ascendentes mientras carga). Ver
   `F5_estilo_fluido_EN`.
   - Selectores en Configuración (Widgets): «Estilo del anillo» y
   «Estilo de la batería» con sonido UI al elegir. Preferencias
   `RING_STYLE`/`BATTERY_STYLE`; se aplican en Home y Charging Screen.
   - **Textura opcional**: si se aporta `res/drawable-nodpi/
   fluid_texture.png` (caústicas), se superpone automáticamente en el
   estilo Fluido (prompt facilitado al usuario).
1m. **Fluido 4 colores + anillo fluido + selectores premium (encargo)**:
   - **Paleta Fluido por estado**: azul al cargar · verde >60 % ·
   ámbar 30–59 % · rojo ≤29 % (`FluidFx.colorFor`), con transiciones
   animadas. Verificado en las 4 casas: `F5_fluido_verde/ambar/rojo_EN`
   y el anillo fluido azul cargando (`F5_anillo_fluido_EN`).
   - **Estilo Fluido para el anillo**: líquido animado en el disco
   central (recortado al círculo, con crestas y burbujas).
   - **Contraste con fluido**: el rayo y «Current level» del anillo
   pasan a **blanco con sombra** cuando el fluido está activo (antes
   invisibles sobre el líquido).
   - **Selectores premium** (`PremiumPicker`): panel con tarjetas,
   descripción por opción, icono y check champagne — aplicado a
   Idioma, Widgets y ambos estilos. Ver `F5_picker_premium_EN`.
   - **Fix**: el color del fluido no cambiaba entre 60/30 % (bandas
   compartidas con el arco); ahora usa bandas propias.
1n. **Widgets de pantalla de inicio (encargo del usuario, preview
   widgets_overview.svg del brand kit)**: los 5 formatos reales de
   Android (`AppWidgetProvider` + RemoteViews con **renderizado a
   Bitmap** — los custom views no valen en widgets):
   - **dial 2x2** (gauge + estado + TENSIO), **vertical 2x2** (batería
   + %), **level 4x1** (barra + estado), **temperature 4x1**
   (lectura + sparkline real), **charging 4x2** (marca + gauge +
   temp + «Aviso al N%»). Colores semánticos, panel premium.
   - **Actualización en vivo** desde `BatteryMonitorService` en cada
   evento de batería + periódica (30 min); toque → abre la app.
   - **Galería de previews** en Configuración → «Widgets de inicio»
   (`WidgetsActivity`) con los 5 renderizados con datos reales y las
   instrucciones para añadirlos al launcher. Ver
   `F5_widgets_galeria_EN`.
   - `WidgetRenderer` (dibujo a Bitmap) y `TensioWidgets` (datos
   reales + RemoteViews) reutilizables.
1o. **Widgets: previews, redimensionado y fluidos (encargo del
   usuario + mockup «Estados de carga»)**:
   - **Vista previa en el launcher**: `previewImage` con PNGs
   renderizados por el propio motor (exportados desde la galería) +
   `previewLayout`; ahora el selector de widgets muestra cada formato.
   - **Redimensionables**: `resizeMode="horizontal|vertical"` en los
   8 widgets + renderizado al tamaño real de cada widget vía
   `getAppWidgetOptions` (nítidos al estirar).
   - **3 widgets nuevos**: `capsule 2x2` (cápsula segmentada del
   mockup), `fluid circle 2x2` (círculo con líquido + chip %) y
   `fluid capsule 4x1` (cápsula con oleaje). Ya son 8 formatos.
   - **Paleta de 6 estados** del mockup «Estados de carga» (Crítica
   ≤10, Baja ≤20, Intermedia ≤60, Avanzada ≤80, Umbral <100, Completa
   100) aplicada a los indicadores de los widgets (`stateColor`).
   - **Fix solapes**: la marca «TENSIO» del dial/vertical se solapaba
   con el círculo; ahora cada render reserva su franja y la geometría
   es adaptativa. Ver `F5_widgets_galeria2/3_EN`.
1p. **4 estilos de indicador en el home (mockup «Estados de carga»)**:
   además de Anillo y Batería, ahora el hero admite **Cápsula**
   (`CapsuleGaugeView`, segmentos que se rellenan con la paleta de 6
   estados) y **Círculo** (`FluidCircleView`, líquido animado con
   oleaje/burbujas y chip %, paleta fluida). Selector de 4 opciones
   en Configuración → Widgets. Ver `F5_home_capsula_EN` y
   `F5_home_circulo_EN`.
1q. **Splash + detalle de sesión + borrado + probador de sonidos**:
   - **Splash premium** (mockup 01, el último sin implementar):
   `SplashActivity` con halo cálido, wordmark, tagline, filete
   champagne y crédito EMJ, entrada animada + sonido `app_startup`
   del kit. Es ahora el launcher de la app. Ver `F5_splash_EN`.
   - **Detalle de sesión** (`SessionDetailActivity`): sustituye al
   toast «próximamente» del Historial — duración, +pp, nivel
   inicial→final, temperatura, inicio/fin con datos reales. Ver
   `F5_sesion_detalle_EN`.
   - **Borrar sesiones**: botón con confirmación + `removeSessionJson`
   (pura, con tests) — el historial se refresca al volver.
   - **Probador de sonidos** (`SoundsActivity`, Ajustes → Sonidos y
   vibración): los 14 avisos del SOUND_KIT con Play + prueba de
   vibración. Ver `F5_sonidos_EN`.
   - Dependencia `org.json:json` para tests JVM (JSON real en tests).
1r. **Retoques finales pre-QA**:
   - **Versión consistente**: `versionName = 1.0` y la pantalla Acerca
   de lee la versión **dinámica** de la APK (ya no puede desincronizarse).
   - **Atajos de app** (`res/xml/shortcuts.xml`): long-press en el
   icono → Temperatura · Línea de tiempo · Widgets (verificados con
   `cmd shortcut`).
   - **Auditoría ES/EN**: paridad completa de traducciones (0 claves
   faltantes en ambos idiomas).
   - **Limpieza**: `bg_dial.xml` sin uso, import Toast suelto y
   `about_text` obsoleto, eliminados.
   - **Accesibilidad**: descripciones de contenido en los indicadores
   nuevos (Cápsula/Círculo).
   - **Sonido del splash** como jingle de marca (suena al abrir la app
   aunque el modo nocturno esté activo — acción explícita del usuario).
1s. **Popup premium de alerta + widget status (mockup Premium Popup)**:
   - **Popup sobre cualquier pantalla** (`AlertPopup`, overlay
   `SYSTEM_ALERT_WINDOW`): se muestra al llegar a un aviso (nivel,
   completa, temperatura, conexión) **con o sin sonido/voz y con el
   teléfono en silencio** — canal visual independiente. Réplica del
   mockup: logo + ✕, título del aviso, pill «Charging · USB», gauge
   real («BATTERY»), tiempo estimado honesto, próximo aviso, tarjetas
   temperatura/voltaje/corriente/sesión, pie con inicio +pp y botón
   «Ver sesión» (degradado champagne) → Charging Screen. Auto-cierre
   a los 20 s. Interruptor «Aviso emergente» en Alertas + permiso
   solicitado desde el home. Ver `F5_popup_alerta_EN`.
   - **Widget `status 4x4`** gemelo del popup (el usuario lo pidió):
   mismo panel con datos reales, actualización en vivo y preview
   renderizado. Ya son 9 widgets. Ver `F5_widget_status_EN`.
   - **Fix rótulo del gauge**: el `letterSpacing` de la marca se
   filtraba al rótulo («CURRENT LEVEL» se ensanchaba) + autoajuste
   del texto al anillo.
   - Hallazgo MIUI: el permiso de overlay concedido por adb se revoca
   a los ~20 s; el flujo real (Ajustes) persiste.
2. **Hueco inferior relleno**: tarjeta «Próximo aviso» (nivel + estado,
   abre Alertas… en la práctica muestra el dato y sirve de resumen),
   tarjeta «Sesión actual» (minutos · +puntos) con «Ver detalle» →
   Historial, aviso honesto y crédito. Ver captura
   `F5_charging_mejorada_EN_2026-12-24.png` (100 % con campana, 80 %,
   20 % con campana; 84 min · +11 puntos reales).

## Siguiente paso

Queda pendiente decidir qué más pulir antes de **F5 — QA y release**.

## Autorizaciones

- ✅ Commit `01d7478` (lote Datos/Gantt/Configuración/voz).
- ✅ Estas pantallas: encargo del usuario (mockups aportados).
- ❌ Commit de este lote: pendiente.
- ❌ Push, releases, web, publicación: **no** autorizados (prohibidos).
