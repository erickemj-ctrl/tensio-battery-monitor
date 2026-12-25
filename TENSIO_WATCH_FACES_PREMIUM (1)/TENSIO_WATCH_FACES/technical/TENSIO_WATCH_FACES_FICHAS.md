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


---
## TENSIO Dial

La esfera insignia: hora analógica, anillo de energía del móvil y dos complicaciones inferiores. El anillo es independiente de las manecillas.

**Recursos del kit:** svg/logo/symbol.svg (silueta vectorial); svg/battery/dial_075.svg como lenguaje de graduación; tarjetas del kit premium.

**Vistas:** [Normal ES SVG](../faces/es/normal/01_tensio_dial.svg) · [Normal ES PNG](../faces/es/normal/01_tensio_dial.png) · [AOD ES SVG](../faces/es/aod/01_tensio_dial.svg) · [AOD ES PNG](../faces/es/aod/01_tensio_dial.png) · [Render comparativo](../renders/01_tensio_dial_mockup.png). Las versiones EN están en faces/en/.

### Vista Normal — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Lienzo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | fondo plano | #000000 |
| Anillo móvil | centro (225, 225) px · (50.0%, 50.0%) · r=210 px (46.7%) | 4 px; arco = 360° × nivel/100 | #29B6D8 activo; #282D30 pista; r203 borde 1 px #282D30 |
| Graduación reloj | centro (225, 225) px · (50.0%, 50.0%) · r=198 px (44.0%) | 60 marcas; mayores de r181–198, 2.3 px; menores r190–198, 1 px | #F2CA81 mayores; #282D30 menores |
| Índices 12, 3, 6, 9 | (225, 64) px · (50.0%, 14.2%) / (390, 233) px · (86.7%, 51.8%) / (225, 403) px · (50.0%, 89.6%) / (60, 233) px · (13.3%, 51.8%) | 18–19 px; peso 400 | #9AA3AA |
| Monograma | 205, 79, 40, 40 px · 45.6%, 17.6%, 8.9%, 8.9% | silueta SVG | #F2CA81 |
| Fecha | (225, 144) px · (50.0%, 32.0%) | 18 px / tracking 1.8 | #9AA3AA |
| Manecilla horaria | centro (225, 225) px · (50.0%, 50.0%) · r=98 px (21.8%) | 7 px; 290.5° en ejemplo 09:41 | #FFFFFF |
| Manecilla minutera | centro (225, 225) px · (50.0%, 50.0%) · r=142 px (31.6%) | 4 px; 246° en ejemplo 09:41 | #F2CA81; pivote r5 |
| Slot móvil | 87, 317, 126, 65 px · 19.3%, 70.4%, 28.0%, 14.4% | r17; borde 1; etiqueta 16px / valor 30px; líneas base y339/y368 | #12161A / #282D30 / #9AA3AA / #29B6D8 |
| Slot reloj | 237, 317, 126, 65 px · 52.7%, 70.4%, 28.0%, 14.4% | r17; borde 1; etiqueta 16px / valor 30px; líneas base y339/y368 | #12161A / #282D30 / #9AA3AA / #29B6D8 |

### Vista AOD — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Fondo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Cuatro índices | centro (225, 225) px · (50.0%, 50.0%) · r=198 px (44.0%) | r184–198; trazo 2px | #FFFFFF |
| Manecillas | centro (225, 225) px · (50.0%, 50.0%) · r=142 px (31.6%) | hora 98px/5px; minuto 142px/3px; pivote r5 | #FFFFFF |
| Fecha | (225, 139) px · (50.0%, 30.9%) | 18 px; tracking 1.8 | #FFFFFF |
| Móvil | (127, 332) px · (28.2%, 73.8%) / (127, 366) px · (28.2%, 81.3%) | 16px etiqueta; 28px valor | #FFFFFF / #29B6D8 |
| Reloj | (323, 332) px · (71.8%, 73.8%) / (323, 366) px · (71.8%, 81.3%) | 16px etiqueta; 28px valor | #FFFFFF |

