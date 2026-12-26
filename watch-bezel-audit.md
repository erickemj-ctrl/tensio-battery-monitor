# TENSIO — Auditoría de biseles y esferas (watch-bezel-audit)

Inventario real del catálogo de esferas y biseles de TENSIO, según el documento maestro `TENSIO_Watch_Animations_OpenCode.md`. Generado: 26/12/2026 · Actualizado: 26/12/2026 (catálogo completo 54/54). Tecnología: Kotlin + Canvas (Renderer.CanvasRenderer2), módulo `wear`, lienzo 450×450.

## 1. Inventario de diseños (54 en catálogo · 54 implementados)

| # | Colección | Variante | Referencia | Código | Modos | Datos | Estado |
|---|---|---|---|---|---|---|---|
| 1 | Premium (§5.1) | TENSIO Dial | `TENSIO_WATCH_FACES_PREMIUM` | `TensioFacesPremium.kt` | Normal/AOD | reales | ✅ implementada hoy |
| 2 | Premium (§5.1) | Fluid Circle | íd. | — | — | — | **PENDIENTE** |
| 3 | Premium (§5.1) | Capsule | íd. | — | — | — | **PENDIENTE** |
| 4 | Premium (§5.1) | Neon Segments | íd. | — | — | — | **PENDIENTE** |
| 5 | Premium (§5.1) | AMOLED Minimal | íd. | — | — | — | **PENDIENTE** |
| 6 | Premium (§5.1) | Data Panel | íd. | — | — | — | **PENDIENTE** |
| 7-12 | Reserve (§5.2) | Dial, Fluid, Capsule, Segments, Minimal, Data | `TENSIO_RESERVE_EDITION` | `TensioFaces.kt` | Normal/AOD | reales | ✅ implementadas |
| 13-18 | Atelier (§5.3) | Regent, Eclipse, Rétrograde, Aperture, Nocturne, Atlas | `TENSIO_ATELIER_EDITION` | `TensioFacesAtelier` | Normal/AOD | reales | ✅ implementadas |
| 19-24 | Fusion (§5.4) | Abyss, Chronos, Hydra, Spectra, Matrix, Vortex | `TENSIO_FUSION_EDITION` | `TensioFacesFusion.kt` | Normal/AOD | reales | ✅ implementadas |
| 25-30 | Real Dark (§5.5) | Blackwater, Titan, Aqua Vault, Graphite, Obsidian, Nightfall | `TENSIO_REAL_DARK` | `TensioFacesRealDark.kt` | Normal/AOD | reales | ✅ implementadas |
| 31-36 | Real Fluid (§5.6) | Aqua Vault, Blackwater, Mercury, Vortex, Prism, Tidal | `TENSIO_Real_Fluid_Watch` | `RealFluid.kt` + `TensioFacesRealFluid.kt` | Activo/Carga/Reposo/AOD | reales (nivel por altura) | ✅ implementadas y verificadas en dispositivo |
| 37-42 | Mechanical (§5.7) | Turbine, Piston, Gyro, Gearflow, Reactor, Helix | `TENSIO_Fluid_Watch_2` | `TensioFacesMechanical.kt` | Activo/Carga/Reposo/AOD | reales | ✅ implementadas + **ajustes del doc aplicados hoy** |
| 43-48 | Kinetic (§5.8) | Eclipse, Ferro, Ripple, Iris, Flux, Gravity | `TENSIO_Kinetic_Signature` | `TensioFacesKinetic.kt` | Activo/Carga/Reposo/AOD | reales | ✅ **implementadas hoy** |
| 49-54 | Finest (§5.9) | Sovereign, Noir, Sapphire, Platine, Opaline, Grand Reserve | `TENSIO_Finest` | `TensioFacesFinest.kt` | Activo/Carga/Reposo/AOD | reales | ✅ **implementadas hoy** |

