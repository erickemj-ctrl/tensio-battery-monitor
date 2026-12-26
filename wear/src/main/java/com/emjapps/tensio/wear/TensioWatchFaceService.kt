// TENSIO Wear — base común de las esferas (Wear OS / Galaxy Watch 4)
// Cada esfera extiende BaseFaceService + FaceRenderer. Geometría de
// referencia del kit: lienzo 450×450, centro (225,225).
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.view.SurfaceHolder
import androidx.wear.watchface.CanvasType
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.DrawMode
import androidx.wear.watchface.Renderer
import androidx.wear.watchface.WatchFace
import androidx.wear.watchface.WatchFaceService
import androidx.wear.watchface.WatchFaceType
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository

/** Servicio base: conecta los datos compartidos y crea el renderer. */
abstract class BaseFaceService : WatchFaceService() {

    protected abstract fun createRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer

    private var renderer: FaceRenderer? = null
    private val onUpdated: () -> Unit = { renderer?.invalidate() }

    /** Ticks de la batería del RELOJ: vigilan batería baja y dato móvil antiguo. */
    private val watchBatteryReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: android.content.Context, intent: android.content.Intent?) {
            FaceAlert.onWatchTick(context)
        }
    }

    override fun onCreate() {
        super.onCreate()
        FaceData.attach(applicationContext, onUpdated)
        runCatching {
            registerReceiver(
                watchBatteryReceiver,
                android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED)
            )
        }
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(watchBatteryReceiver) }
        FaceData.detach(onUpdated)
        super.onDestroy()
    }

    override suspend fun createWatchFace(
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): WatchFace {
        val r = createRenderer(
            this, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
        )
        renderer = r
        return WatchFace(WatchFaceType.ANALOG, r)
    }
}

/** Renderer base: fondo, escala 450×450 y modo AOD. */
abstract class FaceRenderer(
    protected val context: Context,
    surfaceHolder: SurfaceHolder,
    watchState: WatchState,
    complicationSlotsManager: ComplicationSlotsManager,
    currentUserStyleRepository: CurrentUserStyleRepository,
    frameDelayMs: Long = 1000L
) : Renderer.CanvasRenderer2<FaceRenderer.SharedAssets>(
    surfaceHolder,
    currentUserStyleRepository,
    watchState,
    CanvasType.HARDWARE,
    frameDelayMs,
    /* clearWithBackgroundTintBeforeRenderingHighlightLayer = */ true
) {

    class SharedAssets : Renderer.SharedAssets {
        override fun onDestroy() {}
    }

    override suspend fun createSharedAssets(): SharedAssets = SharedAssets()

    private val bgPaint = Paint().apply { color = FaceStyle.BLACK }

    override fun render(
        canvas: Canvas,
        bounds: Rect,
        zonedDateTime: java.time.ZonedDateTime,
        sharedAssets: SharedAssets
    ) {
        canvas.drawRect(bounds, bgPaint)
        val c = FaceStyle.Ctx(canvas, bounds, zonedDateTime)
        val ambient = renderParameters.drawMode == DrawMode.AMBIENT ||
            renderParameters.drawMode == DrawMode.MUTE
        if (ambient) drawAod(c) else drawNormal(c)
        // Popup de alerta nativo (sobre cualquier esfera)
        FaceAlert.active?.let { drawAlertOverlay(c, it) }
    }

    override fun renderHighlightLayer(
        canvas: Canvas,
        bounds: Rect,
        zonedDateTime: java.time.ZonedDateTime,
        sharedAssets: SharedAssets
    ) {
        // Sin capa de resaltado
    }

    protected abstract fun drawNormal(c: FaceStyle.Ctx)
    protected abstract fun drawAod(c: FaceStyle.Ctx)

    /**
     * Alerta inteligente a pantalla completa (TENSIO_Wear_Smart_Alerts):
     * bisel con ticks + arco de progreso por evento, jerarquía
     * dispositivo→valor→título→detalle→icono y fluido decorativo.
     * Los datos son reales; la ETA se omite si no existe.
     * Con el paquete «Signature» se usa el render premium.
     */
    private fun drawAlertOverlay(c: FaceStyle.Ctx, alert: FaceAlert.Alert) {
        val style = FaceData.phone?.alertStyle ?: "classic"
        if (style == "signature") {
            SignatureAlerts.draw(context, c, alert)
        } else {
            SmartAlertRenderer.draw(context, c, alert)
        }
    }

    // ---------- helpers compartidos ----------

    protected fun strokePaint(width: Float, color: Int, cap: Paint.Cap = Paint.Cap.BUTT, alpha: Int = 255): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = width
            this.color = color
            this.alpha = alpha
            strokeCap = cap
        }

    protected fun fillPaint(color: Int, alpha: Int = 255): Paint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            this.color = color
            this.alpha = alpha
        }

    /** Manecillas analógicas (desde 12 en sentido horario). */
    protected fun drawHands(
        c: FaceStyle.Ctx,
        hourLen: Float, hourW: Float, hourColor: Int,
        minLen: Float, minW: Float, minColor: Int,
        pivotRadius: Float, pivotColor: Int, hollowPivot: Boolean
    ) {
        val hour = c.zdt.hour
        val minute = c.zdt.minute
        val hourAngle = Math.toRadians((hour % 12 * 30 + minute * 0.5 - 90).toDouble())
        val minAngle = Math.toRadians((minute * 6 - 90).toDouble())
        val hp = strokePaint(c.px(hourW), hourColor, Paint.Cap.ROUND)
        c.canvas.drawLine(
            c.cx, c.cy,
            c.cx + c.px(hourLen) * Math.cos(hourAngle).toFloat(),
            c.cy + c.px(hourLen) * Math.sin(hourAngle).toFloat(),
            hp
        )
        val mp = strokePaint(c.px(minW), minColor, Paint.Cap.ROUND)
        c.canvas.drawLine(
            c.cx, c.cy,
            c.cx + c.px(minLen) * Math.cos(minAngle).toFloat(),
            c.cy + c.px(minLen) * Math.sin(minAngle).toFloat(),
            mp
        )
        if (hollowPivot) {
            c.canvas.drawCircle(c.cx, c.cy, c.px(pivotRadius), strokePaint(c.px(2f), pivotColor, Paint.Cap.ROUND))
        } else {
            c.canvas.drawCircle(c.cx, c.cy, c.px(pivotRadius), fillPaint(pivotColor))
        }
    }

    /** Hora digital local en formato compacto («10:08» / «9:07»), sin sufijo. */
    protected fun timeText(c: FaceStyle.Ctx): String {
        val is24 = android.text.format.DateFormat.is24HourFormat(context)
        val fmt = java.text.SimpleDateFormat(
            if (is24) "HH:mm" else "h:mm",
            java.util.Locale.getDefault()
        )
        return fmt.format(java.util.Date.from(c.zdt.toInstant()))
    }
}
