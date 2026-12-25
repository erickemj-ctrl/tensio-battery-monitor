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

## Titan

Una esfera analógica con bisel de minutos y dos registros fluidos.

**Recurso de marca:** Monograma original; dial_075.svg y circular_fill_075.svg.

[Normal SVG](../faces/es/normal/02_titan.svg) · [AOD SVG](../faces/es/aod/02_titan.svg) · [Mockup](../mockups/02_titan.png) · [Referencia animada](../animated/02_titan_motion.svg)

### Geometría y tratamientos

| Modo | Elemento | Posición/dimensión (px) | Tratamiento |
|---|---|---|---|
| Normal | Bisel | r224–169 | 55 px de ancho; 60 marcas, índices cada 5 minutos, números de 13 px; champagne/gris |
| Normal | Manecillas | (225,225); r98/r139 | 7/3.6 px; 304°/48° a 10:08; blanco/champagne |
| Normal | Subesferas | (150,315)/(300,315), r49/45/42 | Panel #12161A, clip r42, onda control 5px; 75% móvil: y294; 68% reloj: y299.88; arco 270° proporcional |
| AOD | Bisel simplificado y registros | r192–212; r47 | 4 marcas blancas; manos 5/3 px; 2 arcos 1.6 px y valores |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma |
|---|---|---|---|
| Móvil | 101,266,98,98 px (22.4%, 59.1%, 21.8%, 21.8%) | 101,266,98,98 px (22.4%, 59.1%, 21.8%, 21.8%) | Circular r49 |
| Reloj | 251,266,98,98 px (55.8%, 59.1%, 21.8%, 21.8%) | 251,266,98,98 px (55.8%, 59.1%, 21.8%, 21.8%) | Circular r49 |

### Tipografía — NORMAL

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 00 | 225, 45.8 (50.0%, 10.2%) | 13 | 0.3 | #9AA3AA | middle |
| 05 | 317, 70.45 (70.4%, 15.7%) | 13 | 0.3 | #9AA3AA | middle |
| 10 | 384.35, 137.8 (85.4%, 30.6%) | 13 | 0.3 | #9AA3AA | middle |
| 15 | 409, 229.8 (90.9%, 51.1%) | 13 | 0.3 | #9AA3AA | middle |
| 20 | 384.35, 321.8 (85.4%, 71.5%) | 13 | 0.3 | #9AA3AA | middle |
| 25 | 317, 389.15 (70.4%, 86.5%) | 13 | 0.3 | #9AA3AA | middle |
| 30 | 225, 413.8 (50.0%, 92.0%) | 13 | 0.3 | #9AA3AA | middle |
| 35 | 133, 389.15 (29.6%, 86.5%) | 13 | 0.3 | #9AA3AA | middle |
| 40 | 65.65, 321.8 (14.6%, 71.5%) | 13 | 0.3 | #9AA3AA | middle |
| 45 | 41, 229.8 (9.1%, 51.1%) | 13 | 0.3 | #9AA3AA | middle |
| 50 | 65.65, 137.8 (14.6%, 30.6%) | 13 | 0.3 | #9AA3AA | middle |
| 55 | 133, 70.45 (29.6%, 15.7%) | 13 | 0.3 | #9AA3AA | middle |
| 25 DIC | 225, 142 (50.0%, 31.6%) | 14 | 1.6 | #9AA3AA | middle |
| MÓVIL | 150, 310 (33.3%, 68.9%) | 12 | 0.8 | #FFFFFF | middle |
| 75% | 150, 336 (33.3%, 74.7%) | 26 | -0.4 | #FFFFFF | middle |
| RELOJ | 300, 310 (66.7%, 68.9%) | 12 | 0.8 | #FFFFFF | middle |
| 68% | 300, 336 (66.7%, 74.7%) | 26 | -0.4 | #FFFFFF | middle |

### Tipografía — AOD

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 142 (50.0%, 31.6%) | 14 | 1.5 | #FFFFFF | middle |
| MÓVIL | 150, 310 (33.3%, 68.9%) | 12 | 0.8 | #FFFFFF | middle |
| 75% | 150, 336 (33.3%, 74.7%) | 25 | 0 | #29B6D8 | middle |
| RELOJ | 300, 310 (66.7%, 68.9%) | 12 | 0.8 | #FFFFFF | middle |
| 68% | 300, 336 (66.7%, 74.7%) | 25 | 0 | #FFFFFF | middle |

**Variaciones:** aplicar el mapa de seis estados a las capas semánticas indicadas. No alterar fondo ni acentos de marca.
