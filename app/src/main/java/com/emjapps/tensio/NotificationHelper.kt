// AURORA CHARGE — NotificationHelper (F2): canales y notificaciones
//
// Canales comprensibles que el usuario puede configurar desde Android.
// Se respeta la decisión del usuario: si desactivó las notificaciones de
// la app, no se intenta notificar. En Android 13+ se comprueba
// POST_NOTIFICATIONS antes de emitir.
//
// Sonido/vibración por defecto del canal (personalización en F4).
package com.emjapps.tensio

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import java.util.Locale

object NotificationHelper {

    const val CH_TARGET = "tensio_target"
    const val CH_LOW = "tensio_low"
    const val CH_FULL = "tensio_full"
    const val CH_CONNECT = "tensio_connect"
    const val CH_TEMP = "tensio_temp"
    const val CH_SERVICE = "tensio_service"
    const val CH_LEVELS = "tensio_levels"

    private const val ID_TARGET = 1001
    private const val ID_LOW = 1002
    private const val ID_FULL = 1003
    private const val ID_PLUG = 1004
    private const val ID_UNPLUG = 1005
    private const val ID_TEMP = 1006

    /** ID único por nivel de porcentaje (10..90). */
    private fun levelId(percent: Int) = 2000 + percent

    /** Crea los canales si no existen (idempotente). */
    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        fun ensure(id: String, nameRes: Int, descRes: Int, importance: Int) {
            if (nm.getNotificationChannel(id) != null) return
            nm.createNotificationChannel(
                NotificationChannel(id, context.getString(nameRes), importance).apply {
                    description = context.getString(descRes)
                }
            )
        }

