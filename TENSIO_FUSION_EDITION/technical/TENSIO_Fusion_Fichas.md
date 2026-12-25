# TENSIO Fusion Edition — fichas técnicas

Galaxy Watch 4 · 450 × 450 px · Designed by EMJ Apps

**Diseño conceptual, no programación.** Lienzo circular, centro (225,225), radio 225, fondo negro AMOLED #000000. Se mantiene la geometría del monograma original de TENSIO con acabado monocromo champagne. Manrope Regular 400 (tipografía del kit móvil). Los tamaños son píxeles del lienzo de referencia, no sp: verificar escalado y legibilidad en el reloj. Las coordenadas de texto se miden por x y línea base y. Forma de cada slot propuesta para WFF; en implementación validar proveedor BLE y las regiones, así como soporte de gráficos y ondas; no se ha probado WFF, autonomía ni hardware real.

Los biseles y efectos se componen exclusivamente de formas, trazos y degradados vectoriales. Normal: #FFFFFF, #9AA3AA, #F2CA81, #E79B77, #12161A, #191D20, #282D30 y colores semánticos. En AOD: #000000, #FFFFFF y un único color semántico del móvil; no gradient, rellenos líquidos ni glow. La batería del reloj aparece blanca. No segundos ni animaciones decorativas.

Ejemplo estático: 10:08, 25 dic; batería del móvil 75%, del reloj 68%; Matrix simula el móvil cargando (75% verde), ETA 18 min al próximo aviso 85% y temperatura 34.2 °C. Datos ilustrativos, no mediciones. El gráfico representa el nivel actual de cada batería, no una serie histórica inventada. Si falta un dato, mostrar —; ocultar ETA si no hay estimación válida. El color de carga tiene prioridad sobre el nivel, pero nunca llena más de su porcentaje. En fluidos, la altura media del líquido se calcula como yInferior − altura×nivel/100, no como proporción exacta del área de una máscara curva. Los SVG son estáticos; el movimiento de ondas sería una opción a validar en WFF.

## Mapa semántico (común a los seis conceptos)

| Estado | Nivel | Color |
|---|---|---|
| Crítica | 5–10% | #FF5C68 |
| Baja | 11–20% | #FFB547 |
| Intermedia | 21–60% | #FF6B00 |
| Avanzada | 61–80% | #29B6D8 |
| Umbral | 81–99% | #85D99A |
| Completa/cargando | 100% o cargando | #42D66B |

Se conserva #85D99A como propuesta para el verde suave no especificado en el brief original; se recomienda mapear 0–4% a crítica (intervalo no definido en el brief). Para las variantes cambiar únicamente las capas semánticas del móvil o reloj en Normal y las del móvil en AOD, no los fondos o acentos de marca. Las etiquetas se localizan ES/EN; sin datos no disponibles inventados en implementación. No se entrega código compilado ni integración funcional.

Las posiciones porcentuales se calculan con px/450×100. Los slots incluyen ambos valores y los textos se extraen del SVG para eliminar ambigüedad. El SVG es la referencia exacta de la geometría.

## Abyss

Cámara líquida central con profundidad y onda fina, rodeada de biseles concéntricos y arco activo.

**Recurso de marca:** Monograma svg/logo/symbol.svg; dial_075.svg y circular_fill_075.svg del kit; onda original nueva.

[Normal SVG](../faces/es/normal/01_abyss.svg) · [AOD SVG](../faces/es/aod/01_abyss.svg) · [Mockup Normal/AOD](../mockups/01_abyss.png)

### Geometría