### Slots de complicaciones

| Modo | Dato | Forma | Región (x, y, ancho, alto) | Vinculación visual |
|---|---|---|---|---|
| Normal | Batería del móvil (propia) | Rectangular redondeada r17 | 87, 317, 126, 65 px · 19.3%, 70.4%, 28.0%, 14.4% | MÓVIL/PHONE + % y anillo exterior |
| Normal | Batería del reloj | Rectangular redondeada r17 | 237, 317, 126, 65 px · 52.7%, 70.4%, 28.0%, 14.4% | RELOJ/WATCH + % |
| AOD | Batería del móvil (propia) | Rectangular redondeada sin contorno | 72, 310, 110, 62 px · 16.0%, 68.9%, 24.4%, 13.8% | Etiqueta y % |
| AOD | Batería del reloj | Rectangular redondeada sin contorno | 268, 310, 110, 62 px · 59.6%, 68.9%, 24.4%, 13.8% | Etiqueta y % |

### Variaciones semánticas

| Estado | Nivel | Elemento móvil en Normal | AOD |
|---|---|---|---|
| Crítica | 5–10% | anillo y porcentaje del móvil: #FF5C68 | % móvil: #FF5C68; demás datos blancos |
| Baja | 11–20% | anillo y porcentaje del móvil: #FFB547 | % móvil: #FFB547; demás datos blancos |
| Intermedia | 21–60% | anillo y porcentaje del móvil: #FF6B00 | % móvil: #FF6B00; demás datos blancos |
| Avanzada | 61–80% | anillo y porcentaje del móvil: #29B6D8 | % móvil: #29B6D8; demás datos blancos |
| Umbral | 81–99% | anillo y porcentaje del móvil: #85D99A | % móvil: #85D99A; demás datos blancos |
| Completa/carga | 100% o cargando | anillo y porcentaje del móvil: #42D66B | % móvil: #42D66B; demás datos blancos |

**Reglas de implementación visual:** Graduación fija; solo cambia el arco según porcentaje. El ángulo horario sigue hora + minutos/60, el minutero sigue los minutos; no se añade segundero en AOD.

---
## Fluid Circle

Círculo fluido de carácter calmado: las ondas son geometría vectorial, el nivel móvil está codificado como altura de la superficie; la hora permanece en primer plano.

**Recursos del kit:** svg/logo/symbol.svg, svg/battery/circular_fill_075.svg como referencia de llenado y dial del kit; onda vectorial específica nueva.

**Vistas:** [Normal ES SVG](../faces/es/normal/02_fluid_circle.svg) · [Normal ES PNG](../faces/es/normal/02_fluid_circle.png) · [AOD ES SVG](../faces/es/aod/02_fluid_circle.svg) · [AOD ES PNG](../faces/es/aod/02_fluid_circle.png) · [Render comparativo](../renders/02_fluid_circle_mockup.png). Las versiones EN están en faces/en/.

### Vista Normal — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Lienzo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Anillos | centro (225, 225) px · (50.0%, 50.0%) · r=184 px (40.9%); interior r171 | trazo 1.5/1 px | #282D30 / #F2CA81 al 55% |
| Máscara fluido | centro (225, 225) px · (50.0%, 50.0%) · r=168 px (37.3%) | clip circular; altura interior 336 px | #000000, onda #29B6D8 |
| Superficie líquida 75% | Base de agua y141 (31.3%), amplitud visual ~17 px | path vectorial 2.2px + onda 1.2px; relleno 23%→2.5% y 7% | #29B6D8; sin textura raster |
| Monograma | 207, 70, 36, 36 px · 46.0%, 15.6%, 8.0%, 8.0% | vector | #F2CA81 |
| Fecha | (225, 132) px · (50.0%, 29.3%) | 18 px / tracking 2 | #9AA3AA |
| Hora | (225, 239) px · (50.0%, 53.1%) | 77px, peso 400, tracking 2.7 | #FFFFFF |
| Móvil | (225, 278) px · (50.0%, 61.8%) / (225, 300) px · (50.0%, 66.7%) | 37px valor; etiqueta 16px, tracking 1.8 | #29B6D8 / #FFFFFF |
| Reloj | 151, 331, 148, 42 px · 33.6%, 73.6%, 32.9%, 9.3% | r20 borde 1; 14px etiqueta / 25px valor, y358/y359 | #12161A / #282D30 / #9AA3AA / #29B6D8 |

