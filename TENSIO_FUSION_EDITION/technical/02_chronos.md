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
