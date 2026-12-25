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

    override fun onCreate() {
        super.onCreate()
        FaceData.attach(applicationContext, onUpdated)
    }

    override fun onDestroy() {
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
    currentUserStyleRepository: CurrentUserStyleRepository
) : Renderer.CanvasRenderer2<FaceRenderer.SharedAssets>(
    surfaceHolder,
    currentUserStyleRepository,
    watchState,
    CanvasType.HARDWARE,
    /* interactiveDrawModeUpdateDelayMillis = */ 1000L,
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
     * Popup de alerta TENSIO sobre la esfera (hermano del popup del móvil):
     * fondo atenuado, tarjeta champagne y color semántico. Se dibuja en
     * cualquier esfera y en ambos modos.
     */
    private fun drawAlertOverlay(c: FaceStyle.Ctx, alert: FaceAlert.Alert) {
        val canvas = c.canvas
        // Atenuar el fondo
        canvas.drawRect(c.bounds, fillPaint(FaceStyle.BLACK, 150))

        // Tarjeta
        val rect = android.graphics.RectF(c.X(42f), c.Y(120f), c.X(408f), c.Y(392f))
        canvas.drawRoundRect(rect, c.px(38f), c.px(38f), fillPaint(FaceStyle.PANEL))
        canvas.drawRoundRect(rect, c.px(38f), c.px(38f), strokePaint(c.px(1.5f), FaceStyle.CHAMPAGNE))

        // Kicker
        canvas.drawText(
            context.getString(R.string.alert_kicker),
            c.X(225f), c.Y(172f),
            FaceStyle.textPaint(c.px(19f), FaceStyle.CHAMPAGNE, 3f / 19f)
        )

        // Porcentaje grande (semántico)
        val color = FaceStyle.semantic(alert.percent)
        canvas.drawText(
            "${alert.percent}%", c.X(225f), c.Y(252f),
            FaceStyle.textPaint(c.px(66f), color)
        )

        // Texto del aviso (con ajuste de línea)
        val text = when (alert.type) {
            "FULL" -> context.getString(R.string.alert_full)
            "TEMP" -> context.getString(
                R.string.alert_temp,
                String.format(java.util.Locale.US, "%.1f°C", alert.value / 10f)
            )
            "PLUGGED" -> context.getString(R.string.alert_plugged)
            "UNPLUGGED" -> context.getString(R.string.alert_unplugged)
            else -> context.getString(R.string.alert_level, alert.value)
        }
        val tp = android.text.TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = FaceStyle.TYPE
            textSize = c.px(21f)
            this.color = FaceStyle.WHITE
            textAlign = Paint.Align.CENTER
        }
        val layout = android.text.StaticLayout.Builder
            .obtain(text, 0, text.length, tp, c.px(300f).toInt())
            .setMaxLines(3)
            .setAlignment(android.text.Layout.Alignment.ALIGN_CENTER)
            .build()
        canvas.save()
        canvas.translate(c.X(75f), c.Y(278f))
        layout.draw(canvas)
        canvas.restore()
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
