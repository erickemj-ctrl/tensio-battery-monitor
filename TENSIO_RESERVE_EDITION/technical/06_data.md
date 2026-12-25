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
