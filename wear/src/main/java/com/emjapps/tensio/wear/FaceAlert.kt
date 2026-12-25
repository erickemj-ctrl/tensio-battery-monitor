// TENSIO Wear — alerta nativa en el reloj
// El móvil avisa por el Data Layer y la esfera dibuja el popup sobre sí
// misma con vibración. No depende del espejado de notificaciones.
package com.emjapps.tensio.wear

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator

object FaceAlert {

    data class Alert(val type: String, val value: Int, val percent: Int)

    @Volatile
    var active: Alert? = null
        private set

    private val handler = Handler(Looper.getMainLooper())
    private var onCleared: (() -> Unit)? = null
    private val clear = Runnable {
        active = null
        onCleared?.invoke()
    }

    /** Duración del popup sobre la esfera. */
    private const val VISIBLE_MS = 9000L

    fun setOnClearedListener(l: (() -> Unit)?) {
        onCleared = l
    }

    fun trigger(context: Context, type: String, value: Int, percent: Int) {
        android.util.Log.d("TensioWear", "ALERTA popup: type=$type value=$value percent=$percent")
        active = Alert(type, value, percent)
        handler.removeCallbacks(clear)
        handler.postDelayed(clear, VISIBLE_MS)
        vibrate(context)
    }

    private fun vibrate(context: Context) {
        try {
            val vibrator = context.getSystemService(Vibrator::class.java) ?: return
            vibrator.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 320, 160, 320), -1)
            )
        } catch (e: Exception) {
            // silencio: la alerta visual es el canal principal
        }
    }
}
