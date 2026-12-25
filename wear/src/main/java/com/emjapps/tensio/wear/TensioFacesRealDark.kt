// TENSIO Wear — las 6 esferas «Real Dark» (bisel metálico + fluidos)
// Geometría de TENSIO_REAL_DARK (lienzo 450×450): bisel exterior con
// degradado metálico, ticks de graduación, y cada esfera con su
// composición. Datos reales vía Data Layer local.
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
// 01 · Blackwater — círculo fluido dentro del bisel
// ============================================================
class BlackwaterFaceService : BaseFaceService() {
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
            RealDark.bezel(c, 160f)
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = FaceStyle.fillColor(level, charging)

            // Fluido dentro del dial (nivel como altura)
            if (level in 0..100) RealDark.liquid(c, c.X(225f), c.Y(225f), c.px(152f), level, color)

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(138f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(220f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(256f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f))
            canvas.drawText(pv, c.X(225f), c.Y(303f), FaceStyle.textPaint(c.px(46f), if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv), -0.5f / 46f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(347f), FaceStyle.textPaint(c.px(19f), FaceStyle.WHITE, 0.9f / 19f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, 160f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(138f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(220f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(256f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f))
            canvas.drawText(pv, c.X(225f), c.Y(303f), FaceStyle.textPaint(c.px(46f), FaceStyle.semantic(lv), -0.5f / 46f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(347f), FaceStyle.textPaint(c.px(19f), FaceStyle.WHITE, 0.9f / 19f)
            )
        }
    }
}

// ============================================================
// 02 · Titan — analógica con números en el bisel y 2 subesferas fluidas
// ============================================================
class TitanFaceService : BaseFaceService() {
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

        private fun subFluid(c: FaceStyle.Ctx, x: Float, y: Float, level: Int, color: Int, label: String, value: String) {
            val canvas = c.canvas
            val ccx = c.X(x); val ccy = c.Y(y)
            canvas.drawCircle(ccx, ccy, c.px(49f), FaceStyle.fillPaint(FaceStyle.PANEL))
            canvas.drawCircle(ccx, ccy, c.px(49f), FaceStyle.strokePaint(c.px(1.35f), FaceStyle.CHAMPAGNE))
            canvas.drawCircle(ccx, ccy, c.px(45f), FaceStyle.fillPaint(android.graphics.Color.BLACK))
            canvas.drawCircle(ccx, ccy, c.px(45f), FaceStyle.strokePaint(c.px(1.4f), FaceStyle.TRACK))
            if (level in 0..100) RealDark.liquid(c, ccx, ccy, c.px(43f), level, color)
            canvas.drawText(label, ccx, c.Y(y - 5f), FaceStyle.textPaint(c.px(12f), FaceStyle.WHITE, 1.2f / 12f))
            canvas.drawText(value, ccx, c.Y(y + 21f), FaceStyle.textPaint(c.px(26f), FaceStyle.WHITE, -0.3f / 26f))
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, 169f)
            // Números del bisel (minutos 00-55)
            val nums = listOf(
                Triple(225f, 45.8f, "00"), Triple(317f, 70.45f, "05"), Triple(384.35f, 137.8f, "10"),
                Triple(409f, 229.8f, "15"), Triple(384.35f, 321.8f, "20"), Triple(317f, 389.15f, "25"),
                Triple(225f, 413.8f, "30"), Triple(133f, 389.15f, "35"), Triple(65.65f, 321.8f, "40"),
                Triple(41f, 229.8f, "45"), Triple(65.65f, 137.8f, "50"), Triple(133f, 70.45f, "55")
            )
            val np = FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED)
            nums.forEach { canvas.drawText(it.third, c.X(it.first), c.Y(it.second), np) }

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(142f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.6f / 14f))
            RealDark.hands(c, pivotColor = FaceStyle.CHAMPAGNE, hourW = 6f, minW = 4f, hourLen = 96f, minLen = 146f)

            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            subFluid(c, 150f, 315f, if (lv in 0..100) lv else -1, vColor, context.getString(com.emjapps.tensio.wear.R.string.label_phone), pv)
            subFluid(c, 300f, 315f, FaceData.watchBattery(context), FaceStyle.CYAN, context.getString(com.emjapps.tensio.wear.R.string.label_watch), FaceData.watchValue(context))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, 169f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(142f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f))
            RealDark.hands(c, pivotColor = FaceStyle.WHITE, hourW = 5f, minW = 3f, hourLen = 96f, minLen = 146f)
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(150f), c.Y(310f), FaceStyle.textPaint(c.px(12f), FaceStyle.WHITE, 1.2f / 12f))
            canvas.drawText(pv, c.X(150f), c.Y(336f), FaceStyle.textPaint(c.px(26f), FaceStyle.semantic(lv)))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(300f), c.Y(310f), FaceStyle.textPaint(c.px(12f), FaceStyle.WHITE, 1.2f / 12f))
            canvas.drawText(FaceData.watchValue(context), c.X(300f), c.Y(336f), FaceStyle.textPaint(c.px(26f), FaceStyle.WHITE))
        }
    }
}