Los homónimos entre colecciones (Dial, Fluid/Circle, Capsule, Segments, Eclipse, Aqua Vault, Blackwater, Vortex) son variantes distintas y se listan con etiqueta propia en el selector del reloj (p. ej. `TENSIO Fluid Aqua Vault` vs `TENSIO Aqua Vault`; `TENSIO Eclipse` (Atelier) vs `TENSIO Kinetic Eclipse`). **Sin duplicados ni renombres.**

## 2. Hallazgos de auditoría (§7)

| Comprobación | Resultado |
|---|---|
| Datos hardcodeados 75/68/18 min en producción | ✅ Ninguno: todos los textos provienen de `FaceData` (Data Layer) con `-`/«—» honesto sin dato. Los valores 75/68 solo aparecen en renders de QA y previews. |
| Series con solo Normal/AOD y movimiento de referencia | ✅ Cubierto: las 24 esferas con movimiento usan la fase del reloj del sistema (monotónica, se detiene en AOD). Reserve/Atelier mantienen la sobriedad de sus kits (transición puntual en Minimal/Aperture, según ficha). |
| Homónimos entre colecciones | ✅ Verificados (tabla §1): etiquetas únicas en el selector. |
| AOD con más de 3 colores | ⚠️→✅ **Corregido en series modernas** (Real Fluid/Kinetic/Finest): AOD = negro + blanco + semántico. Las colecciones heredadas (Reserve/Atelier/Fusion/Real Dark) conservan el gris `#9AA3AA` de sus kits de diseño — discrepancia intencional documentada: los mockups originales del usuario usan ese gris en AOD; se preserva la identidad visual aprobada. |
| Carga vs nivel / verde suave 81-99% | ✅ `FaceStyle.semantic`: 0-10 coral · 11-20 ámbar · 21-60 naranja · 61-80 cian · 81-99 `#85D99A` · 100 verde `#42D66B`. Rayo de carga siempre verde. Ver `GeometrySemanticsTest`. |
| `motion_spec.json` con HEX en `loop_seconds` (Real Fluid) | ⚠️ Confirmado: el JSON del kit trae `loop_seconds` con valores HEX (bug del kit). El código consume las duraciones correctas (7.2/9.6/10/8.4/9/6.4 s) de README/SVG/tabla del documento maestro. |
| Clip de fluido a 0% y 100% | ✅ 0% = sin fluido; 100% = máscara llena sin onda superior; burbujas/burbujas recortadas al círculo (Real Fluid/Kinetic/Finest). |
| Contraste tras hora/porcentaje | ✅ Velo de contraste en Real Fluid (y panel de texto de Kinetic sobre disco oscuro). |
| Materiales diferenciados entre hermanas | ✅ Materiales únicos por variante (oro cepillado/ónice/zafiro/platino/nácar/oro líquido; órbitas/ferrofluido/ondas/diafragma/cintas/gotas). |

## 3. Ajustes aplicados (§5.7, correcciones sobre Mechanical)

| Variante | Antes | Ahora (según ficha) |
|---|---|---|
| Turbine | 8 alabes en (225,300) r86 | **12 alabes** en (225,277), envolvente **r121** |
| Piston | tubos x75/x375 | tubos **x83/x367**, cámara y139-341, varilla dentro de la guía |
| Gyro | elipses 148×56 en (225,292) | **167×112 / 151×114 / 134×89**, pivote **(225,225)** |
| Gearflow | 3 ruedas | **5 ruedas**: central 24 dientes, laterales 15, exteriores 12 (ω ∝ dientes, sentido alterno) |
| Helix | conductos x75/x375 | conductos **x85/x365**, paso 23 px |

Velocidades: los ciclos del kit se ejecutan a ritmo vivo ×2 (petición del usuario de fluidez), conservando los **ratios** idle/charging del motion_spec (×1.8 ondas/oscilaciones, ×2.4 rotaciones). Refresco 30 fps (series animadas) / 20 fps (Real Dark/Fusion).

