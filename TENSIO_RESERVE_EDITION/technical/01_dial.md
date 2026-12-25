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
