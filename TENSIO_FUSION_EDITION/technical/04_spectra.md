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
