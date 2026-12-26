// TENSIO Wear — las 6 esferas «Atelier Edition»
// Geometría extraída de los SVG del kit TENSIO_ATELIER_EDITION
// (lienzo de referencia 450×450). Datos reales vía Data Layer local.
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.SurfaceHolder
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository

// ============================================================
// 01 · TENSIO Regent — reloj analógico + 2 subesferas de nivel
// ============================================================
class RegentFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = R(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository)

    private class R(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository) {

        private fun subDial(c: FaceStyle.Ctx, cx450: Float, cy450: Float, level: Int, color: Int, label: String, value: String, valueColor: Int) {
            val canvas = c.canvas
            val ccx = c.X(cx450)
            val ccy = c.Y(cy450)
            val r = c.px(52f)
            canvas.drawCircle(ccx, ccy, r, strokePaint(c.px(2f), FaceStyle.TRACK))
            if (level in 0..100) {
                canvas.drawArc(
                    ccx - r, ccy - r, ccx + r, ccy + r, -90f, level * 3.6f, false,
                    strokePaint(c.px(3.2f), color, Paint.Cap.ROUND)
                )
            }
            canvas.drawText(label, ccx, c.Y(cy450 - 7f), FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 1.2f / 13f))
            canvas.drawText(value, ccx, c.Y(cy450 + 18f), FaceStyle.textPaint(c.px(27f), valueColor, -0.5f / 27f))
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = FaceData.phoneCharging()
            val color = FaceStyle.fillColor(level, charging)

            // Anillos exteriores
            canvas.drawCircle(c.cx, c.cy, c.px(212f), strokePaint(c.px(0.9f), FaceStyle.CHAMPAGNE, alpha = 133))
            canvas.drawCircle(c.cx, c.cy, c.px(206f), strokePaint(c.px(1f), FaceStyle.TRACK))

            // Reloj pequeño: centro (225,178)
            val ox = c.cx
            val oy = c.Y(178f)
            fun X(v: Float) = ox + c.px(v - 225f)
            fun Y(v: Float) = oy + c.px(v - 178f)
            for (i in 0 until 60) {
                val a = Math.toRadians((i * 6 - 90).toDouble())
                val cos = Math.cos(a).toFloat()
                val sin = Math.sin(a).toFloat()
                val major = i % 5 == 0
                val rIn = if (major) 133f else 140f
                canvas.drawLine(
                    ox + c.px(rIn) * cos, oy + c.px(rIn) * sin,
                    ox + c.px(146f) * cos, oy + c.px(146f) * sin,
                    strokePaint(c.px(if (major) 2.2f else 0.9f), if (major) FaceStyle.CHAMPAGNE else FaceStyle.TRACK, Paint.Cap.ROUND)
                )
            }
            val idx = FaceStyle.textPaint(c.px(18f), FaceStyle.CHAMPAGNE, 1f / 18f)
            canvas.drawText("12", X(225f), Y(64f), idx)
            canvas.drawText("3", X(339f), Y(178f), idx)
            canvas.drawText("9", X(111f), Y(178f), idx)
            FaceStyle.drawMonogram(canvas, X(208f), Y(89f), c.px(34f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawText(
                FaceStyle.dateText(c.zdt), X(225f), Y(133f),
                FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 1.8f / 13f)
            )
            // Manecillas desde (225,178)
            val hour = c.zdt.hour
            val minute = c.zdt.minute
            val ha = Math.toRadians((hour % 12 * 30 + minute * 0.5 - 90).toDouble())
            val ma = Math.toRadians((minute * 6 - 90).toDouble())
            canvas.drawLine(ox, oy, ox + c.px(87.5f) * Math.cos(ha).toFloat(), oy + c.px(87.5f) * Math.sin(ha).toFloat(), strokePaint(c.px(6f), FaceStyle.WHITE, Paint.Cap.ROUND))
            canvas.drawLine(ox, oy, ox + c.px(118f) * Math.cos(ma).toFloat(), oy + c.px(118f) * Math.sin(ma).toFloat(), strokePaint(c.px(3.5f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND))
            canvas.drawCircle(ox, oy, c.px(5f), strokePaint(c.px(2f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND))

            // Subesferas MÓVIL / RELOJ
            val (pv, lv) = FaceData.phoneValue()
            subDial(c, 147f, 333f, if (lv in 0..100) lv else -1, color, context.getString(com.emjapps.tensio.wear.R.string.label_phone), pv, if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv))
            subDial(c, 303f, 333f, FaceData.watchBattery(context), FaceStyle.CYAN, context.getString(com.emjapps.tensio.wear.R.string.label_watch), FaceData.watchValue(context), FaceStyle.CYAN)

            // Rombo divisor
            canvas.drawLine(c.X(225f), c.Y(316f), c.X(225f), c.Y(344f), strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, alpha = 150))
            val d = Path().apply {
                moveTo(c.X(225f), c.Y(348f))
                lineTo(c.X(230f), c.Y(353f))
                lineTo(c.X(225f), c.Y(358f))
                lineTo(c.X(220f), c.Y(353f))
                close()
            }
            canvas.drawPath(d, fillPaint(FaceStyle.CHAMPAGNE))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val ox = c.cx
            val oy = c.Y(178f)
            for (deg in intArrayOf(0, 90, 180, 270)) {
                val a = Math.toRadians((deg - 90).toDouble())
                val cos = Math.cos(a).toFloat()
                val sin = Math.sin(a).toFloat()
                canvas.drawLine(
                    ox + c.px(133f) * cos, oy + c.px(133f) * sin,
                    ox + c.px(146f) * cos, oy + c.px(146f) * sin,
                    strokePaint(c.px(2f), FaceStyle.WHITE, Paint.Cap.ROUND)
                )
            }
            canvas.drawText(
                FaceStyle.dateText(c.zdt), ox + c.px(0f), oy - c.px(45f),
                FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.8f / 13f)
            )
            val hour = c.zdt.hour
            val minute = c.zdt.minute
            val ha = Math.toRadians((hour % 12 * 30 + minute * 0.5 - 90).toDouble())
            val ma = Math.toRadians((minute * 6 - 90).toDouble())
            canvas.drawLine(ox, oy, ox + c.px(87.5f) * Math.cos(ha).toFloat(), oy + c.px(87.5f) * Math.sin(ha).toFloat(), strokePaint(c.px(5f), FaceStyle.WHITE, Paint.Cap.ROUND))
            canvas.drawLine(ox, oy, ox + c.px(118f) * Math.cos(ma).toFloat(), oy + c.px(118f) * Math.sin(ma).toFloat(), strokePaint(c.px(3f), FaceStyle.WHITE, Paint.Cap.ROUND))
            val (pv, lv) = FaceData.phoneValue()
            val label = FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.2f / 13f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(147f), c.Y(326f), label)
            canvas.drawText(pv, c.X(147f), c.Y(351f), FaceStyle.textPaint(c.px(27f), FaceStyle.semantic(lv), -0.5f / 27f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(303f), c.Y(326f), label)
            canvas.drawText(FaceData.watchValue(context), c.X(303f), c.Y(351f), FaceStyle.textPaint(c.px(27f), FaceStyle.WHITE, -0.5f / 27f))
        }
    }
}

