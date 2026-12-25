# Ficha técnica individual

# TENSIO Battery Monitor — Watch Face Collection
**Galaxy Watch 4 · diseño conceptual 450 × 450 px · Wear OS**

«Tu energía bajo control.» — Designed by EMJ Apps.

## Convenciones comunes

- Lienzo de referencia de 450 × 450 px, centro (225, 225), máscara circular de radio 225. No se presenta una esfera rectangular.
- Coordenadas de texto: punto de anclaje X, Y de línea base. Para formas rectangulares: X, Y, ancho y alto. Los porcentajes se refieren al lienzo de 450 px; el radio se expresa también como % del ancho. Todas las coordenadas se pueden escalar proporcionalmente al viewport.
- **Tipografía:** Manrope Regular, peso 400 (equivalente geométrico permitido; también coincide con el kit móvil). Cifras ligeras, etiquetas en mayúsculas y tracking indicado. El tamaño está expresado en píxeles del lienzo de referencia; llevarlo a sp depende de la densidad del dispositivo. Verificar legibilidad de etiquetas en hardware; la intención es 10–11 sp.
- Fondo de las esferas: #000000. Panel #12161A, superficie secundaria #191D20, borde #282D30, texto #FFFFFF, secundario #9AA3AA, champagne #F2CA81, melocotón #E79B77 y naranja de marca #FF6B00. Se reutiliza la geometría del monograma original del kit, en su variante monocromática champagne para mantener la paleta solicitada.
- Normal: solo capas vectoriales (relleno, trazo, texto y máscara de círculo; degradados sutiles únicamente en Fluid Circle). Sin fotografías ni texturas de mapa de bits en la esfera.
- AOD: negro + blanco + color semántico del móvil como máximo. Sin degradados, glows, tarjetas rellenas ni movimiento ornamental. Las cifras son estáticas entre actualizaciones de datos/hora. El porcentaje del reloj es blanco en AOD para no añadir un cuarto color.
- Ejemplo estático común: hora 09:41, fecha 24 dic, móvil 75%, reloj 68%. Conceptos 1–5 muestran móvil no cargando (cian avanzado). Data Panel muestra móvil cargando (verde), ETA orientativa de 18 min al 85% y temperatura 34.2 °C. No son mediciones reales.
- Localización: MÓVIL/PHONE, RELOJ/WATCH, CARGANDO/CHARGING, 24 DIC/DEC 24, ETA AL 85%/ETA TO 85%, TEMP MÓVIL/PHONE TEMP. El paquete incluye los 24 SVG y PNG correspondientes a ES/EN, Normal/AOD.
- Ante datos no disponibles, mostrar «—» en el valor pertinente, no inventar 0%, temperatura, ETA ni carga. El reloj conserva sus datos locales. La lógica BLE, la complicación propia y los cambios de estado no están programados ni validados aquí.
- ETA solo cuando exista una estimación válida; sin ella, «—». El dato de hora debe mantenerse legible en todos los estados. El relleno representa el nivel observado (altura para cápsula/fluido; longitud angular para anillos), y el color expresa su estado.
- En los slots, las formas y límites son propuestas de diseño de hitbox para WFF; las dimensiones del texto interno son visibles en las maquetas. Los indicadores decorativos pueden consumir el mismo dato de batería que el slot, sin duplicar proveedores. No se entrega XML compilado ni se afirma que las capas animadas estén soportadas sin validación.
- El render de hardware es una recreación vectorial frontal conceptual de caja y correa negras de un Galaxy Watch 4, no una fotografía ni un CAD oficial.

## Mapa de colores semánticos común

| Estado | Intervalo | HEX |
|---|---|---|
| Crítica | 5–10% | #FF5C68 |
| Baja | 11–20% | #FFB547 |
| Intermedia | 21–60% | #FF6B00 |
| Avanzada | 61–80% | #29B6D8 |
| Umbral | 81–99% | #85D99A |
| Completa / cargando | 100% o cargando | #42D66B |

Nota de diseño: el brief no fijaba el HEX de «verde suave»; se propone #85D99A. El caso 0–4% no está definido en el brief; no debe inventarse una nueva categoría ni simularse un dato; se propone incluirlo en crítica al validar la lógica. Cuando cargando, usar #42D66B y relámpago sutil opcional en Normal; el llenado sigue siendo el porcentaje real, no 100%.
## Neon Segments

Anillo de 40 segmentos medidos, con un brillo muy sutil y hora central. Contraste alto sin estética estridente.

**Recursos del kit:** svg/logo/symbol.svg; dial_075.svg (anillo de energía); capsule_075.svg (filosofía segmentada); iconografía premium.

