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

## Graphite

Dos escalas semicirculares segmentadas y dos barras de batería.

**Recurso de marca:** Monograma original; dial_075.svg y capsule_075.svg.

[Normal SVG](../faces/es/normal/04_graphite.svg) · [AOD SVG](../faces/es/aod/04_graphite.svg) · [Mockup](../mockups/04_graphite.png)

### Geometría y tratamientos

| Modo | Elemento | Posición/dimensión (px) | Tratamiento |
|---|---|---|---|
| Normal | Bisel doble escala | r224–165; centro r196 | 59 px; 25 segmentos por escala, 140° por lado; segmento 3.8° y trazo 14 px; parcial al final para precisión |
| Normal | Escala móvil/reloj | 200°–340° / 20°–160° | 75% / 68% del recorrido; r204 bisel champagne .8 px |
| Normal | Micrográficos | x139, y255/290,148×11 | 75%=111 px y 68%=100.64 px; r5.5; cian sobre #12161A, eje 0–100 |
| AOD | Arcos y barras | r196; x139, y260/295 | Arcos 2/1.6 px, barras 1.5 px; cian y blanco |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma |
|---|---|---|---|
| Móvil | 60,244,305,28 px (13.3%, 54.2%, 67.8%, 6.2%) | 60,244,305,28 px (13.3%, 54.2%, 67.8%, 6.2%) | Rectangular redondeado |
| Reloj | 60,279,305,28 px (13.3%, 62.0%, 67.8%, 6.2%) | 60,279,305,28 px (13.3%, 62.0%, 67.8%, 6.2%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 139 (50.0%, 30.9%) | 14 | 1.6 | #9AA3AA | middle |
| 10:08 | 225, 218 (50.0%, 48.4%) | 72 | 0.2 | #FFFFFF | middle |
| MÓVIL | 128, 266 (28.4%, 59.1%) | 13 | 0.75 | #9AA3AA | end |
| 75% | 332, 267 (73.8%, 59.3%) | 24 | 0 | #29B6D8 | middle |
| RELOJ | 128, 301 (28.4%, 66.9%) | 13 | 0.75 | #9AA3AA | end |
| 68% | 332, 302 (73.8%, 67.1%) | 24 | 0 | #29B6D8 | middle |
| 0 | 139, 339 (30.9%, 75.3%) | 12 | 0 | #9AA3AA | middle |
| 100 | 287, 339 (63.8%, 75.3%) | 12 | 0 | #9AA3AA | middle |

### Tipografía — AOD

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 139 (50.0%, 30.9%) | 14 | 1.6 | #FFFFFF | middle |
| 10:08 | 225, 218 (50.0%, 48.4%) | 72 | 0.2 | #FFFFFF | middle |
| MÓVIL | 128, 266 (28.4%, 59.1%) | 13 | 0.75 | #FFFFFF | end |
| 75% | 332, 267 (73.8%, 59.3%) | 24 | 0 | #29B6D8 | middle |
| RELOJ | 128, 301 (28.4%, 66.9%) | 13 | 0.75 | #FFFFFF | end |
| 68% | 332, 302 (73.8%, 67.1%) | 24 | 0 | #FFFFFF | middle |

**Variaciones:** aplicar el mapa de seis estados a las capas semánticas indicadas. No alterar fondo ni acentos de marca.
