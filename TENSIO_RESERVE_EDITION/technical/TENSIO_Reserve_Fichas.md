# TENSIO Reserve Edition — especificaciones

Galaxy Watch 4 · 450 × 450 · Diseñado por EMJ Apps

## Reglas de la colección

- Fondo puro #000000, radio del lienzo 225 px, centro (225,225). Capas SVG editables; exportación PNG 450 × 450. Los renders representan una recreación vectorial conceptual del hardware.
- Manrope Regular 400, de la identidad móvil. Etiquetas en mayúsculas con tracking (1–2.5 px nominal); probar legibilidad y escala sp en reloj. Todos los tamaños son píxeles del lienzo SVG, no sp directos. El origen (0,0) está arriba a la izquierda; dos valores de coordenadas indican anclajes; texto alineado al centro salvo excepciones en los SVG.
- Paleta: blanco #FFFFFF, secundario #9AA3AA, oro #F2CA81, melocotón #E79B77, panel #12161A, superficie #191D20, borde #282D30. La geometría del monograma original no cambia; se utiliza acabado champagne.
- AOD: solo negro, blanco y el color semántico móvil. Sin glow, degradados, relleno de tarjetas, animación ornamental o segundos. Cifras del reloj blancas para evitar cuarto color. Actualización estática entre cambios de dato/hora. No se ha medido consumo.
- Ejemplo 10:08, 24 dic, teléfono 75%, reloj 68%. Data Panel simula carga: 75% verde, ETA 18 min hasta 85%, temperatura 34.2 °C. Todos los datos son ficticios ilustrativos, no mediciones de usuarios.
- Móvil/PHONE, reloj/WATCH, cargando/CHARGING. Las fuentes de datos y slots son propuestas; no incluyen código, XML WFF implementado ni validación BLE. Cuando la información no esté disponible, mostrar —. Solo mostrar ETA si es válida; cargar tiene prioridad cromática.
- Posiciones porcentuales: cada coordenada/tamaño en píxeles se divide por 450 y multiplica por 100; los slots incluyen ambos valores explícitamente. Las coordenadas de texto son líneas base. El SVG es la referencia geométrica definitiva.
- Los slots son rectángulos redondeados conceptuales, sin borde salvo cuando el diseño presenta panel; las formas decorativas pueden usar el mismo dato del slot. El anillo y los fluidos no son slots adicionales.

## Mapa semántico

| Estado | Rango | HEX |
|---|---|---|
| Crítica | 5–10% | #FF5C68 |
| Baja | 11–20% | #FFB547 |
| Intermedia | 21–60% | #FF6B00 |
| Avanzada | 61–80% | #29B6D8 |
| Umbral | 81–99% | #85D99A |
| Completa / cargando | 100% o cargando | #42D66B |

Se propone #85D99A para el verde suave que no tenía HEX definido. El intervalo 0–4% no estaba definido: se recomienda usar crítica. En Normal, cambiar el color de relleno/anillo/valor del móvil (y la batería del reloj según su propio nivel cuando se use color); en AOD, cambiar exclusivamente el color semántico del móvil. El nivel sigue siendo el porcentaje real durante la carga.

## TENSIO Dial

**Recurso de marca:** Monograma svg/logo/symbol.svg, svg/battery/dial_075.svg (graduación radial).

**Vistas:** [Normal SVG](../faces/es/normal/01_dial.svg) · [AOD SVG](../faces/es/aod/01_dial.svg) · [Mockup](../mockups/01_dial.png)

### Normal

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo | Tratamiento |
|---|---|---|---|
| Arco móvil | 225 (50.0%),225 centro; r210 | 3.8 px; inicia en 12 h, recorrido 270° a 75% | Cian activo / #282D30 pista |
| Relojería | r199, r184–198 (44.0%) | 60 marcas, 3.2/1.1 px; índices 21 px | Champagne, borde #282D30, blanco |
| Marca + fecha | 225 (50.0%),116 (25.8%); 225 (50.0%),159 (35.3%) | 45 px logo; 16 px fecha | Champagne / secundario |
| Manos | 225 (50.0%),225 (50.0%) | horaria r112/7 px a 304°; minutera r152/4 px a 48° | Blanco / champagne |
| Móvil + reloj | 152 (33.8%),315 (70.0%)/351 (78.0%); 298 (66.2%),315 (70.0%)/351 (78.0%) | 15 px etiquetas, 33 px valores | Secundario / cian |
| Divisor | x225, y303–355 (78.9%) | 0.8 px | Champagne |

