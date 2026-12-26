# TENSIO — Signature Alerts

Colección de ocho pantallas de alerta para el reloj, combinando Real Fluid, Fluid Watch II, Finest y AMOLED Minimal. Diseñada para un lienzo redondo de 450 × 450 (Galaxy Watch 4). Las cifras son ejemplos de diseño, no mediciones del usuario.

## Contenido

- `mockup.png`: referencia de dirección artística y acabado premium, montada en relojes.
- `preview.png`: vista de conjunto de los SVG reales renderizados.
- `SVG/`: ocho pantallas vectoriales estáticas, texto editable.
- `Motion/`: ocho SVG de referencia de movimiento con animación declarativa breve (no bucles permanentes).
- `PNG/`: exportaciones de 450 × 450 píxeles, una de cada diseño estático.

Los SVG son interpretaciones vectoriales optimizadas del concepto visual; no son una reconstrucción píxel a píxel del render de producto. Los reflejos de vidrio, caústicas y pulido del mockup deben aproximarse mediante capas vectoriales y gradientes económicos.

| ID | Estado | Ejemplo | Tratamiento |
|---|---|---|---|
| 01 | Carga completa | 100% móvil | Cámara de fluido verde, check y borde champagne |
| 02 | Objetivo alcanzado | 85% móvil | Bisel calibrado de relojería, arco verde |
| 03 | Batería crítica | 5% móvil | Arco coral y luz mínima |
| 04 | Temperatura elevada | 43,2 °C móvil | Anillo instrumental y termómetro ámbar/coral |
| 05 | Carga interrumpida | 62% móvil | Anillos parciales cian y pausa |
| 06 | Móvil desconectado | Última lectura 75% | Eslabón interrumpido y gris de dato no actualizado |
| 07 | Batería baja del reloj | 15% reloj | Cápsula ámbar dentro de un bisel oscuro |
| 08 | Cargando | 75%; ETA 18 min al 85% | Bisel metálico, acento cian y onda champagne |

## Integración recomendada

- Mantener el negro puro #000000, champagne #F2CA81, cobre #E79B77, gris #9AA3AA; usar los colores semánticos de TENSIO. Tipografía Sora si está incluida en el proyecto, o equivalente geométrica.
- Ubicar los valores y las etiquetas dentro del diámetro seguro; no colocar controles sobre el borde físico del reloj.
- Separar los datos dinámicos de los recursos decorativos. Sustituir los porcentajes, las lecturas y ETA por datos reales de TENSIO. Los umbrales de temperatura, objetivo y batería baja deben venir de las preferencias o de la lógica que ya use el proyecto. No asumir que 43,2 °C es un umbral universal. Ocultar ETA cuando no exista estimación válida.
- Para estado desconectado, marcar explícitamente cualquier dato almacenado como última lectura; nunca presentarlo como información en vivo.
- El anillo de porcentaje debe reflejar el dato real. Las ondas de la alerta de carga son ornamentales: no interpretarlas como escala cuantitativa, salvo si el motor las vincula explícitamente al nivel.
- Implementar las pantallas como vistas de TENSIO en el reloj. Los botones son referencias visuales: conectar a acciones reales y accesibles; respetar los mecanismos del sistema para entrega de notificaciones y apertura de la vista. No asumir que los SVG podrán reemplazar la interfaz nativa de notificaciones.
- Adaptar los SVG a la tecnología que ya usa el proyecto (Canvas, Compose, vectores, etc.). No confiar en que Android reproduzca SMIL directamente. Usar las variantes Motion como referencia de keyframes: entrada suave de 550 ms, desplazamiento breve de reflejo o pulso de fluido de 2,4 s como máximo; cancelar cuando la pantalla no esté visible y respetar preferencias de movimiento reducido. AOD no necesita animación de alertas.
- Ajustar los recursos al comportamiento de carga real, sin ciclos permanentes en la pantalla de notificación. El render de producto incluye detalles visuales que los SVG de producción simplifican.

## Validación

SVG analizados como XML y versiones estáticas renderizadas a PNG. Conjunto revisado visualmente. No se ha probado en hardware, ni en el proyecto Android/Wear OS; validar las animaciones y la integración nativa en el entorno de desarrollo.