// ============================================================
// 03 · Aqua Vault — fluido con dos columnas de datos
// ============================================================
class AquaVaultFaceService : BaseFaceService() {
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
            RealDark.bezel(c, 162f)
            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = FaceStyle.fillColor(level, charging)
            if (level in 0..100) RealDark.liquid(c, c.X(225f), c.Y(225f), c.px(154f), level, color)

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(132f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.6f / 14f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(200f), FaceStyle.textPaint(c.px(68f), FaceStyle.WHITE, 1f / 68f))
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            val lab = FaceStyle.textPaint(c.px(12f), FaceStyle.WHITE, 1.4f / 12f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(155.5f), c.Y(239f), lab)
            canvas.drawText(pv, c.X(155.5f), c.Y(288f), FaceStyle.textPaint(c.px(33f), vColor, -0.4f / 33f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(294.5f), c.Y(239f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(294.5f), c.Y(288f), FaceStyle.textPaint(c.px(33f), FaceStyle.WHITE, -0.4f / 33f))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, 162f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(132f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(200f), FaceStyle.textPaint(c.px(68f), FaceStyle.WHITE, 1f / 68f))
            val (pv, lv) = FaceData.phoneValue()
            val lab = FaceStyle.textPaint(c.px(12f), FaceStyle.WHITE, 1.4f / 12f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(155.5f), c.Y(239f), lab)
            canvas.drawText(pv, c.X(155.5f), c.Y(288f), FaceStyle.textPaint(c.px(33f), FaceStyle.semantic(lv), -0.4f / 33f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(294.5f), c.Y(239f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(294.5f), c.Y(288f), FaceStyle.textPaint(c.px(33f), FaceStyle.WHITE, -0.4f / 33f))
        }
    }
}

// ============================================================
// 04 · Graphite — datos en filas + medidor inferior
// ============================================================
class GraphiteFaceService : BaseFaceService() {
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
            RealDark.bezel(c, 162f)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(139f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.6f / 14f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(218f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))

            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            val lab = FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 1.2f / 13f)
            val valP = FaceStyle.textPaint(c.px(24f), FaceStyle.CYAN, -0.2f / 24f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(128f), c.Y(266f), lab)
            canvas.drawText(pv, c.X(332f), c.Y(267f), FaceStyle.textPaint(c.px(24f), vColor, -0.2f / 24f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(128f), c.Y(301f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(332f), c.Y(302f), valP)

            // Medidor inferior 0-100
            val gx = c.X(213f); val gy = c.Y(339f)
            canvas.drawText("0", c.X(139f), c.Y(339f), FaceStyle.textPaint(c.px(12f), FaceStyle.MUTED))
            canvas.drawText("100", c.X(287f), c.Y(339f), FaceStyle.textPaint(c.px(12f), FaceStyle.MUTED))
            val gr = c.px(74f)
            canvas.drawArc(gx - gr, gy - gr, gx + gr, gy + gr, 180f, 180f, false, strokePaint2(c.px(3f), FaceStyle.TRACK))
            if (lv in 0..100) {
                canvas.drawArc(gx - gr, gy - gr, gx + gr, gy + gr, 180f, 180f * lv / 100f, false, strokePaint2(c.px(3f), vColor))
            }
        }

        private fun strokePaint2(w: Float, color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = w; this.color = color; strokeCap = Paint.Cap.ROUND
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, 162f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(139f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(218f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))
            val (pv, lv) = FaceData.phoneValue()
            val lab = FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.2f / 13f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(128f), c.Y(266f), lab)
            canvas.drawText(pv, c.X(332f), c.Y(267f), FaceStyle.textPaint(c.px(24f), FaceStyle.semantic(lv), -0.2f / 24f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(128f), c.Y(301f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(332f), c.Y(302f), FaceStyle.textPaint(c.px(24f), FaceStyle.WHITE, -0.2f / 24f))
        }
    }
}

// ============================================================
// 05 · Obsidian — minimal sobre bisel
// ============================================================
class ObsidianFaceService : BaseFaceService() {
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
            RealDark.bezel(c, 162f)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(140f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(218f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))
            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(254f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.6f / 14f))
            canvas.drawText(pv, c.X(225f), c.Y(298f), FaceStyle.textPaint(c.px(47f), if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv), -0.5f / 47f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(344f), FaceStyle.textPaint(c.px(19f), FaceStyle.WHITE, 0.9f / 19f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, 162f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(140f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(218f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(254f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f))
            canvas.drawText(pv, c.X(225f), c.Y(298f), FaceStyle.textPaint(c.px(47f), FaceStyle.semantic(lv), -0.5f / 47f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(344f), FaceStyle.textPaint(c.px(19f), FaceStyle.WHITE, 0.9f / 19f)
            )
        }
    }
}

// ============================================================
// 06 · Nightfall — panel con barras de nivel y datos
// ============================================================
class NightfallFaceService : BaseFaceService() {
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
            val left = c.X(135f); val top = c.Y(y)
            canvas.drawRoundRect(left, top, c.X(279f), top + c.px(12f), c.px(6f), c.px(6f), FaceStyle.fillPaint(FaceStyle.PANEL))
            canvas.drawRoundRect(left, top, c.X(279f), top + c.px(12f), c.px(6f), c.px(6f), FaceStyle.strokePaint(c.px(0.7f), FaceStyle.TRACK))
            if (pct in 0..100) {
                val right = c.X(135f + 144f * pct / 100f)
                canvas.drawRoundRect(left, top, right, top + c.px(12f), c.px(6f), c.px(6f), FaceStyle.fillPaint(color))
            }
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, 162f)
            val phone = FaceData.phone
            val charging = phone?.charging == true
            canvas.drawText(timeText(c), c.X(225f), c.Y(164f), FaceStyle.textPaint(c.px(67f), FaceStyle.WHITE, 1f / 67f))
            if (charging) {
                val bolt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = FaceStyle.GREEN; style = Paint.Style.FILL }
                val p = Path().apply {
                    moveTo(c.X(211f), c.Y(176f)); lineTo(c.X(201f), c.Y(190f)); lineTo(c.X(208f), c.Y(190f))
                    lineTo(c.X(204f), c.Y(200f)); lineTo(c.X(216f), c.Y(184f)); lineTo(c.X(209f), c.Y(184f)); close()
                }
                canvas.drawPath(p, bolt)
            }
            canvas.drawText(
                if (charging) context.getString(com.emjapps.tensio.wear.R.string.label_charging) else context.getString(com.emjapps.tensio.wear.R.string.label_phone),
                c.X(239f), c.Y(189f),
                FaceStyle.textPaint(c.px(14f), if (charging) FaceStyle.GREEN else FaceStyle.MUTED, 1.8f / 14f)
            )
            val sc = FaceStyle.textPaint(c.px(11f), FaceStyle.MUTED)
            listOf(135f to "0", 171f to "25", 207f to "50", 243f to "75", 279f to "100")
                .forEach { canvas.drawText(it.second, c.X(it.first), c.Y(215f), sc) }

            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            bar(c, 234f, if (lv in 0..100) lv else 0, vColor)
            bar(c, 271f, FaceData.watchBattery(context).coerceIn(0, 100), FaceStyle.CYAN)
            val lab = FaceStyle.textPaint(c.px(12f), FaceStyle.MUTED, 1.2f / 12f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(126f), c.Y(245f), lab)
            canvas.drawText(pv, c.X(327f), c.Y(247f), FaceStyle.textPaint(c.px(23f), vColor, -0.2f / 23f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(126f), c.Y(282f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(327f), c.Y(284f), FaceStyle.textPaint(c.px(23f), FaceStyle.CYAN, -0.2f / 23f))

            val etaTarget = phone?.etaTarget ?: -1
            canvas.drawText(
                if (etaTarget > 0) context.getString(com.emjapps.tensio.wear.R.string.label_eta, etaTarget) else context.getString(com.emjapps.tensio.wear.R.string.label_eta_generic),
                c.X(151f), c.Y(323f), lab
            )
            val eta = phone?.etaMin ?: -1
            canvas.drawText(
                if (eta > 0) "$eta min" else "—",
                c.X(151f), c.Y(351f), FaceStyle.textPaint(c.px(25f), FaceStyle.CHAMPAGNE, -0.3f / 25f)
            )
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_temp), c.X(299f), c.Y(323f), lab)
            canvas.drawText(FaceData.tempValue(), c.X(299f), c.Y(351f), FaceStyle.textPaint(c.px(25f), FaceStyle.WHITE, -0.3f / 25f))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, 162f, aod = true)
            canvas.drawText(timeText(c), c.X(225f), c.Y(164f), FaceStyle.textPaint(c.px(67f), FaceStyle.WHITE, 1f / 67f))
            val (pv, lv) = FaceData.phoneValue()
            val lab = FaceStyle.textPaint(c.px(12f), FaceStyle.WHITE, 1.2f / 12f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(126f), c.Y(245f), lab)
            canvas.drawText(pv, c.X(327f), c.Y(247f), FaceStyle.textPaint(c.px(23f), FaceStyle.semantic(lv), -0.2f / 23f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(126f), c.Y(282f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(327f), c.Y(284f), FaceStyle.textPaint(c.px(23f), FaceStyle.WHITE, -0.2f / 23f))
            val eta = FaceData.phone?.etaMin ?: -1
            val etaTarget = FaceData.phone?.etaTarget ?: -1
            canvas.drawText(
                if (etaTarget > 0) context.getString(com.emjapps.tensio.wear.R.string.label_eta, etaTarget) else context.getString(com.emjapps.tensio.wear.R.string.label_eta_generic),
                c.X(151f), c.Y(323f), lab
            )
            canvas.drawText(if (eta > 0) "$eta min" else "—", c.X(151f), c.Y(351f), FaceStyle.textPaint(c.px(25f), FaceStyle.WHITE, -0.3f / 25f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_temp), c.X(299f), c.Y(323f), lab)
            canvas.drawText(FaceData.tempValue(), c.X(299f), c.Y(351f), FaceStyle.textPaint(c.px(25f), FaceStyle.WHITE, -0.3f / 25f))
        }
    }
}

