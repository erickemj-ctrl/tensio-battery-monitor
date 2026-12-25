# TENSIO Real Dark — especificación visual

**Galaxy Watch 4 · 450×450 px · Designed by EMJ Apps**

Conceptos de diseño, no programación Wear OS. Se conserva la geometría del monograma de TENSIO con variante monocromática champagne. Manrope 400, fuente del kit móvil. Esfera redonda centro (225,225) y r225; fondo AMOLED #000000. El bisel es una capa gráfica dentro de la pantalla, no una modificación del hardware: se extiende de r224 a r159–169 (55–65 px). Negros y grafitos derivados de #000000, #12161A, #191D20 y #282D30, acentos #F2CA81 / #E79B77, blanco #FFFFFF y secundario #9AA3AA. Cada elemento editable en el SVG; textos con posiciones x/línea base y, px de referencia (no sp). Tamaños de etiqueta a validar a escala real.

Normal permite degradados oscuros, reflexiones finas, ondas, menisco y motas de luz ligeras. Estos efectos visuales recrean una apariencia de líquido, no una simulación física. En los cuatro estilos fluidos se incluye una referencia de movimiento SVG con interpolación vectorial de 5.6 s (SMIL) y un GIF de Blackwater. Las ondas oscilan manteniendo la altura media de nivel y no simulan cambios de carga; los SVG animados están pensados para un navegador compatible, no como archivos WFF instalables. No se ha medido consumo ni compatibilidad en el reloj.

**AOD:** como máximo tres colores (negro, blanco y color semántico del móvil), sin degradados/fluido relleno, glows ni movimiento. El reloj se muestra blanco en AOD. Los mockups de hardware son ilustraciones vectoriales conceptuales, no fotografía o CAD oficial.

**Datos de ejemplo**: 10:08, 25 dic, móvil 75%, reloj 68%; Nightfall ejemplifica móvil cargando (75% verde), 18 min estimados al 85%, temperatura 34.2 °C. Los gráficos muestran niveles actuales comparables en eje común de 0–100, no históricos inventados. En fluidos, el nivel es altura vertical relativa (y inferior − altura×nivel/100), no proporción exacta del área de una máscara curva. Si no existe dato presentar —; ocultar ETA sin estimación válida. Las complicaciones son propuestas de regiones; el proveedor del móvil es propio, y todos los gráficos consumen el mismo dato. La conexión BLE y las funciones WFF quedan por implementar/validar.

## Colores semánticos de todos los conceptos

| Estado | Intervalo | HEX |
|---|---|---|
| Crítica | 5–10% | #FF5C68 |
| Baja | 11–20% | #FFB547 |
| Intermedia | 21–60% | #FF6B00 |
| Avanzada | 61–80% | #29B6D8 |
| Umbral | 81–99% | #85D99A |
| Completa / cargando | 100% o cargando | #42D66B |

Se mantiene #85D99A como propuesta para el verde suave no definido en el brief. El 0–4% no tenía categoría: se recomienda incluirlo en crítica. Carga tiene prioridad cromática, sin alterar el llenado del nivel. En Normal se colorea cada cifra/medidor semántico según el nivel de su dispositivo; AOD solo cambia color móvil. Monograma y acentos champagne no cambian. Los fondos de esferas son negro puro, el bisel gráfico es grafito. Posiciones porcentuales = coordenada/450×100. SVG es referencia definitiva.

## Nightfall

Panel de carga con escalas independientes, comparativa, ETA y temperatura.

**Recurso de marca:** Monograma original; medidores del kit y tarjetas de carga/temperatura.

[Normal SVG](../faces/es/normal/06_nightfall.svg) · [AOD SVG](../faces/es/aod/06_nightfall.svg) · [Mockup](../mockups/06_nightfall.png)

### Geometría y tratamientos

