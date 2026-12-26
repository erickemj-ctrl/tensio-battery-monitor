# TENSIO KINETIC SIGNATURE · Watch Collection
Designed by EMJ Apps · Conceptos para pantallas circulares de 450 × 450 px.

Seis nuevos biseles animados. Se mantienen el negro AMOLED, los acentos champagne y cian de la marca, y la prioridad de lectura de la batería y la hora. A diferencia de Fluid Watch II, la cinética se inspira en óptica, magnetismo, ondas y órbitas, no en engranajes o pistones.

| Bisel | Animación activa (cargando) | Reposo |
|---|---|---|
| Eclipse | Corona giratoria 17 s/vuelta, esfera champagne 12 s/vuelta, satélite cian 9 s/vuelta; sentidos opuestos | 2.4× más lento |
| Ferro | Menisco de picos magnéticos, deformación cíclica 8.2 s, reflejos ondulantes en el fluido | 1.8× más lento |
| Ripple | Siete frentes de onda, expansión radial y desaparición escalonada en 7.4 s; superficie ondulante | 1.8× más lento |
| Iris | Nueve hojas de diafragma superpuestas; apertura de radio 114–138 px, ciclos 7.6 s | 1.8× más lento |
| Flux | Nueve cintas ópticas cerradas, deformación de contorno 8.4 s; dos trazas orbitales 9.2 s/vuelta | Contorno 1.8× y órbita 2.4× más lentos |
| Gravity | Gotas de vidrio suspendidas, órbitas 16–26 s, microgotas ascendentes dentro del fluido | órbitas 2.4× y microgotas 1.8× más lentas |

## Contenido
- SVG/: seis composiciones completas estáticas.
- Motion/: seis composiciones completas animadas durante carga.
- Idle/: seis composiciones completas de bajo movimiento.
- AOD/: seis pantallas minimalistas estáticas.
- Layers/: dieciocho biseles (estático, carga, reposo), sin texto y con exterior transparente; pueden ir detrás de los datos actuales de TENSIO.
- Preview/: PNG individuales, lámina de los SVG y video de referencia generado a partir de sus animaciones.
- Preview.html: galería offline autocontenida, con deslizador de batería y cuatro modos. Abrir en navegador compatible con SVG SMIL.
- Mockups/: lámina conceptual fotorrealista. La imagen sirve de referencia de materiales; los SVG son interpretaciones vectoriales más sencillas.
- motion_spec.json: datos técnicos de la colección.

## Geometría y estados
Centro (225,225); disco de radio 200; bisel exterior radio 224; arco cuantitativo radio 206. La composición de ejemplo representa móvil 75%, reloj 68% y hora 10:08. El arco siempre mide el porcentaje del móvil. La decoración orbital no indica el nivel. En Ferro, Ripple y Gravity, además, la altura del líquido representa el porcentaje del móvil: base y=425−4×porcentaje; no es área proporcional del círculo. A 0% ocultar fluido; a 100% llenar el círculo; mantener las ondas dentro del clip.

Color del arco por nivel: 0–10% coral #FF5C68; 11–20% ámbar #FFB547; 21–60% naranja #FF6B00; 61–80% cian #29B6D8; 81–100% verde #42D66B. Borde y reflejos decorativos: champagne #F2CA81 y cobre #E79B77. Texto blanco y secundario #9AA3AA. Estado de carga: relámpago verde y barrido de acento de 7 s.

## Integración
- Actualizar el porcentaje exclusivamente con datos reales. Interpolar un cambio de nivel de 450–750 ms; movimiento y nivel son independientes.
- Carga: animación principal; reposo: velocidad moderada; AOD y pantalla apagada: detener las animaciones.
- Opción de movimiento reducido: seleccionar los recursos estáticos.
- Si se desea sensor de muñeca, aplicar inclinación amortiguada ±10° únicamente en las capas de líquido; no fue implementado en esta entrega.
- Los SVG de demostración emplean SMIL y se han validado como XML y renderizado por fotogramas. La galería permite ensayar el porcentaje; no recibe datos del teléfono. No son recursos XML de Watch Face Format ni un APK. Es necesario adaptar la animación al sistema nativo y verificar rendimiento, consumo y legibilidad en el reloj físico. No se ha comprobado la reproducción de SMIL en el dispositivo.

Recomendación: Eclipse para una apariencia elegante y discreta; Ferro como firma visual distintiva; Iris para una línea de lujo industrial.
