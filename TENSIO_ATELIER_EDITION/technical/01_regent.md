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

## Regent

Relojería de autor. Hora analógica en registro superior y dos complicaciones circulares de energía independientes.

**Recursos del kit:** Monograma original svg/logo/symbol.svg; dial_075.svg como referencia de arcos.

[Normal SVG](../faces/es/normal/01_regent.svg) · [AOD SVG](../faces/es/aod/01_regent.svg) · [Mockup](../mockups/01_regent.png)

### Geometría y trazos

| Modo | Elemento | Centro, radio o caja (px) | Especificación |
|---|---|---|---|
| Normal | Borde exterior | 225,225; r212 y r206 | Champagne .9 px al 52%; #282D30 1 px |
| Normal | Registro horario | 225,172; r140 | 60 marcas, 2.2/0.9 px en champagne/gris; manecillas r84/r114 con trazo 6/3.5 px, ángulos 304°/48° a las 10:08 |
| Normal | Registros móvil/reloj | 147,333 y 303,333; r57, r53, r47 | #12161A, borde gris, bisel champagne de .7 px y arco 3.2 px; arco 270° × nivel/100 |
| AOD | Registro horario | 225,172; r123–135 | 4 índices blancos 1.7 px, manecillas 5/3 px; ángulos iguales |
| AOD | Registros | 147,333 y 303,333; r47 | Sin fondos; arcos 2.5 px, cian móvil y blanco reloj |

### Slots de complicación

| Dato | Normal: x,y,w,h px (%) | AOD: x,y,w,h px (%) | Forma |
|---|---|---|---|
| Móvil | 90,276,114,114 px (20.0%, 61.3%, 25.3%, 25.3%) | 90,276,114,114 px (20.0%, 61.3%, 25.3%, 25.3%) | Circular r57 |
| Reloj | 246,276,114,114 px (54.7%, 61.3%, 25.3%, 25.3%) | 246,276,114,114 px (54.7%, 61.3%, 25.3%, 25.3%) | Circular r57 |

### Tipografía — NORMAL

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 12 | 225, 64 (50.0%, 14.2%) | 18 | 1 | #F2CA81 | middle |
| 3 | 339, 178 (75.3%, 39.6%) | 18 | 1 | #F2CA81 | middle |
| 9 | 111, 178 (24.7%, 39.6%) | 18 | 1 | #F2CA81 | middle |
| 25 DIC | 225, 133 (50.0%, 29.6%) | 13 | 1.8 | #9AA3AA | middle |
| MÓVIL | 147, 326 (32.7%, 72.4%) | 13 | 1.2 | #9AA3AA | middle |
| 75% | 147, 351 (32.7%, 78.0%) | 27 | -0.5 | #29B6D8 | middle |
| RELOJ | 303, 326 (67.3%, 72.4%) | 13 | 1.2 | #9AA3AA | middle |
| 68% | 303, 351 (67.3%, 78.0%) | 27 | -0.5 | #29B6D8 | middle |

### Tipografía — AOD

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 123 (50.0%, 27.3%) | 14 | 1.8 | #FFFFFF | middle |
| MÓVIL | 147, 326 (32.7%, 72.4%) | 13 | 1.1 | #FFFFFF | middle |
| 75% | 147, 350 (32.7%, 77.8%) | 26 | 0 | #29B6D8 | middle |
| RELOJ | 303, 326 (67.3%, 72.4%) | 13 | 1.1 | #FFFFFF | middle |
| 68% | 303, 350 (67.3%, 77.8%) | 26 | 0 | #FFFFFF | middle |

**Estados:** aplicar los seis valores de la tabla común al arco, punto o cifra correspondiente. El AOD mantiene el color del móvil y elimina los colores de marca.