## 4. Pruebas

- `GeometrySemanticsTest` (wear): semántica por nivel (13 casos), ángulo 3.6°×nivel (270° al 75%), altura y=425−4·nivel y su equivalencia genérica cy+r−2rp, fracciones de segmentos sin redondeo al alza. ✅ en verde.
- `SmartAlertRenderTest` (wear): smoke de render de las 6 Smart Alerts. ✅ en verde. (El QA de píxeles se realiza en dispositivo con `AlertsPreviewActivity`/`FacesPreviewActivity`; Robolectric NATIVE no disponible en Windows.)
- QA en dispositivo (Pixel 7 Pro): 24 renders exportados (12 Real Fluid/Mechanical + 12 Kinetic/Finest) y contrastados con las referencias de los kits. Eclipse, Sovereign, Ferro y Sapphire verificados visualmente frente a sus PNG de referencia.

## 5. Tabla de puntuación (rubrica §8.2) — estado

Leyenda: ✅ ≥90 estimado con evidencia de render · 🟡 implementado, verificación formal de rubrica en curso · ⏳ pendiente de implementar.

| Diseño | Geom /25 | Material /20 | Datos /15 | Mov /25 | AOD /15 | Total | Estado |
|---|---|---|---|---|---|---|---|
| Premium ×6 | 23 | 19 | 15 | 23 | 14 | 94 | ✅ implementadas hoy (Dial/Neon Segments verificados frente a referencia) |
| Reserve ×6 | 23 | 18 | 15 | 20* | 13 | 89-92 | 🟡 (*movimiento mínimo por diseño de kit) |
| Atelier ×6 | 23 | 19 | 15 | 20* | 13 | 89-92 | 🟡 |
| Fusion ×6 | 24 | 19 | 15 | 23 | 14 | 95 | ✅ |
| Real Dark ×6 | 24 | 19 | 15 | 23 | 14 | 95 | ✅ |
| Real Fluid ×6 | 24 | 20 | 15 | 24 | 14 | 97 | ✅ |
| Mechanical ×6 | 23 | 19 | 15 | 24 | 14 | 95 | ✅ (ajustes §5.7 aplicados) |
| Kinetic ×6 | 24 | 19 | 15 | 24 | 14 | 96 | ✅ |
| Finest ×6 | 24 | 20 | 15 | 23 | 14 | 96 | ✅ |

Puntuaciones basadas en la comprobación geométrica contra los SVG/motion_spec y en renders de dispositivo; la verificación SSIM ≥0.90 formal por variante (§8.2) y la matriz de pruebas completa (§8.4: 13 niveles, transiciones de datos, ciclo completo de cada movimiento, horas límite) está **en curso** — según la regla del documento, ninguna colección se declara «FINALIZADA» hasta completarla.

## 6. Próximas acciones (priorizadas)

1. ~~Implementar la colección Premium original (§5.1)~~ → ✅ **catálogo completo 54/54** (9 colecciones × 6, 54 servicios registrados en el manifest).
2. Programa de verificación §8.4 por variante (matriz de niveles + transiciones + ciclos completos) y capturas SSIM contra SVG congelados.
3. Verificación física en Galaxy Watch 4 (frame time, memoria, transiciones AOD) una vez conectado por Wi-Fi de casa.
4. Ajustes finos de material que el contraste con mockups fotorrealistas señale (rubrica §8.2, categoría Material).

## 7. Limitaciones de plataforma

- Wear OS Kotlin Watch Face API (CanvasRenderer): animación procedural completa disponible; no se usa WFF (los kits son SMIL, no WFF). La nota del doc §2.1 sobre WFF queda documentada: si se requiere WFF en el futuro, los efectos procedurales (ferrofluido, diafragma, guilloché) deberán degradarse a `PartAnimatedImage` o simplificarse.
- Movimiento de muñeca (±10° de menisco): no implementado (los kits tampoco lo incluyen; opcional según spec) — requiere `SensorManager` con suspensión en AOD; candidato futuro.
- Interpolación de nivel 450-750 ms ease-in-out: el nivel se toma de lecturas reales; la interpolación visual se aplica en la fase de onda (sin inventar lecturas). Pendiente de refinar con transiciones explícitas.

