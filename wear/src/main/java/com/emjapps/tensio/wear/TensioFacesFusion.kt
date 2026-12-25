// TENSIO Wear — las 6 esferas «Fusion Edition»
// Geometría de TENSIO_FUSION_EDITION (lienzo 450×450): anillos finos
// champagne + composiciones propias. Datos reales vía Data Layer local.
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.SurfaceHolder
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository

// ============================================================
// 01 · Abyss — apilado central con profundidad
// ============================================================
class AbyssFaceService : BaseFaceService() {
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
            Fusion.rings(c)
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = FaceStyle.fillColor(level, charging)

            // Anillo de nivel interior (el nivel se lee en la profundidad)
            if (level in 0..100) {
                val r = c.px(175f)
                canvas.drawArc(c.cx - r, c.cy - r, c.cx + r, c.cy + r, -90f, 360f, false, FaceStyle.strokePaint(c.px(2f), FaceStyle.TRACK))
                canvas.drawArc(c.cx - r, c.cy - r, c.cx + r, c.cy + r, -90f, level * 3.6f, false, FaceStyle.strokePaint(c.px(2f), color, Paint.Cap.ROUND))
            }

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(129f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(220f), FaceStyle.textPaint(c.px(76f), FaceStyle.WHITE, 1f / 76f))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(com.emjapps.tensio.wear.R.string.label_phone.let { context.getString(it) }, c.X(225f), c.Y(260f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(pv, c.X(225f), c.Y(312f), FaceStyle.textPaint(c.px(53f), if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv), -0.6f / 53f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(363f), FaceStyle.textPaint(c.px(20f), FaceStyle.WHITE, 0.9f / 20f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(129f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(220f), FaceStyle.textPaint(c.px(76f), FaceStyle.WHITE, 1f / 76f))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(260f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(pv, c.X(225f), c.Y(312f), FaceStyle.textPaint(c.px(53f), FaceStyle.semantic(lv), -0.6f / 53f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(363f), FaceStyle.textPaint(c.px(20f), FaceStyle.WHITE, 0.9f / 20f)
            )
        }
    }
}

// ============================================================
// 02 · Chronos — analógica con números y subesferas
// ============================================================
class ChronosFaceService : BaseFaceService() {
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
            Fusion.rings(c)
            // Números del bisel
            val nums = listOf(
                225f to 42.5f, 318.5f to 67.55f, 386.95f to 136f, 412f to 229.5f,
                386.95f to 323f, 318.5f to 391.45f, 225f to 416.5f, 131.5f to 391.45f,
                63.05f to 323f, 38f to 229.5f, 63.05f to 136f, 131.5f to 67.55f
            )
            val labels = listOf("00", "05", "10", "15", "20", "25", "30", "35", "40", "45", "50", "55")
            val np = FaceStyle.textPaint(c.px(12f), FaceStyle.MUTED)
            nums.forEachIndexed { i, p -> canvas.drawText(labels[i], c.X(p.first), c.Y(p.second), np) }

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(143f), FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 1.6f / 13f))
            RealDark.hands(c, pivotColor = FaceStyle.CHAMPAGNE, hourW = 6f, minW = 4f, hourLen = 100f, minLen = 150f)

            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            Fusion.sub(c, 147f, 325f, if (lv in 0..100) lv else -1, vColor, context.getString(com.emjapps.tensio.wear.R.string.label_phone), pv, context)
            Fusion.sub(c, 303f, 325f, FaceData.watchBattery(context), FaceStyle.CYAN, context.getString(com.emjapps.tensio.wear.R.string.label_watch), FaceData.watchValue(context), context)
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(143f), FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.6f / 13f))
            RealDark.hands(c, pivotColor = FaceStyle.WHITE, hourW = 5f, minW = 3f, hourLen = 100f, minLen = 150f)
            val (pv, lv) = FaceData.phoneValue()
            Fusion.sub(c, 147f, 325f, if (lv in 0..100) lv else -1, FaceStyle.semantic(lv), context.getString(com.emjapps.tensio.wear.R.string.label_phone), pv, context, aod = true)
            Fusion.sub(c, 303f, 325f, FaceData.watchBattery(context), FaceStyle.WHITE, context.getString(com.emjapps.tensio.wear.R.string.label_watch), FaceData.watchValue(context), context, aod = true)
        }
    }
}

