// TENSIO Battery Monitor — UiSounds (retroalimentación sutil)
//
// Sonidos UI del TENSIO_SOUND_KIT (ui_toggle_on/off, ui_confirm) al
// tocar chips y switches. Volumen bajo, respeta el modo nocturno
// (silencio total). SoundPool compartido, sin permisos ni red.
package com.emjapps.tensio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

object UiSounds {

    private var pool: SoundPool? = null
    private var loaded = false
    private val ids = HashMap<String, Int>()

    private fun ensure(context: Context) {
        if (pool != null) return
        pool = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
        val app = context.applicationContext
        ids["on"] = pool!!.load(app, R.raw.ui_toggle_on, 1)
        ids["off"] = pool!!.load(app, R.raw.ui_toggle_off, 1)
        ids["confirm"] = pool!!.load(app, R.raw.ui_confirm, 1)
        pool!!.setOnLoadCompleteListener { _, _, _ -> loaded = true }
    }

    /** key: "on" | "off" | "confirm". Silencio en modo nocturno. */
    fun play(context: Context, key: String) {
        if (Prefs.get(context).getBoolean(Prefs.NIGHT_MODE, true)) return
        runCatching {
            ensure(context)
            val id = ids[key] ?: return
            if (!loaded) return
            pool?.play(id, 0.25f, 0.25f, 1, 0, 1f)
        }
    }

    /** Para un Switch: sonido según el nuevo estado. */
    fun toggle(context: Context, checked: Boolean) =
        play(context, if (checked) "on" else "off")

    /**
     * Reproduce un raw concreto (probador de sonidos, splash). Explota
     * a propósito aunque haya modo nocturno: son pruebas/arranque
     * decididos por el usuario.
     */
    fun playRaw(context: Context, resId: Int, volume: Float = 0.35f, force: Boolean = false) {
        if (!force && Prefs.get(context).getBoolean(Prefs.NIGHT_MODE, true)) return
        runCatching {
            val mp = android.media.MediaPlayer.create(context.applicationContext, resId) ?: return
            mp.setVolume(volume, volume)
            mp.setOnCompletionListener { it.release() }
            mp.start()
        }
    }

    fun release() {
        runCatching { pool?.release() }
        pool = null
        loaded = false
        ids.clear()
    }
}
