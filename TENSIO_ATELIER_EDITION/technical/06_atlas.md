# TENSIO Atelier Edition — fichas de diseño

**Galaxy Watch 4 · 450 × 450 px · ES/EN · Designed by EMJ Apps**

Diseño, no código. Cada Normal y AOD se incluye como SVG editable y PNG. El fondo de todas las esferas es negro AMOLED #000000. Lienzo circular centro (225,225), radio 225. Monograma conserva la geometría original del kit adjunto, con acabado champagne #F2CA81. Tipografía Manrope 400 (equivalente geométrico del kit móvil); los tamaños de texto son px de referencia, no sp. Verificar legibilidad en dispositivo y densidad real. Las coordenadas se miden desde la esquina superior izquierda; textos posicionados por x y línea base y. Los porcentajes de posición son px/450 × 100. Los SVG son la referencia exacta de capas, colores y posición. Los ticks, arcos y valores son vectores estáticos ilustrativos y se parametrizarían durante implementación.

Paleta Normal: blanco #FFFFFF, secundario #9AA3AA, champagne #F2CA81, melocotón #E79B77, panel #12161A, superficie #191D20 y borde #282D30. En AOD: #000000, #FFFFFF y un único color semántico del móvil. Sin degradados ni glow; datos actualizados según disponibilidad, sin animación ornamental. El indicador del reloj es blanco en AOD. Validar consumo, compatibilidad WFF y legibilidad en Galaxy Watch 4 antes de publicar.

Ejemplos ilustrativos: hora 10:08, 25 dic, móvil 75%, reloj 68%; en Atlas, móvil cargando con ETA 18 min al 85% y temperatura 34.2 °C. No son datos reales ni estimaciones calculadas de un dispositivo. Si los datos no están disponibles, mostrar —. Ocultar ETA si no existe. No se entrega implementación BLE, WFF ni código funcional.

## Paleta semántica común a los seis diseños

| Estado | Nivel | HEX |
|---|---|---|
| Crítica | 5–10% | #FF5C68 |
| Baja | 11–20% | #FFB547 |
| Intermedia | 21–60% | #FF6B00 |
| Avanzada | 61–80% | #29B6D8 |
| Umbral | 81–99% | #85D99A |
| Completa/cargando | 100% o cargando | #42D66B |

#85D99A es la propuesta de verde suave mantenida de la colección previa. El rango 0–4% no estaba definido en el brief original: tratar como crítica en la implementación. La carga tiene prioridad sobre el color de nivel; el arco sigue mostrando el porcentaje real. En Normal los arcos/valores de cada batería pueden emplear su color propio; en AOD solo cambia el color móvil. Los slots son regiones conceptuales vinculadas al proveedor de datos; las formas ornamentales pueden consumir el mismo dato sin generar slots adicionales.

## Atlas

Telemetría de carga, doble registro circular y dos lecturas auxiliares de ETA y temperatura.

**Recursos del kit:** Monograma original; diales de batería, estados de carga, ETA y temperatura de la app.

[Normal SVG](../faces/es/normal/06_atlas.svg) · [AOD SVG](../faces/es/aod/06_atlas.svg) · [Mockup](../mockups/06_atlas.png)

### Geometría y trazos

| Modo | Elemento | Centro, radio o caja (px) | Especificación |
|---|---|---|---|
| Normal | Registro móvil | 155,246; r69 | Pista 225–495°, activo 225–427.5° (75%) 4 px verde de carga |
| Normal | Registro reloj | 306,246; r52 | Pista 225–495°, activo 225–408.6° (68%) 3 px cian |
| Normal | Separadores telemetría | x99–351 y318; x225 y326–372 | Oro .85 px, gris 1 px |
| AOD | Registros móvil y reloj | 155,266 r69 y 306,266 r52 | Solo arcos activos 1.6 px verde y 1.25 px blanco; se retiran ETA y temperatura |

### Slots de complicación

| Dato | Normal: x,y,w,h px (%) | AOD: x,y,w,h px (%) | Forma |
|---|---|---|---|
| Móvil | 86,177,138,138 px (19.1%, 39.3%, 30.7%, 30.7%) | 86,197,138,138 px (19.1%, 43.8%, 30.7%, 30.7%) | Circular r69 |
| Reloj | 254,194,104,104 px (56.4%, 43.1%, 23.1%, 23.1%) | 254,214,104,104 px (56.4%, 47.6%, 23.1%, 23.1%) | Circular r52 |
| ETA | 86,326,122,49 px (19.1%, 72.4%, 27.1%, 10.9%) | — | Rectangular redondeado |
| Temperatura | 241,326,132,49 px (53.6%, 72.4%, 29.3%, 10.9%) | — | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10:08 | 225, 132 (50.0%, 29.3%) | 65 | 0.5 | #FFFFFF | middle |
| CARGANDO | 238, 162 (52.9%, 36.0%) | 14 | 1.8 | #42D66B | middle |
| MÓVIL | 155, 235 (34.4%, 52.2%) | 14 | 1.6 | #9AA3AA | middle |
| 75% | 155, 271 (34.4%, 60.2%) | 40 | -0.8 | #42D66B | middle |
| RELOJ | 306, 234 (68.0%, 52.0%) | 13 | 1.4 | #9AA3AA | middle |
| 68% | 306, 266 (68.0%, 59.1%) | 30 | -0.5 | #29B6D8 | middle |
| ETA AL 85% | 147, 342 (32.7%, 76.0%) | 13 | 0.7 | #9AA3AA | middle |
| 18 min | 147, 369 (32.7%, 82.0%) | 27 | -0.4 | #F2CA81 | middle |
| TEMP. MÓVIL | 302, 342 (67.1%, 76.0%) | 13 | 0.6 | #9AA3AA | middle |
| 34.2°C | 302, 369 (67.1%, 82.0%) | 27 | -0.5 | #FFFFFF | middle |

### Tipografía — AOD

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10:08 | 225, 145 (50.0%, 32.2%) | 70 | 1 | #FFFFFF | middle |
| CARGANDO | 225, 181 (50.0%, 40.2%) | 15 | 1.7 | #42D66B | middle |
| MÓVIL | 155, 255 (34.4%, 56.7%) | 14 | 1.5 | #FFFFFF | middle |
| 75% | 155, 291 (34.4%, 64.7%) | 39 | 0 | #42D66B | middle |
| RELOJ | 306, 254 (68.0%, 56.4%) | 13 | 1.4 | #FFFFFF | middle |
| 68% | 306, 285 (68.0%, 63.3%) | 29 | 0 | #FFFFFF | middle |

**Estados:** aplicar los seis valores de la tabla común al arco, punto o cifra correspondiente. El AOD mantiene el color del móvil y elimina los colores de marca.