### Vista AOD — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Fondo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Fecha | (225, 130) px · (50.0%, 28.9%) | 19px, tracking 2 | #FFFFFF |
| Hora | (225, 233) px · (50.0%, 51.8%) | 76px, tracking 3 | #FFFFFF |
| Móvil | (127, 307) px · (28.2%, 68.2%) / (127, 341) px · (28.2%, 75.8%) | 16px etiqueta / 28px valor | #FFFFFF / #29B6D8 |
| Reloj | (323, 307) px · (71.8%, 68.2%) / (323, 341) px · (71.8%, 75.8%) | 16px etiqueta / 28px valor | #FFFFFF |

### Slots de complicaciones

| Modo | Dato | Forma | Región (x, y, ancho, alto) | Vinculación visual |
|---|---|---|---|---|
| Normal | Batería del móvil (propia) | Circular visual r168 + slot rectangular redondeado | 166, 245, 118, 63 px · 36.9%, 54.4%, 26.2%, 14.0% | Dato del círculo, % y etiqueta; no cubre hora |
| Normal | Batería del reloj | Rectangular redondeada r20 | 151, 331, 148, 42 px · 33.6%, 73.6%, 32.9%, 9.3% | Etiqueta y % |
| AOD | Batería del móvil (propia) | Rectangular redondeada sin borde | 72, 285, 110, 63 px · 16.0%, 63.3%, 24.4%, 14.0% | Etiqueta y % |
| AOD | Batería del reloj | Rectangular redondeada sin borde | 268, 285, 110, 63 px · 59.6%, 63.3%, 24.4%, 14.0% | Etiqueta y % |

### Variaciones semánticas

| Estado | Nivel | Elemento móvil en Normal | AOD |
|---|---|---|---|
| Crítica | 5–10% | fluido, onda y porcentaje móvil: #FF5C68 | % móvil: #FF5C68; demás datos blancos |
| Baja | 11–20% | fluido, onda y porcentaje móvil: #FFB547 | % móvil: #FFB547; demás datos blancos |
| Intermedia | 21–60% | fluido, onda y porcentaje móvil: #FF6B00 | % móvil: #FF6B00; demás datos blancos |
| Avanzada | 61–80% | fluido, onda y porcentaje móvil: #29B6D8 | % móvil: #29B6D8; demás datos blancos |
| Umbral | 81–99% | fluido, onda y porcentaje móvil: #85D99A | % móvil: #85D99A; demás datos blancos |
| Completa/carga | 100% o cargando | fluido, onda y porcentaje móvil: #42D66B | % móvil: #42D66B; demás datos blancos |

**Reglas de implementación visual:** La altura media del líquido: y=393−336×nivel/100. Ajustar ondas solo dentro de la máscara, no alterar el valor numérico; sin movimiento en AOD. Movimiento de ondas es concepto visual y requiere validación WFF, no se supone que esté implementado.

---
## Capsule

La hora se lee en dos líneas verticales y el móvil se representa con una batería de cápsula lateral. Una separación fina distingue tiempo de energía.

**Recursos del kit:** svg/logo/symbol.svg; svg/battery/vertical_075.svg y cápsula del kit premium; regla vertical y tarjetas.

**Vistas:** [Normal ES SVG](../faces/es/normal/03_capsule.svg) · [Normal ES PNG](../faces/es/normal/03_capsule.png) · [AOD ES SVG](../faces/es/aod/03_capsule.svg) · [AOD ES PNG](../faces/es/aod/03_capsule.png) · [Render comparativo](../renders/03_capsule_mockup.png). Las versiones EN están en faces/en/.