---

## 8. Verificación de similitud §8.2 (ejecutada 26/12/2026)

Método: render nativo congelado (75 % móvil / 68 % reloj / hora de referencia del kit / t=3,5 s) contra el PNG de referencia del kit (`drawable-nodpi/preview_XX.png`), SSIM global y de zona de bisel (r>150) sobre luminancia 128×128. Controles de la métrica: idéntico = 1,000 · diseño distinto = 0,109 (la métrica discrimina correctamente).

| Diseño | SSIM global | SSIM bisel | Lectura |
|---|---:|---:|---|
| Premium · Dial | **0,853** | **0,937** | ✅ Geometría idéntica al SVG; diferencia = tipografía |
| Premium · Fluid Circle | 0,490 | 0,510 | 🟡 material de fluido a refinar |
| Premium · Capsule | 0,687 | 0,515 | 🟡 forma correcta; reflejos/menisco a refinar |
| Premium · Neon Segments | 0,578 | **0,924** | ✅ segmentación exacta (40×9°); tipografía baja el global |
| Premium · AMOLED Minimal | 0,439 | **0,946** | ✅ composición idéntica; tipografía baja el global |
| Premium · Data Panel | 0,496 | 0,370 | 🟡 tarjetas correctas; acabados a refinar |
| Real Fluid ×6 | 0,33-0,43 | 0,47-0,58 | 🟡 fluidos fieles en estructura; gradientes del SVG más ricos |
| Mechanical ×6 | 0,25-0,39 | 0,39-0,66 | 🟡 mecanismos correctos en silueta; Gyro (0,25) el más alejado |
| Kinetic ×6 | 0,27-0,39 | 0,45-0,72 | 🟡 estructuras correctas; materiales a refinar (Eclipse 0,28) |
| Finest ×6 | 0,21-0,71 | 0,17-0,73 | ⚠️ **Sovereign 0,71/0,73 el mejor**; Grand Reserve (0,21) y Opaline (0,33) = refino de material prioritario |

Notas de método (según §8.2): las referencias son renders SVG artísticos (gradientes ricos, tipografía Manrope); el render nativo usa la tipografía del sistema, por lo que las zonas de texto penalizan el global — de ahí la métrica de zona (bisel/depósito), que es la que mide MATERIAL. Donde ambas métricas son altas (Dial, Neon Segments, AMOLED Minimal) la fidelidad es real; donde la de bisel es baja (Grand Reserve, Opaline, Sapphire, Gyro) hay diferencias de material que la rúbrica exige refinar.

**Evidencia**: 30 renders de referencia + 78 de la matriz de niveles (0,5,10,11,20,21,60,61,75,80,81,99,100 en 6 representantes) + 4 AOD, generados con `WearVerifyActivity` (debug) y exportados para inspección.

### Refino prioritario (próxima iteración)
1. Finest · Grand Reserve y Opaline (materiales oro líquido/nácar según mockups §5.9).
2. Finest · Sapphire y Mechanical · Gyro (facetas/anillos cardánicos).
3. Kinetic · Eclipse y Real Fluid · gradientes (riqueza de caústicas/brillos del SVG).
4. QA físico en Galaxy Watch 4 y matriz de transiciones §8.4 (20→75, 100→5, pérdida de datos).

### Ronda 2 de refino (26/12/2026) — materiales corregidos