### AOD

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo |
|---|---|---|
| Índices | r179–194 (43.1%) | 4 marcas de 2 px |
| Manos | 225 (50.0%),225 (50.0%) | r105/5 px y r145/3 px |
| Fecha | 225 (50.0%),145 (32.2%) | 16 px |
| Móvil y reloj | 152 (33.8%),319 (70.9%)/350 (77.8%); 298 (66.2%),319 (70.9%)/350 (77.8%) | 15/29 px |

### Complicaciones

| Dato | Región Normal (x,y,ancho,alto) | Región AOD | Forma |
|---|---|---|---|
| Móvil | 96,294,112,64 px · 21.3%, 65.3%, 24.9%, 14.2% | 96,298,112,60 px · 21.3%, 66.2%, 24.9%, 13.3% | Rectangular redondeada |
| Reloj | 242,294,112,64 px · 53.8%, 65.3%, 24.9%, 14.2% | 242,298,112,60 px · 53.8%, 66.2%, 24.9%, 13.3% | Rectangular redondeada |

**Variaciones:** usar el mapa semántico completo de la colección (6 estados). La complicación del móvil es propia de TENSIO y las demás deben vincularse a su proveedor correspondiente.

---
## Fluid Circle

**Recurso de marca:** Monograma original y svg/battery/circular_fill_075.svg (referencia). Onda nueva vectorial.

**Vistas:** [Normal SVG](../faces/es/normal/02_fluid.svg) · [AOD SVG](../faces/es/aod/02_fluid.svg) · [Mockup](../mockups/02_fluid.png)

### Normal

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo | Tratamiento |
|---|---|---|---|
| Aros | 225 (50.0%),225 (50.0%); r188 y r180 | 1 y 1.2 px | Champagne / #282D30 |
| Fluido | 225 (50.0%),225 (50.0%); r174; nivel medio y138 | ondas de trazo 2.6/1.2 px; degradado 24%→2.5% | Cian |
| Logo, fecha | 225 (50.0%),84 (18.7%); 225 (50.0%),122 (27.1%) | 39 px; 16 px | Champagne / secundario |
| Hora | 225 (50.0%),230 (51.1%) | 78 px, tracking 1.5 | Blanco |
| Móvil | 225 (50.0%),270 (60.0%)/315 (70.0%) | 15/46 px | Blanco / cian |
| Divisor + reloj | x182–268 (59.6%), y334; 225 (50.0%),365 (81.1%) | 0.8 px; 20 px | Champagne / blanco |

### AOD

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo |
|---|---|---|
| Arcos decorativos | r188, 45–135° y 225–315° | 2 px color de estado, no indican nivel |
| Fecha y hora | 225 (50.0%),149 (33.1%); 225 (50.0%),243 (54.0%) | 17/76 px |
| Móvil y reloj | 147 (32.7%),309 (68.7%)/340 (75.6%); 303 (67.3%),309 (68.7%)/340 (75.6%) | 15/29 px |

### Complicaciones

| Dato | Región Normal (x,y,ancho,alto) | Región AOD | Forma |
|---|---|---|---|
| Móvil | 156,249,138,73 px · 34.7%, 55.3%, 30.7%, 16.2% | 91,289,112,60 px · 20.2%, 64.2%, 24.9%, 13.3% | Rectangular redondeada |
| Reloj | 151,343,148,32 px · 33.6%, 76.2%, 32.9%, 7.1% | 247,289,112,60 px · 54.9%, 64.2%, 24.9%, 13.3% | Rectangular redondeada |

**Variaciones:** usar el mapa semántico completo de la colección (6 estados). La complicación del móvil es propia de TENSIO y las demás deben vincularse a su proveedor correspondiente.

---
## Capsule

**Recurso de marca:** Monograma original, svg/battery/vertical_075.svg y cápsula del kit.

**Vistas:** [Normal SVG](../faces/es/normal/03_capsule.svg) · [AOD SVG](../faces/es/aod/03_capsule.svg) · [Mockup](../mockups/03_capsule.png)

### Normal

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo | Tratamiento |
|---|---|---|---|
| Logo y fecha | 225 (50.0%),74 (16.4%); 225 (50.0%),114 (25.3%) | 40/16 px | Champagne / secundario |
| Hora apilada | 136 (30.2%),209 (46.4%); 136 (30.2%),306 (68.0%) | 93 px, tracking −1 | Blanco |
| Divisor | x216, y142–316 (70.2%) | 1 px | Champagne |
| Cápsula | 249 (55.3%),145 (32.2%),82 (18.2%),161 (35.8%); interior 257 (57.1%),153 (34.0%),66 (14.7%),145 (32.2%) | r29/23; borde 1.2 px; terminal 44×7 | Champagne / panel |
| Relleno | 257 (57.1%),189.25 (42.1%),66 (14.7%),108.75 (24.2%) | 75% de 145 px | Cian |
| Móvil | 290 (64.4%),339 (75.3%)/360 (80.0%) | 33/15 px | Cian / secundario |
| Reloj | 225 (50.0%),399 (88.7%) | 20 px | Blanco |

