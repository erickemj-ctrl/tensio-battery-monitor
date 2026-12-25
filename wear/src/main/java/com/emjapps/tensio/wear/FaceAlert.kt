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

    data class Alert(
        val type: String,
        val value: Int,
        val percent: Int,
        val createdAt: Long = android.os.SystemClock.uptimeMillis()
    )

    @Volatile
    var active: Alert? = null
        private set

    private val handler = Handler(Looper.getMainLooper())
    private var onCleared: (() -> Unit)? = null
    private val clear = Runnable {
        active = null
        onCleared?.invoke()
    }

    /** Duración del popup sobre la esfera (la barra de cuenta atrás la usa). */
    const val VISIBLE_MS = 9000L

    fun setOnClearedListener(l: (() -> Unit)?) {
        onCleared = l
    }

    fun trigger(context: Context, type: String, value: Int, percent: Int) {
        android.util.Log.d("TensioWear", "ALERTA popup: type=$type value=$value percent=$percent")
        active = Alert(type, value, percent)
        handler.removeCallbacks(clear)
        handler.postDelayed(clear, VISIBLE_MS)
        vibrate(context, type)
    }

    private fun vibrate(context: Context, type: String) {
        try {
            val vibrator = context.getSystemService(Vibrator::class.java) ?: return
            // Patrón por tipo: doble en carga completa, triple en temperatura
            val pattern = when (type) {
                "FULL" -> longArrayOf(0, 200, 120, 420)
                "TEMP" -> longArrayOf(0, 150, 100, 150, 100, 320)
                "PLUGGED", "UNPLUGGED" -> longArrayOf(0, 130)
                else -> longArrayOf(0, 320, 160, 320)
            }
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } catch (e: Exception) {
            // silencio: la alerta visual es el canal principal
        }
    }
}
