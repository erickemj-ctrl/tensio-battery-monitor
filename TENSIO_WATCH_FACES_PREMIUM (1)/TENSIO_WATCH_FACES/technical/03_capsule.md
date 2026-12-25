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
