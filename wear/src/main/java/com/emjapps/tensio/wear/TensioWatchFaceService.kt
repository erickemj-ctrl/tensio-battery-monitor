// TENSIO Battery Monitor — esfera «TENSIO Dial» (Wear OS / Galaxy Watch 4)
// Render propio en Canvas con el ADN visual de la app: AMOLED negro,
// anillo semántico de la batería del móvil, tipografía ligera y acentos
// champagne. Datos reales del móvil vía Data Layer local (sin Internet).
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.os.BatteryManager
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
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class TensioWatchFaceService : WatchFaceService() {

    private lateinit var repository: PhoneBatteryRepository
    private var renderer: TensioRenderer? = null

    override fun onCreate() {
        super.onCreate()
        repository = PhoneBatteryRepository(applicationContext) {
            renderer?.invalidate()
        }
        repository.start()
    }

    override fun onDestroy() {
        repository.stop()
        super.onDestroy()
    }

    override suspend fun createWatchFace(
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): WatchFace {
        val r = TensioRenderer(
            this,
            surfaceHolder,
            watchState,
            complicationSlotsManager,
            currentUserStyleRepository,
            repository
        )
        renderer = r
        return WatchFace(WatchFaceType.ANALOG, r)
    }

    // ----------------------------------------------------------

    private class TensioRenderer(
        private val context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository,
        private val repository: PhoneBatteryRepository
    ) : Renderer.CanvasRenderer2<TensioRenderer.SharedAssets>(
        surfaceHolder,
        currentUserStyleRepository,
        watchState,
        CanvasType.HARDWARE,
        /* interactiveDrawModeUpdateDelayMillis = */ 250L,
        /* clearWithBackgroundTintBeforeRenderingHighlightLayer = */ true
    ) {

        class SharedAssets : Renderer.SharedAssets {
            override fun onDestroy() {}
        }

        override suspend fun createSharedAssets(): SharedAssets = SharedAssets()

        // --- identidad TENSIO ---
        private val typeLight: Typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        private val typeNormal: Typeface = Typeface.create("sans-serif", Typeface.NORMAL)

        private val paintBg = Paint().apply { color = Color.BLACK }
        private val paintTrack = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = TRACK
        }
        private val paintArc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        private val paintGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        private val paintTick = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            color = CHAMPAGNE
        }
        private val paintTime = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = typeLight
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
        }
        private val paintDate = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = typeNormal
            color = MUTED
            textAlign = Paint.Align.CENTER
        }
        private val paintLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = typeNormal
            color = CHAMPAGNE
            textAlign = Paint.Align.CENTER
        }
        private val paintValue = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = typeLight
            textAlign = Paint.Align.CENTER
        }
        private val paintMeta = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = typeNormal
            color = MUTED
            textAlign = Paint.Align.CENTER
        }

        private val timeFormat = android.text.format.DateFormat.getTimeFormat(context)
        private val dateFormat =
            DateTimeFormatter.ofPattern("EEE d MMM", Locale.getDefault())

        override fun render(
            canvas: Canvas,
            bounds: Rect,
            zonedDateTime: ZonedDateTime,
            sharedAssets: SharedAssets
        ) {
            // Modo ambiente/AOD: dibujo tenue y minimalista
            val ambient = renderParameters.drawMode == DrawMode.AMBIENT ||
                renderParameters.drawMode == DrawMode.MUTE

            canvas.drawRect(bounds, paintBg)

            val s = minOf(bounds.width(), bounds.height()).toFloat()
            val cx = bounds.exactCenterX()
            val cy = bounds.exactCenterY()

            val phone = repository.latest
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = semanticColor(level)

            // --- anillo exterior (batería del móvil) ---
            val ringRadius = s * 0.400f
            paintTrack.strokeWidth = s * 0.028f
            paintTrack.alpha = if (ambient) 60 else 255
            canvas.drawCircle(cx, cy, ringRadius, paintTrack)

            if (level in 0..100) {
                val sweep = level * 3.6f
                paintArc.strokeWidth = s * 0.028f
                paintArc.color = color
                paintArc.alpha = if (ambient) 140 else 255
                if (!ambient) {
                    paintGlow.strokeWidth = s * 0.075f
                    paintGlow.color = color
                    paintGlow.alpha = 46
                    canvas.drawArc(
                        cx - ringRadius, cy - ringRadius, cx + ringRadius, cy + ringRadius,
                        -90f, sweep, false, paintGlow
                    )
                }
                canvas.drawArc(
                    cx - ringRadius, cy - ringRadius, cx + ringRadius, cy + ringRadius,
                    -90f, sweep, false, paintArc
                )
            }

            // --- esfera: 12 marcas champagne ---
            if (!ambient) {
                paintTick.strokeWidth = s * 0.005f
                paintTick.alpha = 110
                val rIn = s * 0.345f
                val rOut = s * 0.365f
                for (i in 0 until 12) {
                    val a = Math.toRadians((i * 30 - 90).toDouble())
                    canvas.drawLine(
                        cx + (rIn * Math.cos(a)).toFloat(),
                        cy + (rIn * Math.sin(a)).toFloat(),
                        cx + (rOut * Math.cos(a)).toFloat(),
                        cy + (rOut * Math.sin(a)).toFloat(),
                        paintTick
                    )
                }
            }

            // --- reloj: hora ---
            paintTime.textSize = s * 0.170f
            paintTime.letterSpacing = 0.06f
            paintTime.color = if (ambient) Color.rgb(138, 144, 150) else Color.WHITE
            val timeText = timeFormat.format(java.util.Date.from(zonedDateTime.toInstant()))
            canvas.drawText(timeText, cx, cy + s * 0.020f, paintTime)

            // --- fecha ---
            if (!ambient) {
                paintDate.textSize = s * 0.042f
                paintDate.letterSpacing = 0.16f
                val dateText = dateFormat.format(zonedDateTime).uppercase(Locale.getDefault())
                canvas.drawText(dateText, cx, cy + s * 0.105f, paintDate)
            }

            // --- batería del móvil (abajo) ---
            if (!ambient) {
                paintLabel.textSize = s * 0.030f
                paintLabel.letterSpacing = 0.30f
                val label = when {
                    phone == null -> context.getString(R.string.label_no_data)
                    charging -> context.getString(R.string.label_charging)
                    else -> context.getString(R.string.label_phone)
                }
                canvas.drawText(label, cx, cy + s * 0.240f, paintLabel)

                paintValue.textSize = s * 0.075f
                paintValue.letterSpacing = 0.04f
                paintValue.color = if (level in 0..100) color else MUTED
                val value = if (level in 0..100) "$level%" else "--%"
                canvas.drawText(value, cx, cy + s * 0.315f, paintValue)

                if (charging) drawBolt(canvas, cx - s * 0.115f, cy + s * 0.288f, s * 0.030f)

                // --- batería del propio reloj (arriba) ---
                paintMeta.textSize = s * 0.030f
                paintMeta.letterSpacing = 0.22f
                val watchLevel = watchBattery()
                canvas.drawText(
                    "${context.getString(R.string.label_watch)} $watchLevel%",
                    cx, cy - s * 0.275f, paintMeta
                )
            }
        }

        override fun renderHighlightLayer(
            canvas: Canvas,
            bounds: Rect,
            zonedDateTime: ZonedDateTime,
            sharedAssets: SharedAssets
        ) {
            // Sin capa de resaltado: la esfera no usa complicaciones interactivas
        }

        // --- relámpago (cargando) ---
        private fun drawBolt(canvas: Canvas, x: Float, y: Float, size: Float) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = CHAMPAGNE
                style = Paint.Style.FILL
            }
            val path = android.graphics.Path().apply {
                moveTo(x + size * 0.55f, y - size)
                lineTo(x, y + size * 0.18f)
                lineTo(x + size * 0.38f, y + size * 0.18f)
                lineTo(x + size * 0.30f, y + size)
                lineTo(x + size, y - size * 0.12f)
                lineTo(x + size * 0.60f, y - size * 0.12f)
                close()
            }
            canvas.drawPath(path, p)
        }

        private fun watchBattery(): Int = try {
            val bm = context.getSystemService(BatteryManager::class.java)
            bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        } catch (e: Exception) {
            -1
        }

        private fun semanticColor(level: Int): Int = when {
            level < 0 -> MUTED
            level <= 10 -> CORAL
            level <= 20 -> AMBER
            level <= 60 -> ORANGE
            level <= 80 -> CYAN
            else -> GREEN
        }
    }

    private companion object {
        val TRACK = Color.rgb(0x28, 0x2D, 0x30)
        val CHAMPAGNE = Color.rgb(0xF2, 0xCA, 0x81)
        val MUTED = Color.rgb(0x9A, 0xA3, 0xAA)
        val CORAL = Color.rgb(0xFF, 0x5C, 0x68)
        val AMBER = Color.rgb(0xFF, 0xB5, 0x47)
        val ORANGE = Color.rgb(0xFF, 0x6B, 0x00)
        val CYAN = Color.rgb(0x29, 0xB6, 0xD8)
        val GREEN = Color.rgb(0x42, 0xD6, 0x6B)
    }
}
