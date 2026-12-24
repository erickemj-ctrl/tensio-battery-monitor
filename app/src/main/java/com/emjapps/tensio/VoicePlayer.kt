// TENSIO Battery Monitor — VoicePlayer (Configuración: aviso por voz)
//
// Reproduce el MP3 de voz correspondiente a cada alerta (kit
// TENSIO_VOICE_KIT copiado a assets/voices/{ES,EN}). La voz activa es
// la femenina; el idioma sigue la elección de idioma de la app. Solo
// se reproduce si el usuario activó «Aviso por voz»; no requiere red ni
// permisos adicionales (archivos incluidos en la APK).
package com.emjapps.tensio

import android.content.Context
import android.media.MediaPlayer

object VoicePlayer {

    private var player: MediaPlayer? = null

    /** key: level_10..level_100, full, plug, unplug, temp. */
    fun play(context: Context, key: String) {
        runCatching {
            stop()
            val lang = if (LocaleHelper.code(context) == "en") "EN" else "ES"
            val gender = if (Prefs.get(context).getString(Prefs.VOICE_GENDER, "female") == "male") "Male" else "Female"
            val afd = context.assets.openFd("voices/$lang/$gender/$key.mp3") ?: return
            player = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener {
                    it.release()
                    player = null
                }
                setOnErrorListener { _, _, _ ->
                    player?.release()
                    player = null
                    true
                }
                prepare()
                start()
            }
        }
    }

    fun stop() {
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
}
