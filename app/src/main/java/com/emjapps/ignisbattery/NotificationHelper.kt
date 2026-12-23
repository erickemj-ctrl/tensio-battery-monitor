// AURORA CHARGE — NotificationHelper (F2): canales y notificaciones
//
// Canales comprensibles que el usuario puede configurar desde Android.
// Se respeta la decisión del usuario: si desactivó las notificaciones de
// la app, no se intenta notificar. En Android 13+ se comprueba
// POST_NOTIFICATIONS antes de emitir.
//
// Sonido/vibración por defecto del canal (personalización en F4).
package com.emjapps.ignisbattery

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

    const val CH_TARGET = "ignis_target"
    const val CH_LOW = "ignis_low"
    const val CH_FULL = "ignis_full"
    const val CH_CONNECT = "ignis_connect"
    const val CH_TEMP = "ignis_temp"
    const val CH_SERVICE = "ignis_service"

    private const val ID_TARGET = 1001
    private const val ID_LOW = 1002
    private const val ID_FULL = 1003
    private const val ID_PLUG = 1004
    private const val ID_UNPLUG = 1005
    private const val ID_TEMP = 1006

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
            nm.notify(idFor(a.type), build(context, a))
        }
    }

    private fun idFor(type: AlertType) = when (type) {
        AlertType.TARGET -> ID_TARGET
        AlertType.LOW -> ID_LOW
        AlertType.FULL -> ID_FULL
        AlertType.PLUGGED -> ID_PLUG
        AlertType.UNPLUGGED -> ID_UNPLUG
        AlertType.TEMP -> ID_TEMP
    }

    private fun channelFor(type: AlertType) = when (type) {
        AlertType.TARGET -> CH_TARGET
        AlertType.LOW -> CH_LOW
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
        return Notification.Builder(context, channelFor(a.type))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setCategory(Notification.CATEGORY_STATUS)
            .build()
    }

    private fun texts(context: Context, a: Alert): Pair<String, String> = when (a.type) {
        AlertType.TARGET -> context.getString(R.string.notif_target_title) to
            context.getString(R.string.notif_target_body, a.value)
        AlertType.LOW -> context.getString(R.string.notif_low_title) to
            context.getString(R.string.notif_low_body, a.value)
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
