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
