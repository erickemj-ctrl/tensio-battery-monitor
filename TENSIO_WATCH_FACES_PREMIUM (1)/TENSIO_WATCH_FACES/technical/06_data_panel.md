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