### Vista Normal — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Lienzo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Monograma | 207, 49, 36, 36 px · 46.0%, 10.9%, 8.0%, 8.0% | vector | #F2CA81 |
| Fecha | (225, 104) px · (50.0%, 23.1%) | 17px, tracking 2 | #9AA3AA |
| Separador | x208, y122–318 · x46.2%, y27.1%–70.7% | 1px | #282D30 |
| Hora apilada | (131, 194) px · (29.1%, 43.1%) / (131, 282) px · (29.1%, 62.7%) | 78px, peso 400, tracking 2.5 | #FFFFFF |
| Separadores hora/minuto | (131, 209) px · (29.1%, 46.4%) / (131, 219) px · (29.1%, 48.7%) | 2 puntos r2.5 | #F2CA81 |
| Terminal cápsula | 269, 119, 36, 9 px · 59.8%, 26.4%, 8.0%, 2.0% | r4 | #282D30 |
| Cuerpo cápsula | 247, 133, 80, 166 px · 54.9%, 29.6%, 17.8%, 36.9% | r23; borde 2px | #12161A / #282D30 |
| Interior batería | 255, 141, 64, 150 px · 56.7%, 31.3%, 14.2%, 33.3% | r17; relleno 112.5px a 75% | #191D20 / #29B6D8 |
| Graduación lateral | x337–345 (74.9–76.7%), y141–291 (31.3–64.7%); 5 marcas | 1.3px | #282D30 |
| Móvil | (287, 326) px · (63.8%, 72.4%) / (287, 348) px · (63.8%, 77.3%) | 31px % / etiqueta 16px | #29B6D8 / #9AA3AA |
| Reloj | 142, 360, 166, 44 px · 31.6%, 80.0%, 36.9%, 9.8% | r21, borde 1px; 15px/26px y388/y389 | #12161A / #282D30 / #9AA3AA / #29B6D8 |

### Vista AOD — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Fondo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Hora apilada | (134, 187) px · (29.8%, 41.6%) / (134, 273) px · (29.8%, 60.7%) | 79px, tracking 2.5 | #FFFFFF |
| Móvil | (308, 185) px · (68.4%, 41.1%) / (308, 227) px · (68.4%, 50.4%) | 16px etiqueta / 35px valor | #FFFFFF / #29B6D8 |
| Reloj | (225, 337) px · (50.0%, 74.9%) / (225, 368) px · (50.0%, 81.8%) | 16px etiqueta / 27px valor | #FFFFFF |

### Slots de complicaciones

| Modo | Dato | Forma | Región (x, y, ancho, alto) | Vinculación visual |
|---|---|---|---|---|
| Normal | Batería del móvil (propia) | Rectangular redondeada vertical | 238, 118, 110, 234 px · 52.9%, 26.2%, 24.4%, 52.0% | Cápsula y porcentaje móvil |
| Normal | Batería del reloj | Rectangular redondeada r21 | 142, 360, 166, 44 px · 31.6%, 80.0%, 36.9%, 9.8% | Etiqueta y porcentaje reloj |
| AOD | Batería del móvil (propia) | Rectangular redondeada sin borde | 250, 160, 116, 76 px · 55.6%, 35.6%, 25.8%, 16.9% | Etiqueta y porcentaje |
| AOD | Batería del reloj | Rectangular redondeada sin borde | 167, 315, 116, 61 px · 37.1%, 70.0%, 25.8%, 13.6% | Etiqueta y porcentaje |

### Variaciones semánticas

| Estado | Nivel | Elemento móvil en Normal | AOD |
|---|---|---|---|
| Crítica | 5–10% | relleno cápsula y porcentaje móvil: #FF5C68 | % móvil: #FF5C68; demás datos blancos |
| Baja | 11–20% | relleno cápsula y porcentaje móvil: #FFB547 | % móvil: #FFB547; demás datos blancos |
| Intermedia | 21–60% | relleno cápsula y porcentaje móvil: #FF6B00 | % móvil: #FF6B00; demás datos blancos |
| Avanzada | 61–80% | relleno cápsula y porcentaje móvil: #29B6D8 | % móvil: #29B6D8; demás datos blancos |
| Umbral | 81–99% | relleno cápsula y porcentaje móvil: #85D99A | % móvil: #85D99A; demás datos blancos |
| Completa/carga | 100% o cargando | relleno cápsula y porcentaje móvil: #42D66B | % móvil: #42D66B; demás datos blancos |