// ============================================================
// 02 · TENSIO Eclipse — arco de nivel con luna
// ============================================================
class EclipseFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = R(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository)

    private class R(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = FaceData.phoneCharging()
            val color = FaceStyle.fillColor(level, charging)

            // Luna (círculo tras RELOJ)
            canvas.drawCircle(c.X(261f), c.Y(247f), c.px(50f), strokePaint(c.px(1f), FaceStyle.TRACK))

            // Arco de nivel r197 + punto terminal
            val r = c.px(197f)
            if (level in 0..100) {
                canvas.drawArc(
                    c.cx - r, c.cy - r, c.cx + r, c.cy + r, -90f, level * 3.6f, false,
                    strokePaint(c.px(3.2f), color, Paint.Cap.ROUND)
                )
                val end = Math.toRadians((level * 3.6 - 90).toDouble())
                canvas.drawCircle(
                    c.cx + r * Math.cos(end).toFloat(),
                    c.cy + r * Math.sin(end).toFloat(),
                    c.px(4.8f), fillPaint(color)
                )
            }

            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(66f), c.px(36f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(139f), FaceStyle.textPaint(c.px(16f), FaceStyle.MUTED, 2.5f / 16f))
            canvas.drawText(timeText(c), c.X(208f), c.Y(230f), FaceStyle.textPaint(c.px(77f), FaceStyle.WHITE, -0.75f / 77f))

            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(135f), c.Y(269f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.7f / 14f))
            canvas.drawText(pv, c.X(135f), c.Y(307f), FaceStyle.textPaint(c.px(39f), vColor, -0.7f / 39f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(300f), c.Y(286f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.4f / 14f))
            canvas.drawText(FaceData.watchValue(context), c.X(300f), c.Y(322f), FaceStyle.textPaint(c.px(32f), FaceStyle.CYAN, -0.2f / 32f))
            canvas.drawLine(c.X(94f), c.Y(325f), c.X(176f), c.Y(325f), strokePaint(c.px(0.9f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 153))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(139f), FaceStyle.textPaint(c.px(16f), FaceStyle.WHITE, 2.5f / 16f))
            canvas.drawText(timeText(c), c.X(208f), c.Y(230f), FaceStyle.textPaint(c.px(77f), FaceStyle.WHITE, -0.75f / 77f))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(135f), c.Y(269f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.7f / 14f))
            canvas.drawText(pv, c.X(135f), c.Y(307f), FaceStyle.textPaint(c.px(39f), FaceStyle.semantic(lv), -0.7f / 39f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(300f), c.Y(286f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.4f / 14f))
            canvas.drawText(FaceData.watchValue(context), c.X(300f), c.Y(322f), FaceStyle.textPaint(c.px(32f), FaceStyle.WHITE, -0.2f / 32f))
        }
    }
}

