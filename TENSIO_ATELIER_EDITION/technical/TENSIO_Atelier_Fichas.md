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

---
## Eclipse

Doble órbita desplazada: arco dominante de batería móvil y órbita menor del reloj. Los arcos se pueden cruzar, pero no las cifras.

**Recursos del kit:** Monograma original; medidores dial_075.svg, órbitas de nueva construcción.

[Normal SVG](../faces/es/normal/02_eclipse.svg) · [AOD SVG](../faces/es/aod/02_eclipse.svg) · [Mockup](../mockups/02_eclipse.png)

### Geometría y trazos

| Modo | Elemento | Centro, radio o caja (px) | Especificación |
|---|---|---|---|
| Normal | Órbita móvil | 204,215; r177 y r187 | Pista 50–350°, 2 px gris; arco activo 50–275° (75%), 4 px cian; bisel champagne .85 px |
| Normal | Órbita reloj | 300,300; r66 | Pista 140–410°, arco activo 140–323.6° (68%), 3 px cian; extremo redondo |
| AOD | Órbitas | 204,215 r177 / 300,300 r66 | Solo activos, trazos 1.7 / 1.25 px; cian y blanco; estáticos |

### Slots de complicación

| Dato | Normal: x,y,w,h px (%) | AOD: x,y,w,h px (%) | Forma |
|---|---|---|---|
| Móvil | 79,249,112,70 px (17.6%, 55.3%, 24.9%, 15.6%) | 79,249,112,70 px (17.6%, 55.3%, 24.9%, 15.6%) | Rectangular redondeado; consume dato de órbita grande |
| Reloj | 234,234,132,132 px (52.0%, 52.0%, 29.3%, 29.3%) | 234,234,132,132 px (52.0%, 52.0%, 29.3%, 29.3%) | Circular r66 |

### Tipografía — NORMAL

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 139 (50.0%, 30.9%) | 16 | 2.5 | #9AA3AA | middle |
| 10:08 | 208, 230 (46.2%, 51.1%) | 77 | -0.75 | #FFFFFF | middle |
| MÓVIL | 135, 269 (30.0%, 59.8%) | 14 | 1.7 | #9AA3AA | middle |
| 75% | 135, 307 (30.0%, 68.2%) | 39 | -0.7 | #29B6D8 | middle |
| RELOJ | 300, 286 (66.7%, 63.6%) | 14 | 1.4 | #9AA3AA | middle |
| 68% | 300, 322 (66.7%, 71.6%) | 32 | -0.2 | #29B6D8 | middle |

### Tipografía — AOD

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 25 DIC | 225, 139 (50.0%, 30.9%) | 16 | 2 | #FFFFFF | middle |
| 10:08 | 208, 230 (46.2%, 51.1%) | 77 | -0.75 | #FFFFFF | middle |
| MÓVIL | 135, 269 (30.0%, 59.8%) | 14 | 1.6 | #FFFFFF | middle |
| 75% | 135, 307 (30.0%, 68.2%) | 36 | 0 | #29B6D8 | middle |
| RELOJ | 300, 286 (66.7%, 63.6%) | 14 | 1.4 | #FFFFFF | middle |
| 68% | 300, 322 (66.7%, 71.6%) | 29 | 0 | #FFFFFF | middle |

**Estados:** aplicar los seis valores de la tabla común al arco, punto o cifra correspondiente. El AOD mantiene el color del móvil y elimina los colores de marca.

---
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

---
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

---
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

---
## Atlas

Telemetría de carga, doble registro circular y dos lecturas auxiliares de ETA y temperatura.

**Recursos del kit:** Monograma original; diales de batería, estados de carga, ETA y temperatura de la app.

[Normal SVG](../faces/es/normal/06_atlas.svg) · [AOD SVG](../faces/es/aod/06_atlas.svg) · [Mockup](../mockups/06_atlas.png)

### Geometría y trazos

