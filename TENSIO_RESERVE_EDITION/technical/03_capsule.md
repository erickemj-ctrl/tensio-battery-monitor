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