        ensure(CH_TARGET, R.string.channel_target_name, R.string.channel_target_desc,
            NotificationManager.IMPORTANCE_HIGH)
        ensure(CH_LOW, R.string.channel_low_name, R.string.channel_low_desc,
            NotificationManager.IMPORTANCE_HIGH)
        ensure(CH_FULL, R.string.channel_full_name, R.string.channel_full_desc,
            NotificationManager.IMPORTANCE_DEFAULT)
        ensure(CH_CONNECT, R.string.channel_connect_name, R.string.channel_connect_desc,
            NotificationManager.IMPORTANCE_DEFAULT)
        ensure(CH_TEMP, R.string.channel_temp_name, R.string.channel_temp_desc,
            NotificationManager.IMPORTANCE_HIGH)
        ensure(CH_LEVELS, R.string.channel_levels_name, R.string.channel_levels_desc,
            NotificationManager.IMPORTANCE_HIGH)
        // Notificación permanente del servicio: baja prioridad (sin sonido
        // ni cabezal), visible en el panel de notificaciones
        ensure(CH_SERVICE, R.string.channel_service_name, R.string.channel_service_desc,
            NotificationManager.IMPORTANCE_LOW)
    }

    fun show(context: Context, alerts: List<Alert>) {
        ensureChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        // Respetar la decisión del usuario (deshabilitadas en ajustes)
        if (!nm.areNotificationsEnabled()) return
        // Android 13+: sin permiso no se puede notificar
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        for (a in alerts) {
            nm.notify(idFor(a.type, a.value), build(context, a))
        }
    }

    /** Sonido TENSIO por tipo de aviso (kit de sonido en res/raw). */
    private fun soundResFor(context: Context, channelId: String): Int = when (channelId) {
        CH_LEVELS -> UiSounds.rawFor(context, "charge_threshold")
        CH_TARGET -> UiSounds.rawFor(context, "charge_threshold")
        CH_LOW -> UiSounds.rawFor(context, "battery_low")
        CH_FULL -> UiSounds.rawFor(context, "charge_complete")
        CH_CONNECT -> UiSounds.rawFor(context, "power_connect")
        CH_TEMP -> UiSounds.rawFor(context, "thermal_warning")
        else -> UiSounds.rawFor(context, "notification")
    }

    /** Sonido correcto por EVENTO (plug ≠ unplug). */
    private fun soundResForAlert(context: Context, type: AlertType): Int = when (type) {
        AlertType.LEVEL -> UiSounds.rawFor(context, "charge_threshold")
        AlertType.FULL -> UiSounds.rawFor(context, "charge_complete")
        AlertType.PLUGGED -> UiSounds.rawFor(context, "power_connect")
        AlertType.UNPLUGGED -> UiSounds.rawFor(context, "power_disconnect")
        AlertType.TEMP -> UiSounds.rawFor(context, "thermal_warning")
    }

    private fun rawUri(context: Context, resId: Int) =
        android.net.Uri.parse("android.resource://${context.packageName}/$resId")

    /**
     * Aplica sonido/vibración de los avisos según las preferencias:
     * el **modo nocturno** silencia todo; si está desactivado, cada
     * canal usa su sonido del kit TENSIO (o silencio con el toggle de
     * sonido apagado).
     */
    fun applyFeedback(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val prefs = Prefs.get(context)
        val night = prefs.getBoolean(Prefs.NIGHT_MODE, true)
        val soundOn = prefs.getBoolean(Prefs.ALERT_SOUND, true) && !night
        val vibrateOn = prefs.getBoolean(Prefs.ALERT_VIBRATE, false) && !night

        val audio = android.media.AudioAttributes.Builder()
            .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        for (id in listOf(CH_LEVELS, CH_TARGET, CH_LOW, CH_FULL, CH_CONNECT, CH_TEMP)) {
            val ch = nm.getNotificationChannel(id) ?: continue
            ch.setSound(if (soundOn) rawUri(context, soundResFor(context, id)) else null, if (soundOn) audio else null)
            ch.enableVibration(vibrateOn)
            ch.vibrationPattern = if (vibrateOn) when (id) {
                CH_TEMP -> longArrayOf(0, 180, 120, 180, 120, 180) // triple: urgencia térmica
                CH_FULL -> longArrayOf(0, 220, 160, 340)           // doble: carga completa
                else -> longArrayOf(0, 250, 200, 250)
            } else null
            nm.createNotificationChannel(ch) // actualizar el canal existente
        }
    }

    private fun idFor(type: AlertType, value: Int = 0) = when (type) {
        AlertType.LEVEL -> levelId(value)
        AlertType.FULL -> ID_FULL
        AlertType.PLUGGED -> ID_PLUG
        AlertType.UNPLUGGED -> ID_UNPLUG
        AlertType.TEMP -> ID_TEMP
    }

    private fun channelFor(type: AlertType) = when (type) {
        AlertType.LEVEL -> CH_LEVELS
        AlertType.FULL -> CH_FULL
        AlertType.PLUGGED, AlertType.UNPLUGGED -> CH_CONNECT
        AlertType.TEMP -> CH_TEMP
    }

    private fun build(context: Context, a: Alert): Notification {
        val (title, body) = texts(context, a)
        val openApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Sonido por EVENTO (el canal no distingue plug/unplug); se
        // respeta silencio global (modo nocturno o sonido apagado)
        val prefs = Prefs.get(context)
        val night = prefs.getBoolean(Prefs.NIGHT_MODE, true)
        val soundOn = prefs.getBoolean(Prefs.ALERT_SOUND, true) && !night
        val builder = Notification.Builder(context, channelFor(a.type))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_STATUS)
        if (soundOn) {
            builder.setSound(
                rawUri(context, soundResForAlert(context, a.type)),
                android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
        }
        return builder.build()
    }

    private fun texts(context: Context, a: Alert): Pair<String, String> = when (a.type) {
        AlertType.LEVEL -> context.getString(R.string.notif_level_title, a.value) to
            if (a.current >= 0 && a.current != a.value)
                context.getString(R.string.notif_level_body_actual, a.value, a.current)
            else
                context.getString(R.string.notif_level_body, a.value)
        AlertType.FULL -> context.getString(R.string.notif_full_title) to
            context.getString(R.string.notif_full_body, a.value)
        AlertType.PLUGGED -> context.getString(R.string.notif_plug_title) to
            context.getString(R.string.notif_plug_body)
        AlertType.UNPLUGGED -> context.getString(R.string.notif_unplug_title) to
            context.getString(R.string.notif_unplug_body)
        AlertType.TEMP -> context.getString(R.string.notif_temp_title) to
            context.getString(R.string.notif_temp_body, formatTemp(a.value))
    }

    private fun formatTemp(tenths: Int): String =
        String.format(Locale.getDefault(), "%.1f °C", tenths / 10.0)
}
