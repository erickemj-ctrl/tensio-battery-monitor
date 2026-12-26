// TENSIO Wear — las 6 esferas «Reserve Edition»
// Geometría extraída de los SVG del kit TENSIO_RESERVE_EDITION
// (lienzo de referencia 450×450). Datos reales vía Data Layer local.
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.view.SurfaceHolder
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository

// ============================================================
// 01 · TENSIO Dial — analógica con anillo de batería del móvil
// ============================================================
class DialFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = DialRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    )

    private class DialRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    ) {
        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val hasData = level in 0..100
            val color = FaceStyle.fillColor(level, FaceData.phoneCharging())

            // Pista r210 · aro champagne r199
            canvas.drawCircle(c.cx, c.cy, c.px(210f), strokePaint(c.px(2f), FaceStyle.TRACK))
            canvas.drawCircle(
                c.cx, c.cy, c.px(199f),
                strokePaint(c.px(0.7f), FaceStyle.CHAMPAGNE, alpha = 66)
            )

            // Graduación: 60 marcas (mayores cada 5)
            for (i in 0 until 60) {
                val a = Math.toRadians((i * 6 - 90).toDouble())
                val cos = Math.cos(a).toFloat()
                val sin = Math.sin(a).toFloat()
                val major = i % 5 == 0
                val rIn = if (major) 184f else 191f
                val rOut = if (major) 198f else 197f
                canvas.drawLine(
                    c.cx + c.px(rIn) * cos,
                    c.cy + c.px(rIn) * sin,
                    c.cx + c.px(rOut) * cos,
                    c.cy + c.px(rOut) * sin,
                    strokePaint(
                        c.px(if (major) 3.2f else 1.1f),
                        if (major) FaceStyle.CHAMPAGNE else FaceStyle.TRACK,
                        Paint.Cap.ROUND
                    )
                )
            }

            // Anillo de nivel (grueso, exterior)
            if (hasData) {
                val r = c.px(215f)
                canvas.drawArc(
                    c.cx - r, c.cy - r, c.cx + r, c.cy + r,
                    -90f, level * 3.6f, false,
                    strokePaint(c.px(11f), color, Paint.Cap.ROUND)
                )
            }

            // Índices 12/3/9
            val tp = FaceStyle.textPaint(c.px(21f), FaceStyle.WHITE, 1f / 21f)
            canvas.drawText("12", c.X(225f), c.Y(63f), tp)
            canvas.drawText("3", c.X(394f), c.Y(232f), tp)
            canvas.drawText("9", c.X(56f), c.Y(232f), tp)

            // Monograma + fecha
            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(70f), c.px(36f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(159f),
                FaceStyle.textPaint(c.px(16f), FaceStyle.MUTED, 2.5f / 16f)
            )

            // Manecillas
            drawHands(c, 110f, 7f, FaceStyle.WHITE, 152f, 4f, FaceStyle.CHAMPAGNE, 8f, FaceStyle.CHAMPAGNE, true)

            // Divisor + valores MÓVIL / RELOJ
            canvas.drawLine(
                c.X(225f), c.Y(296f), c.X(225f), c.Y(364f),
                strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, alpha = 148)
            )
            val label = FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f)
            val value = FaceStyle.textPaint(c.px(33f), color, -0.4f / 33f)
            canvas.drawText(context.getString(R.string.label_phone), c.X(152f), c.Y(315f), label)
            canvas.drawText(FaceData.phoneValue().first, c.X(152f), c.Y(351f), value)
            canvas.drawText(context.getString(R.string.label_watch), c.X(298f), c.Y(315f), label)
            canvas.drawText(
                FaceData.watchValue(context), c.X(298f), c.Y(351f),
                FaceStyle.textPaint(c.px(33f), FaceStyle.CYAN, -0.4f / 33f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            // Índices cardinales blancos
            for (deg in intArrayOf(0, 90, 180, 270)) {
                val a = Math.toRadians((deg - 90).toDouble())
                val cos = Math.cos(a).toFloat()
                val sin = Math.sin(a).toFloat()
                canvas.drawLine(
                    c.cx + c.px(184f) * cos, c.cy + c.px(184f) * sin,
                    c.cx + c.px(198f) * cos, c.cy + c.px(198f) * sin,
                    strokePaint(c.px(2f), FaceStyle.WHITE, Paint.Cap.ROUND)
                )
            }
            drawHands(c, 110f, 5f, FaceStyle.WHITE, 152f, 3f, FaceStyle.WHITE, 8f, FaceStyle.WHITE, true)
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(159f),
                FaceStyle.textPaint(c.px(16f), FaceStyle.WHITE, 2.5f / 16f)
            )
            val (pv, level) = FaceData.phoneValue()
            val label = FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f)
            canvas.drawText(context.getString(R.string.label_phone), c.X(152f), c.Y(315f), label)
            canvas.drawText(
                pv, c.X(152f), c.Y(351f),
                FaceStyle.textPaint(c.px(30f), FaceStyle.semantic(level), -0.4f / 30f)
            )
            canvas.drawText(context.getString(R.string.label_watch), c.X(298f), c.Y(315f), label)
            canvas.drawText(
                FaceData.watchValue(context), c.X(298f), c.Y(351f),
                FaceStyle.textPaint(c.px(30f), FaceStyle.WHITE, -0.4f / 30f)
            )
        }
    }
}

