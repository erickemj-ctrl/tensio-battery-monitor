// TENSIO Wear — las 6 esferas «Real Dark» (bisel metálico + fluidos)
// Geometría completa de TENSIO_REAL_DARK (lienzo 450×450): bisel metálico
// con degradado + brillos + destellos, ticks de graduación, arcos de nivel,
// cámara de fluido con doble onda e icono rayo TENSIO. Datos reales vía
// Data Layer local.
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, dialR = 160f, innerR = 169f)
            RealDark.glints(c)
            RealDark.bolt(c, 208.5f, 88.5f, 0.3055f)

            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = FaceStyle.fillColor(level, charging)

            // Anillo de nivel grueso (track + progreso) + arco fino exterior
            RealDark.ringLevel(c, 186f, if (level in 0..100) level else -1, 10f, color)
            canvas.drawArc(
                RectF(c.cx - c.px(192f), c.cy - c.px(192f), c.cx + c.px(192f), c.cy + c.px(192f)),
                -90f, 270f, false, FaceStyle.strokePaint(c.px(0.7f), FaceStyle.WHITE, alpha = 77)
            )

            // Fluido: nivel como altura de la onda dentro del dial
            RealDark.wave(c, 67f, 383f, waveTop(385f, 67f, 318f, level), 385f, color, clipR = 154f)

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(138f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(220f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))
            RealDark.divider(c, 178f, 319f, 272f, 319f, 163)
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
            RealDark.bezel(c, dialR = 160f, innerR = 169f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(138f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(220f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))
            RealDark.divider(c, 178f, 319f, 272f, 319f, 70)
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        private fun subFluid(c: FaceStyle.Ctx, x: Float, y: Float, level: Int, color: Int, label: String, value: String) {
            val canvas = c.canvas
            val ccx = c.X(x); val ccy = c.Y(y)
            canvas.drawCircle(ccx, ccy, c.px(49f), FaceStyle.fillPaint(0xFF12161A.toInt()))
            canvas.drawCircle(ccx, ccy, c.px(49f), FaceStyle.strokePaint(c.px(1.35f), FaceStyle.CHAMPAGNE))
            canvas.drawCircle(ccx, ccy, c.px(45f), FaceStyle.fillPaint(Color.BLACK))
            canvas.drawCircle(ccx, ccy, c.px(45f), FaceStyle.strokePaint(c.px(1.4f), FaceStyle.TRACK))
            // Fluido dentro de la subesfera (nivel como altura)
            RealDark.wave(c, x - 44f, x + 44f, waveTop(y + 44f, y - 44f, 88f, level), y + 44f, color, clipCircle = Triple(ccx, ccy, 43f))
            canvas.drawText(label, ccx, c.Y(y - 5f), FaceStyle.textPaint(c.px(12f), FaceStyle.WHITE, 1.2f / 12f))
            canvas.drawText(value, ccx, c.Y(y + 21f), FaceStyle.textPaint(c.px(26f), FaceStyle.WHITE, -0.3f / 26f))
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, dialR = 169f, innerR = 178f)
            RealDark.glints(c)
            RealDark.bolt(c, 208f, 93f, 0.3148f)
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
            RealDark.hands(c, pivotColor = FaceStyle.CHAMPAGNE, hourW = 7f, minW = 3.6f, hourLen = 98f, minLen = 139f)
            RealDark.divider(c, 225f, 285f, 225f, 348f, 128)

            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            subFluid(c, 150f, 315f, if (lv in 0..100) lv else -1, vColor, context.getString(com.emjapps.tensio.wear.R.string.label_phone), pv)
            subFluid(c, 300f, 315f, FaceData.watchBattery(context), FaceStyle.CYAN, context.getString(com.emjapps.tensio.wear.R.string.label_watch), FaceData.watchValue(context))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, dialR = 169f, innerR = 178f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(142f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f))
            RealDark.hands(c, pivotColor = FaceStyle.WHITE, hourW = 5f, minW = 3f, hourLen = 98f, minLen = 139f)
            RealDark.divider(c, 225f, 285f, 225f, 348f, 60)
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, dialR = 169f, innerR = 178f)
            RealDark.glints(c)
            RealDark.bolt(c, 209f, 84f, 0.2963f)

            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = FaceStyle.fillColor(level, charging)
            val watchLevel = FaceData.watchBattery(context)

            // Columnas de fluido (nivel de móvil / reloj como altura)
            RealDark.wave(c, 103f, 208f, waveTop(310f, 218f, 92f, level), 310f, color, clipR = -1f, clipRect = floatArrayOf(103f, 240f, 208f, 310f))
            RealDark.wave(c, 242f, 347f, waveTop(310f, 218f, 92f, watchLevel), 310f, FaceStyle.CYAN, clipR = -1f, clipRect = floatArrayOf(242f, 240f, 347f, 310f))

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(132f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.6f / 14f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(200f), FaceStyle.textPaint(c.px(68f), FaceStyle.WHITE, 1f / 68f))
            RealDark.divider(c, 225f, 218f, 225f, 320f, 135)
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
            RealDark.bezel(c, dialR = 169f, innerR = 178f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(132f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(200f), FaceStyle.textPaint(c.px(68f), FaceStyle.WHITE, 1f / 68f))
            RealDark.divider(c, 225f, 218f, 225f, 320f, 65)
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        /** Medidor de guiones a lo largo del borde inferior (r=196). */
        private fun gauge(c: FaceStyle.Ctx, pct: Int, color: Int) {
            val canvas = c.canvas
            val n = 32
            for (i in 0 until n) {
                val ang = Math.toRadians((155.0 - i * 130.0 / (n - 1)))
                val on = pct in 0..100 && i < n * pct / 100
                val rIn = if (on) 191f else 193f
                val rOut = 199f
                val cos = Math.cos(ang).toFloat(); val sin = Math.sin(ang).toFloat()
                canvas.drawLine(
                    c.cx + c.px(rIn) * cos, c.cy + c.px(rIn) * sin,
                    c.cx + c.px(rOut) * cos, c.cy + c.px(rOut) * sin,
                    FaceStyle.strokePaint(c.px(if (on) 3.2f else 2.2f), if (on) color else FaceStyle.TRACK, Paint.Cap.ROUND)
                )
            }
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, dialR = 165f, innerR = 174f)
            RealDark.glints(c)
            RealDark.bolt(c, 209f, 91f, 0.2963f)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(139f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.6f / 14f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(218f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))

            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            val lab = FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 1.2f / 13f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(128f), c.Y(266f), lab)
            canvas.drawText(pv, c.X(332f), c.Y(267f), FaceStyle.textPaint(c.px(24f), vColor, -0.2f / 24f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(128f), c.Y(301f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(332f), c.Y(302f), FaceStyle.textPaint(c.px(24f), FaceStyle.CYAN, -0.2f / 24f))

            // Medidor 0-100 con guiones en el borde inferior
            canvas.drawText("0", c.X(139f), c.Y(339f), FaceStyle.textPaint(c.px(12f), FaceStyle.MUTED))
            canvas.drawText("100", c.X(287f), c.Y(339f), FaceStyle.textPaint(c.px(12f), FaceStyle.MUTED))
            gauge(c, if (lv in 0..100) lv else -1, vColor)
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, dialR = 165f, innerR = 174f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(139f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.6f / 14f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(218f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))
            val (pv, lv) = FaceData.phoneValue()
            val lab = FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.2f / 13f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(128f), c.Y(266f), lab)
            canvas.drawText(pv, c.X(332f), c.Y(267f), FaceStyle.textPaint(c.px(24f), FaceStyle.semantic(lv), -0.2f / 24f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(128f), c.Y(301f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(332f), c.Y(302f), FaceStyle.textPaint(c.px(24f), FaceStyle.WHITE, -0.2f / 24f))
            gauge(c, if (lv in 0..100) lv else -1, FaceStyle.semantic(lv))
        }
    }
}

