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
