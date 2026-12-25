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

## Eclipse

Doble órbita desplazada: arco dominante de batería móvil y órbita menor del reloj. Los arcos se pueden cruzar, pero no las cifras.

**Recursos del kit:** Monograma original; medidores dial_075.svg, órbitas de nueva construcción.

[Normal SVG](../faces/es/normal/02_eclipse.svg) · [AOD SVG](../faces/es/aod/02_eclipse.svg) · [Mockup](../mockups/02_eclipse.png)

### Geometría y trazos

| Modo | Elemento | Centro, radio o caja (px) | Especificación |
|---|---|---|---|
| Normal | Órbita móvil | 204,215; r177 y r187 | Pista 50–350°, 2 px gris; arco activo 50–275° (75%), 4 px cian; bisel champagne .85 px |
| Normal | Órbita reloj | 300,300; r66 | Pista 140–410°, arco activo 140–323.6° (68%), 3 px cian; extremo redondo |
| AOD | Órbitas | 204,215 r177 / 300,300 r66 | Solo activos, trazos 1.7 / 1.25 px; cian y blanco; estáticos |

### Slots de complicación

| Dato | Normal: x,y,w,h px (%) | AOD: x,y,w,h px (%) | Forma |
|---|---|---|---|
| Móvil | 79,249,112,70 px (17.6%, 55.3%, 24.9%, 15.6%) | 79,249,112,70 px (17.6%, 55.3%, 24.9%, 15.6%) | Rectangular redondeado; consume dato de órbita grande |
| Reloj | 234,234,132,132 px (52.0%, 52.0%, 29.3%, 29.3%) | 234,234,132,132 px (52.0%, 52.0%, 29.3%, 29.3%) | Circular r66 |

### Tipografía — NORMAL

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 139 (50.0%, 30.9%) | 16 | 2.5 | #9AA3AA | middle |
| 10:08 | 208, 230 (46.2%, 51.1%) | 77 | -0.75 | #FFFFFF | middle |
| MÓVIL | 135, 269 (30.0%, 59.8%) | 14 | 1.7 | #9AA3AA | middle |
| 75% | 135, 307 (30.0%, 68.2%) | 39 | -0.7 | #29B6D8 | middle |
| RELOJ | 300, 286 (66.7%, 63.6%) | 14 | 1.4 | #9AA3AA | middle |
| 68% | 300, 322 (66.7%, 71.6%) | 32 | -0.2 | #29B6D8 | middle |

### Tipografía — AOD

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 139 (50.0%, 30.9%) | 16 | 2 | #FFFFFF | middle |
| 10:08 | 208, 230 (46.2%, 51.1%) | 77 | -0.75 | #FFFFFF | middle |
| MÓVIL | 135, 269 (30.0%, 59.8%) | 14 | 1.6 | #FFFFFF | middle |
| 75% | 135, 307 (30.0%, 68.2%) | 36 | 0 | #29B6D8 | middle |
| RELOJ | 300, 286 (66.7%, 63.6%) | 14 | 1.4 | #FFFFFF | middle |
| 68% | 300, 322 (66.7%, 71.6%) | 29 | 0 | #FFFFFF | middle |

**Estados:** aplicar los seis valores de la tabla común al arco, punto o cifra correspondiente. El AOD mantiene el color del móvil y elimina los colores de marca.
