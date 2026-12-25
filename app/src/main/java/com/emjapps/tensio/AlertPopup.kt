// TENSIO Battery Monitor — AlertPopup (popup premium de alerta)
//
// Muestra el popup del mockup «Premium Popup» sobre CUALQUIER pantalla
// cuando se dispara un aviso (nivel, completa, temperatura, conexión).
// Canal visual independiente del sonido: funciona con voces/sonidos
// apagados o el teléfono en silencio, y también junto a ellos.
// Requiere permiso «mostrar sobre otras apps» (se pide en el home);
// sin él, se omite sin romper nada. Datos reales; se cierra con ✕,
// con «Ver sesión» o automáticamente a los 20 s.
package com.emjapps.tensio

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import java.util.Locale

object AlertPopup {

    private var showing: View? = null
    private val handler = Handler(Looper.getMainLooper())
    private val dismissRunnable = Runnable { dismiss() }

    fun show(
        context: Context,
        alert: Alert,
        snapshot: BatterySnapshot,
        voltageMv: Int,
        microAmps: Long
    ) {
        runCatching {
            if (!Prefs.get(context).getBoolean(Prefs.ENABLE_POPUP, true)) return
            if (!Settings.canDrawOverlays(context)) return
            val app = LocaleHelper.apply(context.applicationContext)
            val wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager

            val card = LayoutInflater.from(app).inflate(R.layout.view_alert_popup, null)
            val container = FrameLayout(app)
            val pad = (14 * app.resources.displayMetrics.density).toInt()
            container.setPadding(pad, pad, pad, pad)
            container.addView(
                card,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT
                )
            )

            bind(app, card, alert, snapshot, voltageMv, microAmps)

            // Sustituye un popup anterior (nunca se apilan)
            dismiss()
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.CENTER }

            wm.addView(container, params)
            showing = container

            // Despierta la pantalla si está apagada: el popup de alerta
            // debe verse también con el móvil en reposo/bloqueado.
            runCatching {
                val pm = app.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
                val wl = pm.newWakeLock(
                    android.os.PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                        android.os.PowerManager.ACQUIRE_CAUSES_WAKEUP,
                    "tensio:popup"
                )
                wl.acquire(22000L) // el popup se cierra solo a los 20 s
            }

            handler.removeCallbacks(dismissRunnable)
            handler.postDelayed(dismissRunnable, AUTO_DISMISS_MS)
        }.onFailure {
            android.util.Log.e("TensioPopup", "popup show failed", it)
        }
    }

    fun dismiss() {
        runCatching {
            val v = showing ?: return
            val wm = v.context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm.removeView(v)
        }
        showing = null
    }

    private fun bind(
        ctx: Context, card: View, alert: Alert,
        snapshot: BatterySnapshot, voltageMv: Int, microAmps: Long
    ) {
        val level = snapshot.percent.coerceIn(0, 100)
        val charging = snapshot.plugged != 0
        val full = snapshot.status == BatteryManager.BATTERY_STATUS_FULL || level >= 100

        // Título según el aviso
        card.findViewById<TextView>(R.id.popup_title).text = when (alert.type) {
            AlertType.PLUGGED -> ctx.getString(R.string.popup_title_plug)
            AlertType.UNPLUGGED -> ctx.getString(R.string.popup_title_unplug)
            AlertType.LEVEL -> ctx.getString(R.string.popup_title_level, alert.value)
            AlertType.FULL -> ctx.getString(R.string.popup_title_full)
            AlertType.TEMP -> ctx.getString(R.string.popup_title_temp)
        }

        // Pill de estado + fuente («Cargando · USB»)
        val stateLabel = if (full) ctx.getString(R.string.status_full)
            else if (charging) ctx.getString(R.string.status_charging)
            else ctx.getString(R.string.status_discharging)
        card.findViewById<TextView>(R.id.popup_pill).text =
            "$stateLabel · ${shortSource(ctx, snapshot.plugged)}"

        // Gauge real (mismo motor de dibujo que los widgets)
        card.findViewById<ImageView>(R.id.popup_gauge).setImageBitmap(
            WidgetRenderer.dial(
                ctx, (128 * ctx.resources.displayMetrics.density).toInt(),
                level, charging, full,
                ctx.getString(R.string.label_battery).uppercase(Locale.getDefault())
            )
        )

        // ETA honesta hacia el próximo nivel
        val p = Prefs.get(ctx)
        val enabled: (Int) -> Boolean = { lvl ->
            p.getBoolean(Prefs.levelKey(lvl), lvl in Prefs.DEFAULT_LEVELS)
        }
        val next = SessionTracker.nextLevel(level, charging, enabled)
        val eta = if (charging && level in 0..99 && next != null) {
            SessionTracker.computeEtaMinutes(
                SessionTracker.etaSamples(ctx), next, System.currentTimeMillis()
            )
        } else null
        card.findViewById<TextView>(R.id.popup_eta).text =
            eta?.let { ctx.getString(R.string.eta_minutes, it) } ?: "—"
        card.findViewById<TextView>(R.id.popup_eta_until).text =
            next?.let { ctx.getString(R.string.popup_eta_until, it) } ?: "—"
        card.findViewById<TextView>(R.id.popup_next).text =
            next?.let { ctx.getString(R.string.widget_next, it) } ?: "—"

        // Lecturas del dispositivo (reales)
        card.findViewById<TextView>(R.id.popup_temp).text =
            if (snapshot.tempTenths > 0)
                String.format(Locale.getDefault(), "%.1f °C", snapshot.tempTenths / 10.0)
            else "—"
        card.findViewById<TextView>(R.id.popup_voltage).text =
            if (voltageMv > 0)
                String.format(Locale.getDefault(), "%.1f V", voltageMv / 1000.0)
            else "—"
        card.findViewById<TextView>(R.id.popup_current).text =
            if (microAmps != 0L && microAmps != Long.MIN_VALUE)
                String.format(Locale.getDefault(), "%.1f A", kotlin.math.abs(microAmps) / 1000000.0)
            else "—"

        // Sesión en curso (datos reales del historial)
        val session = SessionTracker.currentSession(ctx, level)
        card.findViewById<TextView>(R.id.popup_session).text =
            session?.let { ctx.getString(R.string.eta_minutes, it.minutes) } ?: "—"
        card.findViewById<TextView>(R.id.popup_start).text =
            session?.let { "${it.startPct}%" } ?: "—"
        card.findViewById<TextView>(R.id.popup_pp).text =
            session?.let { "+${it.points} pp" } ?: "—"

        // Acciones
        card.findViewById<TextView>(R.id.popup_close).setOnClickListener { dismiss() }
        card.findViewById<TextView>(R.id.popup_see).setOnClickListener {
            dismiss()
            ctx.startActivity(
                Intent(ctx, ChargingActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    private fun shortSource(ctx: Context, plugged: Int): String = when {
        plugged and BatteryManager.BATTERY_PLUGGED_AC != 0 ->
            ctx.getString(R.string.source_ac)
        plugged and BatteryManager.BATTERY_PLUGGED_USB != 0 ->
            ctx.getString(R.string.source_usb)
        plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 ->
            ctx.getString(R.string.source_wireless)
        plugged != 0 -> ctx.getString(R.string.source_dock)
        else -> ctx.getString(R.string.source_none)
    }

    private const val AUTO_DISMISS_MS = 20_000L
}
