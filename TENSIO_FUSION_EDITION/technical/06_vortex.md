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
