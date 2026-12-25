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

---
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

---
## Aqua Vault

Dos ventanas de líquido con bordes champagne y micrográficos.

**Recurso de marca:** Monograma original; cápsula y vertical_075.svg.

[Normal SVG](../faces/es/normal/03_aqua_vault.svg) · [AOD SVG](../faces/es/aod/03_aqua_vault.svg) · [Mockup](../mockups/03_aqua_vault.png) · [Referencia animada](../animated/03_aqua_vault_motion.svg)

### Geometría y tratamientos

| Modo | Elemento | Posición/dimensión (px) | Tratamiento |
|---|---|---|---|
| Normal | Bisel | r224–169 | 55 px, 60 marcas; 4 índices interiores |
| Normal | Ventanas de líquido | x100/239, y218,111×93 | r16 borde champagne 1px; interior x105/244, y223,101×83, r12; onda control 5px; niveles medios y243.75/249.56 |
| Normal | Micrográficos | x118/257, y319,75×3 | 75% y 68% longitud; cian sobre gris |
| AOD | Ventanas | x100/239, y218,111×93 | Contorno blanco .85 px; líneas horizontales semánticas 1.7 px representan altura de nivel |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma |
|---|---|---|---|
| Móvil | 100,218,111,110 px (22.2%, 48.4%, 24.7%, 24.4%) | 100,218,111,93 px (22.2%, 48.4%, 24.7%, 20.7%) | Rectangular redondeado |
| Reloj | 239,218,111,110 px (53.1%, 48.4%, 24.7%, 24.4%) | 239,218,111,93 px (53.1%, 48.4%, 24.7%, 20.7%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 132 (50.0%, 29.3%) | 14 | 1.8 | #9AA3AA | middle |
| 10:08 | 225, 200 (50.0%, 44.4%) | 68 | 0 | #FFFFFF | middle |
| MÓVIL | 155.5, 239 (34.6%, 53.1%) | 12 | 1.25 | #FFFFFF | middle |
| 75% | 155.5, 288 (34.6%, 64.0%) | 33 | -0.6 | #FFFFFF | middle |
| RELOJ | 294.5, 239 (65.4%, 53.1%) | 12 | 1.25 | #FFFFFF | middle |
| 68% | 294.5, 288 (65.4%, 64.0%) | 33 | -0.6 | #FFFFFF | middle |

### Tipografía — AOD

| Texto ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 132 (50.0%, 29.3%) | 14 | 1.8 | #FFFFFF | middle |
| 10:08 | 225, 200 (50.0%, 44.4%) | 68 | 0 | #FFFFFF | middle |
| MÓVIL | 155.5, 239 (34.6%, 53.1%) | 12 | 1.1 | #FFFFFF | middle |
| 75% | 155.5, 288 (34.6%, 64.0%) | 31 | 0 | #29B6D8 | middle |
| RELOJ | 294.5, 239 (65.4%, 53.1%) | 12 | 1.1 | #FFFFFF | middle |
| 68% | 294.5, 288 (65.4%, 64.0%) | 31 | 0 | #FFFFFF | middle |

**Variaciones:** aplicar el mapa de seis estados a las capas semánticas indicadas. No alterar fondo ni acentos de marca.

---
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

---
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

---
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

## Prioridad de desarrollo

1. Obsidian: el bisel fluido es un elemento memorable, validar máscara, nivel y movimiento.
2. Titan: reloj analógico distintivo con doble fluido independiente.
3. Nightfall: máxima utilidad de telemetría de carga.

Blackwater, Aqua Vault y Graphite completan la colección.
