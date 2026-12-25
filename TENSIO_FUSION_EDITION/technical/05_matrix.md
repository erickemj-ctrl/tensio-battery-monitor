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
