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

## Nocturne

Composición editorial diagonal: hora y minuto en dos grandes bloques; complicaciones en los espacios opuestos.

**Recursos del kit:** Monograma original; tipografía Manrope de la identidad y color semántico.

[Normal SVG](../faces/es/normal/05_nocturne.svg) · [AOD SVG](../faces/es/aod/05_nocturne.svg) · [Mockup](../mockups/05_nocturne.png)

### Geometría y trazos

| Modo | Elemento | Centro, radio o caja (px) | Especificación |
|---|---|---|---|
| Normal | Diagonal editorial | 302,105 → 149,346 | Champagne 1 px al 75% |
| Normal | Indicadores | 326,204; x94–133 y317 | Punto cian r3 y línea champagne 1 px |
| AOD | Diagonal | 302,105 → 149,346 | Blanco .85 px al 55%; sin decoración adicional |

### Slots de complicación

| Dato | Normal: x,y,w,h px (%) | AOD: x,y,w,h px (%) | Forma |
|---|---|---|---|
| Móvil | 278,140,96,70 px (61.8%, 31.1%, 21.3%, 15.6%) | 278,140,96,70 px (61.8%, 31.1%, 21.3%, 15.6%) | Rectangular redondeado |
| Reloj | 65,252,96,73 px (14.4%, 56.0%, 21.3%, 16.2%) | 65,252,96,73 px (14.4%, 56.0%, 21.3%, 16.2%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10 | 66, 183 (14.7%, 40.7%) | 124 | -3 | #FFFFFF | start |
| 08 | 385, 306 (85.6%, 68.0%) | 124 | -3 | #FFFFFF | end |
| 25 DIC | 326, 128 (72.4%, 28.4%) | 14 | 1.4 | #9AA3AA | middle |
| MÓVIL | 326, 156 (72.4%, 34.7%) | 14 | 1.5 | #9AA3AA | middle |
| 75% | 326, 190 (72.4%, 42.2%) | 32 | -0.5 | #29B6D8 | middle |
| RELOJ | 113, 270 (25.1%, 60.0%) | 15 | 1.3 | #9AA3AA | middle |
| 68% | 113, 306 (25.1%, 68.0%) | 32 | -0.5 | #29B6D8 | middle |

### Tipografía — AOD

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10 | 66, 183 (14.7%, 40.7%) | 124 | -3 | #FFFFFF | start |
| 08 | 385, 306 (85.6%, 68.0%) | 124 | -3 | #FFFFFF | end |
| MÓVIL | 326, 156 (72.4%, 34.7%) | 14 | 1.5 | #FFFFFF | middle |
| 75% | 326, 190 (72.4%, 42.2%) | 30 | 0 | #29B6D8 | middle |
| RELOJ | 113, 270 (25.1%, 60.0%) | 15 | 1.3 | #FFFFFF | middle |
| 68% | 113, 306 (25.1%, 68.0%) | 30 | 0 | #FFFFFF | middle |

**Estados:** aplicar los seis valores de la tabla común al arco, punto o cifra correspondiente. El AOD mantiene el color del móvil y elimina los colores de marca.
