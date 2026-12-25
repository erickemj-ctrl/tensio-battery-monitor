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

## Aperture

Dos ventanas digitales de horas y minutos, con marco champagne y microbarras independientes.

**Recursos del kit:** Monograma original; superficies y cápsulas del kit móvil.

[Normal SVG](../faces/es/normal/04_aperture.svg) · [AOD SVG](../faces/es/aod/04_aperture.svg) · [Mockup](../mockups/04_aperture.png)

### Geometría y trazos

| Modo | Elemento | Centro, radio o caja (px) | Especificación |
|---|---|---|---|
| Normal | Ventanas horarias | 87,139,130,119 / 233,139,130,119 | r23, #12161A, gris 1.1 px, líneas champagne 1.2 px |
| Normal | Dos puntos | 225,183 /225,214 | r2.8 champagne |
| Normal | Microbarras independientes | 90,351,100,3 /260,351,100,3 | 75 y 68 px activos; cian, fondo gris |
| AOD | Ventanas | 87,139,130,119 /233,139,130,119 | r23, borde blanco .8 px al 62%, sin relleno |

### Slots de complicación

| Dato | Normal: x,y,w,h px (%) | AOD: x,y,w,h px (%) | Forma |
|---|---|---|---|
| Móvil | 85,277,110,82 px (18.9%, 61.6%, 24.4%, 18.2%) | 85,277,110,66 px (18.9%, 61.6%, 24.4%, 14.7%) | Rectangular redondeado |
| Reloj | 255,277,110,82 px (56.7%, 61.6%, 24.4%, 18.2%) | 255,277,110,66 px (56.7%, 61.6%, 24.4%, 14.7%) | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 117 (50.0%, 26.0%) | 16 | 2 | #9AA3AA | middle |
| 10 | 152, 225 (33.8%, 50.0%) | 79 | -1.5 | #FFFFFF | middle |
| 08 | 298, 225 (66.2%, 50.0%) | 79 | -1.5 | #FFFFFF | middle |
| MÓVIL | 140, 298 (31.1%, 66.2%) | 14 | 1.6 | #9AA3AA | middle |
| 75% | 140, 337 (31.1%, 74.9%) | 38 | -0.5 | #29B6D8 | middle |
| RELOJ | 310, 298 (68.9%, 66.2%) | 14 | 1.6 | #9AA3AA | middle |
| 68% | 310, 337 (68.9%, 74.9%) | 38 | -0.5 | #29B6D8 | middle |

### Tipografía — AOD

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10 | 152, 225 (33.8%, 50.0%) | 79 | -1.5 | #FFFFFF | middle |
| 08 | 298, 225 (66.2%, 50.0%) | 79 | -1.5 | #FFFFFF | middle |
| MÓVIL | 140, 298 (31.1%, 66.2%) | 14 | 1.6 | #FFFFFF | middle |
| 75% | 140, 337 (31.1%, 74.9%) | 35 | 0 | #29B6D8 | middle |
| RELOJ | 310, 298 (68.9%, 66.2%) | 14 | 1.6 | #FFFFFF | middle |
| 68% | 310, 337 (68.9%, 74.9%) | 35 | 0 | #FFFFFF | middle |

**Estados:** aplicar los seis valores de la tabla común al arco, punto o cifra correspondiente. El AOD mantiene el color del móvil y elimina los colores de marca.
