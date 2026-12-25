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

## Blackwater

Un gran bisel de energía y cámara central de líquido translúcido.

**Recurso de marca:** Monograma svg/logo/symbol.svg; dial_075.svg y circular_fill_075.svg.

[Normal SVG](../faces/es/normal/01_blackwater.svg) · [AOD SVG](../faces/es/aod/01_blackwater.svg) · [Mockup](../mockups/01_blackwater.png) · [Referencia animada](../animated/01_blackwater_motion.svg)

### Geometría y tratamientos

| Modo | Elemento | Posición/dimensión (px) | Tratamiento |
|---|---|---|---|
| Normal | Bisel de pantalla | (225,225); r224–160 | 64 px de anchura; 50 marcas cada 7.2°, 10 mayores; arco r186, 10 px, 75% = 270°; pistas #282D30, activo #29B6D8 |
| Normal | Cámara | (225,225), r156 | Máscara circular; nivel y147 al 75%; amplitud control 15 px; dos ondas, 5.6 s en referencia animada; cuerpo cian 68→2.5% opacidad |
| Normal | Bordes | r156 y r154; x178–272 y319 | Champagne .8 px y reflejo blanco .8 px, separador .8 px |
| AOD | Arco | (225,225) r186 | Trazo 2 px cian, 0–270°; sin fluido ni bisel lleno |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma |
|---|---|---|---|
| Móvil | 155,239,140,73 px (34.4%, 53.1%, 31.1%, 16.2%) | 155,239,140,73 px (34.4%, 53.1%, 31.1%, 16.2%) | Rectangular redondeado; vincula arco y líquido |
| Reloj | 150,327,150,29 px (33.3%, 72.7%, 33.3%, 6.4%) | 150,327,150,29 px (33.3%, 72.7%, 33.3%, 6.4%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 138 (50.0%, 30.7%) | 15 | 2 | #9AA3AA | middle |
| 10:08 | 225, 220 (50.0%, 48.9%) | 72 | 0.25 | #FFFFFF | middle |
| MÓVIL | 225, 256 (50.0%, 56.9%) | 14 | 1.8 | #FFFFFF | middle |
| 75% | 225, 303 (50.0%, 67.3%) | 46 | -0.7 | #29B6D8 | middle |
| RELOJ  68% | 225, 347 (50.0%, 77.1%) | 19 | 0.6 | #FFFFFF | middle |

### Tipografía — AOD

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 140 (50.0%, 31.1%) | 15 | 2 | #FFFFFF | middle |
| 10:08 | 225, 220 (50.0%, 48.9%) | 72 | 0.25 | #FFFFFF | middle |
| MÓVIL | 225, 256 (50.0%, 56.9%) | 14 | 1.6 | #FFFFFF | middle |
| 75% | 225, 303 (50.0%, 67.3%) | 43 | 0 | #29B6D8 | middle |
| RELOJ  68% | 225, 347 (50.0%, 77.1%) | 19 | 0.6 | #FFFFFF | middle |

**Variaciones:** aplicar el mapa de seis estados a las capas semánticas indicadas. No alterar fondo ni acentos de marca.
