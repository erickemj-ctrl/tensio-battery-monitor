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
        val alert = Alert(type, value, percent)
        active = alert
        handler.removeCallbacks(clear)
        handler.postDelayed(clear, VISIBLE_MS)
        vibrate(context, alert)
    }

    /**
     * Patrones hápticos por evento (notification_specs.json), respetando
     * la preferencia de vibración del usuario y sin repetición excesiva.
     */
    private fun vibrate(context: Context, alert: Alert) {
        try {
            val vibrator = context.getSystemService(Vibrator::class.java) ?: return
            val critical = alert.type == "LEVEL" &&
                (alert.value in 1..20 || alert.percent in 0..20)
            val pattern = when {
                alert.type == "TEMP" -> longArrayOf(0, 160, 140, 160)
                alert.type == "FULL" -> longArrayOf(0, 160)
                alert.type == "PLUGGED" -> longArrayOf(0, 95)
                alert.type == "UNPLUGGED" -> longArrayOf(0, 65)
                critical -> longArrayOf(0, 75, 100, 75, 100, 75)
                else -> longArrayOf(0, 70, 120, 70)
            }
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } catch (e: Exception) {
            // silencio: la alerta visual es el canal principal
        }
    }
}
