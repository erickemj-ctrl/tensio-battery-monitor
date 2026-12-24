# Informe TENSIO Battery Monitor — F4: Configuración, voz y sonido

**Fecha:** 2026-12-24 · **Fase:** F4 · **Estado:** ✅ completada
**Base:** mockup premium «Configuración» + encargos del usuario
(separadores en Alertas, selector de voz male/female).

## Objetivos cumplidos

1. **Separadores bajo cada porcentaje** en la lista de alertas (10
   filas, línea divisoria bajo cada una, estética del mockup).
2. **Pantalla Configuración** completa según el mockup.
3. **Selector de voz Femenina/Masculina** en Configuración.

## Cambios

### Configuración (mockup «Configuración»)

- Cabecera «Configuración / Personaliza TENSIO», navegación por
  pestañas (sin botón atrás; Ajustes activa en la barra inferior).
- **PREFERENCIAS** (tarjeta con filas de icono ámbar + título +
  subtítulo, divisores):
  - **Idioma** (globe): diálogo ES/EN, subtítulo con el idioma actual.
  - **Modo nocturno** (moon, ON por defecto como el mockup):
    **alertas silenciosas reales** — silencia sonido y vibración de
    todos los canales (se aplica al instante).
  - **Aviso por voz** (mic): reproduce el MP3 del aviso; al activarlo
    suena una demo («¡Carga completa!…»).
  - **Tipo de voz** (mic, nuevo): selector **Femenina/Masculina** —
    voz activa por preferencia; la demo usa la voz elegida.
  - **Widgets / Estilos de batería** (widget): diálogo Anillo/Batería.
- **DATOS Y PRIVACIDAD**:
  - **Exportar historial / Archivo CSV**: genera
    `tensio_history.csv` (fecha, duración, % inicio/fin, temperatura)
    y ofrece **Compartir** vía `FileProvider` (todo local).
  - **Borrar historial / Datos locales**: confirmación y borrado real.
  - **Privacidad**: diálogo con el texto de privacidad.
- **Acerca de TENSIO / Versión conceptual 1.0**: versión, crédito
  `Designed by EMJ Apps`, política local y licencia.

### Voces y sonidos (kits del usuario)

- **TENSIO_VOICE_KIT** → `assets/voices/{ES,EN}/{Female,Male}/` con
  14 claves por combinación (`level_10`…`level_100`, `full`, `plug`,
  `unplug`, `temp`) — 56 MP3 integrados y reproducidos por
  `VoicePlayer` según idioma y voz elegidos (solo si «Aviso por voz»
  está activo).
- **TENSIO_SOUND_KIT** → `res/raw/` con los 56 OGG del kit. Cada canal
  de aviso usa su sonido por evento: niveles→`charge_threshold`,
  completa→`charge_complete`, conexión→`power_connect`,
  temperatura→`thermal_warning`. El **modo nocturno** los silencia.
- En Alertas se añadió **«Otros avisos»**: umbral de temperatura
  (35–50 °C) y toggles de temperatura/conexión/desconexión (que antes
  vivían en Ajustes).

## Correcciones

- **Crash al abrir Configuración**: las filas (LinearLayout) se
  buscaban como `TextView` → `ClassCastException` y vuelta al launcher.
  Corregido a `View`; verificado sin crashes.
- Se eliminó un atributo `android:background` duplicado del layout.
- **Separadores invisibles en Alertas**: el color se pasaba sin canal
  alfa (`0x282D30` → alfa 0). Corregido a `#FF282D30` y limitado a los
  intervalos **10 %–90 %** (el100 % cierra la tarjeta), según encargo.
  Verificado en dispositivo con captura limpia.

## Pruebas en dispositivo (Redmi Note9 Pro)

| Prueba | Resultado |
|---|---|
| Abrir Configuración | ✅ `SettingsActivity` en foco, sin crashes |
| Fidelidad al mockup | ✅ captura `F4_settings_voice_EN`: PREFERENCES/DATA & PRIVACY, iconos, divisores, switches champagne |
| **Tipo de voz → Male** | ✅ diálogo → `voice_gender=male`; subtítulo «Male» |
| Aviso por voz ON | ✅ `voice_enabled=true`; **demo reproducida con la voz elegida** |
| Separadores en Alertas | ✅ visibles bajo cada % (`F4_alertas_otros_EN`) |
| Otros avisos | ✅ umbral40 °C + toggles de temperatura/conexión |
| Modo nocturno | ✅ por defecto ON (alertas silenciosas); aplicado a canales |
| Build/tests | ✅ BUILD SUCCESSFUL,30 tests en verde |

## Evidencias

- `F4_settings_voice_EN_2026-12-24.png` — Configuración completa con
  «Voice type: Male» y switches activos.
- `F4_alertas_otros_EN_2026-12-24.png` — Alertas: separadores por
  nivel + «More alerts» (temperatura/conexión).
- `F4_settings_ES_2026-12-24.png` — Configuración (captura inicial).

## Observaciones

1. **Modo nocturno ON por defecto** (según mockup): los avisos
   llegan sin sonido hasta que el usuario lo desactive. Documentado.
2. La demo de voz se reproduce al activar «Aviso por voz» o cambiar
   el tipo de voz (si la voz está activada).
3. `System.err: JSONException: No value for joyeuse` en logcat es
   ruido de una librería del sistema (lee el codename del dispositivo);
   no es de la app.
4. Voces: se integró el set **Female + Male**; si quieres una
   preferencia de voz inicial distinta, se ajusta en un momento.

## Siguiente paso

**F5 — QA y release:** pruebas amplias (reinicio, batería baja/100 %,
consumo, accesibilidad, traducciones), pulido y candidata a release.

## Autorizaciones

- ✅ Separadores, Configuración y selector de voz: encargos del usuario.
- ❌ Commit del lote (Datos + Gantt + Configuración + voz/sonido):
  pendiente.
- ❌ Push, releases, web, publicación: **no** autorizados (prohibidos).