// ============================================================
// 05 · Obsidian — minimal sobre bisel con anillo de nivel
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            // Bisel propio: metálico + anillos champagne + banda interior
            RealDark.bezelMetal(c, aod = false, w224 = 1.4f)
            canvas.drawCircle(c.cx, c.cy, c.px(220f), FaceStyle.strokePaint(c.px(0.9f), FaceStyle.CHAMPAGNE, alpha = 173))
            canvas.drawCircle(c.cx, c.cy, c.px(214f), FaceStyle.strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, alpha = 186))
            RealDark.ticks(c, 211f, majorLen = 0f, minorLen = 0f, minorColor = 0xFFFFFFFF.toInt(), minorW = 1.4f, majorW = 3.2f)
            // Banda entre 159 y 214
            canvas.drawCircle(c.cx, c.cy, c.px(186f), FaceStyle.fillPaint(0xFF0B0E11.toInt()))
            canvas.drawCircle(c.cx, c.cy, c.px(163f), FaceStyle.strokePaint(c.px(1.1f), FaceStyle.BLACK))
            canvas.drawCircle(c.cx, c.cy, c.px(159f), FaceStyle.fillPaint(FaceStyle.BLACK))
            canvas.drawCircle(c.cx, c.cy, c.px(159f), FaceStyle.strokePaint(c.px(1.2f), FaceStyle.CHAMPAGNE, alpha = 230))
            RealDark.glints(c, floatArrayOf(70.92f, 214.3f, 1.7f, 366.24f, 256.03f, 1.25f, 319.16f, 365.17f, 1.1f, 113.72f, 329.86f, 1f))
            RealDark.bolt(c, 207.5f, 87.5f, 0.324f)

            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = FaceStyle.fillColor(level, charging)

            // Anillo de nivel fino
            RealDark.ringLevel(c, 176f, if (level in 0..100) level else -1, 3.3f, color, trackW = 2.3f)

            // Onda a todo el ancho del dial
            RealDark.wave(c, 9f, 441f, waveTop(443f, 102f, 341f, level), 443f, color, clipR = 157f)

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(140f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(218f), FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, 1f / 72f))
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
            RealDark.bezelMetal(c, aod = true, w224 = 1.4f)
            canvas.drawCircle(c.cx, c.cy, c.px(220f), FaceStyle.strokePaint(c.px(0.9f), FaceStyle.CHAMPAGNE, alpha = 80))
            canvas.drawCircle(c.cx, c.cy, c.px(214f), FaceStyle.strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, alpha = 88))
            RealDark.ticks(c, 211f, majorLen = 0f, minorLen = 0f, minorColor = 0xFFFFFFFF.toInt(), minorW = 1.4f, majorW = 3.2f, aod = true)
            canvas.drawCircle(c.cx, c.cy, c.px(186f), FaceStyle.fillPaint(0xFF0B0E11.toInt()))
            canvas.drawCircle(c.cx, c.cy, c.px(163f), FaceStyle.strokePaint(c.px(1.1f), FaceStyle.BLACK))
            canvas.drawCircle(c.cx, c.cy, c.px(159f), FaceStyle.fillPaint(FaceStyle.BLACK))
            canvas.drawCircle(c.cx, c.cy, c.px(159f), FaceStyle.strokePaint(c.px(1.2f), FaceStyle.CHAMPAGNE, alpha = 110))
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
// 06 · Nightfall — panel con barras, arcos laterales y datos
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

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

        /** Arcos laterales de nivel (r=187, w=9): izq. móvil, dcha. reloj. */
        private fun sideArcs(c: FaceStyle.Ctx, phoneLevel: Int, phoneColor: Int, watchLevel: Int) {
            val canvas = c.canvas
            val r = c.px(187f)
            val oval = RectF(c.cx - r, c.cy - r, c.cx + r, c.cy + r)
            val track = FaceStyle.strokePaint(c.px(9f), FaceStyle.TRACK, Paint.Cap.ROUND)
            val wp = FaceStyle.strokePaint(c.px(9f), phoneColor, Paint.Cap.ROUND)
            val ww = FaceStyle.strokePaint(c.px(9f), FaceStyle.CYAN, Paint.Cap.ROUND)
            // Izquierda: fondo → arriba por la izquierda
            canvas.drawArc(oval, 90f, 180f, false, track)
            if (phoneLevel in 0..100) canvas.drawArc(oval, 90f, 180f * phoneLevel / 100f, false, wp)
            // Derecha: arriba → fondo por la derecha
            canvas.drawArc(oval, 270f, 180f, false, track)
            if (watchLevel in 0..100) canvas.drawArc(oval, 270f, 180f * watchLevel / 100f, false, ww)
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            RealDark.bezel(c, dialR = 165f, innerR = 174f)
            RealDark.glints(c)
            RealDark.bolt(c, 210f, 85f, 0.2778f)

            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)

            sideArcs(c, if (lv in 0..100) lv else -1, vColor, FaceData.watchBattery(context).coerceIn(0, 100))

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
            // Líneas de guía verticales tras las barras
            listOf(135f, 171f, 207f, 243f, 279f).forEach {
                canvas.drawLine(c.X(it), c.Y(220f), c.X(it), c.Y(289f), FaceStyle.strokePaint(c.px(0.8f), FaceStyle.TRACK))
            }
            val sc = FaceStyle.textPaint(c.px(11f), FaceStyle.MUTED)
            listOf(135f to "0", 171f to "25", 207f to "50", 243f to "75", 279f to "100")
                .forEach { canvas.drawText(it.second, c.X(it.first), c.Y(215f), sc) }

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
            RealDark.bezel(c, dialR = 165f, innerR = 174f, aod = true)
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
// Utilidades compartidas «Real Dark» / «Fusion»
// ============================================================

