# TENSIO — Premium Sound Design Kit

**EMJ Apps · Energy under control.**

14 efectos sintetizados desde cero (sin muestras externas), en 4 variantes: 56 sonidos.

## Variantes
- **Classic**: claro y preciso. Es la variante por defecto.
- **Soft**: ataques lentos, menos agudos y 2 dB más bajo.
- **Futuristic**: modulación FM, ligero desafinado y eco corto.
- **Alert** (`alert/`, `wav/alert/`): timbres distintos (pitidos, barridos, golpes metálicos y sonar). En `res/raw` lleva el sufijo `_alerta`.

## Carpetas
- `classic/`, `soft/`, `futuristic/`: OGG Vorbis.
- `wav/<variante>/`: WAV PCM 16 bits.
- `android/res/raw/`: OGG listos para copiar. Classic usa el nombre base; las otras, sufijo `_soft` o `_futuristic`.
- `preview/`: demostración de cada variante (WAV y MP3) con sus marcas de tiempo.

Todo es 48 kHz mono.

## Eventos
| Archivo | Evento | Prioridad | Uso |
|---|---|---|---|
| `power_connect` | Cargador conectado | media | SoundPool / canal |
| `power_disconnect` | Cargador desconectado | media | SoundPool / canal |
| `charge_threshold` | Porcentaje configurado alcanzado | alta | canal de notificación |
| `charge_complete` | Carga al 100% | alta | canal de notificación |
| `battery_low` | Batería baja | alta | canal de notificación |
| `battery_critical` | Batería crítica | critica | canal de notificación |
| `thermal_warning` | Temperatura elevada | critica | canal de notificación |
| `ui_confirm` | Acción confirmada | interfaz | SoundPool |
| `ui_toggle_on` | Opción activada | interfaz | SoundPool |
| `ui_toggle_off` | Opción desactivada | interfaz | SoundPool |
| `notification` | Notificación general | media | canal de notificación |
| `app_startup` | Inicio de la aplicación | marca | SoundPool |
| `night_alert` | Alerta nocturna | baja | canal de notificación |
| `error` | Error o acción inválida | media | SoundPool |

## Volumen
Niveles coherentes dentro de cada categoría y escalonados por importancia: crítico > carga > general > interfaz > nocturno.
Se miden como máximo en ventana de 200 ms con ponderación K (no es LUFS integrado). Pico máximo de los WAV: -3 dBFS.

## Integración en Android

Efectos de interfaz con SoundPool:

```kotlin
val attrs = AudioAttributes.Builder()
    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
    .build()
val pool = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attrs).build()
val confirmId = pool.load(context, R.raw.ui_confirm, 1)
// Reproducir cuando setOnLoadCompleteListener haya confirmado la carga
pool.play(confirmId, 1f, 1f, 1, 0, 1f)
```

Alertas (Android 8+), mediante un canal de notificación:

```kotlin
val uri = Uri.parse("android.resource://${context.packageName}/raw/battery_critical")
val channel = NotificationChannel("battery_critical_classic_v1", "Batería crítica",
    NotificationManager.IMPORTANCE_HIGH).apply {
    setSound(uri, AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build())
}
context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
```

- El sonido de un canal no se puede cambiar después de crearlo: para ofrecer variantes, usa un ID de canal distinto por variante.
- Si activas la reducción de recursos y cargas sonidos por nombre, decláralos en `res/raw/keep.xml`.
- El volumen final depende de los ajustes del usuario y del modo No molestar.

Prueba los sonidos en varios teléfonos reales antes de publicar.

**Designed by EMJ Apps.**
