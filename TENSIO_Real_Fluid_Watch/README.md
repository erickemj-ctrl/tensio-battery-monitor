# TENSIO REAL FLUID · WATCH COLLECTION
Designed by EMJ Apps · Propuesta visual para Galaxy Watch 4, pantalla circular de 450 × 450.

## Qué es
Un bisel de precisión con un depósito de líquido visual **dentro de la esfera completa**. El nivel del líquido representa el porcentaje de batería del móvil; la esfera conserva su propia hora y datos superpuestos. Los acabados no requieren una textura raster pesada: los SVG son vectores con formas, gradientes y transparencias.

## Seis acabados
| Concepto | Material y movimiento de referencia | Ciclo principal al cargar |
|---|---|---|
| Aqua Vault | Agua cian profunda, ondas y caústicas | 7.2 s |
| Blackwater | Obsidiana líquida, menisco de bajo contraste | 9.6 s |
| Mercury | Metal champagne, franjas especulares viscosas | 10 s |
| Vortex | Corrientes circulares bajo el agua | 8.4 s |
| Prism | Dos densidades (oro y cian) | 9 s |
| Tidal | Dos capas de oleaje desplazadas | 6.4 s |

## Archivos
- **SVG/**: seis esferas de muestra estáticas, con los datos de ejemplo.
- **Animated_SVG/**: seis esferas de muestra animadas mediante SMIL.
- **Fluid_Layers/**: seis fondos sin texto ni porcentajes, en tres estados (Static, Idle, Charging). Úsalos como referencia de la capa que irá detrás de los datos actuales de TENSIO.
- **AOD/**: variantes de pantalla ambiente minimalista coherentes entre sí.
- **Preview/**: previsualizaciones PNG de los vectores; **Preview.html**: galería offline con modo animación, vista estática y AOD. Descomprime todo antes de abrirla en un navegador.
- **Mockups/**: presentación visual del concepto. Los acabados realistas del mockup son una referencia artística, no capturas de los SVG.
- **motion_spec.json**: parámetros de diseño y animación.

## Especificación de capas, de atrás hacia delante
1. Fondo negro AMOLED #000000.
2. Bisel metálico: centro (225,225), radio exterior 224, marcas minuto a minuto. Radio del arco de progreso (batería móvil) 206.3. Acento champagne #F2CA81 y cobre #E79B77.
3. Depósito circular: clip de radio 200. La superficie libre del líquido se mantiene aproximadamente horizontal; sus ondas se desplazan dentro del círculo. El nivel base es y=425−4×porcentaje: 0% en y=425, 100% en y=25. Esta regla indica altura relativa, no área del círculo; en 0% ocultar todo el líquido, en 100% eliminar la onda arriba y llenar el clip completo.
4. Caústicas, vetas o corrientes recortadas por el volumen de líquido; burbujas ascendentes en carga; máximo 12 elementos visibles, sin chispas agresivas. Los SVG muestran un nivel fijo de 75%; recalcular las máscaras, zonas de burbujas y curvas con el nuevo nivel real en la app.
5. Velo oscuro para preservar contraste, especialmente tras la hora, porcentaje y ETA.
6. UI nativa de TENSIO: hora, batería móvil, carga y ETA, batería del reloj. En la muestra: 10:08, 75%, 68%, 18 min al 85% (solo datos ilustrativos). Si no hay Bluetooth/dato nuevo, mostrar el estado de conexión o último dato marcado como tal, nunca simular datos nuevos.

## Comportamiento recomendado
- **Sin cargador:** olas lentas; amplitud 4–13 unidades a escala 450px; sin barrido energético. Los ciclos duran 1.7 veces más que durante carga.
- **Cargando:** burbujas ascendentes, ondas algo más vivas, brillo champagne que recorre el borde cada 6 s. Rayo discreto verde #42D66B. No incrementar el porcentaje de forma artificial; el nivel solo cambia al llegar una lectura real.
- **Actualización de porcentaje:** interpolar desde el nivel anterior al nuevo con ease-in-out de 450–750 ms; arco = 3.6 × nivel (grados). El brillo de carga es decorativo e independiente del arco cuantitativo.
- **Movimiento por muñeca (opcional, no implementado en los SVG):** filtrar la gravedad/orientación y limitar inclinación del menisco a ±10° en pantalla activa; amortiguación suave. No mantener sensores ni animación en AOD o con pantalla apagada. El cambio de orientación no cambia el nivel de batería.
- **AOD / ahorro / movimiento reducido:** negro puro, hora, porcentaje móvil y dato del reloj; no animación, glows ni burbujas. Al 75%, cian semántico; adaptar el color a cada nivel.
- **Estados:** 5–10% coral #FF5C68, 11–20% ámbar #FFB547, 21–60% naranja #FF6B00, 61–80% cian #29B6D8, 81–99% verde suave, 100% verde #42D66B. El material puede conservar un realce de identidad oro/cian; el arco cuantitativo y el indicador de estado deben usar el color semántico que corresponda. En el extremo inferior 0–4% conservar coral.
- **Implementación nativa:** SMIL es una demostración compatible con navegadores modernos; estos archivos no son un paquete Watch Face Format ejecutable ni se deben importar como VectorDrawable animado sin adaptación. Reconstruir capas con recursos y reglas de animación compatibles con la versión de Wear OS / WFF elegida. Para experiencias que requieran físicas de líquido o sensores, evaluar la capacidad técnica y las restricciones del tipo de esfera antes de implementarlo.

Recomendación inicial: Aqua Vault para la identidad principal, Blackwater para el modo ultradiscreto y Mercury como acabado exclusivo.
