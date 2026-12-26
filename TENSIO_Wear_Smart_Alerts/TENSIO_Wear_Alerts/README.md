# TENSIO — Wear OS Smart Alerts
Designed by EMJ Apps

Diseño de avisos para el reloj, continuidad estética TENSIO Real Dark. Seis eventos del móvil, con ejemplos de datos ilustrativos:
1. Umbral alcanzado: 85 %, verde y champagne.
2. Batería crítica: 10 %, coral.
3. Temperatura alta: 42.0° (ejemplo, no valor de seguridad ni umbral universal), ámbar.
4. Carga completa: 100 %, verde.
5. Cargador conectado: 75 %, cian, ETA si disponible.
6. Cargador desconectado: 85 %, champagne.

## Archivos
- SVG/: seis diseños SVG editables, nativos y sin imágenes incrustadas. Vista 450 × 450, pantalla redonda AMOLED.
- Screen_PNG/: cada SVG renderizado a 450 × 450 para inspección o referencia de UI.
- Mockups/: seis imágenes de presentación independientes en una representación fotográfica del Galaxy Watch 4. Son renders conceptuales generados a partir de los diseños; pueden tener pequeñas variaciones de brillo, material, proporción o tipografía. Los SVG son la fuente de diseño.
- Reference/: lámina conceptual original y vista conjunta de las pantallas SVG renderizadas.
- notification_specs.json: valores ejemplares, eventos, colores y patrones hápticos propuestos.

## Implementación
- Datos: reemplazar ejemplos por valores reales del móvil. Si la conexión está obsoleta, no mostrar el dato como actual. La ETA se omite si no existe.
- Bisel cuantitativo: progreso de batería 0–100 % desde las 12 en sentido horario. Temperatura: borde de estado no cuantitativo.
- Jerarquía: dispositivo (MÓVIL o RELOJ según el dato), valor, título del evento, texto breve, icono. IDs: device_label, primary_value, event_title, event_detail, status_icon, battery_progress, temperature_status_border y decorative_fluid.
- Paleta exacta en SVG y JSON. Usar Sora o alternativa geométrica equivalente. Cambiar el significado con texto e iconos además del color.
- El fluido inferior es decorativo, no un segundo medidor.
- Diseño estático, no software ni animación implementada. Se debe validar la viabilidad de la experiencia con las APIs, permisos y restricciones de notificación de Wear OS; no se garantiza que el sistema permita sustituir una notificación estándar por esta composición a pantalla completa.
- La vibración propuesta debe respetar preferencias del usuario y evitar repetición excesiva. Los umbrales son configurables; no usar un valor ilustrativo como norma de seguridad.