// ============================================================
// 02 · TENSIO Fluid — círculo fluido con el nivel como altura
// ============================================================
class FluidFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = FluidRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    )

    private class FluidRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    ) {
        private fun drawLiquid(c: FaceStyle.Ctx, flat: Boolean) {
            val canvas = c.canvas
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            if (level !in 0..100) return
            val color = FaceStyle.fillColor(level, FaceData.phoneCharging())
            val r = c.px(174f)
            val top = c.cy - r
            val bottom = c.cy + r
            val surfaceY = bottom - (level / 100f) * (2 * r)

            val clip = Path().apply { addCircle(c.cx, c.cy, r, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clip)

            if (flat) {
                canvas.drawRect(c.cx - r, surfaceY, c.cx + r, bottom, fillPaint(color, 70))
            } else {
                val g2 = LinearGradient(
                    0f, surfaceY, 0f, bottom,
                    android.graphics.Color.argb(60, android.graphics.Color.red(color), android.graphics.Color.green(color), android.graphics.Color.blue(color)),
                    android.graphics.Color.argb(16, android.graphics.Color.red(color), android.graphics.Color.green(color), android.graphics.Color.blue(color)),
                    Shader.TileMode.CLAMP
                )
                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = g2 }
                canvas.drawRect(c.cx - r, surfaceY, c.cx + r, bottom, fill)

                // Ondas vectoriales (fase ligada a los minutos) — 3 líneas finas
                val phase = (c.zdt.second + c.zdt.minute * 60) / 20f
                for (wave in 0..2) {
                    val amp = c.px(when (wave) { 0 -> 9f; 1 -> 5f; else -> 7f })
                    val path = Path()
                    path.moveTo(c.cx - r, surfaceY)
                    var x = -r
                    while (x <= r) {
                        val y = surfaceY + amp * Math.sin((x / c.px(110f) + phase + wave * 1.7f + if (wave == 2) 0.6f else 0f) * Math.PI).toFloat()
                        path.lineTo(c.cx + x, y)
                        x += c.px(6f)
                    }
                    canvas.drawPath(
                        path,
                        strokePaint(c.px(when (wave) { 0 -> 2.2f; 1 -> 1.2f; else -> 1f }), color, Paint.Cap.ROUND, when (wave) { 0 -> 255; 1 -> 150; else -> 90 })
                    )
                }
            }
            canvas.restore()
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            canvas.drawCircle(c.cx, c.cy, c.px(188f), strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, alpha = 163))
            canvas.drawCircle(c.cx, c.cy, c.px(180f), strokePaint(c.px(1.2f), FaceStyle.TRACK))
            drawLiquid(c, flat = false)

            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(57f), c.px(36f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(122f),
                FaceStyle.textPaint(c.px(16f), FaceStyle.MUTED, 2.2f / 16f)
            )
            canvas.drawText(
                timeText(c), c.X(225f), c.Y(230f),
                FaceStyle.textPaint(c.px(78f), FaceStyle.WHITE, 1.5f / 78f)
            )
            canvas.drawText(
                context.getString(R.string.label_phone), c.X(225f), c.Y(270f),
                FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 2.2f / 15f)
            )
            val (pv, level) = FaceData.phoneValue()
            val phone = FaceData.phone
            val color = if (FaceData.phoneCharging()) FaceStyle.GREEN else FaceStyle.semantic(level)
            canvas.drawText(pv, c.X(225f), c.Y(315f), FaceStyle.textPaint(c.px(46f), color, -0.6f / 46f))
            canvas.drawLine(
                c.X(182f), c.Y(334f), c.X(268f), c.Y(334f),
                strokePaint(c.px(0.8f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 158)
            )
            canvas.drawText(
                "${context.getString(R.string.label_watch)} ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(365f),
                FaceStyle.textPaint(c.px(20f), FaceStyle.WHITE, 1.1f / 20f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            drawLiquid(c, flat = true)
            val (pv, level) = FaceData.phoneValue()
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(122f),
                FaceStyle.textPaint(c.px(16f), FaceStyle.WHITE, 2.2f / 16f)
            )
            canvas.drawText(
                timeText(c), c.X(225f), c.Y(230f),
                FaceStyle.textPaint(c.px(78f), FaceStyle.WHITE, 1.5f / 78f)
            )
            canvas.drawText(
                context.getString(R.string.label_phone), c.X(225f), c.Y(270f),
                FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 2.2f / 15f)
            )
            canvas.drawText(
                pv, c.X(225f), c.Y(315f),
                FaceStyle.textPaint(c.px(46f), FaceStyle.semantic(level), -0.6f / 46f)
            )
            canvas.drawText(
                "${context.getString(R.string.label_watch)} ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(365f),
                FaceStyle.textPaint(c.px(20f), FaceStyle.WHITE, 1.1f / 20f)
            )
        }
    }
}