// ============================================================
// 03 · Hydra — hora apilada con datos en las esquinas
// ============================================================
class HydraFaceService : BaseFaceService() {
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
            Fusion.rings(c)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(117f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            val parts = timeText(c).split(":")
            val big = FaceStyle.textPaint(c.px(87f), FaceStyle.WHITE, -1f / 87f)
            canvas.drawText(parts.getOrElse(0) { "00" }.padStart(2, '0'), c.X(225f), c.Y(210f), big)
            canvas.drawText(parts.getOrElse(1) { "00" }, c.X(225f), c.Y(300f), big)

            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            canvas.drawText(pv, c.X(105f), c.Y(334f), FaceStyle.textPaint(c.px(31f), vColor, -0.4f / 31f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(105f), c.Y(354f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.4f / 14f))
            canvas.drawText(FaceData.watchValue(context), c.X(345f), c.Y(334f), FaceStyle.textPaint(c.px(31f), FaceStyle.CYAN, -0.4f / 31f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(345f), c.Y(354f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.4f / 14f))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(117f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            val parts = timeText(c).split(":")
            val big = FaceStyle.textPaint(c.px(87f), FaceStyle.WHITE, -1f / 87f)
            canvas.drawText(parts.getOrElse(0) { "00" }.padStart(2, '0'), c.X(225f), c.Y(210f), big)
            canvas.drawText(parts.getOrElse(1) { "00" }, c.X(225f), c.Y(300f), big)
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(pv, c.X(105f), c.Y(334f), FaceStyle.textPaint(c.px(31f), FaceStyle.semantic(lv), -0.4f / 31f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(105f), c.Y(354f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.4f / 14f))
            canvas.drawText(FaceData.watchValue(context), c.X(345f), c.Y(334f), FaceStyle.textPaint(c.px(31f), FaceStyle.WHITE, -0.4f / 31f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(345f), c.Y(354f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.4f / 14f))
        }
    }
}

// ============================================================
// 04 · Spectra — dos columnas con barras de nivel
// ============================================================
class SpectraFaceService : BaseFaceService() {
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

        private fun bar(c: FaceStyle.Ctx, x: Float, pct: Int, color: Int) {
            val canvas = c.canvas
            val left = c.X(x); val top = c.Y(319f)
            canvas.drawRoundRect(left, top, c.X(x + 104f), top + c.px(5f), c.px(2.5f), c.px(2.5f), FaceStyle.fillPaint(FaceStyle.TRACK))
            if (pct in 0..100) {
                val right = c.X(x + 104f * pct / 100f)
                canvas.drawRoundRect(left, top, right, top + c.px(5f), c.px(2.5f), c.px(2.5f), FaceStyle.fillPaint(color))
            }
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(136f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(225f), FaceStyle.textPaint(c.px(76f), FaceStyle.WHITE, 1f / 76f))
            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            val lab = FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.4f / 14f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(140f), c.Y(267f), lab)
            canvas.drawText(pv, c.X(140f), c.Y(302f), FaceStyle.textPaint(c.px(35f), vColor, -0.4f / 35f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(310f), c.Y(267f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(310f), c.Y(302f), FaceStyle.textPaint(c.px(35f), FaceStyle.CYAN, -0.4f / 35f))
            bar(c, 88f, if (lv in 0..100) lv else 0, vColor)
            bar(c, 258f, FaceData.watchBattery(context).coerceIn(0, 100), FaceStyle.CYAN)
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(136f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(225f), FaceStyle.textPaint(c.px(76f), FaceStyle.WHITE, 1f / 76f))
            val (pv, lv) = FaceData.phoneValue()
            val lab = FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.4f / 14f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(140f), c.Y(267f), lab)
            canvas.drawText(pv, c.X(140f), c.Y(302f), FaceStyle.textPaint(c.px(35f), FaceStyle.semantic(lv), -0.4f / 35f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(310f), c.Y(267f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(310f), c.Y(302f), FaceStyle.textPaint(c.px(35f), FaceStyle.WHITE, -0.4f / 35f))
        }
    }
}

// ============================================================
// 05 · Matrix — panel de datos con escala y barras
// ============================================================
class MatrixFaceService : BaseFaceService() {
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

        private fun bar(c: FaceStyle.Ctx, y: Float, pct: Int, color: Int) {
            val canvas = c.canvas
            val left = c.X(127f); val top = c.Y(y)
            canvas.drawRoundRect(left, top, c.X(321f), top + c.px(10f), c.px(5f), c.px(5f), FaceStyle.fillPaint(FaceStyle.PANEL))
            canvas.drawRoundRect(left, top, c.X(321f), top + c.px(10f), c.px(5f), c.px(5f), FaceStyle.strokePaint(c.px(0.7f), FaceStyle.TRACK))
            if (pct in 0..100) {
                canvas.drawRoundRect(left, top, c.X(127f + 194f * pct / 100f), top + c.px(10f), c.px(5f), c.px(5f), FaceStyle.fillPaint(color))
            }
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c)
            val phone = FaceData.phone
            val charging = phone?.charging == true
            canvas.drawText(timeText(c), c.X(225f), c.Y(142f), FaceStyle.textPaint(c.px(70f), FaceStyle.WHITE, 1f / 70f))
            if (charging) {
                val bolt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = FaceStyle.GREEN; style = Paint.Style.FILL }
                val p = android.graphics.Path().apply {
                    moveTo(c.X(211f), c.Y(154f)); lineTo(c.X(201f), c.Y(168f)); lineTo(c.X(208f), c.Y(168f))
                    lineTo(c.X(204f), c.Y(178f)); lineTo(c.X(216f), c.Y(162f)); lineTo(c.X(209f), c.Y(162f)); close()
                }
                canvas.drawPath(p, bolt)
            }
            canvas.drawText(
                if (charging) context.getString(com.emjapps.tensio.wear.R.string.label_charging) else context.getString(com.emjapps.tensio.wear.R.string.label_phone),
                c.X(239f), c.Y(167f),
                FaceStyle.textPaint(c.px(14f), if (charging) FaceStyle.GREEN else FaceStyle.MUTED, 1.8f / 14f)
            )
            val sc = FaceStyle.textPaint(c.px(12f), FaceStyle.MUTED)
            listOf(137f to "0", 183f to "25", 229f to "50", 275f to "75", 321f to "100")
                .forEach { canvas.drawText(it.second, c.X(it.first), c.Y(199f), sc) }

            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            bar(c, 230f, if (lv in 0..100) lv else 0, vColor)
            bar(c, 272f, FaceData.watchBattery(context).coerceIn(0, 100), FaceStyle.CYAN)
            val lab = FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 1.2f / 13f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(127f), c.Y(240f), lab)
            canvas.drawText(pv, c.X(371f), c.Y(242f), FaceStyle.textPaint(c.px(24f), vColor, -0.2f / 24f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(127f), c.Y(282f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(371f), c.Y(284f), FaceStyle.textPaint(c.px(24f), FaceStyle.CYAN, -0.2f / 24f))

            val etaTarget = phone?.etaTarget ?: -1
            canvas.drawText(
                if (etaTarget > 0) context.getString(com.emjapps.tensio.wear.R.string.label_eta, etaTarget)
                else context.getString(com.emjapps.tensio.wear.R.string.label_eta_generic),
                c.X(146f), c.Y(329f), lab
            )
            val eta = phone?.etaMin ?: -1
            canvas.drawText(if (eta > 0) "$eta min" else "—", c.X(146f), c.Y(357f), FaceStyle.textPaint(c.px(27f), FaceStyle.CHAMPAGNE, -0.3f / 27f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_temp), c.X(304f), c.Y(329f), lab)
            canvas.drawText(FaceData.tempValue(), c.X(304f), c.Y(357f), FaceStyle.textPaint(c.px(26f), FaceStyle.WHITE, -0.3f / 26f))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, aod = true)
            canvas.drawText(timeText(c), c.X(225f), c.Y(142f), FaceStyle.textPaint(c.px(70f), FaceStyle.WHITE, 1f / 70f))
            val (pv, lv) = FaceData.phoneValue()
            val lab = FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.2f / 13f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(127f), c.Y(240f), lab)
            canvas.drawText(pv, c.X(371f), c.Y(242f), FaceStyle.textPaint(c.px(24f), FaceStyle.semantic(lv), -0.2f / 24f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(127f), c.Y(282f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(371f), c.Y(284f), FaceStyle.textPaint(c.px(24f), FaceStyle.WHITE, -0.2f / 24f))
            val eta = FaceData.phone?.etaMin ?: -1
            val etaTarget = FaceData.phone?.etaTarget ?: -1
            canvas.drawText(
                if (etaTarget > 0) context.getString(com.emjapps.tensio.wear.R.string.label_eta, etaTarget)
                else context.getString(com.emjapps.tensio.wear.R.string.label_eta_generic),
                c.X(146f), c.Y(329f), lab
            )
            canvas.drawText(if (eta > 0) "$eta min" else "—", c.X(146f), c.Y(357f), FaceStyle.textPaint(c.px(27f), FaceStyle.WHITE, -0.3f / 27f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_temp), c.X(304f), c.Y(329f), lab)
            canvas.drawText(FaceData.tempValue(), c.X(304f), c.Y(357f), FaceStyle.textPaint(c.px(26f), FaceStyle.WHITE, -0.3f / 26f))
        }
    }
}

// ============================================================
// 06 · Vortex — apilado central con anillo de nivel
// ============================================================
class VortexFaceService : BaseFaceService() {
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
            Fusion.rings(c)
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = FaceStyle.fillColor(level, charging)
            if (level in 0..100) {
                val r = c.px(178f)
                canvas.drawArc(c.cx - r, c.cy - r, c.cx + r, c.cy + r, -90f, 360f, false, FaceStyle.strokePaint(c.px(1.6f), FaceStyle.TRACK))
                canvas.drawArc(c.cx - r, c.cy - r, c.cx + r, c.cy + r, -90f, level * 3.6f, false, FaceStyle.strokePaint(c.px(1.6f), color, Paint.Cap.ROUND))
            }
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(143f), FaceStyle.textPaint(c.px(16f), FaceStyle.MUTED, 1.6f / 16f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(224f), FaceStyle.textPaint(c.px(74f), FaceStyle.WHITE, 1f / 74f))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(257f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.4f / 14f))
            canvas.drawText(pv, c.X(225f), c.Y(304f), FaceStyle.textPaint(c.px(51f), if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv), -0.5f / 51f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(341f), FaceStyle.textPaint(c.px(19f), FaceStyle.WHITE, 0.9f / 19f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(143f), FaceStyle.textPaint(c.px(16f), FaceStyle.WHITE, 1.6f / 16f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(224f), FaceStyle.textPaint(c.px(74f), FaceStyle.WHITE, 1f / 74f))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(257f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.4f / 14f))
            canvas.drawText(pv, c.X(225f), c.Y(304f), FaceStyle.textPaint(c.px(51f), FaceStyle.semantic(lv), -0.5f / 51f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(341f), FaceStyle.textPaint(c.px(19f), FaceStyle.WHITE, 0.9f / 19f)
            )
        }
    }
}

// ============================================================
// Utilidades «Fusion»: anillos finos + subesferas
// ============================================================
object Fusion {

    /** Anillos finos champagne característicos de la colección. */
    fun rings(c: FaceStyle.Ctx, aod: Boolean = false) {
        val canvas = c.canvas
        val champ = if (aod) 70 else 173
        canvas.drawCircle(c.cx, c.cy, c.px(219f), FaceStyle.strokePaint(c.px(0.9f), FaceStyle.CHAMPAGNE, alpha = champ))
        canvas.drawCircle(c.cx, c.cy, c.px(215f), FaceStyle.strokePaint(c.px(1.1f), FaceStyle.TRACK))
        canvas.drawCircle(c.cx, c.cy, c.px(204f), FaceStyle.strokePaint(c.px(0.85f), FaceStyle.TRACK))
        canvas.drawCircle(c.cx, c.cy, c.px(185f), FaceStyle.strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, alpha = champ))
        canvas.drawCircle(c.cx, c.cy, c.px(181f), FaceStyle.strokePaint(c.px(1.3f), FaceStyle.TRACK))
    }

    /** Subesfera compacta con arco de nivel. */
    fun sub(c: FaceStyle.Ctx, x: Float, yLabel: Float, level: Int, color: Int, label: String, value: String, context: Context, aod: Boolean = false) {
        val canvas = c.canvas
        val ccx = c.X(x)
        val ccy = c.Y(yLabel + 25f)
        val r = c.px(42f)
        canvas.drawCircle(ccx, ccy, r, FaceStyle.strokePaint(c.px(1.2f), FaceStyle.TRACK))
        if (level in 0..100) {
            canvas.drawArc(ccx - r, ccy - r, ccx + r, ccy + r, -90f, level * 3.6f, false, FaceStyle.strokePaint(c.px(2.6f), color, Paint.Cap.ROUND))
        }
        canvas.drawText(label, ccx, c.Y(yLabel), FaceStyle.textPaint(c.px(13f), if (aod) FaceStyle.WHITE else FaceStyle.WHITE, 1.2f / 13f))
        canvas.drawText(value, ccx, c.Y(yLabel + 25f), FaceStyle.textPaint(c.px(27f), if (aod) color else color, -0.3f / 27f))
    }
}
