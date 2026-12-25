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