// ============================================================
// 03 · TENSIO Rétrograde — medidor retrógrado de nivel
// ============================================================
class RetrogradeFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = R(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository)

    private class R(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = FaceData.phoneCharging()
            val color = FaceStyle.fillColor(level, charging)

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(112f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 2f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(188f), FaceStyle.textPaint(c.px(77f), FaceStyle.WHITE))

            // Medidor retrógrado: centro (225,333), 11 ticks de 180° a 0°
            val gx = c.X(225f)
            val gy = c.Y(333f)
            for (i in 0..10) {
                val deg = 180.0 - i * 18.0
                val a = Math.toRadians(deg)
                val cos = Math.cos(a).toFloat()
                val sin = Math.sin(a).toFloat()
                val major = i == 0 || i == 5 || i == 10
                canvas.drawLine(
                    gx + c.px(107f) * cos, gy - c.px(107f) * sin,
                    gx + c.px(115f) * cos, gy - c.px(115f) * sin,
                    strokePaint(c.px(1.7f), if (major) FaceStyle.CHAMPAGNE else FaceStyle.TRACK, Paint.Cap.ROUND)
                )
            }
            // Aguja (nivel) — champagne fija según el diseño, hasta el borde
            if (level in 0..100) {
                val a = Math.toRadians(180.0 - level * 1.8)
                canvas.drawLine(
                    gx + c.px(102f) * Math.cos(a).toFloat(), gy - c.px(102f) * Math.sin(a).toFloat(),
                    gx + c.px(117f) * Math.cos(a).toFloat(), gy - c.px(117f) * Math.sin(a).toFloat(),
                    strokePaint(c.px(3.2f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND)
                )
            }
            canvas.drawText("0", c.X(81f), c.Y(338f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED))
            canvas.drawText("100", c.X(369f), c.Y(338f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED))

            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(267f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.8f / 14f))
            canvas.drawText(pv, c.X(225f), c.Y(317f), FaceStyle.textPaint(c.px(49f), vColor, -1f / 49f))
            canvas.drawLine(c.X(165f), c.Y(342f), c.X(285f), c.Y(342f), strokePaint(c.px(0.9f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 153))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(368f), FaceStyle.textPaint(c.px(21f), FaceStyle.WHITE, 0.9f / 21f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(112f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 2f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(188f), FaceStyle.textPaint(c.px(77f), FaceStyle.WHITE))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(267f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.8f / 14f))
            canvas.drawText(pv, c.X(225f), c.Y(317f), FaceStyle.textPaint(c.px(49f), FaceStyle.semantic(lv), -1f / 49f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(368f), FaceStyle.textPaint(c.px(21f), FaceStyle.WHITE, 0.9f / 21f)
            )
        }
    }
}