// ============================================================
// 03 · TENSIO Capsule — hora apilada + cápsula de nivel
// ============================================================
class CapsuleFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = CapsuleRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    )

    private class CapsuleRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    ) {
        private fun drawCapsule(c: FaceStyle.Ctx, flat: Boolean) {
            val canvas = c.canvas
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val color = FaceStyle.fillColor(level, FaceData.phoneCharging())

            // Tapa superior
            canvas.drawRoundRect(
                c.X(268f), c.Y(132f), c.X(312f), c.Y(139f),
                c.px(3f), c.px(3f), fillPaint(FaceStyle.TRACK)
            )
            // Cuerpo + interior
            canvas.drawRoundRect(
                c.X(249f), c.Y(145f), c.X(331f), c.Y(306f),
                c.px(29f), c.px(29f), fillPaint(FaceStyle.PANEL)
            )
            canvas.drawRoundRect(
                c.X(249f), c.Y(145f), c.X(331f), c.Y(306f),
                c.px(29f), c.px(29f), strokePaint(c.px(1.2f), FaceStyle.CHAMPAGNE)
            )
            canvas.drawRoundRect(
                c.X(257f), c.Y(153f), c.X(323f), c.Y(298f),
                c.px(23f), c.px(23f), fillPaint(FaceStyle.PANEL2)
            )
            // Relleno de nivel (altura)
            if (level in 0..100) {
                val h = c.px(145f) * level / 100f
                val top = c.Y(298f) - h
                canvas.drawRoundRect(
                    c.X(257f), top, c.X(323f), c.Y(298f),
                    c.px(23f), c.px(23f), fillPaint(color, if (flat) 90 else 224)
                )
                canvas.drawLine(
                    c.X(266f), top, c.X(313f), top,
                    strokePaint(c.px(2f), color, Paint.Cap.ROUND)
                )
            }
            // Ticks laterales
            for (y in floatArrayOf(154f, 190f, 226f, 262f, 298f)) {
                val len = if (y == 154f || y == 298f) 350f else 347f
                canvas.drawLine(
                    c.X(343f), c.Y(y), c.X(len), c.Y(y),
                    strokePaint(c.px(1.4f), FaceStyle.TRACK, Paint.Cap.ROUND)
                )
            }
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(50f), c.px(36f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(114f),
                FaceStyle.textPaint(c.px(16f), FaceStyle.MUTED, 2.4f / 16f)
            )
            // Hora apilada (2 dígitos por línea, como el diseño)
            val tt = timeText(c)
            val parts = tt.split(":")
            val h = parts.getOrElse(0) { "00" }.padStart(2, '0')
            val m = parts.getOrElse(1) { "00" }
            val bigTime = FaceStyle.textPaint(c.px(93f), FaceStyle.WHITE, -1f / 93f)
            canvas.drawText(h, c.X(136f), c.Y(209f), bigTime)
            canvas.drawText(m, c.X(136f), c.Y(306f), bigTime)

            canvas.drawLine(
                c.X(216f), c.Y(142f), c.X(216f), c.Y(316f),
                strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 148)
            )
            drawCapsule(c, flat = false)

            val (pv, level) = FaceData.phoneValue()
            val phone = FaceData.phone
            val color = if (FaceData.phoneCharging()) FaceStyle.GREEN else FaceStyle.semantic(level)
            canvas.drawText(pv, c.X(290f), c.Y(339f), FaceStyle.textPaint(c.px(33f), color, -0.4f / 33f))
            canvas.drawText(
                context.getString(R.string.label_phone), c.X(290f), c.Y(360f),
                FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.7f / 15f)
            )
            canvas.drawLine(
                c.X(159f), c.Y(373f), c.X(291f), c.Y(373f),
                strokePaint(c.px(1f), FaceStyle.TRACK)
            )
            canvas.drawText(
                "${context.getString(R.string.label_watch)} ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(399f),
                FaceStyle.textPaint(c.px(20f), FaceStyle.WHITE, 1f / 20f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(114f),
                FaceStyle.textPaint(c.px(16f), FaceStyle.WHITE, 2.4f / 16f)
            )
            val parts = timeText(c).split(":")
            val bigTime = FaceStyle.textPaint(c.px(93f), FaceStyle.WHITE, -1f / 93f)
            canvas.drawText(parts.getOrElse(0) { "00" }.padStart(2, '0'), c.X(136f), c.Y(209f), bigTime)
            canvas.drawText(parts.getOrElse(1) { "00" }, c.X(136f), c.Y(306f), bigTime)
            drawCapsule(c, flat = true)
            val (pv, level) = FaceData.phoneValue()
            canvas.drawText(pv, c.X(290f), c.Y(339f), FaceStyle.textPaint(c.px(33f), FaceStyle.semantic(level), -0.4f / 33f))
            canvas.drawText(
                context.getString(R.string.label_phone), c.X(290f), c.Y(360f),
                FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.7f / 15f)
            )
            canvas.drawText(
                "${context.getString(R.string.label_watch)} ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(399f),
                FaceStyle.textPaint(c.px(20f), FaceStyle.WHITE, 1f / 20f)
            )
        }
    }
}