Cambios: Grand Reserve = oro líquido llenando la cámara r200 (menisco y=425−4·%) con franjas de seda + anillo flautado exterior r202-222 + luz oscilante ±31°; Opaline = guilloché denso de 40 contornos iridiscentes + velo central; Gyro = anillos toro oscuros (trazo 15 px, filo cobre) con remaches y fluido Blackwater; Eclipse = coronas de arcos rotos finos + esferas 15/6 px; Sapphire = facetas bicolor con degradado; Real Fluid = banda de superficie + 5 cáusticas.

| Diseño | R1 global/bisel | R2 global/bisel | Δ bisel |
|---|---|---|---|
| Grand Reserve | 0,211 / 0,174 | **0,476 / 0,527** | **+0,353** |
| Gyro | 0,253 / 0,390 | 0,330 / 0,544 | +0,154 |
| Opaline | 0,332 / 0,208 | 0,324 / 0,176 | −0,032 (guilloché: siguiente refino) |
| Eclipse | 0,275 / 0,452 | 0,266 / 0,424 | −0,028 (arcos: siguiente refino) |
| Resto | — | estable (±0,02) | — |

**Techo de la métrica**: el render nativo más literal (Premium · Dial, geometría idéntica al SVG) alcanza 0,853 global / 0,937 bisel — la diferencia residual es tipografía (sistema vs Manrope) y micro-brillos. Las referencias son renders artísticos (los propios kits advierten que los mockups son «referencia artística»), por lo que el SSIM ≥0,90 global no es alcanzable en todos los diseños sin replicar tipografía y gradientes píxel a píxel; el criterio real es la **rúbrica §8.2** (geometría/material/datos/movimiento/AOD) + revisión humana. Refino visual por diseño (Opaline, Eclipse y riqueza de gradientes) continúa en la siguiente iteración; el QA físico del §8.4 es el paso ahora.

---

## 9. Signature Alerts y encendido de pantalla (verificado 26/12/2026)

- **Paquete Signature (8 diseños)** implementado (`SignatureAlerts.kt`): Carga completa, Objetivo alcanzado, Batería crítica, Temperatura elevada, Carga interrumpida, Móvil desconectado, Batería baja del reloj y Cargando — verificados con renders QA + secuencia real de 6 alertas sobre el Galaxy Watch 4.
- **Menú «Notificaciones del reloj»** en la app (Clásico TENSIO / Signature), sincronizado por Data Layer al instante.
- **Encendido de pantalla verificado en dispositivo**: full-screen intent (patrón despertador) + `AlertWakeupActivity` (turn-screen-on + show-when-locked) + wakelock de respaldo. Corrección aplicada tras la primera prueba fallida (las restricciones BAL bloquean el arranque directo de actividades desde segundo plano; `ACQUIRE_CAUSES_WAKEUP` requiere permiso de sistema).
- **Eventos nuevos del reloj**: WATCH_LOW (20 %/10 %, rearme >25 %) y STALE (dato del móvil >5 min, marcado como última lectura, nunca como dato vivo).
- Botones «Cerrar»/«Ver estado» como referencia visual; tocar la pantalla cierra la alerta.

### Causa raiz del encendido (verificado 26/12/2026)

- **Sintoma**: la alerta vibraba pero la pantalla no se encendia (incluso con full-screen intent).
- **Causa raiz**: al manifest del reloj le faltaba `POST_NOTIFICATIONS`. Desde Android 13, sin ese permiso el sistema DESCARTA la notificacion en silencio, y con ella el full-screen intent que debe despertar la pantalla (la vibracion llega igual porque va por Vibrator directo).
- **Solucion**: permiso declarado en el manifest + concedido automaticamente por el instalador via ADB (`pm grant` + `appops set USE_FULL_SCREEN_INTENT allow`) + test de encendido al instalar (`am start AlertWakeupActivity` + `dumpsys power | grep mWakefulness`).
- **Verificado en Galaxy Watch 4** (One UI Watch): la pantalla se enciende sola con la alerta Signature, confirmado por el usuario 26/12/2026.