/** Y (en coordenadas de diseño) de la superficie del fluido para un nivel. */
fun waveTop(bottom: Float, regionTop: Float, height: Float, level: Int): Float =
    if (level in 0..100) bottom - height * level / 100f else bottom

object RealDark {

    /** Bisel metálico exterior (degradado + brillos) sin el dial interior. */
    fun bezelMetal(c: FaceStyle.Ctx, aod: Boolean = false, w224: Float = 1.25f) {
        val canvas = c.canvas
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
        canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.strokePaint(c.px(w224), FaceStyle.TRACK))
        canvas.drawCircle(c.cx, c.cy, c.px(220f), FaceStyle.strokePaint(c.px(2f), FaceStyle.BLACK))
        canvas.drawCircle(c.cx, c.cy, c.px(216f), FaceStyle.strokePaint(c.px(0.8f), FaceStyle.CHAMPAGNE, alpha = if (aod) 60 else 158))
        // Brillo metálico sobre el bisel (arco blanco tenue arriba)
        val r223 = RectF(c.cx - c.px(223f), c.cy - c.px(223f), c.cx + c.px(223f), c.cy + c.px(223f))
        canvas.drawArc(r223, 185f, 142f, false, FaceStyle.strokePaint(c.px(0.7f), FaceStyle.WHITE, alpha = 36))
    }

    /** Bisel completo (metálico + interior + dial). */
    fun bezel(c: FaceStyle.Ctx, dialR: Float, innerR: Float, aod: Boolean = false) {
        val canvas = c.canvas
        bezelMetal(c, aod)
        // Bisel interior con degradado + brillo
        val inner = c.px(innerR)
        canvas.drawCircle(c.cx, c.cy, inner, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(
                c.cx - inner, c.cy - inner, c.cx + inner, c.cy + inner,
                intArrayOf(0xFF000000.toInt(), 0xFF191D20.toInt(), 0xFF12161A.toInt(), 0xFF000000.toInt()),
                floatArrayOf(0f, 0.4f, 0.72f, 1f), Shader.TileMode.CLAMP
            )
        })
        canvas.drawCircle(c.cx, c.cy, inner, FaceStyle.strokePaint(c.px(1.25f), FaceStyle.TRACK))
        val rIn = RectF(c.cx - inner, c.cy - inner, c.cx + inner, c.cy + inner)
        canvas.drawArc(rIn, 300f, 130f, false, FaceStyle.strokePaint(c.px(0.8f), FaceStyle.WHITE, alpha = 26))
        canvas.drawCircle(c.cx, c.cy, c.px(dialR), FaceStyle.fillPaint(FaceStyle.BLACK))
        canvas.drawCircle(c.cx, c.cy, c.px(dialR), FaceStyle.strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, alpha = if (aod) 50 else 217))
        ticks(c, 213f, aod = aod)
    }

    /**
     * Ticks de graduación en el anillo exterior: 12 mayores (champagne) +
     * 48 menores. Con longitud 0 se dibujan como puntos.
     */
    fun ticks(
        c: FaceStyle.Ctx, outerR: Float,
        majorLen: Float = 10f, minorLen: Float = 3f,
        majorColor: Int = FaceStyle.CHAMPAGNE, minorColor: Int = 0xFF9AA3AA.toInt(),
        majorW: Float = 2f, minorW: Float = 1.1f,
        aod: Boolean = false
    ) {
        val canvas = c.canvas
        val mAlpha = if (aod) 110 else 255
        for (i in 0 until 60) {
            val ang = Math.toRadians((i * 6 - 90).toDouble())
            val cos = Math.cos(ang).toFloat(); val sin = Math.sin(ang).toFloat()
            val major = i % 5 == 0
            val len = if (major) majorLen else minorLen
            val rIn = outerR - len
            val paint = FaceStyle.strokePaint(
                c.px(if (major) majorW else minorW),
                if (major) majorColor else minorColor,
                Paint.Cap.ROUND,
                if (major) mAlpha else mAlpha * 3 / 5
            )
            if (len <= 0f) {
                canvas.drawPoint(c.cx + c.px(outerR) * cos, c.cy + c.px(outerR) * sin, paint)
            } else {
                canvas.drawLine(
                    c.cx + c.px(rIn) * cos, c.cy + c.px(rIn) * sin,
                    c.cx + c.px(outerR) * cos, c.cy + c.px(outerR) * sin, paint
                )
            }
        }
    }

    /** Destellos diminutos sobre el bisel (por defecto los de Blackwater). */
    fun glints(c: FaceStyle.Ctx, pts: FloatArray? = null) {
        val p = pts ?: floatArrayOf(112.68f, 217.2f, 1.7f, 327.96f, 247.62f, 1.25f, 293.64f, 327.18f, 1.1f, 143.88f, 301.44f, 1f)
        var i = 0
        while (i + 2 < p.size) {
            c.canvas.drawCircle(
                c.X(p[i]), c.Y(p[i + 1]), c.px(p[i + 2]),
                FaceStyle.strokePaint(c.px(0.65f), FaceStyle.WHITE, alpha = 38)
            )
            i += 3
        }
    }

    /** Icono rayo TENSIO (champagne) — marca superior de cada esfera. */
    fun bolt(c: FaceStyle.Ctx, x: Float, y: Float, scale: Float, color: Int = FaceStyle.CHAMPAGNE, alpha: Int = 255) {
        val canvas = c.canvas
        canvas.save()
        canvas.translate(c.X(x), c.Y(y))
        canvas.scale(c.px(scale), c.px(scale))
        canvas.translate(6f, 6f)
        val p = Path().apply {
            moveTo(8f, 16f); lineTo(88f, 16f); lineTo(76f, 34f); lineTo(56f, 34f)
            lineTo(36f, 88f); lineTo(15f, 88f); lineTo(35f, 34f); lineTo(8f, 34f); close()
            moveTo(61f, 45f); lineTo(81f, 45f); lineTo(65f, 88f); lineTo(45f, 88f); close()
        }
        canvas.drawPath(p, FaceStyle.fillPaint(color, alpha))
        canvas.restore()
    }

    /**
     * Fluido con superficie ondulada: relleno tenue + doble onda (banda
     * suave + línea blanca) + ondas de reparto. El nivel define la altura.
     */
    fun wave(
        c: FaceStyle.Ctx, left: Float, right: Float, top: Float, bottom: Float, color: Int,
        clipR: Float = -1f,
        clipCircle: Triple<Float, Float, Float>? = null,
        clipRect: FloatArray? = null,
        periods: Float = 1.5f
    ) {
        if (bottom <= top + 1f) return
        val canvas = c.canvas
        val w = right - left
        val amp = w / 26f
        // Fase animada: la onda se mueve en bucle lento (variante «motion»)
        val ph = (android.os.SystemClock.uptimeMillis() % 9000L) / 9000.0 * 2.0 * Math.PI
        val surface = Path()
        surface.moveTo(c.X(left), c.Y(top))
        var x = left
        while (x < right) {
            val t = (x - left) / w
            val y = top + amp * Math.sin(2.0 * Math.PI * periods * t + ph).toFloat()
            surface.lineTo(c.X(x), c.Y(y))
            x += w / 22f
        }
        surface.lineTo(c.X(right), c.Y(top))

        val fill = Path()
        fill.addPath(surface)
        fill.lineTo(c.X(right), c.Y(bottom))
        fill.lineTo(c.X(left), c.Y(bottom))
        fill.close()

        canvas.save()
        when {
            clipCircle != null -> {
                val cl = Path()
                cl.addCircle(c.X(clipCircle.first), c.Y(clipCircle.second), c.px(clipCircle.third), Path.Direction.CW)
                canvas.clipPath(cl)
            }
            clipRect != null -> canvas.clipRect(
                c.X(clipRect[0]), c.Y(clipRect[1]), c.X(clipRect[2]), c.Y(clipRect[3])
            )
            clipR > 0f -> {
                val cl = Path()
                cl.addCircle(c.cx, c.cy, c.px(clipR), Path.Direction.CW)
                canvas.clipPath(cl)
            }
        }
        val r = Color.red(color); val g = Color.green(color); val b = Color.blue(color)
        val grad = LinearGradient(
            0f, c.Y(top - amp), 0f, c.Y(bottom),
            Color.argb(52, r, g, b), Color.argb(14, r, g, b), Shader.TileMode.CLAMP
        )
        canvas.drawPath(fill, Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = grad })
        // Banda suave del contorno + línea blanca de superficie
        canvas.drawPath(surface, FaceStyle.strokePaint(c.px(5.5f), color, alpha = 46))
        canvas.drawPath(surface, FaceStyle.strokePaint(c.px(1f), FaceStyle.WHITE, alpha = 66))
        // Ondas de reparto dentro del fluido
        for (k in 1..2) {
            val yk = top + (bottom - top) * k / 3f
            val rip = Path()
            rip.moveTo(c.X(left + w * 0.1f), c.Y(yk))
            rip.quadTo(c.X(left + w * 0.32f), c.Y(yk - 7f), c.X(left + w * 0.54f), c.Y(yk))
            canvas.drawPath(rip, FaceStyle.strokePaint(c.px(if (k == 1) 1.15f else 0.8f), color, alpha = if (k == 1) 46 else 26))
        }
        canvas.restore()
    }

    /** Anillo de nivel grueso: track + progreso desde las 12. */
    fun ringLevel(c: FaceStyle.Ctx, r: Float, pct: Int, w: Float, color: Int, trackW: Float = w) {
        val canvas = c.canvas
        val oval = RectF(c.cx - c.px(r), c.cy - c.px(r), c.cx + c.px(r), c.cy + c.px(r))
        canvas.drawArc(oval, -90f, 360f, false, FaceStyle.strokePaint(c.px(trackW), FaceStyle.TRACK))
        if (pct in 0..100) {
            canvas.drawArc(oval, -90f, 360f * pct / 100f, false, FaceStyle.strokePaint(c.px(w), color, Paint.Cap.ROUND))
        }
    }

    /** Línea divisoria fina champagne. */
    fun divider(c: FaceStyle.Ctx, x1: Float, y1: Float, x2: Float, y2: Float, alpha: Int = 163) {
        c.canvas.drawLine(
            c.X(x1), c.Y(y1), c.X(x2), c.Y(y2),
            FaceStyle.strokePaint(c.px(0.85f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, alpha)
        )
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
