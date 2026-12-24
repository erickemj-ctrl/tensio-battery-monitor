// TENSIO Battery Monitor — VoicePlayer (Configuración: aviso por voz)
//
// Reproduce los MP3 de voz del kit TENSIO_VOICE_KIT copiado a
// assets/voices/{ES,EN}/{Female,Male}. La voz activa es la elegida en
// Configuración (Sarah=Femenina, James=Masculina); el idioma sigue la
// elección de idioma de la app. Soporta secuencias (saludo de conexión:
// intro + bienvenida) y reproducción con voz concreta (muestras).
// Solo se reproduce si el usuario activó «Aviso por voz» (las muestras
// explícitas en Ajustes se permiten siempre); no requiere red.
package com.emjapps.tensio

import android.content.Context
import android.media.MediaPlayer

object VoicePlayer {

    private var player: MediaPlayer? = null
    private val queue = ArrayDeque<String>()

    /**
     * key: level_10..level_100, full, plug, unplug, temp, intro, welcome.
     * genderOverride: "female" | "male" (para muestras) o null (voz activa).
     */
    fun play(context: Context, key: String, genderOverride: String? = null) {
        queue.clear()
        queue.add(key)
        startNext(context.applicationContext, genderOverride)
    }

    /** Reproduce las claves en orden (p. ej. intro → welcome). */
    fun playSequence(context: Context, keys: List<String>, genderOverride: String? = null) {
        queue.clear()
        queue.addAll(keys)
        startNext(context.applicationContext, genderOverride)
    }

    private fun startNext(app: Context, genderOverride: String?) {
        val key = queue.removeFirstOrNull() ?: return
        runCatching {
            stopPlayer()
            val lang = if (LocaleHelper.code(app) == "en") "EN" else "ES"
            val gender = when (genderOverride) {
                "male" -> "Male"
                "female" -> "Female"
                else -> if (Prefs.get(app).getString(Prefs.VOICE_GENDER, "female") == "male")
                    "Male" else "Female"
            }
            val afd = app.assets.openFd("voices/$lang/$gender/$key.mp3") ?: return
            player = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener {
                    it.release()
                    player = null
                    startNext(app, genderOverride) // sigue la secuencia
                }
                setOnErrorListener { _, _, _ ->
                    player?.release()
                    player = null
                    startNext(app, genderOverride)
                    true
                }
                prepare()
                start()
            }
        }
    }

    fun stop() {
        queue.clear()
        stopPlayer()
    }

    private fun stopPlayer() {
        runCatching { player?.release() }
        player = null
    }

    /** Clave de voz para un aviso del motor. */
    fun keyFor(alert: Alert): String = when (alert.type) {
        AlertType.LEVEL -> "level_${alert.value}"
        AlertType.FULL -> "full"
        AlertType.PLUGGED -> "plug"
        AlertType.UNPLUGGED -> "unplug"
        AlertType.TEMP -> "temp"
    }

    /**
     * Aviso más relevante para la voz cuando hay varios a la vez
     * (p. ej. varios niveles cruzados): FULL > UNPLUGGED > TEMP y, si
     * solo hay niveles, el más cercano al % actual (el recién cruzado).
     */
    fun pickVoice(alerts: List<Alert>, percent: Int): Alert? =
        alerts.firstOrNull { it.type == AlertType.FULL }
            ?: alerts.firstOrNull { it.type == AlertType.UNPLUGGED }
            ?: alerts.firstOrNull { it.type == AlertType.TEMP }
            ?: alerts.filter { it.type == AlertType.LEVEL }
                .minByOrNull { kotlin.math.abs(it.value - percent) }
            ?: alerts.firstOrNull()
}
