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
