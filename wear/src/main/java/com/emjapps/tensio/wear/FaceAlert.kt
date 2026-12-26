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
    @Volatile private var appContext: Context? = null
    private val clear = Runnable {
        active = null
        onCleared?.invoke()
        // retirar la notificación de encendido si quedó visible
        runCatching {
            (appContext?.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager)
                ?.cancel(WAKE_NOTIF_ID)
        }
    }

    /** Duración del popup sobre la esfera (la barra de cuenta atrás la usa). */
    const val VISIBLE_MS = 9000L

    fun setOnClearedListener(l: (() -> Unit)?) {
        onCleared = l
    }

    fun trigger(context: Context, type: String, value: Int, percent: Int) {
        android.util.Log.d("TensioWear", "ALERTA popup: type=$type value=$value percent=$percent")
        appContext = context.applicationContext
        val alert = Alert(type, value, percent)
        active = alert
        handler.removeCallbacks(clear)
        handler.postDelayed(clear, VISIBLE_MS)
        wakeScreen(context)
        vibrate(context, alert)
    }

    /** Enciende la pantalla del reloj si está apagada al llegar la alerta. */
    private fun wakeScreen(context: Context) {
        runCatching {
            val pm = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
            pm.newWakeLock(
                android.os.PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                    android.os.PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "tensio:alert"
            ).acquire(VISIBLE_MS + 1500L)
        }
        // Mecanismo principal: notificación con full-screen intent (el
        // sistema enciende la pantalla y lanza la actividad aunque la
        // app esté en segundo plano — el patrón de los despertadores).
        val intent = android.content.Intent(context, AlertWakeupActivity::class.java)
            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching {
            val pi = android.app.PendingIntent.getActivity(
                context, 0, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or
                    android.app.PendingIntent.FLAG_IMMUTABLE
            )
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val nm = context.getSystemService(android.app.NotificationManager::class.java) ?: return
                val ch = android.app.NotificationChannel(
                    WAKE_CHANNEL, "TENSIO alertas",
                    android.app.NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    setSound(null, null) // el sonido/vibración los pone FaceAlert
                    enableVibration(false)
                }
                nm.createNotificationChannel(ch)
                android.util.Log.d(
                    "TensioWear",
                    "wake: notificaciones=${nm.areNotificationsEnabled()}"
                )
                val n = android.app.Notification.Builder(context, WAKE_CHANNEL)
                    .setSmallIcon(com.emjapps.tensio.wear.R.drawable.ic_alert)
                    .setCategory(android.app.Notification.CATEGORY_ALARM)
                    .setFullScreenIntent(pi, true)
                    .setAutoCancel(true)
                    .build()
                nm.notify(WAKE_NOTIF_ID, n)
            } else {
                context.startActivity(intent)
            }
        }
        // Respaldo: intento directo (por si el sistema lo permite)
        runCatching { context.startActivity(intent) }
    }

    private const val WAKE_CHANNEL = "tensio_wake"
    private const val WAKE_NOTIF_ID = 9001

    // ---- Chequeos del propio reloj: batería baja y dato del móvil antiguo ----
    @Volatile private var lowFired = 0
    @Volatile private var staleFired = false

    /** Se llama con los ticks de batería del reloj (receiver en BaseFaceService). */
    fun onWatchTick(context: Context) {
        runCatching {
            val wLevel = FaceData.watchBattery(context)
            when {
                wLevel in 0..10 && lowFired < 2 -> {
                    lowFired = 2
                    trigger(context, "WATCH_LOW", wLevel, wLevel)
                }
                wLevel in 0..20 && lowFired == 0 -> {
                    lowFired = 1
                    trigger(context, "WATCH_LOW", wLevel, wLevel)
                }
                wLevel > 25 -> lowFired = 0
            }
            // Dato del móvil no actualizado (>5 min): última lectura marcada
            val last = FaceData.lastPhoneDataMs
            val isStale = last > 0L && System.currentTimeMillis() - last > 5 * 60_000L
            if (isStale && !staleFired) {
                staleFired = true
                val lvl = FaceData.phone?.level ?: -1
                trigger(context, "STALE", lvl, lvl)
            } else if (!isStale) {
                staleFired = false
            }
        }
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
                alert.type == "STALE" -> longArrayOf(0, 80)
                alert.type == "WATCH_LOW" -> longArrayOf(0, 120, 120, 120)
                critical -> longArrayOf(0, 75, 100, 75, 100, 75)
                else -> longArrayOf(0, 70, 120, 70)
            }
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } catch (e: Exception) {
            // silencio: la alerta visual es el canal principal
        }
    }
}