**Reglas de implementación visual:** Altura de relleno 150×nivel/100, desde y291 hacia arriba. La cápsula visual no debe verse llena cuando cargando a 75%; solo cambia el color. Mantener formato 24h de dos cifras por línea.

---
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

---
## AMOLED Minimal

Prácticamente todo el lienzo queda negro; una hora ligera y una pequeña cápsula con estado del móvil bastan para una lectura instantánea.

**Recursos del kit:** Paleta, tipografía y pequeña cápsula de estado del kit premium; prescinde del logo en la esfera para reducir superficie visual.

**Vistas:** [Normal ES SVG](../faces/es/normal/05_amoled_minimal.svg) · [Normal ES PNG](../faces/es/normal/05_amoled_minimal.png) · [AOD ES SVG](../faces/es/aod/05_amoled_minimal.svg) · [AOD ES PNG](../faces/es/aod/05_amoled_minimal.png) · [Render comparativo](../renders/05_amoled_minimal_mockup.png). Las versiones EN están en faces/en/.

### Vista Normal — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Lienzo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Fecha | (225, 139) px · (50.0%, 30.9%) | 18px 400, tracking 3.3 | #9AA3AA |
| Hora | (225, 240) px · (50.0%, 53.3%) | 89px 400, tracking 3.6 | #FFFFFF |
| Slot móvil | 100, 278, 250, 50 px · 22.2%, 61.8%, 55.6%, 11.1% | r25, borde 1 | #12161A / #282D30 |
| Punto de estado | centro (121, 303) px · (26.9%, 67.3%) · r=4.5 px (1.0%) | relleno plano | #29B6D8 |
| Etiqueta móvil | (139, 310) px · (30.9%, 68.9%) | 16px, tracking 1.5, izquierda | #9AA3AA |
| % móvil | (329, 313) px · (73.1%, 69.6%) | 30px, tracking .4, derecha | #29B6D8 |
| Reloj | (208, 364) px · (46.2%, 80.9%) / (222, 364) px · (49.3%, 80.9%) | 18px etiqueta alineada derecha / 20px valor izquierda | #9AA3AA / #29B6D8 |

### Vista AOD — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Fondo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Hora | (225, 226) px · (50.0%, 50.2%) | 82px, tracking 3.6 | #FFFFFF |
| Móvil | (127, 302) px · (28.2%, 67.1%) / (127, 336) px · (28.2%, 74.7%) | 16px / 28px | #FFFFFF / #29B6D8 |
| Reloj | (323, 302) px · (71.8%, 67.1%) / (323, 336) px · (71.8%, 74.7%) | 16px / 28px | #FFFFFF |

### Slots de complicaciones

| Modo | Dato | Forma | Región (x, y, ancho, alto) | Vinculación visual |
|---|---|---|---|---|
| Normal | Batería del móvil (propia) | Rectangular redondeada r25 | 100, 278, 250, 50 px · 22.2%, 61.8%, 55.6%, 11.1% | Punto de estado y porcentaje |
| Normal | Batería del reloj | Rectangular redondeada sin borde | 145, 342, 160, 34 px · 32.2%, 76.0%, 35.6%, 7.6% | Etiqueta y porcentaje |
| AOD | Batería del móvil (propia) | Rectangular redondeada sin borde | 72, 280, 110, 63 px · 16.0%, 62.2%, 24.4%, 14.0% | Etiqueta y porcentaje |
| AOD | Batería del reloj | Rectangular redondeada sin borde | 268, 280, 110, 63 px · 59.6%, 62.2%, 24.4%, 14.0% | Etiqueta y porcentaje |

### Variaciones semánticas