| Modo | Elemento | Centro, radio o caja (px) | Especificación |
|---|---|---|---|
| Normal | Registro móvil | 155,246; r69 | Pista 225–495°, activo 225–427.5° (75%) 4 px verde de carga |
| Normal | Registro reloj | 306,246; r52 | Pista 225–495°, activo 225–408.6° (68%) 3 px cian |
| Normal | Separadores telemetría | x99–351 y318; x225 y326–372 | Oro .85 px, gris 1 px |
| AOD | Registros móvil y reloj | 155,266 r69 y 306,266 r52 | Solo arcos activos 1.6 px verde y 1.25 px blanco; se retiran ETA y temperatura |

### Slots de complicación

| Dato | Normal: x,y,w,h px (%) | AOD: x,y,w,h px (%) | Forma |
|---|---|---|---|
| Móvil | 86,177,138,138 px (19.1%, 39.3%, 30.7%, 30.7%) | 86,197,138,138 px (19.1%, 43.8%, 30.7%, 30.7%) | Circular r69 |
| Reloj | 254,194,104,104 px (56.4%, 43.1%, 23.1%, 23.1%) | 254,214,104,104 px (56.4%, 47.6%, 23.1%, 23.1%) | Circular r52 |
| ETA | 86,326,122,49 px (19.1%, 72.4%, 27.1%, 10.9%) | — | Rectangular redondeado |
| Temperatura | 241,326,132,49 px (53.6%, 72.4%, 29.3%, 10.9%) | — | Rectangular redondeado |

### Tipografía — NORMAL

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10:08 | 225, 132 (50.0%, 29.3%) | 65 | 0.5 | #FFFFFF | middle |
| CARGANDO | 238, 162 (52.9%, 36.0%) | 14 | 1.8 | #42D66B | middle |
| MÓVIL | 155, 235 (34.4%, 52.2%) | 14 | 1.6 | #9AA3AA | middle |
| 75% | 155, 271 (34.4%, 60.2%) | 40 | -0.8 | #42D66B | middle |
| RELOJ | 306, 234 (68.0%, 52.0%) | 13 | 1.4 | #9AA3AA | middle |
| 68% | 306, 266 (68.0%, 59.1%) | 30 | -0.5 | #29B6D8 | middle |
| ETA AL 85% | 147, 342 (32.7%, 76.0%) | 13 | 0.7 | #9AA3AA | middle |
| 18 min | 147, 369 (32.7%, 82.0%) | 27 | -0.4 | #F2CA81 | middle |
| TEMP. MÓVIL | 302, 342 (67.1%, 76.0%) | 13 | 0.6 | #9AA3AA | middle |
| 34.2°C | 302, 369 (67.1%, 82.0%) | 27 | -0.5 | #FFFFFF | middle |

### Tipografía — AOD

| Texto de ejemplo | Anclaje px (% del lienzo) | Tamaño px | Tracking px | HEX | Alineación |
|---|---|---|---|---|---|
| 10:08 | 225, 145 (50.0%, 32.2%) | 70 | 1 | #FFFFFF | middle |
| CARGANDO | 225, 181 (50.0%, 40.2%) | 15 | 1.7 | #42D66B | middle |
| MÓVIL | 155, 255 (34.4%, 56.7%) | 14 | 1.5 | #FFFFFF | middle |
| 75% | 155, 291 (34.4%, 64.7%) | 39 | 0 | #42D66B | middle |
| RELOJ | 306, 254 (68.0%, 56.4%) | 13 | 1.4 | #FFFFFF | middle |
| 68% | 306, 285 (68.0%, 63.3%) | 29 | 0 | #FFFFFF | middle |

**Estados:** aplicar los seis valores de la tabla común al arco, punto o cifra correspondiente. El AOD mantiene el color del móvil y elimina los colores de marca.

## Prioridad de desarrollo

1. Nocturne: máxima diferenciación visual, diseño ligero sin medidores animados.
2. Regent: insignia analógica con complicaciones propias.
3. Retrograde: lectura de carga clara y medidor distintivo.

Atlas ofrece más datos cuando la sincronización de carga ha sido validada. Eclipse y Aperture completan la colección.
