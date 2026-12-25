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

## Retrograde

Medidor de escala semicircular con lectura de batería grande y un marcador de precisión.

**Recursos del kit:** Monograma original; graduación radial de dial_075.svg transformada en escala semicircular.

[Normal SVG](../faces/es/normal/03_retrograde.svg) · [AOD SVG](../faces/es/aod/03_retrograde.svg) · [Mockup](../mockups/03_retrograde.png)

### Geometría y trazos

| Modo | Elemento | Centro, radio o caja (px) | Especificación |
|---|---|---|---|
| Normal | Escala móvil | 225,333; r119 y r129 | Pista 270–450°, activo 270–405° (75%), 4.4 px cian; oro .75 px |
| Normal | Graduaciones | 225,333; r107–115 | 11 subdivisiones de 18°, 1.7 px; indicador champagne 3.2 px a 405° |
| Normal | Separador reloj | x165–285, y342 | Champagne .9 px |
| AOD | Escala móvil | 225,333; r119 | Solo arco activo cian 2 px |

### Slots de complicación

| Dato | Normal: x,y,w,h px (%) | AOD: x,y,w,h px (%) | Forma |
|---|---|---|---|
| Móvil | 150,246,150,80 px (33.3%, 54.7%, 33.3%, 17.8%) | 150,246,150,80 px (33.3%, 54.7%, 33.3%, 17.8%) | Rectangular redondeado, controla arco |
| Reloj | 144,347,162,30 px (32.0%, 77.1%, 36.0%, 6.7%) | 144,347,162,30 px (32.0%, 77.1%, 36.0%, 6.7%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 112 (50.0%, 24.9%) | 15 | 2 | #9AA3AA | middle |
| 10:08 | 225, 188 (50.0%, 41.8%) | 77 | 0 | #FFFFFF | middle |
| 0 | 81, 338 (18.0%, 75.1%) | 14 | 0 | #9AA3AA | middle |
| 100 | 369, 338 (82.0%, 75.1%) | 14 | 0 | #9AA3AA | middle |
| MÓVIL | 225, 267 (50.0%, 59.3%) | 14 | 1.8 | #9AA3AA | middle |
| 75% | 225, 317 (50.0%, 70.4%) | 49 | -1 | #29B6D8 | middle |
| RELOJ  68% | 225, 368 (50.0%, 81.8%) | 21 | 0.9 | #FFFFFF | middle |

### Tipografía — AOD

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 111 (50.0%, 24.7%) | 15 | 2 | #FFFFFF | middle |
| 10:08 | 225, 188 (50.0%, 41.8%) | 77 | 0 | #FFFFFF | middle |
| MÓVIL | 225, 267 (50.0%, 59.3%) | 14 | 1.6 | #FFFFFF | middle |
| 75% | 225, 317 (50.0%, 70.4%) | 46 | -0.6 | #29B6D8 | middle |
| RELOJ  68% | 225, 368 (50.0%, 81.8%) | 20 | 1 | #FFFFFF | middle |

**Estados:** aplicar los seis valores de la tabla común al arco, punto o cifra correspondiente. El AOD mantiene el color del móvil y elimina los colores de marca.