// ============================================================
// 04 · TENSIO Aperture — doble tarjeta HH | MM
// ============================================================
class ApertureFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = R(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository)

    private class R(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository) {

        private fun card(c: FaceStyle.Ctx, x: Float) {
            val canvas = c.canvas
            canvas.drawRoundRect(c.X(x), c.Y(139f), c.X(x + 130f), c.Y(258f), c.px(23f), c.px(23f), fillPaint(FaceStyle.PANEL))
            canvas.drawRoundRect(c.X(x), c.Y(139f), c.X(x + 130f), c.Y(258f), c.px(23f), c.px(23f), strokePaint(c.px(1.1f), FaceStyle.TRACK))
            canvas.drawLine(c.X(x + 18f), c.Y(140f), c.X(x + 112f), c.Y(140f), strokePaint(c.px(1.2f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 217))
            canvas.drawLine(c.X(x + 18f), c.Y(257f), c.X(x + 112f), c.Y(257f), strokePaint(c.px(1.2f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 217))
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(117f), FaceStyle.textPaint(c.px(16f), FaceStyle.MUTED, 2f / 16f))
            card(c, 87f)
            card(c, 233f)
            val parts = timeText(c).split(":")
            val hh = parts.getOrElse(0) { "00" }
            val mm = parts.getOrElse(1) { "00" }
            val big = FaceStyle.textPaint(c.px(79f), FaceStyle.WHITE, -1.5f / 79f)
            canvas.drawText(hh, c.X(152f), c.Y(225f), big)
            canvas.drawText(mm, c.X(298f), c.Y(225f), big)
            canvas.drawCircle(c.X(225f), c.Y(183f), c.px(2.8f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawCircle(c.X(225f), c.Y(214f), c.px(2.8f), fillPaint(FaceStyle.CHAMPAGNE))

            val phone = FaceData.phone
            val charging = FaceData.phoneCharging()
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            val label = FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.6f / 14f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(140f), c.Y(298f), label)
            canvas.drawText(pv, c.X(140f), c.Y(337f), FaceStyle.textPaint(c.px(38f), vColor, -0.5f / 38f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(310f), c.Y(298f), label)
            canvas.drawText(FaceData.watchValue(context), c.X(310f), c.Y(337f), FaceStyle.textPaint(c.px(38f), FaceStyle.CYAN, -0.5f / 38f))
            // Barras
            drawBar(c, 90f, 190f, if (lv in 0..100) lv else 0, vColor)
            drawBar(c, 260f, 360f, FaceData.watchBattery(context).coerceIn(0, 100), FaceStyle.CYAN)
        }

        private fun drawBar(c: FaceStyle.Ctx, x1: Float, x2: Float, pct: Int, color: Int) {
            val canvas = c.canvas
            val top = c.Y(351f)
            canvas.drawRoundRect(c.X(x1), top, c.X(x2), top + c.px(3f), c.px(1.5f), c.px(1.5f), fillPaint(FaceStyle.TRACK))
            val xf = x1 + (x2 - x1) * pct / 100f
            if (pct > 0) canvas.drawRoundRect(c.X(x1), top, c.X(xf), top + c.px(3f), c.px(1.5f), c.px(1.5f), fillPaint(color))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(117f), FaceStyle.textPaint(c.px(16f), FaceStyle.WHITE, 2f / 16f))
            val parts = timeText(c).split(":")
            val big = FaceStyle.textPaint(c.px(79f), FaceStyle.WHITE, -1.5f / 79f)
            canvas.drawText(parts.getOrElse(0) { "00" }, c.X(152f), c.Y(225f), big)
            canvas.drawText(parts.getOrElse(1) { "00" }, c.X(298f), c.Y(225f), big)
            val (pv, lv) = FaceData.phoneValue()
            val label = FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(140f), c.Y(298f), label)
            canvas.drawText(pv, c.X(140f), c.Y(337f), FaceStyle.textPaint(c.px(38f), FaceStyle.semantic(lv), -0.5f / 38f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(310f), c.Y(298f), label)
            canvas.drawText(FaceData.watchValue(context), c.X(310f), c.Y(337f), FaceStyle.textPaint(c.px(38f), FaceStyle.WHITE, -0.5f / 38f))
        }
    }
}

// ============================================================
// 05 · TENSIO Nocturne — composición diagonal HH / MM
// ============================================================
class NocturneFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = R(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository)

    private class R(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val parts = timeText(c).split(":")
            val hh = parts.getOrElse(0) { "00" }
            val mm = parts.getOrElse(1) { "00" }
            val huge = FaceStyle.textPaint(c.px(124f), FaceStyle.WHITE, -3f / 124f)
            canvas.drawText(hh, c.X(66f), c.Y(183f), FaceStyle.textPaint(c.px(124f), FaceStyle.WHITE, -3f / 124f, Paint.Align.LEFT))
            canvas.drawText(mm, c.X(385f), c.Y(306f), FaceStyle.textPaint(c.px(124f), FaceStyle.WHITE, -3f / 124f, Paint.Align.RIGHT))

            // Diagonal champagne
            canvas.drawLine(c.X(302f), c.Y(105f), c.X(149f), c.Y(346f), strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 191))

            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(52f), c.px(36f), fillPaint(FaceStyle.CHAMPAGNE))

            val phone = FaceData.phone
            val charging = FaceData.phoneCharging()
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(326f), c.Y(128f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.4f / 14f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(326f), c.Y(156f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.5f / 14f))
            canvas.drawText(pv, c.X(326f), c.Y(190f), FaceStyle.textPaint(c.px(32f), vColor, -0.5f / 32f))
            canvas.drawCircle(c.X(326f), c.Y(204f), c.px(3f), fillPaint(vColor))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(113f), c.Y(270f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.3f / 15f))
            canvas.drawText(FaceData.watchValue(context), c.X(113f), c.Y(306f), FaceStyle.textPaint(c.px(32f), FaceStyle.CYAN, -0.5f / 32f))
            canvas.drawLine(c.X(94f), c.Y(317f), c.X(133f), c.Y(317f), strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 166))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val parts = timeText(c).split(":")
            canvas.drawText(parts.getOrElse(0) { "00" }, c.X(66f), c.Y(183f), FaceStyle.textPaint(c.px(124f), FaceStyle.WHITE, -3f / 124f, Paint.Align.LEFT))
            canvas.drawText(parts.getOrElse(1) { "00" }, c.X(385f), c.Y(306f), FaceStyle.textPaint(c.px(124f), FaceStyle.WHITE, -3f / 124f, Paint.Align.RIGHT))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(326f), c.Y(156f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.5f / 14f))
            canvas.drawText(pv, c.X(326f), c.Y(190f), FaceStyle.textPaint(c.px(32f), FaceStyle.semantic(lv), -0.5f / 32f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(113f), c.Y(270f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.3f / 15f))
            canvas.drawText(FaceData.watchValue(context), c.X(113f), c.Y(306f), FaceStyle.textPaint(c.px(32f), FaceStyle.WHITE, -0.5f / 32f))
        }
    }
}

