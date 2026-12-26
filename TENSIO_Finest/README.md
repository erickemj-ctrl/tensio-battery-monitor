# TENSIO FINEST · Luxury Watch Collection
Designed by EMJ Apps · Edición insignia de la colección de biseles para Galaxy Watch 4 / pantalla circular 450 × 450.

## Concepto
Lujo discreto: materiales nobles, micrograbados, reflejos suaves y una esfera con amplia zona negra. Frente a las colecciones mecánicas de TENSIO, Finest prioriza la hora y la elegancia de la composición, sin perder el porcentaje del móvil y del propio reloj. Los seis diseños comparten una lectura centrada de referencia (10:08, móvil 75%, reloj 68%), completamente ilustrativa.

| Bisel | Acabado | Animación durante carga | Reposo |
|---|---|---|---|
| SOVEREIGN | Champagne pulido con finas 96 estrías solares | Reflejos circulares, 16 s/vuelta | 2.4× más lento |
| NOIR | Ónix y guilloché oscuro con 35 contornos | Roseta grabada, 48 s/vuelta; destello fino, 23 s/vuelta | 2.4× más lento |
| SAPPHIRE | Zafiro azul de 16 facetas, cámara de líquido | Olas de 10.2 s; reflejos facetados, 13.5 s/vuelta | Olas 1.8× y giro 2.4× más lentos |
| PLATINE | Platino satinado y anillos escalonados | Desplazamiento de reflejo metálico, 20 s/vuelta | 2.4× más lento |
| OPALINE | Nácar oscuro con 9 cintas nacaradas | Refracciones de 15 s y destello de 24 s/vuelta | Refracción 1.8× y giro 2.4× más lentos |
| GRAND RESERVE | Oro líquido y cámara grabada de reserva | Oleaje de 11.2 s; luz oscilante ±31°, 7.8 s | 1.8× más lento |

## Entregables
- SVG/: seis composiciones estáticas con datos de ejemplo.
- Motion/: seis composiciones SVG animadas durante carga.
- Idle/: seis composiciones animadas de reposo.
- AOD/: seis vistas minimalistas coherentes, sin movimiento.
- Layers/: dieciocho biseles sin texto ni porcentajes, en tres variantes de movimiento. Usarlos detrás de la interfaz vigente; el arco cuantitativo sí permanece como elemento gráfico actualizable.
- Preview/: PNG individuales, lámina de vectores y video renderizado desde las animaciones vectoriales.
- Preview.html: galería autocontenida, con deslizador de batería y los modos cargando, reposo, estático y AOD. Usar un navegador compatible con SMIL.
- Mockups/: referencia conceptual de producto fotorrealista; el SVG es una interpretación más ligera de esos materiales.
- motion_spec.json: parámetros de integración.

## Especificaciones de composición
Lienzo 450×450, centro (225,225). Bisel exterior de radio 224; clip interno radio 200. Arco de progreso radio 206; ángulo = 3.6° × nivel de batería del móvil. En Sapphire y Grand Reserve, superficie líquida y=425−4×porcentaje; 0% oculta fluido, 100% llena el disco. Representa altura relativa y no el área del círculo. Olas, reflejos y destellos son decorativos y se desacoplan del nivel real.

Composición de texto sugerida: marca y=119, batería móvil y=166 (20 px), hora y=239 (72 px), reloj y=280 (16 px), estado de carga y=311 (10 px). Los SVG Layers no contienen estos textos: son propuestas de fondo para conservar la interfaz ya implementada.

Paleta: fondo AMOLED #000000, champagne #F2CA81, cobre #E79B77, cian #29B6D8, blanco #FFFFFF, secundario #9AA3AA. Arco de nivel por semántica: 0–10% #FF5C68, 11–20% #FFB547, 21–60% #FF6B00, 61–80% #29B6D8, 81–100% #42D66B. El relámpago verde y el barrido decorativo de 7 s se activan por estado de carga, no por %.

## Implementación y consumo
- Usar los datos reales del teléfono y el reloj. Cambiar el nivel con interpolación suave de 450–750 ms.
- En carga, habilitar el efecto y el brillo discreto de carga. En reposo, desacelerar o detener. En AOD, pantalla apagada o movimiento reducido, eliminar los efectos animados.
- Mantener la hora y la batería legibles; el material de la esfera es decorativo.
- Fijar una frecuencia de render acorde con las capacidades del reloj y medir el consumo en un dispositivo real.
- Los SVG son prototipos SMIL, no paquetes de Watch Face Format ni APKs. Se han validado los documentos XML y renderizado una muestra de animación a video. La reproducción de SMIL y la integración real de datos no se han comprobado en Galaxy Watch.