// ============================================================
// 04 · TENSIO Segments — anillo segmentado de nivel
// ============================================================
class SegmentsFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = SegmentsRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    )

    private class SegmentsRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    ) {
        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val color = FaceStyle.fillColor(level, FaceData.phoneCharging())

            canvas.drawCircle(c.cx, c.cy, c.px(188f), strokePaint(c.px(0.8f), FaceStyle.CHAMPAGNE, alpha = 107))
            // 12 ticks champagne
            for (i in 0 until 12) {
                val a = Math.toRadians((i * 30 - 90).toDouble())
                val cos = Math.cos(a).toFloat()
                val sin = Math.sin(a).toFloat()
                canvas.drawLine(
                    c.cx + c.px(176f) * cos, c.cy + c.px(176f) * sin,
                    c.cx + c.px(184f) * cos, c.cy + c.px(184f) * sin,
                    strokePaint(c.px(1.6f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 204)
                )
            }
            // Anillo segmentado: 24 dashes (12° + 3° de hueco)
            val r = c.px(213f)
            for (i in 0 until 24) {
                val start = -90f + i * 15f + 1.5f
                val on = level in 0..100 && (i * 15f + 7.5f) < level * 3.6f
                canvas.drawArc(
                    c.cx - r, c.cy - r, c.cx + r, c.cy + r,
                    start, 12f, false,
                    strokePaint(c.px(11f), if (on) color else FaceStyle.TRACK, Paint.Cap.ROUND)
                )
            }

            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(70f), c.px(36f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(138f),
                FaceStyle.textPaint(c.px(16f), FaceStyle.MUTED, 2.3f / 16f)
            )
            canvas.drawText(
                timeText(c), c.X(225f), c.Y(235f),
                FaceStyle.textPaint(c.px(80f), FaceStyle.WHITE, 1.5f / 80f)
            )
            canvas.drawLine(
                c.X(105f), c.Y(263f), c.X(345f), c.Y(263f),
                strokePaint(c.px(1f), FaceStyle.TRACK)
            )
            val label = FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f)
            canvas.drawText(context.getString(R.string.label_phone), c.X(147f), c.Y(298f), label)
            canvas.drawText(context.getString(R.string.label_watch), c.X(303f), c.Y(298f), label)
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (FaceData.phoneCharging()) FaceStyle.GREEN else FaceStyle.semantic(lv)
            canvas.drawText(pv, c.X(147f), c.Y(334f), FaceStyle.textPaint(c.px(35f), vColor, -0.4f / 35f))
            canvas.drawText(
                FaceData.watchValue(context), c.X(303f), c.Y(334f),
                FaceStyle.textPaint(c.px(35f), FaceStyle.CYAN, -0.4f / 35f)
            )
            // Barras de progreso
            drawBar(c, 110f, 184f, 352f, if (lv in 0..100) lv else 0, vColor)
            drawBar(c, 266f, 340f, 352f, FaceData.watchBattery(context).coerceIn(0, 100), FaceStyle.CYAN)
        }

        private fun drawBar(c: FaceStyle.Ctx, x1: Float, x2: Float, y: Float, pct: Int, color: Int) {
            val canvas = c.canvas
            canvas.drawLine(
                c.X(x1), c.Y(y), c.X(x2), c.Y(y),
                strokePaint(c.px(4f), FaceStyle.TRACK, Paint.Cap.ROUND)
            )
            val xf = x1 + (x2 - x1) * pct / 100f
            if (pct > 0) {
                canvas.drawLine(
                    c.X(x1), c.Y(y), c.X(xf), c.Y(y),
                    strokePaint(c.px(4f), color, Paint.Cap.ROUND)
                )
            }
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(70f), c.px(36f), fillPaint(FaceStyle.WHITE))
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(138f),
                FaceStyle.textPaint(c.px(16f), FaceStyle.WHITE, 2.3f / 16f)
            )
            canvas.drawText(
                timeText(c), c.X(225f), c.Y(235f),
                FaceStyle.textPaint(c.px(80f), FaceStyle.WHITE, 1.5f / 80f)
            )
            val (pv, lv) = FaceData.phoneValue()
            val label = FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f)
            canvas.drawText(context.getString(R.string.label_phone), c.X(147f), c.Y(298f), label)
            canvas.drawText(context.getString(R.string.label_watch), c.X(303f), c.Y(298f), label)
            canvas.drawText(pv, c.X(147f), c.Y(334f), FaceStyle.textPaint(c.px(35f), FaceStyle.semantic(lv), -0.4f / 35f))
            canvas.drawText(
                FaceData.watchValue(context), c.X(303f), c.Y(334f),
                FaceStyle.textPaint(c.px(35f), FaceStyle.WHITE, -0.4f / 35f)
            )
        }
    }
}

