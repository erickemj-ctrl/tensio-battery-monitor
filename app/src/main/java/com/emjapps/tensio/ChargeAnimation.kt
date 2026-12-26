// TENSIO Battery Monitor — ChargeAnimation (pantalla animada al cargar)
//
// Overlay a pantalla completa (como las pantallas de carga de Xiaomi)
// que aparece al CONECTAR el cargador si el usuario la activó en
// Alertas. Estilo elegible (fluido / anillo / aurora / batería / metal /
// neón), animación real con datos honestos (% y ETA reales, «—» sin
// dato). Se cierra al tocar o automáticamente a los 30 s.
package com.emjapps.tensio

import android.content.Context
import android.graphics.PixelFormat
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout

object ChargeAnimation {

    private var showing: View? = null
    private var viewRef: ChargeAnimView? = null
    private val handler = Handler(Looper.getMainLooper())
    private val dismissRunnable = Runnable { dismiss() }

    fun show(context: Context, snapshot: BatterySnapshot, force: Boolean = false) {
        runCatching {
            if (!force && !Prefs.get(context).getBoolean(Prefs.CHARGE_ANIM, true)) return
            if (!Settings.canDrawOverlays(context)) return
            val app = LocaleHelper.apply(context.applicationContext)
            val wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager

            val etaData = etaFor(app, snapshot)
            val view = ChargeAnimView(app).apply {
                style = Prefs.get(app).getString(Prefs.CHARGE_ANIM_STYLE, "fluid") ?: "fluid"
                percent = snapshot.percent.coerceIn(0, 100)
                etaMin = etaData.first
                etaTarget = etaData.second
                charging = snapshot.plugged != 0
                full = snapshot.status == BatteryManager.BATTERY_STATUS_FULL || snapshot.percent >= 100
                setOnClickListener { dismiss() }
            }
            viewRef = view

            dismiss()
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.CENTER }

            val container = FrameLayout(app)
            container.addView(view, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
            ))
            wm.addView(container, params)
            showing = container

            // Despierta la pantalla: la animación es el canal visual principal
            runCatching {
                val pm = app.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
                val wl = pm.newWakeLock(
                    android.os.PowerManager.SCREEN_BRIGHT_WAKE_LOCK or
                        android.os.PowerManager.ACQUIRE_CAUSES_WAKEUP,
                    "tensio:chargeanim"
                )
                wl.acquire(if (closeMode(app) == "always") 30 * 60_000L else AUTO_DISMISS_MS + 2000L)
            }

            handler.removeCallbacks(dismissRunnable)
            handler.removeCallbacks(refreshRunnable)
            if (closeMode(app) == "always") {
                // Pantalla de carga persistente: datos vivos hasta que se toque
                handler.postDelayed(refreshRunnable, REFRESH_MS)
            } else {
                handler.postDelayed(dismissRunnable, closeTimeoutMs(app))
            }
        }.onFailure {
            android.util.Log.e("TensioChargeAnim", "charge animation failed", it)
        }
    }

    /** Modo de cierre elegido: "30s" | "1min" | "always" (pantalla de carga). */
    private fun closeMode(ctx: Context): String =
        Prefs.get(ctx).getString(Prefs.CHARGE_CLOSE, "30s") ?: "30s"

    private fun closeTimeoutMs(ctx: Context): Long = when (closeMode(ctx)) {
        "1min" -> 60_000L
        else -> AUTO_DISMISS_MS
    }

    /** ETA honesta hacia el próximo nivel configurado. */
    private fun etaFor(ctx: Context, snapshot: BatterySnapshot): Pair<Int, Int> {
        val level = snapshot.percent.coerceIn(0, 100)
        val charging = snapshot.plugged != 0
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
        return (eta ?: -1) to (next ?: -1)
    }

    /** Refresco de datos mientras la pantalla de carga está visible. */
    private val refreshRunnable: Runnable = Runnable {
        runCatching {
            val app = viewRef?.context ?: return@Runnable
            val sticky = app.registerReceiver(
                null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED)
            )
            val snap = if (sticky != null) BatterySnapshot.from(sticky) else null
            if (snap != null && viewRef != null) {
                val eta = etaFor(app, snap)
                viewRef!!.update(
                    snap.percent.coerceIn(0, 100), eta.first, eta.second,
                    snap.plugged != 0,
                    snap.status == BatteryManager.BATTERY_STATUS_FULL || snap.percent >= 100
                )
            }
        }
        handler.postDelayed(refreshRunnable, REFRESH_MS)
    }

    fun dismiss() {
        handler.removeCallbacks(refreshRunnable)
        runCatching {
            val v = showing ?: return
            val wm = v.context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            wm.removeView(v)
        }
        showing = null
        viewRef = null
    }

    /**
     * Vista previa breve al elegir estilo en Ajustes (ignora el
     * interruptor: es una acción explícita del usuario).
     */
    fun preview(context: Context, style: String) {
        runCatching {
            val app = LocaleHelper.apply(context.applicationContext)
            val sticky = app.registerReceiver(null, android.content.IntentFilter(
                android.content.Intent.ACTION_BATTERY_CHANGED
            )) ?: return
            val snap = BatterySnapshot.from(sticky) ?: return
            Prefs.get(app).edit().putString(Prefs.CHARGE_ANIM_STYLE, style).apply()
            show(app, snap, force = true)
            handler.removeCallbacks(dismissRunnable)
            handler.removeCallbacks(refreshRunnable)
            handler.postDelayed(dismissRunnable, PREVIEW_MS)
        }
    }

    private const val AUTO_DISMISS_MS = 30_000L
    private const val PREVIEW_MS = 5_000L
    private const val REFRESH_MS = 45_000L
}
