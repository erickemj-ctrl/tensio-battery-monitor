# TENSIO FLUID WATCH II · Mechanical Series
Designed by EMJ Apps. Colección de conceptos para Galaxy Watch 4 / pantalla circular 450 × 450.

## Novedad frente a Real Fluid
La misma cámara de fluido dentro de la esfera, ahora con mecanismos de relojería industrial. El porcentaje de batería del móvil controla el **nivel visual del líquido y el arco cuantitativo**, mientras que los movimientos mecánicos comunican el estado de carga. No son simulaciones de componentes físicos reales.

| Bisel | Mecanismo | Movimiento cargando | Reposo |
|---|---|---|---|
| TURBINE | Impulsor centrífugo | Giro continuo, 9 s/vuelta | Giro 2.4× más lento |
| PISTON | Dos pistones hidráulicos | Recorrido ±27 px, alterno, 5.6 s/ciclo | 1.8× más lento |
| GYRO | Tres elipses cardánicas | Oscilaciones ±10°, ±20°, ±31° con ciclos de 9.8, 11.8, 13.8 s | 1.8× más lento |
| GEARFLOW | Engranajes de 24, 15 y 12 dientes | Vuelta cada 12, 7.5 y 6 s; sentido alterno | 2.4× más lento |
| REACTOR | Dieciséis celdas radiales | Onda de iluminación de 3.2 s, desfase 0.2 s | Sin pulsos |
| HELIX | Dos bombas de tornillo | Hélice gráfica de paso 23 px; traslación continua por ciclo 3.6 s, opuestas | 2.4× más lento |

Todos presentan una superficie ondulante de fluido (ciclos 5.6–12 s), burbujas cuando cargan y un brillo decorativo de carga en el anillo externo. En carga, el barrido de brillo dura 7 s. Las velocidades no representan corriente eléctrica ni RPM reales.

## Archivos
- SVG/: seis esferas estáticas (muestras).
- Motion/: seis SVG SMIL en modo cargando.
- Idle/: seis SVG SMIL en reposo.
- AOD/: seis pantallas ambiente estáticas coherentes con la marca.
- Layers/: dieciocho biseles sin texto (tres estados por acabado), con exterior de la esfera transparente.
- Preview/: contacto de los SVG y PNG individuales; animación de referencia renderizada.
- Preview.html: galería offline autocontenida con control de porcentaje y selección de cargando, reposo, estático y AOD. Todos los datos son ilustrativos.
- Mockups/: imagen de concepto fotorrealista. **No es una captura de los SVG:** muestra el objetivo visual del material.
- motion_spec.json: parámetros de implementación.

## Capas y dimensiones
Lienzo 450×450. Centro 225,225. Bisel exterior radio 224. Depósito circular recortado a radio 200. Arco de nivel radio 206; ángulo = 3.6° × porcentaje. La altura del líquido es y=425−4×porcentaje, con pequeñas ondas; a 0% ocultar el líquido, a 100% cubrir totalmente la cámara. El nivel es porcentaje de altura, no porcentaje de superficie del círculo.

Orden: fondo AMOLED, bisel de precisión, cámara líquida, mecanismos, velo de contraste y cristal, indicadores, texto. Los SVG de Layers no contienen textos, por lo que pueden ponerse detrás de la UI existente. La hora, batería del móvil y batería del reloj quedan fijadas al frente. El porcentaje del móvil mostrado por defecto es 75%, el reloj 68% y la hora 10:08, solo como muestra.

Marca: #000000 fondo, #F2CA81 champagne, #E79B77 cobre, #29B6D8 cian; #FFFFFF texto, #9AA3AA secundario. Arco semántico: 0–10% #FF5C68, 11–20% #FFB547, 21–60% #FF6B00, 61–80% #29B6D8, 81–100% #42D66B (verde suave en niveles altos). La luz de carga #42D66B es independiente del nivel. Materiales del líquido y metal pueden mantener sus colores de identidad.

## Integración recomendada
- Leer el porcentaje real del móvil desde la sincronización existente. Interpolar el nuevo nivel 450–750 ms con ease-in-out, sin aumentar el porcentaje artificialmente.
- Cargando: activar mecánica, burbujas y brillo. Tras desconectar, cambiar a reposo y desacelerar durante 0.8–1.5 s en una implementación nativa, sin salto brusco.
- Opcional: inclinación de hasta ±10° de la superficie del líquido con movimiento de muñeca, amortiguada. No incluida en los SVG; implementar solo si la plataforma lo admite y con pantalla activa.
- AOD: hora y dos niveles de batería, arco fino fijo sin efectos; detener toda animación. Modo de ahorro o preferencia de movimiento reducido: usar estático.
- Los SVG SMIL son prototipos visuales, no watch faces compilados ni VectorDrawable Android importables directamente. Adaptar al motor de renderizado y a los recursos compatibles con Wear OS/Watch Face Format elegidos. No se ha verificado en un Galaxy Watch físico; no se presupone disponibilidad de sensores ni una tasa de redibujado determinada.