// ============================================================
// Utilidades compartidas «Real Dark» (bisel metálico + fluido)
// ============================================================
object RealDark {

    /** Bisel metálico con degradado + ticks de graduación + dial interior. */
    fun bezel(c: FaceStyle.Ctx, dialR: Float, aod: Boolean = false) {
        val canvas = c.canvas
        // Bisel exterior metálico
        val r224 = RectF(c.cx - c.px(224f), c.cy - c.px(224f), c.cx + c.px(224f), c.cy + c.px(224f))
        val metal = LinearGradient(
            r224.left + r224.width() * 0.1f, r224.top,
            r224.left + r224.width() * 0.88f, r224.bottom,
            intArrayOf(0xFF282D30.toInt(), 0xFF191D20.toInt(), 0xFF000000.toInt(),
                0xFF12161A.toInt(), 0xFF191D20.toInt(), 0xFF000000.toInt()),
            floatArrayOf(0f, 0.16f, 0.37f, 0.63f, 0.86f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(c.cx, c.cy, c.px(224f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL; shader = metal
        })
        canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.strokePaint(c.px(1.25f), FaceStyle.TRACK))
        canvas.drawCircle(c.cx, c.cy, c.px(220f), FaceStyle.strokePaint(c.px(2f), FaceStyle.BLACK))
        canvas.drawCircle(c.cx, c.cy, c.px(216f), FaceStyle.strokePaint(c.px(0.8f), FaceStyle.CHAMPAGNE, alpha = if (aod) 60 else 158))

        // Ticks del bisel: mayores champagne, menores tenues
        for (i in 0 until 60) {
            val a = Math.toRadians((i * 6 - 90).toDouble())
            val cos = Math.cos(a).toFloat(); val sin = Math.sin(a).toFloat()
            val major = i % 5 == 0
            val rIn = if (major) 203f else 207f
            canvas.drawLine(
                c.cx + c.px(rIn) * cos, c.cy + c.px(rIn) * sin,
                c.cx + c.px(213f) * cos, c.cy + c.px(213f) * sin,
                FaceStyle.strokePaint(
                    c.px(if (major) 2.2f else 0.9f),
                    if (major) FaceStyle.CHAMPAGNE else FaceStyle.MUTED,
                    Paint.Cap.ROUND,
                    if (major) 255 else 86
                )
            )
        }

        // Bisel interior + dial
        val inner = c.px(dialR + 9f)
        canvas.drawCircle(c.cx, c.cy, inner, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(
                c.cx - inner, c.cy - inner, c.cx + inner, c.cy + inner,
                intArrayOf(0xFF000000.toInt(), 0xFF191D20.toInt(), 0xFF12161A.toInt(), 0xFF000000.toInt()),
                floatArrayOf(0f, 0.4f, 0.72f, 1f), Shader.TileMode.CLAMP
            )
        })
        canvas.drawCircle(c.cx, c.cy, inner, FaceStyle.strokePaint(c.px(1.25f), FaceStyle.TRACK))
        canvas.drawCircle(c.cx, c.cy, c.px(dialR), FaceStyle.fillPaint(FaceStyle.BLACK))
        canvas.drawCircle(c.cx, c.cy, c.px(dialR), FaceStyle.strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, alpha = if (aod) 50 else 217))
    }

    /** Fluido dentro de un círculo: nivel como altura + superficie. */
    fun liquid(c: FaceStyle.Ctx, cx: Float, cy: Float, r: Float, level: Int, color: Int) {
        val canvas = c.canvas
        val top = cy - r
        val bottom = cy + r
        val surfaceY = bottom - (level / 100f) * (2 * r)
        val clip = Path().apply { addCircle(cx, cy, r, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clip)
        val g = LinearGradient(
            0f, surfaceY, 0f, bottom,
            android.graphics.Color.argb(70, android.graphics.Color.red(color), android.graphics.Color.green(color), android.graphics.Color.blue(color)),
            android.graphics.Color.argb(22, android.graphics.Color.red(color), android.graphics.Color.green(color), android.graphics.Color.blue(color)),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(cx - r, surfaceY, cx + r, bottom, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = g })
        // Superficie con onda
        val path = Path()
        path.moveTo(cx - r, surfaceY)
        var x = -r
        while (x <= r) {
            val y = surfaceY + r * 0.045f * Math.sin((x / (r * 0.7f)) * Math.PI).toFloat()
            path.lineTo(cx + x, y)
            x += r * 0.05f
        }
        canvas.drawPath(path, FaceStyle.strokePaint(r * 0.014f, color, Paint.Cap.ROUND))
        canvas.restore()
    }

    /** Manecillas analógicas desde el centro del lienzo. */
    fun hands(c: FaceStyle.Ctx, pivotColor: Int, hourW: Float, minW: Float, hourLen: Float, minLen: Float) {
        val hour = c.zdt.hour
        val minute = c.zdt.minute
        val ha = Math.toRadians((hour % 12 * 30 + minute * 0.5 - 90).toDouble())
        val ma = Math.toRadians((minute * 6 - 90).toDouble())
        c.canvas.drawLine(c.cx, c.cy, c.cx + c.px(hourLen) * Math.cos(ha).toFloat(), c.cy + c.px(hourLen) * Math.sin(ha).toFloat(),
            FaceStyle.strokePaint(c.px(hourW), FaceStyle.WHITE, Paint.Cap.ROUND))
        c.canvas.drawLine(c.cx, c.cy, c.cx + c.px(minLen) * Math.cos(ma).toFloat(), c.cy + c.px(minLen) * Math.sin(ma).toFloat(),
            FaceStyle.strokePaint(c.px(minW), pivotColor, Paint.Cap.ROUND))
        c.canvas.drawCircle(c.cx, c.cy, c.px(6f), FaceStyle.fillPaint(pivotColor))
        c.canvas.drawCircle(c.cx, c.cy, c.px(2f), FaceStyle.fillPaint(FaceStyle.BLACK))
    }
}