### AOD

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo |
|---|---|---|
| Hora | 137 (30.4%),205 (45.6%); 137 (30.4%),302 (67.1%) | 91 px |
| Cápsula | 253 (56.2%),159 (35.3%),70 (15.6%),130 (28.9%); 260 (57.8%),190 (42.2%),56 (12.4%),92 (20.4%) | contornos 1.6/2.2 px |
| Móvil | 288 (64.0%),327 (72.7%)/348 (77.3%) | 31/15 px |
| Reloj | 225 (50.0%),391 (86.9%) | 19 px |

### Complicaciones

| Dato | Región Normal (x,y,ancho,alto) | Región AOD | Forma |
|---|---|---|---|
| Móvil | 239,130,110,236 px · 53.1%, 28.9%, 24.4%, 52.4% | 244,151,91,201 px · 54.2%, 33.6%, 20.2%, 44.7% | Rectangular redondeada |
| Reloj | 147,376,156,30 px · 32.7%, 83.6%, 34.7%, 6.7% | 147,368,156,32 px · 32.7%, 81.8%, 34.7%, 7.1% | Rectangular redondeada |

**Variaciones:** usar el mapa semántico completo de la colección (6 estados). La complicación del móvil es propia de TENSIO y las demás deben vincularse a su proveedor correspondiente.

---
## Neon Segments

**Recurso de marca:** Monograma original, svg/battery/dial_075.svg y estética segmentada de capsule_075.svg.

**Vistas:** [Normal SVG](../faces/es/normal/04_segments.svg) · [AOD SVG](../faces/es/aod/04_segments.svg) · [Mockup](../mockups/04_segments.png)

### Normal

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo | Tratamiento |
|---|---|---|---|
| Anillo | 225 (50.0%),225 (50.0%); r207 | 48 segmentos, 7.5° unidad, 5.3° activo; trazo 3.5 px | Cian / #282D30 |
| Aro y índices | r188; r176–184 (40.9%) | 0.8/1.6 px | Champagne |
| Marca, fecha | 225 (50.0%),96 (21.3%); 225 (50.0%),138 (30.7%) | 43/16 px | Champagne / secundario |
| Hora | 225 (50.0%),235 (52.2%) | 80 px | Blanco |
| Móvil y reloj | 147 (32.7%),298 (66.2%)/334 (74.2%); 303 (67.3%),298 (66.2%)/334 (74.2%) | 15/35 px | Secundario / cian |
| Microbarras | 105 (23.3%),353 (78.4%),84 (18.7%),3 (0.7%); 261 (58.0%),353 (78.4%),84 (18.7%),3 (0.7%) | 75%, 68%; r1.5 | Cian / #282D30 |

### AOD

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo |
|---|---|---|
| Anillo reducido | r207; 12 marcas (9 activas) | 1.4 px color de estado para activas / blanco restantes |
| Fecha y hora | 225 (50.0%),143 (31.8%); 225 (50.0%),236 (52.4%) | 16/77 px |
| Móvil y reloj | 147 (32.7%),302 (67.1%)/333 (74.0%); 303 (67.3%),302 (67.1%)/333 (74.0%) | 15/29 px |

### Complicaciones

| Dato | Región Normal (x,y,ancho,alto) | Región AOD | Forma |
|---|---|---|---|
| Móvil | 90,278,114,80 px · 20.0%, 61.8%, 25.3%, 17.8% | 91,282,112,60 px · 20.2%, 62.7%, 24.9%, 13.3% | Rectangular redondeada |
| Reloj | 246,278,114,80 px · 54.7%, 61.8%, 25.3%, 17.8% | 247,282,112,60 px · 54.9%, 62.7%, 24.9%, 13.3% | Rectangular redondeada |

**Variaciones:** usar el mapa semántico completo de la colección (6 estados). La complicación del móvil es propia de TENSIO y las demás deben vincularse a su proveedor correspondiente.

---
## AMOLED Minimal

**Recurso de marca:** Monograma original e indicadores de la interfaz móvil; cápsula reducida.

**Vistas:** [Normal SVG](../faces/es/normal/05_minimal.svg) · [AOD SVG](../faces/es/aod/05_minimal.svg) · [Mockup](../mockups/05_minimal.png)