| Modo | Elemento | Posición y dimensión (px) | Trazo y color |
|---|---|---|---|
| Normal | Bisel | (225,225), r219/215/204 | 60 marcas cada 6°, mayores 2.1 px; menores .9; champagne/gris |
| Normal | Cámara | (225,225), r178 | Máscara circular; nivel vertical 75%: y136; ondas 14 px, 2.3/1.15 px; degradado cian 38%→4.5% |
| Normal | Arco de nivel | (225,225), r194 | 0–270° a 75%; 3.4 px cian + pista gris 2 px |
| Normal | Separador | x162–288, y333 | Champagne .9 px |
| AOD | Arco activo | r194 | 0–270°, 1.5 px cian; no ondas ni relleno |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma propuesta |
|---|---|---|---|
| Móvil | 155,241,140,80 px (34.4%, 53.6%, 31.1%, 17.8%) | 155,241,140,80 px (34.4%, 53.6%, 31.1%, 17.8%) | Rectangular redondeado; controla líquido y arco |
| Reloj | 145,340,160,35 px (32.2%, 75.6%, 35.6%, 7.8%) | 145,340,160,35 px (32.2%, 75.6%, 35.6%, 7.8%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 129 (50.0%, 28.7%) | 15 | 2.2 | #9AA3AA | middle |
| 10:08 | 225, 220 (50.0%, 48.9%) | 76 | 1 | #FFFFFF | middle |
| MÓVIL | 225, 260 (50.0%, 57.8%) | 15 | 2 | #FFFFFF | middle |
| 75% | 225, 312 (50.0%, 69.3%) | 53 | -0.8 | #29B6D8 | middle |
| RELOJ  68% | 225, 363 (50.0%, 80.7%) | 20 | 1.2 | #FFFFFF | middle |

### Tipografía — AOD

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 132 (50.0%, 29.3%) | 15 | 2 | #FFFFFF | middle |
| 10:08 | 225, 220 (50.0%, 48.9%) | 75 | 1 | #FFFFFF | middle |
| MÓVIL | 225, 260 (50.0%, 57.8%) | 15 | 1.8 | #FFFFFF | middle |
| 75% | 225, 312 (50.0%, 69.3%) | 48 | -0.5 | #29B6D8 | middle |
| RELOJ  68% | 225, 363 (50.0%, 80.7%) | 20 | 1.1 | #FFFFFF | middle |

**Variaciones cromáticas:** aplicar el mapa de seis estados en las capas de energía. La complicación móvil es propia de TENSIO; los arcos y fluidos consumen el mismo dato sin agregar slots.

---
## Chronos

Esfera analógica con bisel de minutos y dos subesferas líquidas independientes.

**Recurso de marca:** Monograma, dial_075.svg y circular_fill_075.svg como referencia de subesferas.

[Normal SVG](../faces/es/normal/02_chronos.svg) · [AOD SVG](../faces/es/aod/02_chronos.svg) · [Mockup Normal/AOD](../mockups/02_chronos.png)

### Geometría

| Modo | Elemento | Posición y dimensión (px) | Trazo y color |
|---|---|---|---|
| Normal | Bisel de minutos | (225,225), r218/214/201 | 60 marcas, índices cada 5 min; champagne/gris; 2.1/.9 px |
| Normal | Manecillas | (225,225), r87/r121 | 6.5/3.5 px, 304°/48° (10:08); blanco/champagne |
| Normal | Subesferas | (147,330), (303,330), r55/51/47 | Panel #12161A; borde champagne 1.15 px; clip circular r47; nivel vertical 75%/68% y306.5/313.08; onda 4.5 px |
| Normal | Arcos inferiores | r52 | 225°–(225+270×nivel/100); trazo 2.7 px |
| AOD | Hitos, manecillas y subesferas | r198–210, r87/r121, r51 | Cuatro índices blancos, manos blancas 5/3, arcos 1.65 px cian/blanco; sin líquido |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma propuesta |
|---|---|---|---|
| Móvil | 92,275,110,110 px (20.4%, 61.1%, 24.4%, 24.4%) | 92,275,110,110 px (20.4%, 61.1%, 24.4%, 24.4%) | Circular |
| Reloj | 248,275,110,110 px (55.1%, 61.1%, 24.4%, 24.4%) | 248,275,110,110 px (55.1%, 61.1%, 24.4%, 24.4%) | Circular |

### Tipografía — NORMAL

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 00 | 225, 42.5 (50.0%, 9.4%) | 12 | 0 | #9AA3AA | middle |
| 05 | 318.5, 67.55 (70.8%, 15.0%) | 12 | 0 | #9AA3AA | middle |
| 10 | 386.95, 136 (86.0%, 30.2%) | 12 | 0 | #9AA3AA | middle |
| 15 | 412, 229.5 (91.6%, 51.0%) | 12 | 0 | #9AA3AA | middle |
| 20 | 386.95, 323 (86.0%, 71.8%) | 12 | 0 | #9AA3AA | middle |
| 25 | 318.5, 391.45 (70.8%, 87.0%) | 12 | 0 | #9AA3AA | middle |
| 30 | 225, 416.5 (50.0%, 92.6%) | 12 | 0 | #9AA3AA | middle |
| 35 | 131.5, 391.45 (29.2%, 87.0%) | 12 | 0 | #9AA3AA | middle |
| 40 | 63.05, 323 (14.0%, 71.8%) | 12 | 0 | #9AA3AA | middle |
| 45 | 38, 229.5 (8.4%, 51.0%) | 12 | 0 | #9AA3AA | middle |
| 50 | 63.05, 136 (14.0%, 30.2%) | 12 | 0 | #9AA3AA | middle |
| 55 | 131.5, 67.55 (29.2%, 15.0%) | 12 | 0 | #9AA3AA | middle |
| 25 DIC | 225, 143 (50.0%, 31.8%) | 13 | 1.8 | #9AA3AA | middle |
| MÓVIL | 147, 325 (32.7%, 72.2%) | 13 | 1 | #FFFFFF | middle |
| 75% | 147, 350 (32.7%, 77.8%) | 27 | -0.45 | #FFFFFF | middle |
| RELOJ | 303, 325 (67.3%, 72.2%) | 13 | 1 | #FFFFFF | middle |
| 68% | 303, 350 (67.3%, 77.8%) | 27 | -0.45 | #FFFFFF | middle |

### Tipografía — AOD

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 143 (50.0%, 31.8%) | 14 | 2 | #FFFFFF | middle |
| MÓVIL | 147, 325 (32.7%, 72.2%) | 13 | 1 | #FFFFFF | middle |
| 75% | 147, 350 (32.7%, 77.8%) | 26 | 0 | #29B6D8 | middle |
| RELOJ | 303, 325 (67.3%, 72.2%) | 13 | 1 | #FFFFFF | middle |
| 68% | 303, 350 (67.3%, 77.8%) | 26 | 0 | #FFFFFF | middle |

**Variaciones cromáticas:** aplicar el mapa de seis estados en las capas de energía. La complicación móvil es propia de TENSIO; los arcos y fluidos consumen el mismo dato sin agregar slots.

---
## Hydra

Depósitos verticales de móvil/reloj con relleno ondulado y graduaciones laterales; hora apilada en el centro.

**Recurso de marca:** Monograma, vertical_075.svg y capsule_075.svg; depósitos de onda vectorial propia.

[Normal SVG](../faces/es/normal/03_hydra.svg) · [AOD SVG](../faces/es/aod/03_hydra.svg) · [Mockup Normal/AOD](../mockups/03_hydra.png)

### Geometría

| Modo | Elemento | Posición y dimensión (px) | Trazo y color |
|---|---|---|---|
| Normal | Bisel | r219/215/201 | 60 marcas, 2.1/.9 px |
| Normal | Depósitos | (63,151,84,150), (303,151,84,150) | r28; panel, borde champagne 1.15 px; terminal 46×8 |
| Normal | Interior | x71 y311; y159; 68×134 | r23; clip rectangular, 75% móvil y192.5, 68% reloj y201.88; ondas de amplitud 5 px; degradado 65%→12% |
| Normal | Graduación lateral | x153–162 y x291–297, y159–293 | 5 líneas 1.1 px, escala uniforme |
| AOD | Contornos y nivel | x71 y311, y159, 68×134 | Borde blanco 1.1 px, líneas de nivel 2 px (y192.5/201.88), sin relleno |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma propuesta |
|---|---|---|---|
| Móvil | 60,140,90,219 px (13.3%, 31.1%, 20.0%, 48.7%) | 69,153,72,206 px (15.3%, 34.0%, 16.0%, 45.8%) | Rectangular redondeado |
| Reloj | 300,140,90,219 px (66.7%, 31.1%, 20.0%, 48.7%) | 309,153,72,206 px (68.7%, 34.0%, 16.0%, 45.8%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 117 (50.0%, 26.0%) | 15 | 2.1 | #9AA3AA | middle |
| 10 | 225, 210 (50.0%, 46.7%) | 87 | -1.7 | #FFFFFF | middle |
| 08 | 225, 300 (50.0%, 66.7%) | 87 | -1.7 | #FFFFFF | middle |
| 75% | 105, 334 (23.3%, 74.2%) | 31 | -0.8 | #29B6D8 | middle |
| MÓVIL | 105, 354 (23.3%, 78.7%) | 14 | 1.2 | #9AA3AA | middle |
| 68% | 345, 334 (76.7%, 74.2%) | 31 | -0.8 | #29B6D8 | middle |
| RELOJ | 345, 354 (76.7%, 78.7%) | 14 | 1.2 | #9AA3AA | middle |

### Tipografía — AOD

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10 | 225, 210 (50.0%, 46.7%) | 83 | -1.7 | #FFFFFF | middle |
| 08 | 225, 300 (50.0%, 66.7%) | 83 | -1.7 | #FFFFFF | middle |
| 75% | 105, 334 (23.3%, 74.2%) | 30 | -0.4 | #29B6D8 | middle |
| MÓVIL | 105, 354 (23.3%, 78.7%) | 14 | 1.2 | #FFFFFF | middle |
| 68% | 345, 334 (76.7%, 74.2%) | 30 | -0.4 | #FFFFFF | middle |
| RELOJ | 345, 354 (76.7%, 78.7%) | 14 | 1.2 | #FFFFFF | middle |

**Variaciones cromáticas:** aplicar el mapa de seis estados en las capas de energía. La complicación móvil es propia de TENSIO; los arcos y fluidos consumen el mismo dato sin agregar slots.

---
## Spectra

Doble anillo de segmentos activos y escalas lineales independientes, con hora digital centrada.

**Recurso de marca:** Monograma, dial_075.svg y capsule_075.svg; nuevos anillos de 60 segmentos.

[Normal SVG](../faces/es/normal/04_spectra.svg) · [AOD SVG](../faces/es/aod/04_spectra.svg) · [Mockup Normal/AOD](../mockups/04_spectra.png)

### Geometría

| Modo | Elemento | Posición y dimensión (px) | Trazo y color |
|---|---|---|---|
| Normal | Doble anillo | (225,225), r204 y r187 | 60 segmentos de paso 6°, tramo 3.4°; trazos 4.8/3 px; 45 activos móvil, 40.8 equivalentes reloj (parcial al final). Cian sobre gris. |
| Normal | Bisel e índices | r219, r212; r170–179 | Champagne 1/1.5 px, gris 1 px |
| Normal | Micrográficos | 88,319 y 258,319; 104×5 | 75% y 68% relleno; escala de 5 marcas; divisor vertical champagne |
| AOD | Anillos reducidos | r204/r187 | 12 segmentos potenciales de 8°; mostrar nivel redondeado al entero más cercano, 9 y 8 activos; 1.5 px cian y blanco |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma propuesta |
|---|---|---|---|
| Móvil | 83,247,114,91 px (18.4%, 54.9%, 25.3%, 20.2%) | 83,247,114,65 px (18.4%, 54.9%, 25.3%, 14.4%) | Rectangular redondeado |
| Reloj | 253,247,114,91 px (56.2%, 54.9%, 25.3%, 20.2%) | 253,247,114,65 px (56.2%, 54.9%, 25.3%, 14.4%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 136 (50.0%, 30.2%) | 15 | 2.2 | #9AA3AA | middle |
| 10:08 | 225, 225 (50.0%, 50.0%) | 76 | 1.2 | #FFFFFF | middle |
| MÓVIL | 140, 267 (31.1%, 59.3%) | 14 | 1.5 | #9AA3AA | middle |
| 75% | 140, 302 (31.1%, 67.1%) | 35 | -0.4 | #29B6D8 | middle |
| RELOJ | 310, 267 (68.9%, 59.3%) | 14 | 1.5 | #9AA3AA | middle |
| 68% | 310, 302 (68.9%, 67.1%) | 35 | -0.4 | #29B6D8 | middle |

### Tipografía — AOD

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 137 (50.0%, 30.4%) | 15 | 2 | #FFFFFF | middle |
| 10:08 | 225, 225 (50.0%, 50.0%) | 76 | 1.2 | #FFFFFF | middle |
| MÓVIL | 140, 267 (31.1%, 59.3%) | 14 | 1.5 | #FFFFFF | middle |
| 75% | 140, 302 (31.1%, 67.1%) | 34 | -0.4 | #29B6D8 | middle |
| RELOJ | 310, 267 (68.9%, 59.3%) | 14 | 1.5 | #FFFFFF | middle |
| 68% | 310, 302 (68.9%, 67.1%) | 34 | -0.4 | #FFFFFF | middle |

**Variaciones cromáticas:** aplicar el mapa de seis estados en las capas de energía. La complicación móvil es propia de TENSIO; los arcos y fluidos consumen el mismo dato sin agregar slots.

---
## Matrix

Gráfico comparativo de barras con eje común 0–100, estado de carga, ETA y temperatura.

**Recurso de marca:** Monograma y lenguaje de tarjetas, gráficos de estadísticas, alertas y temperatura del kit; gráfico nuevo de niveles actuales.

[Normal SVG](../faces/es/normal/05_matrix.svg) · [AOD SVG](../faces/es/aod/05_matrix.svg) · [Mockup Normal/AOD](../mockups/05_matrix.png)

### Geometría

| Modo | Elemento | Posición y dimensión (px) | Trazo y color |
|---|---|---|---|
| Normal | Bisel | r219, r215, r205 | 60 marcas; champagne/gris |
| Normal | Eje comparativo | x137–321, y204–292 | 0 a 100 cada 25, 5 líneas grises de 1 px; escala de longitud común |
| Normal | Barras | x137, centros y235/277; 184×16 | 75% =138 px verde; 68%=125.12 px cian; pista panel/borde; r8 |
| Normal | Telemetría | x94–356 y305; x225 y314–361 | Separación .9 px champagne y 1 px gris; ETA y temp debajo |
| AOD | Barras | x137; centros y238/292 | Solo trazos activos, 2.3 px verde/blanco; sin eje ni datos auxiliares |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma propuesta |
|---|---|---|---|
| Móvil | 62,219,329,32 px (13.8%, 48.7%, 73.1%, 7.1%) | 62,219,329,32 px (13.8%, 48.7%, 73.1%, 7.1%) | Rectangular redondeado |
| Reloj | 62,261,329,32 px (13.8%, 58.0%, 73.1%, 7.1%) | 62,275,329,32 px (13.8%, 61.1%, 73.1%, 7.1%) | Rectangular redondeado |
| ETA | 84,313,124,50 px (18.7%, 69.6%, 27.6%, 11.1%) | — | Rectangular redondeado |
| Temperatura | 241,313,126,50 px (53.6%, 69.6%, 28.0%, 11.1%) | — | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10:08 | 225, 142 (50.0%, 31.6%) | 70 | 0.7 | #FFFFFF | middle |
| CARGANDO | 239, 167 (53.1%, 37.1%) | 14 | 1.5 | #42D66B | middle |
| 0 | 137, 199 (30.4%, 44.2%) | 12 | 0 | #9AA3AA | middle |
| 25 | 183, 199 (40.7%, 44.2%) | 12 | 0 | #9AA3AA | middle |
| 50 | 229, 199 (50.9%, 44.2%) | 12 | 0 | #9AA3AA | middle |
| 75 | 275, 199 (61.1%, 44.2%) | 12 | 0 | #9AA3AA | middle |
| 100 | 321, 199 (71.3%, 44.2%) | 12 | 0 | #9AA3AA | middle |
| MÓVIL | 127, 240 (28.2%, 53.3%) | 13 | 1 | #9AA3AA | end |
| 75% | 371, 242 (82.4%, 53.8%) | 24 | 0 | #42D66B | middle |
| RELOJ | 127, 282 (28.2%, 62.7%) | 13 | 1 | #9AA3AA | end |
| 68% | 371, 284 (82.4%, 63.1%) | 24 | 0 | #29B6D8 | middle |
| ETA AL 85% | 146, 329 (32.4%, 73.1%) | 13 | 0.6 | #9AA3AA | middle |
| 18 min | 146, 357 (32.4%, 79.3%) | 27 | -0.3 | #F2CA81 | middle |
| TEMP. MÓVIL | 304, 329 (67.6%, 73.1%) | 13 | 0.5 | #9AA3AA | middle |
| 34.2°C | 304, 357 (67.6%, 79.3%) | 26 | -0.4 | #FFFFFF | middle |

### Tipografía — AOD

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10:08 | 225, 142 (50.0%, 31.6%) | 70 | 0.8 | #FFFFFF | middle |
| CARGANDO | 225, 174 (50.0%, 38.7%) | 14 | 1.5 | #42D66B | middle |
| MÓVIL | 127, 243 (28.2%, 54.0%) | 13 | 0.8 | #FFFFFF | end |
| 75% | 371, 245 (82.4%, 54.4%) | 24 | 0 | #42D66B | middle |
| RELOJ | 127, 297 (28.2%, 66.0%) | 13 | 0.8 | #FFFFFF | end |
| 68% | 371, 299 (82.4%, 66.4%) | 24 | 0 | #FFFFFF | middle |

**Variaciones cromáticas:** aplicar el mapa de seis estados en las capas de energía. La complicación móvil es propia de TENSIO; los arcos y fluidos consumen el mismo dato sin agregar slots.

---
## Vortex

Cámara anular de líquido alrededor de una esfera interior limpia, con doble bisel y arco semántico.

**Recurso de marca:** Monograma, dial_075.svg, circular_fill_075.svg; cámara anular nueva.

[Normal SVG](../faces/es/normal/06_vortex.svg) · [AOD SVG](../faces/es/aod/06_vortex.svg) · [Mockup Normal/AOD](../mockups/06_vortex.png)

### Geometría

| Modo | Elemento | Posición y dimensión (px) | Trazo y color |
|---|---|---|---|
| Normal | Bisel | r220, r216, r206 | 60 marcas mayores 2.1 px, menores .9 |
| Normal | Cámara anular | (225,225), r199/r168 | Máscara anular evenodd; nivel vertical medio y125.5 al 75%; ondas 16 px; cian 76%→9% |
| Normal | Bordes | r199/168 | Oro 1.1/1.15 px |
| Normal | Arco semántico | r181.5 | 0–270° (75%) cian 2.4 px, opacidad .8 |
| AOD | Arco y contorno | r181.5/r168 | Arco activo 2 px cian; contorno interior blanco .8 px; sin relleno |

### Complicaciones

| Dato | Normal (x,y,w,h) | AOD (x,y,w,h) | Forma propuesta |
|---|---|---|---|
| Móvil | 155,238,140,78 px (34.4%, 52.9%, 31.1%, 17.3%) | 155,238,140,78 px (34.4%, 52.9%, 31.1%, 17.3%) | Rectangular redondeado; controla cámara y arco |
| Reloj | 145,324,160,28 px (32.2%, 72.0%, 35.6%, 6.2%) | 145,324,160,28 px (32.2%, 72.0%, 35.6%, 6.2%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 143 (50.0%, 31.8%) | 16 | 2 | #9AA3AA | middle |
| 10:08 | 225, 224 (50.0%, 49.8%) | 74 | 1.2 | #FFFFFF | middle |
| MÓVIL | 225, 257 (50.0%, 57.1%) | 14 | 2 | #9AA3AA | middle |
| 75% | 225, 304 (50.0%, 67.6%) | 51 | -0.7 | #29B6D8 | middle |
| RELOJ  68% | 225, 341 (50.0%, 75.8%) | 19 | 1.1 | #FFFFFF | middle |

### Tipografía — AOD

| Texto de muestra | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 143 (50.0%, 31.8%) | 16 | 1.8 | #FFFFFF | middle |
| 10:08 | 225, 224 (50.0%, 49.8%) | 74 | 1.2 | #FFFFFF | middle |
| MÓVIL | 225, 257 (50.0%, 57.1%) | 14 | 1.8 | #FFFFFF | middle |
| 75% | 225, 304 (50.0%, 67.6%) | 47 | -0.4 | #29B6D8 | middle |
| RELOJ  68% | 225, 341 (50.0%, 75.8%) | 19 | 1 | #FFFFFF | middle |

**Variaciones cromáticas:** aplicar el mapa de seis estados en las capas de energía. La complicación móvil es propia de TENSIO; los arcos y fluidos consumen el mismo dato sin agregar slots.

## Prioridad de desarrollo

1. Chronos: identidad de relojería premium y dos subesferas distintivas; validar integración de porcentajes.
2. Vortex: indicador líquido singular; parametrizar y validar máscara anular.
3. Matrix: valor funcional máximo al cargar; validar fuente de ETA y temperatura y escala compartida.

Abyss, Hydra y Spectra completan la colección.
