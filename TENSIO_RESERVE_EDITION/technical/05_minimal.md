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