| Estado | Nivel | Elemento móvil en Normal | AOD |
|---|---|---|---|
| Crítica | 5–10% | punto de estado y porcentaje móvil: #FF5C68 | % móvil: #FF5C68; demás datos blancos |
| Baja | 11–20% | punto de estado y porcentaje móvil: #FFB547 | % móvil: #FFB547; demás datos blancos |
| Intermedia | 21–60% | punto de estado y porcentaje móvil: #FF6B00 | % móvil: #FF6B00; demás datos blancos |
| Avanzada | 61–80% | punto de estado y porcentaje móvil: #29B6D8 | % móvil: #29B6D8; demás datos blancos |
| Umbral | 81–99% | punto de estado y porcentaje móvil: #85D99A | % móvil: #85D99A; demás datos blancos |
| Completa/carga | 100% o cargando | punto de estado y porcentaje móvil: #42D66B | % móvil: #42D66B; demás datos blancos |

**Reglas de implementación visual:** No añadir patrones, efectos ni tarjetas extra. En Normal el valor del reloj también usa su propio color semántico; en AOD permanece blanco.

---
## Data Panel

Panel de datos compacto: hora, batería móvil y reloj, carga, ETA estimada y temperatura. Es el concepto funcional para quien utiliza TENSIO durante sesiones de carga.

**Recursos del kit:** svg/logo/symbol.svg; svg/icons/charging.svg; paneles de superficie y organización de datos del monitor móvil.

**Vistas:** [Normal ES SVG](../faces/es/normal/06_data_panel.svg) · [Normal ES PNG](../faces/es/normal/06_data_panel.png) · [AOD ES SVG](../faces/es/aod/06_data_panel.svg) · [AOD ES PNG](../faces/es/aod/06_data_panel.png) · [Render comparativo](../renders/06_data_panel_mockup.png). Las versiones EN están en faces/en/.

### Vista Normal — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Lienzo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Monograma | 210, 45, 30, 30 px · 46.7%, 10.0%, 6.7%, 6.7% | vector | #F2CA81 |
| Hora | (225, 146) px · (50.0%, 32.4%) | 68px, tracking 2.6 | #FFFFFF |
| Estado carga | 122, 161, 206, 32 px · 27.1%, 35.8%, 45.8%, 7.1% | r16, borde 1; icono 19px x135 y167; etiqueta 17px y182 | #12161A / #282D30 / #42D66B |
| Slot móvil | 63, 207, 155, 69 px · 14.0%, 46.0%, 34.4%, 15.3% | r15, borde 1; etiqueta 16px y230 / valor 32px y261 | #12161A / #282D30 / #9AA3AA / #42D66B (cargando) |
| Slot reloj | 232, 207, 155, 69 px · 51.6%, 46.0%, 34.4%, 15.3% | r15, borde 1; etiqueta 16px y230 / valor 32px y261 | #12161A / #282D30 / #9AA3AA / #29B6D8 |
| ETA al aviso | 82, 287, 137, 69 px · 18.2%, 63.8%, 30.4%, 15.3% | r15, borde 1; etiqueta 16px y310 / valor 32px y341 | #12161A / #282D30 / #9AA3AA / #F2CA81 |
| Temperatura | 231, 287, 137, 69 px · 51.3%, 63.8%, 30.4%, 15.3% | r15, borde 1; etiqueta 16px y310 / valor 32px y341 | #12161A / #282D30 / #9AA3AA / #FFFFFF |
| Fecha | (225, 391) px · (50.0%, 86.9%) | 17px, tracking 2 | #9AA3AA |

### Vista AOD — 450 × 450