// ============================================================
// 05 · TENSIO Minimal — hora grande + píldora de nivel
// ============================================================
class MinimalFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = MinimalRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    )

    private class MinimalRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    ) {
        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(85f), c.px(36f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(151f),
                FaceStyle.textPaint(c.px(18f), FaceStyle.MUTED, 2.7f / 18f)
            )
            canvas.drawText(
                timeText(c), c.X(225f), c.Y(254f),
                FaceStyle.textPaint(c.px(97f), FaceStyle.WHITE, -0.4f / 97f)
            )
            // Píldora
            canvas.drawRoundRect(
                c.X(108f), c.Y(286f), c.X(342f), c.Y(334f),
                c.px(24f), c.px(24f), fillPaint(FaceStyle.PANEL)
            )
            canvas.drawRoundRect(
                c.X(108f), c.Y(286f), c.X(342f), c.Y(334f),
                c.px(24f), c.px(24f), strokePaint(c.px(1f), FaceStyle.TRACK)
            )
            val (pv, lv) = FaceData.phoneValue()
            val phone = FaceData.phone
            val color = if (FaceData.phoneCharging()) FaceStyle.GREEN else FaceStyle.semantic(lv)
            canvas.drawCircle(c.X(128f), c.Y(310f), c.px(3.8f), fillPaint(color))
            canvas.drawText(
                context.getString(R.string.label_phone), c.X(146f), c.Y(316f),
                FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.8f / 15f, Paint.Align.LEFT)
            )
            canvas.drawText(
                pv, c.X(323f), c.Y(322f),
                FaceStyle.textPaint(c.px(32f), color, 0f, Paint.Align.RIGHT)
            )
            canvas.drawText(
                "${context.getString(R.string.label_watch)} ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(370f),
                FaceStyle.textPaint(c.px(19f), FaceStyle.WHITE, 1.8f / 19f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(151f),
                FaceStyle.textPaint(c.px(18f), FaceStyle.WHITE, 2.7f / 18f)
            )
            canvas.drawText(
                timeText(c), c.X(225f), c.Y(254f),
                FaceStyle.textPaint(c.px(97f), FaceStyle.WHITE, -0.4f / 97f)
            )
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(
                "${context.getString(R.string.label_phone)} $pv", c.X(225f), c.Y(316f),
                FaceStyle.textPaint(c.px(22f), FaceStyle.semantic(lv), 1f / 22f)
            )
            canvas.drawText(
                "${context.getString(R.string.label_watch)} ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(370f),
                FaceStyle.textPaint(c.px(19f), FaceStyle.WHITE, 1.8f / 19f)
            )
        }
    }
}

