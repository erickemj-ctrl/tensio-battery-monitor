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