| Elemento | Posición / dimensiones | Tipografía / trazo | Color / tratamiento |
|---|---|---|---|
| Fondo | 0, 0, 450, 450 px · 0.0%, 0.0%, 100.0%, 100.0% | plano | #000000 |
| Hora | (225, 160) px · (50.0%, 35.6%) | 73px, tracking 2.5 | #FFFFFF |
| Estado carga | (225, 208) px · (50.0%, 46.2%) | 18px, tracking 1.8 | #42D66B |
| Móvil | (129, 276) px · (28.7%, 61.3%) / (129, 312) px · (28.7%, 69.3%) | 16px / 30px | #FFFFFF / #42D66B |
| Reloj | (321, 276) px · (71.3%, 61.3%) / (321, 312) px · (71.3%, 69.3%) | 16px / 30px | #FFFFFF |

### Slots de complicaciones

| Modo | Dato | Forma | Región (x, y, ancho, alto) | Vinculación visual |
|---|---|---|---|---|
| Normal | Batería del móvil (propia) | Rectangular redondeada r15 | 63, 207, 155, 69 px · 14.0%, 46.0%, 34.4%, 15.3% | Porcentaje móvil y estado de carga |
| Normal | Batería del reloj | Rectangular redondeada r15 | 232, 207, 155, 69 px · 51.6%, 46.0%, 34.4%, 15.3% | Porcentaje reloj |
| Normal | ETA estimada (dato opcional de móvil) | Rectangular redondeada r15 | 82, 287, 137, 69 px · 18.2%, 63.8%, 30.4%, 15.3% | 18 min hasta el próximo aviso (85%) |
| Normal | Temperatura móvil (dato opcional) | Rectangular redondeada r15 | 231, 287, 137, 69 px · 51.3%, 63.8%, 30.4%, 15.3% | 34.2 °C |
| AOD | Batería del móvil (propia) | Rectangular redondeada sin borde | 74, 254, 110, 65 px · 16.4%, 56.4%, 24.4%, 14.4% | Etiqueta y porcentaje |
| AOD | Batería del reloj | Rectangular redondeada sin borde | 266, 254, 110, 65 px · 59.1%, 56.4%, 24.4%, 14.4% | Etiqueta y porcentaje |

### Variaciones semánticas

| Estado | Nivel | Elemento móvil en Normal | AOD |
|---|---|---|---|
| Crítica | 5–10% | porcentaje móvil; chip de carga solo si está cargando: #FF5C68 | % móvil: #FF5C68; demás datos blancos |
| Baja | 11–20% | porcentaje móvil; chip de carga solo si está cargando: #FFB547 | % móvil: #FFB547; demás datos blancos |
| Intermedia | 21–60% | porcentaje móvil; chip de carga solo si está cargando: #FF6B00 | % móvil: #FF6B00; demás datos blancos |
| Avanzada | 61–80% | porcentaje móvil; chip de carga solo si está cargando: #29B6D8 | % móvil: #29B6D8; demás datos blancos |
| Umbral | 81–99% | porcentaje móvil; chip de carga solo si está cargando: #85D99A | % móvil: #85D99A; demás datos blancos |
| Completa/carga | 100% o cargando | porcentaje móvil; chip de carga solo si está cargando: #42D66B | % móvil: #42D66B; demás datos blancos |

**Reglas de implementación visual:** Para el ejemplo, el 75% móvil aparece verde por estar cargando; 68% reloj es cian. En AOD no aparecen ETA ni temperatura; si no carga, suprimir el chip/texto CARGANDO para conservar solo el color semántico del móvil.

---
## Recomendación de desarrollo

1. **AMOLED Minimal:** primera versión de bajo riesgo visual. Permite validar hora, complicación BLE del móvil, reloj, legibilidad y AOD con pocas capas.
2. **TENSIO Dial:** identidad de marca y lectura analógica distintiva. Añade el arco de energía y comprueba que los datos del móvil se puedan reutilizar visualmente.
3. **Data Panel:** mayor valor funcional al cargar el móvil; validar primero disponibilidad y frecuencia de ETA/temperatura antes de habilitar todas las tarjetas.

A continuación, Neon Segments (reutiliza el dato del arco), Capsule (relleno vertical) y Fluid Circle (máscara y eventual movimiento de ondas). La priorización es de diseño; no implica que se haya medido autonomía ni validado la compatibilidad técnica de WFF.

**Designed by EMJ Apps.**