// ============================================================
// 06 · TENSIO Data — panel de datos (móvil, reloj, ETA, temperatura)
// ============================================================
class DataFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = DataRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    )

    private class DataRenderer(
        context: Context,
        surfaceHolder: SurfaceHolder,
        watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(
        context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository
    ) {
        private fun card(c: FaceStyle.Ctx, x1: Float, y1: Float, x2: Float, y2: Float) {
            c.canvas.drawRoundRect(
                c.X(x1), c.Y(y1), c.X(x2), c.Y(y2),
                c.px(14f), c.px(14f), fillPaint(FaceStyle.PANEL)
            )
            c.canvas.drawRoundRect(
                c.X(x1), c.Y(y1), c.X(x2), c.Y(y2),
                c.px(14f), c.px(14f), strokePaint(c.px(1f), FaceStyle.TRACK)
            )
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val phone = FaceData.phone
            val charging = FaceData.phoneCharging()
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)

            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(52f), c.px(36f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawText(
                timeText(c), c.X(225f), c.Y(153f),
                FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1.3f / 72f)
            )
            // Fila de estado de carga
            if (charging) {
                val bolt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = FaceStyle.GREEN; style = Paint.Style.FILL }
                val p = Path().apply {
                    moveTo(c.X(183f), c.Y(170f))
                    lineTo(c.X(171f), c.Y(186f))
                    lineTo(c.X(179f), c.Y(186f))
                    lineTo(c.X(175f), c.Y(197f))
                    lineTo(c.X(189f), c.Y(179f))
                    lineTo(c.X(181f), c.Y(179f))
                    close()
                }
                canvas.drawPath(p, bolt)
            }
            canvas.drawText(
                if (charging) context.getString(R.string.label_charging) else context.getString(R.string.label_phone),
                c.X(238f), c.Y(183f),
                FaceStyle.textPaint(c.px(15f), if (charging) FaceStyle.GREEN else FaceStyle.MUTED, 2.1f / 15f)
            )

            // Tarjetas
            card(c, 65f, 207f, 220f, 275f)
            card(c, 230f, 207f, 385f, 275f)
            card(c, 85f, 285f, 220f, 353f)
            card(c, 230f, 285f, 365f, 353f)

            val label14 = FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.6f / 14f)
            val label13 = FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 0.7f / 13f)
            canvas.drawText(context.getString(R.string.label_phone), c.X(142.5f), c.Y(228f), label14)
            canvas.drawText(pv, c.X(142.5f), c.Y(261f), FaceStyle.textPaint(c.px(33f), vColor))
            canvas.drawText(context.getString(R.string.label_watch), c.X(307.5f), c.Y(228f), label14)
            canvas.drawText(
                FaceData.watchValue(context), c.X(307.5f), c.Y(261f),
                FaceStyle.textPaint(c.px(33f), FaceStyle.CYAN)
            )
            val etaTarget = phone?.etaTarget ?: -1
            canvas.drawText(
                if (etaTarget > 0) context.getString(R.string.label_eta, etaTarget)
                else context.getString(R.string.label_eta_generic),
                c.X(152.5f), c.Y(307f), label13
            )
            val eta = phone?.etaMin ?: -1
            canvas.drawText(
                if (eta > 0) "$eta min" else "—",
                c.X(152.5f), c.Y(338f),
                FaceStyle.textPaint(c.px(26f), FaceStyle.CHAMPAGNE)
            )
            canvas.drawText(context.getString(R.string.label_temp), c.X(297.5f), c.Y(307f), label13)
            canvas.drawText(
                FaceData.tempValue(), c.X(297.5f), c.Y(338f),
                FaceStyle.textPaint(c.px(26f), FaceStyle.WHITE)
            )
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(387f),
                FaceStyle.textPaint(c.px(17f), FaceStyle.MUTED, 2.2f / 17f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(
                timeText(c), c.X(225f), c.Y(153f),
                FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1.3f / 72f)
            )
            val label = FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f)
            canvas.drawText(context.getString(R.string.label_phone), c.X(142.5f), c.Y(228f), label)
            canvas.drawText(pv, c.X(142.5f), c.Y(261f), FaceStyle.textPaint(c.px(33f), FaceStyle.semantic(lv)))
            canvas.drawText(context.getString(R.string.label_watch), c.X(307.5f), c.Y(228f), label)
            canvas.drawText(
                FaceData.watchValue(context), c.X(307.5f), c.Y(261f),
                FaceStyle.textPaint(c.px(33f), FaceStyle.WHITE)
            )
            val label13 = FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 0.7f / 13f)
            val etaTarget2 = FaceData.phone?.etaTarget ?: -1
            canvas.drawText(
                if (etaTarget2 > 0) context.getString(R.string.label_eta, etaTarget2)
                else context.getString(R.string.label_eta_generic),
                c.X(152.5f), c.Y(307f), label13
            )
            val eta = FaceData.phone?.etaMin ?: -1
            canvas.drawText(
                if (eta > 0) "$eta min" else "—",
                c.X(152.5f), c.Y(338f),
                FaceStyle.textPaint(c.px(26f), FaceStyle.WHITE)
            )
            canvas.drawText(context.getString(R.string.label_temp), c.X(297.5f), c.Y(307f), label13)
            canvas.drawText(
                FaceData.tempValue(), c.X(297.5f), c.Y(338f),
                FaceStyle.textPaint(c.px(26f), FaceStyle.WHITE)
            )
            canvas.drawText(
                FaceStyle.dateText(c.zdt), c.X(225f), c.Y(387f),
                FaceStyle.textPaint(c.px(17f), FaceStyle.WHITE, 2.2f / 17f)
            )
        }
    }
}
