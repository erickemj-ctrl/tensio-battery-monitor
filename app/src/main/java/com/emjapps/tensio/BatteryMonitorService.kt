// TENSIO Battery Monitor — BatteryMonitorService (F2): servicio en primer plano
//
// Justificación técnica (aprobada por el usuario): Android 8+ no entrega
// ACTION_BATTERY_CHANGED a receivers declarados en el manifiesto, y un
// receiver registrado en código muere con el proceso. Sin este servicio,
// las alertas no funcionarían con la app cerrada — que es el propósito
// del producto.
//
// Qué hace: mantiene vivo un receiver en vivo de batería mientras el
// servicio exista. No hace polling ni cálculos: solo reacciona a los
// eventos del sistema. La notificación permanente es de baja prioridad
// (sin sonido, sin cabezal) e informa honestamente de su función.
package com.emjapps.tensio

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.IBinder
import android.util.Log
import androidx.core.content.ContextCompat

class BatteryMonitorService : Service() {

    // F3: las notificaciones del servicio usan el idioma propio de la app
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    // Receiver en vivo: mientras el servicio viva, cada cambio de batería
    // llega aquí aunque la app esté cerrada y la pantalla apagada.
    // El primer evento tras (re)arrancar solo sincroniza el % (prime):
    // evita cruces fantasma con un LAST_PERCENT viejo.
    private var primed = false
    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != Intent.ACTION_BATTERY_CHANGED) return
            val snapshot = BatterySnapshot.from(intent) ?: return
            val engine = AlertEngine(PrefsStore(Prefs.get(context)))
            val alerts = if (primed) {
                engine.evaluate(snapshot)
            } else {
                primed = true
                engine.prime(snapshot)
                emptyList()
            }
            // Home: sesión de carga + muestras para la ETA (local, sin red)
            SessionTracker.onBattery(context, snapshot)
            // Widgets de inicio: actualización en vivo con datos reales
            TensioWidgets.updateAll(context)
            // Reloj (Wear OS): bateria del movil al reloj (Data Layer local)
            WatchSync.push(context, snapshot)
            // Registro local en logcat (solo diagnóstico; nada sale del móvil)
            Log.d(TAG, "eval p=${snapshot.percent} st=${snapshot.status} " +
                "plugged=${snapshot.plugged} temp=${snapshot.tempTenths} -> $alerts")
            if (alerts.isNotEmpty()) {
                Log.i(TAG, "ALERTAS: $alerts")
            alerts.forEach { a ->
                WatchSync.sendAlert(context, a.type.name, a.value, snapshot.percent)
            }
                NotificationHelper.show(context, alerts)

                // Popup visual sobre cualquier pantalla (aviso del
                // usuario: también con sonidos apagados o en silencio)
                // Menú «Cuándo mostrar el popup»: qué avisos y en qué momento
                val popupWhen = Prefs.get(context).getString(Prefs.POPUP_WHEN, "always") ?: "always"
                val pm = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
                val kg = context.getSystemService(Context.KEYGUARD_SERVICE) as android.app.KeyguardManager
                val screenOff = !pm.isInteractive
                val locked = kg.isKeyguardLocked
                val timeOk = when (popupWhen) {
                    "screen_off" -> screenOff
                    "not_using" -> screenOff || locked
                    else -> true
                }
                val popupCandidates = if (popupWhen == "programmed") {
                    alerts.filter { it.type == AlertType.LEVEL || it.type == AlertType.FULL }
                } else alerts

                // La animación de carga NO es un aviso: es la experiencia de
                // "al conectar" y se muestra siempre que esté activada,
                // independientemente del modo del popup.
                val plugAlert = alerts.firstOrNull { it.type == AlertType.PLUGGED }
                val animOn = Prefs.get(context).getBoolean(Prefs.CHARGE_ANIM, true)
                if (plugAlert != null && animOn && snapshot.plugged != 0) {
                    ChargeAnimation.show(context, snapshot)
                }

                val popupAlert = if (timeOk) {
                    popupCandidates.firstOrNull { it.type == AlertType.PLUGGED }
                        ?: VoicePlayer.pickVoice(popupCandidates, snapshot.percent)
                } else null
                popupAlert?.let {
                    if (it.type == AlertType.PLUGGED && animOn && snapshot.plugged != 0) {
                        // ya cubierto por la animación de carga
                    } else {
                        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
                        val uA = runCatching {
                            bm.getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
                        }.getOrDefault(0L)
                        AlertPopup.show(context, it, snapshot,
                            intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1), uA)
                    }
                }
                // Aviso por voz (si el usuario lo activó): primer aviso.
                // Al conectar el cargador suena el saludo elegido en
                // Configuración (intro, welcome o ninguno).
                if (Prefs.get(context).getBoolean(Prefs.VOICE_ENABLED, false)) {
                    val plug = alerts.firstOrNull { it.type == AlertType.PLUGGED }
                    if (plug != null) {
                        // Al conectar: el saludo elegido (intro/welcome/ninguno)
                        val greeting = Prefs.get(context)
                            .getString(Prefs.GREETING, "intro") ?: "intro"
                        // Frase real del cargador («Cargador conectado.
                        // Comenzando la carga.»). El saludo de bienvenida
                        // (intro/welcome) SOLO suena si el usuario eligió
                        // explícitamente una voz (Sarah/James).
                        val voiceChosen = Prefs.get(context).getBoolean(Prefs.VOICE_CHOSEN, false)
                        if (greeting != "none" && voiceChosen) {
                            VoicePlayer.playSequence(context, listOf("plug", greeting))
                        } else {
                            VoicePlayer.play(context, "plug")
                        }
                    } else {
                        // Voz del aviso más relevante (no el primero)
                        VoicePlayer.pickVoice(alerts, snapshot.percent)?.let {
                            VoicePlayer.play(context, VoicePlayer.keyFor(it))
                        }
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
        // Sonido/vibración según preferencias (modo nocturno silencia)
        NotificationHelper.applyFeedback(this)
        // La notificación del servicio es obligatoria y no es dismissable
        startForeground(NOTIF_ID, buildForegroundNotification())

        // Registro en vivo. Se evalúa además el estado sticky actual
        // (devuelto por registerReceiver) para tener el primer resultado
        // nada más empezar; si el sistema también lo entregara al
        // receiver, la segunda evaluación es inocua (el motor es
        // idempotente: las banderas evitan duplicados).
        val sticky = ContextCompat.registerReceiver(
            this,
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        sticky?.let { receiver.onReceive(this, it) }
        Log.i(TAG, "BatteryMonitorService iniciado (receiver en vivo)")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Si el matador del sistema lo mata, Android lo reinicia
        return START_STICKY
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(receiver) }
        Log.i(TAG, "BatteryMonitorService destruido")
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildForegroundNotification(): Notification {
        val openApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return Notification.Builder(this, NotificationHelper.CH_SERVICE)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(getString(R.string.service_notif_title))
            .setContentText(getString(R.string.service_notif_body))
            .setContentIntent(openApp)
            .setOngoing(true)
            .setCategory(Notification.CATEGORY_SERVICE)
            .build()
    }

    companion object {
        private const val TAG = "TensioBattery"
        private const val NOTIF_ID = 100

        /** Arranca el servicio (llamar desde la Activity o desde Boot). */
        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context, Intent(context, BatteryMonitorService::class.java)
            )
        }
    }
}