### Normal

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo | Tratamiento |
|---|---|---|---|
| Marca y fecha | 225 (50.0%),107 (23.8%); 225 (50.0%),151 (33.6%) | 35/18 px | Champagne / secundario |
| Hora | 225 (50.0%),254 (56.4%) | 97 px tracking −0.4 | Blanco |
| Píldora móvil | 108 (24.0%),286 (63.6%),234 (52.0%),48 (10.7%) | r24, borde 1 px; punto r3.8; etiqueta 15, valor 32 | Panel, borde #282D30, cian |
| Reloj | 225 (50.0%),370 (82.2%) | 19 px | Blanco |

### AOD

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo |
|---|---|---|
| Hora | 225 (50.0%),244 (54.2%) | 89 px |
| Móvil | punto 141 (31.3%),293 (65.1%); 155 (34.4%),299 (66.4%); 310 (68.9%),305 (67.8%) | r3.4; 15/29 px |
| Reloj | 225 (50.0%),353 (78.4%) | 19 px |

### Complicaciones

| Dato | Región Normal (x,y,ancho,alto) | Región AOD | Forma |
|---|---|---|---|
| Móvil | 108,286,234,48 px · 24.0%, 63.6%, 52.0%, 10.7% | 126,279,198,33 px · 28.0%, 62.0%, 44.0%, 7.3% | Rectangular redondeada |
| Reloj | 145,350,160,32 px · 32.2%, 77.8%, 35.6%, 7.1% | 145,331,160,32 px · 32.2%, 73.6%, 35.6%, 7.1% | Rectangular redondeada |

**Variaciones:** usar el mapa semántico completo de la colección (6 estados). La complicación del móvil es propia de TENSIO y las demás deben vincularse a su proveedor correspondiente.

---
## Data Panel

**Recurso de marca:** Monograma original, tarjetas y alertas de carga de la interfaz móvil.

**Vistas:** [Normal SVG](../faces/es/normal/06_data.svg) · [AOD SVG](../faces/es/aod/06_data.svg) · [Mockup](../mockups/06_data.png)

### Normal

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo | Tratamiento |
|---|---|---|---|
| Marca y hora | 225 (50.0%),73 (16.2%); 225 (50.0%),153 (34.0%) | 34/72 px | Champagne / blanco |
| Estado de carga | 238 (52.9%),183 (40.7%); relámpago x155, y169 | 15 px; vector | Verde |
| Móvil y reloj | 65 (14.4%),207 (46.0%),155 (34.4%),68 (15.1%); 230 (51.1%),207 (46.0%),155 (34.4%),68 (15.1%) | r14; etiquetas 14 px; valores 33 px | Panel / verde y cian |
| ETA y temperatura | 85 (18.9%),285 (63.3%),135 (30.0%),68 (15.1%); 230 (51.1%),285 (63.3%),135 (30.0%),68 (15.1%) | r14; etiquetas 13 px; valores 26 px | Panel / champagne y blanco |
| Fecha | 225 (50.0%),387 (86.0%) | 17 px | Secundario |

### AOD

| Elemento | Posición (px; % donde corresponde) | Tamaño/trazo |
|---|---|---|
| Hora y carga | 225 (50.0%),182 (40.4%); 225 (50.0%),218 (48.4%) | 75/16 px |
| Móvil y reloj | 146 (32.4%),299 (66.4%)/330 (73.3%); 304 (67.6%),299 (66.4%)/330 (73.3%) | 15/29 px |

### Complicaciones

| Dato | Región Normal (x,y,ancho,alto) | Región AOD | Forma |
|---|---|---|---|
| Móvil | 65,207,155,68 px · 14.4%, 46.0%, 34.4%, 15.1% | 90,280,112,60 px · 20.0%, 62.2%, 24.9%, 13.3% | Rectangular redondeada |
| Reloj | 230,207,155,68 px · 51.1%, 46.0%, 34.4%, 15.1% | 248,280,112,60 px · 55.1%, 62.2%, 24.9%, 13.3% | Rectangular redondeada |
| ETA | 85,285,135,68 px · 18.9%, 63.3%, 30.0%, 15.1% | — | Rectangular redondeada |
| Temperatura | 230,285,135,68 px · 51.1%, 63.3%, 30.0%, 15.1% | — | Rectangular redondeada |

**Variaciones:** usar el mapa semántico completo de la colección (6 estados). La complicación del móvil es propia de TENSIO y las demás deben vincularse a su proveedor correspondiente.

## Prioridad de desarrollo

1. AMOLED Minimal: base de legibilidad, BLE y AOD.
2. TENSIO Dial: identidad insignia.
3. Data Panel: utilidad durante la carga.

Fluid Circle y Neon Segments son candidatos para segunda fase por sus medidores; Capsule permite reutilizar la presentación vertical.
