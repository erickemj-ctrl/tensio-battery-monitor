// TENSIO Battery Monitor — TensioWidgets (widgets de inicio)
//
// Construye y actualiza los 5 widgets del brand kit con datos REALES
// del dispositivo (lectura sticky + preferencias + muestras locales).
// Se actualiza en vivo desde BatteryMonitorService y periódicamente
// (updatePeriodMillis). Idioma propio de la app; sin red.
package com.emjapps.tensio

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import android.widget.RemoteViews
import kotlin.math.min

object TensioWidgets {

    enum class Type { DIAL, VERTICAL, LEVEL, TEMP, CHARGING, CAPSULE, CIRCLE, FLUID_CAPSULE, STATUS, FLUID }

    data class Data(
        val level: Int,
        val charging: Boolean,
        val full: Boolean,
        val stateLabel: String,
        val tempText: String,
        val nextLevel: Int?,
        val etaMinutes: Int? = null,
        val voltageText: String = "—",
        val currentText: String = "—",
        val sessionMin: Int? = null,
        val startPct: Int = 0,
        val points: Int = 0,
        val sourceText: String = ""
    )

    private fun providerClassOf(type: Type): Class<*> = when (type) {
        Type.DIAL -> DialWidgetProvider::class.java
        Type.VERTICAL -> VerticalWidgetProvider::class.java
        Type.LEVEL -> LevelWidgetProvider::class.java
        Type.TEMP -> TempWidgetProvider::class.java
        Type.CHARGING -> ChargingWidgetProvider::class.java
        Type.CAPSULE -> CapsuleWidgetProvider::class.java
        Type.CIRCLE -> CircleWidgetProvider::class.java
        Type.FLUID_CAPSULE -> FluidCapsuleWidgetProvider::class.java
        Type.STATUS -> StatusWidgetProvider::class.java
        Type.FLUID -> FluidWidgetProvider::class.java
    }

    fun updateAll(context: Context) {
        Type.values().forEach { update(context, it) }
    }

