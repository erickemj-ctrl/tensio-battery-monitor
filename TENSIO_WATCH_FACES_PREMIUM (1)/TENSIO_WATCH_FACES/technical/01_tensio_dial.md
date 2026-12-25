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