// ============================================================
// 06 · TENSIO Atlas — panel compacto (ETA + temperatura)
// ============================================================
class AtlasFaceService : BaseFaceService() {
    override fun createRenderer(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = R(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository)

    private class R(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val phone = FaceData.phone
            val charging = FaceData.phoneCharging()
            val (pv, lv) = FaceData.phoneValue()

            FaceStyle.drawMonogram(canvas, c.X(207f), c.Y(50f), c.px(36f), fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawText(timeText(c), c.X(225f), c.Y(132f), FaceStyle.textPaint(c.px(65f), FaceStyle.WHITE, 0.5f / 65f))
            if (charging) {
                val bolt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = FaceStyle.GREEN; style = Paint.Style.FILL }
                val p = Path().apply {
                    moveTo(c.X(184f), c.Y(150f)); lineTo(c.X(172f), c.Y(166f)); lineTo(c.X(180f), c.Y(166f))
                    lineTo(c.X(176f), c.Y(177f)); lineTo(c.X(190f), c.Y(159f)); lineTo(c.X(182f), c.Y(159f)); close()
                }
                canvas.drawPath(p, bolt)
            }
            canvas.drawText(
                if (charging) context.getString(com.emjapps.tensio.wear.R.string.label_charging) else context.getString(com.emjapps.tensio.wear.R.string.label_phone),
                c.X(238f), c.Y(162f),
                FaceStyle.textPaint(c.px(14f), if (charging) FaceStyle.GREEN else FaceStyle.MUTED, 1.8f / 14f)
            )

            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(155f), c.Y(235f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.6f / 14f))
            canvas.drawText(pv, c.X(155f), c.Y(271f), FaceStyle.textPaint(c.px(40f), vColor, -0.8f / 40f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(306f), c.Y(234f), FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 1.4f / 13f))
            canvas.drawText(FaceData.watchValue(context), c.X(306f), c.Y(266f), FaceStyle.textPaint(c.px(30f), FaceStyle.CYAN, -0.5f / 30f))
            canvas.drawLine(c.X(99f), c.Y(318f), c.X(351f), c.Y(318f), strokePaint(c.px(0.85f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 140))

            // ETA (objetivo real) + temperatura
            val etaTarget = phone?.etaTarget ?: -1
            canvas.drawText(
                if (etaTarget > 0) context.getString(com.emjapps.tensio.wear.R.string.label_eta, etaTarget) else context.getString(com.emjapps.tensio.wear.R.string.label_eta_generic),
                c.X(147f), c.Y(342f), FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 0.7f / 13f)
            )
            val eta = phone?.etaMin ?: -1
            canvas.drawText(
                if (eta > 0) "$eta min" else "—",
                c.X(147f), c.Y(369f), FaceStyle.textPaint(c.px(27f), FaceStyle.CHAMPAGNE, -0.4f / 27f)
            )
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_temp), c.X(302f), c.Y(342f), FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 0.6f / 13f))
            canvas.drawText(FaceData.tempValue(), c.X(302f), c.Y(369f), FaceStyle.textPaint(c.px(27f), FaceStyle.WHITE, -0.5f / 27f))
            canvas.drawLine(c.X(225f), c.Y(326f), c.X(225f), c.Y(372f), strokePaint(c.px(1f), FaceStyle.TRACK))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(timeText(c), c.X(225f), c.Y(132f), FaceStyle.textPaint(c.px(65f), FaceStyle.WHITE, 0.5f / 65f))
            val label = FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(155f), c.Y(235f), label)
            canvas.drawText(pv, c.X(155f), c.Y(271f), FaceStyle.textPaint(c.px(40f), FaceStyle.semantic(lv), -0.8f / 40f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(306f), c.Y(234f), label)
            canvas.drawText(FaceData.watchValue(context), c.X(306f), c.Y(266f), FaceStyle.textPaint(c.px(30f), FaceStyle.WHITE, -0.5f / 30f))
            val etaTarget = FaceData.phone?.etaTarget ?: -1
            canvas.drawText(
                if (etaTarget > 0) context.getString(com.emjapps.tensio.wear.R.string.label_eta, etaTarget) else context.getString(com.emjapps.tensio.wear.R.string.label_eta_generic),
                c.X(147f), c.Y(342f), FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 0.7f / 13f)
            )
            val eta = FaceData.phone?.etaMin ?: -1
            canvas.drawText(
                if (eta > 0) "$eta min" else "—",
                c.X(147f), c.Y(369f), FaceStyle.textPaint(c.px(27f), FaceStyle.WHITE, -0.4f / 27f)
            )
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_temp), c.X(302f), c.Y(342f), FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 0.6f / 13f))
            canvas.drawText(FaceData.tempValue(), c.X(302f), c.Y(369f), FaceStyle.textPaint(c.px(27f), FaceStyle.WHITE, -0.5f / 27f))
        }
    }
}