| Modo | Elemento | Posición/dimensión (px) | Tratamiento |
|---|---|---|---|
| Normal | Bisel | r224–165 | 59 px; 60 marcas; dos arcos r187 de 130°; móvil 75% verde, reloj 68% cian; 9 px |
| Normal | Gráfico | x135–279; y220–289 | Eje común 0–100, 5 líneas de .8 px; barras x135 y234/271,144×12, 108/97.92 px activas |
| Normal | Telemetría | x110–340, y301 | Divisor champagne .9px; ETA/temperatura debajo; divisor vertical gris 1px |
| AOD | Barras | x135, y240/285 | 2 px verde y blanco, sin eje ni detalles auxiliares |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma |
|---|---|---|---|
| Móvil | 60,225,299,28 px (13.3%, 50.0%, 66.4%, 6.2%) | 60,225,299,28 px (13.3%, 50.0%, 66.4%, 6.2%) | Rectangular redondeado |
| Reloj | 60,262,299,28 px (13.3%, 58.2%, 66.4%, 6.2%) | 60,270,299,28 px (13.3%, 60.0%, 66.4%, 6.2%) | Rectangular redondeado |
| ETA | 93,309,116,47 px (20.7%, 68.7%, 25.8%, 10.4%) | — | Rectangular redondeado |
| Temperatura | 240,309,118,47 px (53.3%, 68.7%, 26.2%, 10.4%) | — | Rectangular redondeado |

### Tipografía — NORMAL

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10:08 | 225, 164 (50.0%, 36.4%) | 67 | 0.45 | #FFFFFF | middle |
| CARGANDO | 239, 189 (53.1%, 42.0%) | 14 | 1.3 | #42D66B | middle |
| 0 | 135, 215 (30.0%, 47.8%) | 11 | 0 | #9AA3AA | middle |
| 25 | 171, 215 (38.0%, 47.8%) | 11 | 0 | #9AA3AA | middle |
| 50 | 207, 215 (46.0%, 47.8%) | 11 | 0 | #9AA3AA | middle |
| 75 | 243, 215 (54.0%, 47.8%) | 11 | 0 | #9AA3AA | middle |
| 100 | 279, 215 (62.0%, 47.8%) | 11 | 0 | #9AA3AA | middle |
| MÓVIL | 126, 245 (28.0%, 54.4%) | 12 | 0.65 | #9AA3AA | end |
| 75% | 327, 247 (72.7%, 54.9%) | 23 | 0 | #42D66B | middle |
| RELOJ | 126, 282 (28.0%, 62.7%) | 12 | 0.65 | #9AA3AA | end |
| 68% | 327, 284 (72.7%, 63.1%) | 23 | 0 | #29B6D8 | middle |
| ETA AL 85% | 151, 323 (33.6%, 71.8%) | 12 | 0.6 | #9AA3AA | middle |
| 18 min | 151, 351 (33.6%, 78.0%) | 25 | -0.3 | #F2CA81 | middle |
| TEMP. MÓVIL | 299, 323 (66.4%, 71.8%) | 12 | 0.45 | #9AA3AA | middle |
| 34.2°C | 299, 351 (66.4%, 78.0%) | 25 | -0.4 | #FFFFFF | middle |

### Tipografía — AOD

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10:08 | 225, 164 (50.0%, 36.4%) | 67 | 0.45 | #FFFFFF | middle |
| CARGANDO | 225, 193 (50.0%, 42.9%) | 14 | 1.4 | #42D66B | middle |
| MÓVIL | 126, 245 (28.0%, 54.4%) | 12 | 0.65 | #FFFFFF | end |
| 75% | 327, 247 (72.7%, 54.9%) | 23 | 0 | #42D66B | middle |
| RELOJ | 126, 290 (28.0%, 64.4%) | 12 | 0.65 | #FFFFFF | end |
| 68% | 327, 292 (72.7%, 64.9%) | 23 | 0 | #FFFFFF | middle |

**Variaciones:** aplicar el mapa de seis estados a las capas semánticas indicadas. No alterar fondo ni acentos de marca.