**Vistas:** [Normal ES SVG](../faces/es/normal/04_neon_segments.svg) · [Normal ES PNG](../faces/es/normal/04_neon_segments.png) · [AOD ES SVG](../faces/es/aod/04_neon_segments.svg) · [AOD ES PNG](../faces/es/aod/04_neon_segments.png) · [Render comparativo](../renders/04_neon_segments_mockup.png). Las versiones EN están en faces/en/.

### Vista Normal — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Lienzo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Anillo segmentado | centro (225, 225) px · (50.0%, 50.0%) · r=204 px (45.3%) | 40 segmentos de 9°; separación total 2.1°; trazo 3.7px | #29B6D8 activo; #282D30 inactivo |
| Brillo sutil | centro (225, 225) px · (50.0%, 50.0%) · r=204 px (45.3%) | duplicado activo 8px con opacidad 7.5% | #29B6D8 |
| Anillo interior | centro (225, 225) px · (50.0%, 50.0%) · r=190 px (42.2%) | 1px | #282D30 |
| Monograma | 204, 67, 42, 42 px · 45.3%, 14.9%, 9.3%, 9.3% | vector | #F2CA81 |
| Fecha | (225, 139) px · (50.0%, 30.9%) | 18px / tracking 2 | #9AA3AA |
| Hora | (225, 238) px · (50.0%, 52.9%) | 79px, tracking 2.4 | #FFFFFF |
| Separador | x145–305, y256 (32.2–67.8%, 56.9%) | 1px | #282D30 |
| Móvil | 92, 284, 126, 68 px · 20.4%, 63.1%, 28.0%, 15.1% | r17, borde 1; etiqueta 16px / valor 30px; y306/y335 | #12161A / #282D30 / #9AA3AA / #29B6D8 |
| Reloj | 232, 284, 126, 68 px · 51.6%, 63.1%, 28.0%, 15.1% | r17, borde 1; etiqueta 16px / valor 30px; y306/y335 | #12161A / #282D30 / #9AA3AA / #29B6D8 |

### Vista AOD — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Fondo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Fecha | (225, 147) px · (50.0%, 32.7%) | 18px, tracking 2 | #FFFFFF |
| Hora | (225, 241) px · (50.0%, 53.6%) | 76px, tracking 2.6 | #FFFFFF |
| Móvil | (127, 306) px · (28.2%, 68.0%) / (127, 340) px · (28.2%, 75.6%) | 16px / 28px | #FFFFFF / #29B6D8 |
| Reloj | (323, 306) px · (71.8%, 68.0%) / (323, 340) px · (71.8%, 75.6%) | 16px / 28px | #FFFFFF |

### Slots de complicaciones

| Modo | Dato | Forma | Región (x, y, ancho, alto) | Vinculación visual |
|---|---|---|---|---|
| Normal | Batería del móvil (propia) | Rectangular redondeada r17 | 92, 284, 126, 68 px · 20.4%, 63.1%, 28.0%, 15.1% | Dato y anillo segmentado |
| Normal | Batería del reloj | Rectangular redondeada r17 | 232, 284, 126, 68 px · 51.6%, 63.1%, 28.0%, 15.1% | Dato reloj |
| AOD | Batería del móvil (propia) | Rectangular redondeada sin borde | 72, 284, 110, 63 px · 16.0%, 63.1%, 24.4%, 14.0% | Etiqueta y porcentaje |
| AOD | Batería del reloj | Rectangular redondeada sin borde | 268, 284, 110, 63 px · 59.6%, 63.1%, 24.4%, 14.0% | Etiqueta y porcentaje |

### Variaciones semánticas

| Estado | Nivel | Elemento móvil en Normal | AOD |
|---|---|---|---|
| Crítica | 5–10% | segmentos activos y porcentaje móvil: #FF5C68 | % móvil: #FF5C68; demás datos blancos |
| Baja | 11–20% | segmentos activos y porcentaje móvil: #FFB547 | % móvil: #FFB547; demás datos blancos |
| Intermedia | 21–60% | segmentos activos y porcentaje móvil: #FF6B00 | % móvil: #FF6B00; demás datos blancos |
| Avanzada | 61–80% | segmentos activos y porcentaje móvil: #29B6D8 | % móvil: #29B6D8; demás datos blancos |
| Umbral | 81–99% | segmentos activos y porcentaje móvil: #85D99A | % móvil: #85D99A; demás datos blancos |
| Completa/carga | 100% o cargando | segmentos activos y porcentaje móvil: #42D66B | % móvil: #42D66B; demás datos blancos |

**Reglas de implementación visual:** A 75% hay exactamente 30 segmentos activos; 40×nivel/100. Cuando no sea entero, utilizar el último segmento parcialmente completado para evitar redondeos engañosos. AOD elimina todos los segmentos y brillos.
