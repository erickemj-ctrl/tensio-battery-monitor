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

## Obsidian

El bisel se convierte en una cámara anular de líquido.

**Recurso de marca:** Monograma original; circular_fill_075.svg y dial_075.svg.

[Normal SVG](../faces/es/normal/05_obsidian.svg) · [AOD SVG](../faces/es/aod/05_obsidian.svg) · [Mockup](../mockups/05_obsidian.png) · [Referencia animada](../animated/05_obsidian_motion.svg)

### Geometría y tratamientos

| Modo | Elemento | Posición/dimensión (px) | Tratamiento |
|---|---|---|---|
| Normal | Cámara anular/bisel | (225,225), r214–159 | 55 px de líquido; clip evenodd; nivel medio y118 al 75%, control onda 16 px; degradado 68→2.5% y reflejos |
| Normal | Exterior/interior | r224, r220, r214, r159 | Gradiente grafito, líneas champagne; 60 marcas superiores; esfera central negra |
| Normal | Arco proporcional | r176, 0–270° | Cian 3.3 px; pista gris 2.3 px |
| AOD | Arco y borde | r176/r159 | Trazo cian 2.2 px y blanco .7 px; sin líquido |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma |
|---|---|---|---|
| Móvil | 150,236,150,74 px (33.3%, 52.4%, 33.3%, 16.4%) | 150,236,150,74 px (33.3%, 52.4%, 33.3%, 16.4%) | Rectangular redondeado; vincula cámara anular |
| Reloj | 150,323,150,29 px (33.3%, 71.8%, 33.3%, 6.4%) | 150,323,150,29 px (33.3%, 71.8%, 33.3%, 6.4%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 140 (50.0%, 31.1%) | 15 | 1.8 | #9AA3AA | middle |
| 10:08 | 225, 218 (50.0%, 48.4%) | 72 | 0.4 | #FFFFFF | middle |
| MÓVIL | 225, 254 (50.0%, 56.4%) | 14 | 1.8 | #9AA3AA | middle |
| 75% | 225, 298 (50.0%, 66.2%) | 47 | -0.5 | #29B6D8 | middle |
| RELOJ  68% | 225, 344 (50.0%, 76.4%) | 19 | 0.8 | #FFFFFF | middle |

### Tipografía — AOD

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 140 (50.0%, 31.1%) | 15 | 1.8 | #FFFFFF | middle |
| 10:08 | 225, 218 (50.0%, 48.4%) | 72 | 0.4 | #FFFFFF | middle |
| MÓVIL | 225, 254 (50.0%, 56.4%) | 14 | 1.8 | #FFFFFF | middle |
| 75% | 225, 298 (50.0%, 66.2%) | 45 | 0 | #29B6D8 | middle |
| RELOJ  68% | 225, 344 (50.0%, 76.4%) | 19 | 0.8 | #FFFFFF | middle |

**Variaciones:** aplicar el mapa de seis estados a las capas semánticas indicadas. No alterar fondo ni acentos de marca.