    fun update(context: Context, type: Type) {
        runCatching {
            val app = LocaleHelper.apply(context.applicationContext)
            val manager = AppWidgetManager.getInstance(app)
            val ids = manager.getAppWidgetIds(ComponentName(app, providerClassOf(type)))
            if (ids.isEmpty()) return
            val data = readData(app)
            for (id in ids) {
                // Tamaño real del widget (para nitidez al redimensionar)
                val opts = manager.getAppWidgetOptions(id)
                val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH,
                    opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110))
                val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT,
                    opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 110))
                manager.updateAppWidget(id, buildViews(app, type, data, wDp, hDp))
            }
        }
    }

    /** Datos reales del dispositivo (sticky + preferencias). */
    fun readData(context: Context): Data {
        val sticky = context.registerReceiver(
            null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = sticky?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = sticky?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else 0
        val status = sticky?.getIntExtra(BatteryManager.EXTRA_STATUS, 0) ?: 0
        val plugged = sticky?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val tempT = sticky?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1

        val charging = plugged != 0
        val full = status == BatteryManager.BATTERY_STATUS_FULL || percent >= 100
        val stateLabel = context.getString(
            when {
                full -> R.string.status_full
                charging -> R.string.status_charging
                else -> R.string.status_discharging
            }
        )
        val tempText = if (tempT > 0)
            String.format(java.util.Locale.getDefault(), "%.1f", tempT / 10.0) else "—"

        val p = Prefs.get(context)
        val enabled: (Int) -> Boolean = { lvl ->
            p.getBoolean(Prefs.levelKey(lvl), lvl in Prefs.DEFAULT_LEVELS)
        }
        val next = SessionTracker.nextLevel(percent, charging, enabled)
        val eta = if (charging && percent in 0..99 && next != null)
            SessionTracker.computeEtaMinutes(
                SessionTracker.etaSamples(context), next, System.currentTimeMillis()
            )
        else null

        // Lecturas reales del dispositivo
        val voltageMv = sticky?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1) ?: -1
        val microAmps = runCatching {
            (context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager)
                .getLongProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        }.getOrDefault(0L)
        val session = SessionTracker.currentSession(context, percent.coerceIn(0, 100))
        val sourceText = when {
            plugged and BatteryManager.BATTERY_PLUGGED_AC != 0 -> context.getString(R.string.source_ac)
            plugged and BatteryManager.BATTERY_PLUGGED_USB != 0 -> context.getString(R.string.source_usb)
            plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 -> context.getString(R.string.source_wireless)
            plugged != 0 -> context.getString(R.string.source_dock)
            else -> context.getString(R.string.source_none)
        }

        return Data(
            percent.coerceIn(0, 100), charging, full, stateLabel, tempText, next,
            etaMinutes = eta,
            voltageText = if (voltageMv > 0)
                String.format(java.util.Locale.getDefault(), "%.1f V", voltageMv / 1000.0)
            else "-",
            currentText = if (microAmps != 0L && microAmps != Long.MIN_VALUE)
                String.format(
                    java.util.Locale.getDefault(), "%.1f A",
                    kotlin.math.abs(microAmps) / 1000000.0
                )
            else "-",
            sessionMin = session?.minutes,
            startPct = session?.startPct ?: 0,
            points = session?.points ?: 0,
            sourceText = sourceText
        )
    }

    private fun buildViews(
        context: Context, type: Type, d: Data, wDp: Int, hDp: Int
    ): RemoteViews {
        val pending = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // Área dibujable (con margen del panel) en px
        val wPx = ((wDp - 20).coerceAtLeast(80) * context.resources.displayMetrics.density).toInt()
        val hPx = ((hDp - 20).coerceAtLeast(80) * context.resources.displayMetrics.density).toInt()
        return when (type) {
            Type.DIAL -> {
                val v = RemoteViews(context.packageName, R.layout.widget_dial)
                val bmp = WidgetRenderer.dial(
                    context, min(wPx, hPx), d.level, d.charging, d.full,
                    d.stateLabel, "TENSIO"
                )
                v.setImageViewBitmap(R.id.widget_img, bmp)
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
            Type.FLUID -> {
                val v = RemoteViews(context.packageName, R.layout.widget_fluid)
                v.setImageViewBitmap(
                    R.id.widget_img,
                    WidgetRenderer.fluidPanel(context, wPx, hPx, d.level, d.charging, d.full, d.stateLabel)
                )
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
            Type.VERTICAL -> {
                val v = RemoteViews(context.packageName, R.layout.widget_vertical)
                val bmp = WidgetRenderer.vertical(
                    context, min(wPx, hPx * 3 / 4), hPx,
                    d.level, d.charging, d.full, "TENSIO"
                )
                v.setImageViewBitmap(R.id.widget_img, bmp)
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
            Type.CAPSULE -> {
                val v = RemoteViews(context.packageName, R.layout.widget_capsule)
                v.setImageViewBitmap(
                    R.id.widget_img,
                    WidgetRenderer.capsule(context, wPx, hPx / 2, d.level, d.charging, d.full)
                )
                v.setTextViewText(R.id.widget_percent, "${d.level}%")
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
            Type.CIRCLE -> {
                val v = RemoteViews(context.packageName, R.layout.widget_circle)
                v.setImageViewBitmap(
                    R.id.widget_img,
                    WidgetRenderer.fluidCircle(context, min(wPx, hPx), d.level, d.charging, d.full)
                )
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
            Type.FLUID_CAPSULE -> {
                val v = RemoteViews(context.packageName, R.layout.widget_fluid_capsule)
                v.setTextViewText(R.id.widget_label, context.getString(R.string.label_battery))
                v.setTextViewText(R.id.widget_percent, "${d.level}%")
                v.setImageViewBitmap(
                    R.id.widget_img,
                    WidgetRenderer.fluidCapsule(context, wPx, hPx / 2, d.level, d.charging, d.full)
                )
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
            Type.LEVEL -> {
                val v = RemoteViews(context.packageName, R.layout.widget_level)
                v.setTextViewText(R.id.widget_label, context.getString(R.string.label_battery))
                v.setTextViewText(R.id.widget_percent, "${d.level}%")
                v.setImageViewBitmap(
                    R.id.widget_bar,
                    WidgetRenderer.bar(context, dpPx(context, 120f), dpPx(context, 16f), d.level, d.charging, d.full)
                )
                v.setTextViewText(R.id.widget_state, d.stateLabel)
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
            Type.TEMP -> {
                val v = RemoteViews(context.packageName, R.layout.widget_temp)
                v.setTextViewText(R.id.widget_label, context.getString(R.string.label_temperature))
                v.setTextViewText(R.id.widget_temp_value, "${d.tempText}°")
                v.setImageViewBitmap(
                    R.id.widget_spark,
                    WidgetRenderer.sparkline(
                        context, dpPx(context, 110f), dpPx(context, 40f),
                        SessionTracker.tempSamples(context).filter { it.second > 0 }
                    )
                )
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
            Type.CHARGING -> {
                val v = RemoteViews(context.packageName, R.layout.widget_charging)
                v.setImageViewBitmap(
                    R.id.widget_dial_img,
                    WidgetRenderer.dial(context, dpPx(context, 120f), d.level, d.charging, d.full, "")
                )
                v.setTextViewText(R.id.widget_state, d.stateLabel)
                v.setTextViewText(R.id.widget_temp_value, "${d.tempText} °C")
                v.setTextViewText(
                    R.id.widget_next,
                    d.nextLevel?.let { context.getString(R.string.widget_next, it) } ?: "—"
                )
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
            Type.STATUS -> {
                // Gemelo del popup premium de alerta
                val v = RemoteViews(context.packageName, R.layout.widget_status)
                v.setTextViewText(R.id.widget_state, d.stateLabel)
                v.setTextViewText(R.id.widget_pill, "${d.stateLabel} · ${d.sourceText}")
                v.setImageViewBitmap(
                    R.id.widget_gauge,
                    WidgetRenderer.dial(
                        context, min(wPx, hPx) / 2, d.level, d.charging, d.full,
                        context.getString(R.string.label_battery)
                            .uppercase(java.util.Locale.getDefault())
                    )
                )
                v.setTextViewText(
                    R.id.widget_eta,
                    d.etaMinutes?.let { context.getString(R.string.eta_minutes, it) } ?: "—"
                )
                v.setTextViewText(
                    R.id.widget_eta_until,
                    d.nextLevel?.let { context.getString(R.string.popup_eta_until, it) } ?: "—"
                )
                v.setTextViewText(
                    R.id.widget_next,
                    d.nextLevel?.let { context.getString(R.string.widget_next, it) } ?: "—"
                )
                v.setTextViewText(R.id.widget_temp_value, "${d.tempText} °C")
                v.setTextViewText(R.id.widget_voltage, d.voltageText)
                v.setTextViewText(R.id.widget_current, d.currentText)
                v.setTextViewText(
                    R.id.widget_session,
                    d.sessionMin?.let { context.getString(R.string.eta_minutes, it) } ?: "—"
                )
                v.setTextViewText(R.id.widget_start, "${d.startPct}%")
                v.setTextViewText(R.id.widget_pp, "+${d.points} pp")
                v.setOnClickPendingIntent(R.id.widget_root, pending)
                v
            }
        }
    }

    private fun dpPx(context: Context, dp: Float): Int =
        (dp * context.resources.displayMetrics.density).toInt()
}
