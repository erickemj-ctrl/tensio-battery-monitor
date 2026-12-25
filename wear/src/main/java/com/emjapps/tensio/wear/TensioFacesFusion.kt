// TENSIO Wear — las 6 esferas «Fusion Edition»
// Geometría completa de TENSIO_FUSION_EDITION (lienzo 450×450): anillos
// finos champagne + ticks de graduación (12 mayores + 48 menores), icono
// rayo TENSIO, arcos de nivel y fluidos con doble onda. Datos reales vía
// Data Layer local.
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, r1 = 219f, r2 = 215f, r3 = 204f, r4 = 188f, r5 = 182f)
            RealDark.ticks(c, 211f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f)
            RealDark.bolt(c, 207.5f, 74.5f, 0.324f)

            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = FaceStyle.fillColor(level, charging)

            // Anillo de nivel (track + progreso) a r=194
            RealDark.ringLevel(c, 194f, if (level in 0..100) level else -1, 3.4f, color, trackW = 2f)

            // Cámara de fluido dentro del dial
            RealDark.wave(c, 45f, 405f, waveTop(406f, 45f, 361f, level), 406f, color, clipR = 178f)

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(129f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(220f), FaceStyle.textPaint(c.px(76f), FaceStyle.WHITE, 1f / 76f))
            RealDark.divider(c, 162f, 333f, 288f, 333f, 179)
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(225f), c.Y(260f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(pv, c.X(225f), c.Y(312f), FaceStyle.textPaint(c.px(53f), if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv), -0.6f / 53f))
            canvas.drawText(
                "${context.getString(com.emjapps.tensio.wear.R.string.label_watch)}  ${FaceData.watchValue(context)}",
                c.X(225f), c.Y(363f), FaceStyle.textPaint(c.px(20f), FaceStyle.WHITE, 0.9f / 20f)
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, r1 = 219f, r2 = 215f, r3 = 204f, r4 = 188f, r5 = 182f, aod = true)
            RealDark.ticks(c, 211f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(129f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(220f), FaceStyle.textPaint(c.px(76f), FaceStyle.WHITE, 1f / 76f))
            RealDark.divider(c, 162f, 333f, 288f, 333f, 80)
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
// 02 · Chronos — analógica con números, subesferas fluidas y arcos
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        private fun subFluid(c: FaceStyle.Ctx, x: Float, y: Float, level: Int, color: Int, label: String, value: String) {
            val canvas = c.canvas
            val ccx = c.X(x); val ccy = c.Y(y)
            canvas.drawCircle(ccx, ccy, c.px(55f), FaceStyle.fillPaint(0xFF12161A.toInt()))
            canvas.drawCircle(ccx, ccy, c.px(55f), FaceStyle.strokePaint(c.px(1.15f), FaceStyle.CHAMPAGNE))
            canvas.drawCircle(ccx, ccy, c.px(51f), FaceStyle.fillPaint(android.graphics.Color.BLACK))
            canvas.drawCircle(ccx, ccy, c.px(51f), FaceStyle.strokePaint(c.px(1f), FaceStyle.TRACK))
            // Fluido dentro de la subesfera
            RealDark.wave(c, x - 50f, x + 50f, waveTop(y + 50f, y - 50f, 100f, level), y + 50f, color, clipCircle = Triple(ccx, ccy, 49f))
            // Arco de nivel alrededor de la subesfera
            canvas.save()
            canvas.translate(ccx - c.cx, ccy - c.cy)
            canvas.drawArc(
                RectF(c.cx - c.px(52f), c.cy - c.px(52f), c.cx + c.px(52f), c.cy + c.px(52f)),
                -90f, 360f, false, FaceStyle.strokePaint(c.px(1.8f), FaceStyle.TRACK, Paint.Cap.ROUND)
            )
            if (level in 0..100) {
                canvas.drawArc(
                    RectF(c.cx - c.px(52f), c.cy - c.px(52f), c.cx + c.px(52f), c.cy + c.px(52f)),
                    -90f, 360f * level / 100f, false, FaceStyle.strokePaint(c.px(2.2f), color, Paint.Cap.ROUND)
                )
            }
            canvas.restore()
            canvas.drawText(label, ccx, c.Y(y - 5f), FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.2f / 13f))
            canvas.drawText(value, ccx, c.Y(y + 20f), FaceStyle.textPaint(c.px(27f), FaceStyle.WHITE, -0.3f / 27f))
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, r1 = 218f, r2 = 214f, r3 = 201f)
            RealDark.ticks(c, 210f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f)
            RealDark.bolt(c, 209f, 92f, 0.2963f)
            // Números del bisel (minutos 00-55)
            val nums = listOf(
                225f to 42.5f, 318.5f to 67.55f, 386.95f to 136f, 412f to 229.5f,
                386.95f to 323f, 318.5f to 391.45f, 225f to 416.5f, 131.5f to 391.45f,
                63.05f to 323f, 38f to 229.5f, 63.05f to 136f, 131.5f to 67.55f
            )
            val labels = listOf("00", "05", "10", "15", "20", "25", "30", "35", "40", "45", "50", "55")
            val np = FaceStyle.textPaint(c.px(12f), FaceStyle.MUTED)
            nums.forEachIndexed { i, p -> canvas.drawText(labels[i], c.X(p.first), c.Y(p.second), np) }

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(143f), FaceStyle.textPaint(c.px(13f), FaceStyle.MUTED, 1.6f / 13f))
            RealDark.hands(c, pivotColor = FaceStyle.CHAMPAGNE, hourW = 6.5f, minW = 3.5f, hourLen = 87f, minLen = 121f)
            RealDark.divider(c, 225f, 301f, 225f, 358f, 179)

            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)
            subFluid(c, 147f, 330f, if (lv in 0..100) lv else -1, vColor, context.getString(com.emjapps.tensio.wear.R.string.label_phone), pv)
            subFluid(c, 303f, 330f, FaceData.watchBattery(context), FaceStyle.CYAN, context.getString(com.emjapps.tensio.wear.R.string.label_watch), FaceData.watchValue(context))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, r1 = 218f, r2 = 214f, r3 = 201f, aod = true)
            RealDark.ticks(c, 210f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(143f), FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.6f / 13f))
            RealDark.hands(c, pivotColor = FaceStyle.WHITE, hourW = 5f, minW = 3f, hourLen = 87f, minLen = 121f)
            RealDark.divider(c, 225f, 301f, 225f, 358f, 80)
            val (pv, lv) = FaceData.phoneValue()
            Fusion.sub(c, 147f, 325f, if (lv in 0..100) lv else -1, FaceStyle.semantic(lv), context.getString(com.emjapps.tensio.wear.R.string.label_phone), pv, context, aod = true)
            Fusion.sub(c, 303f, 325f, FaceData.watchBattery(context), FaceStyle.WHITE, context.getString(com.emjapps.tensio.wear.R.string.label_watch), FaceData.watchValue(context), context, aod = true)
        }
    }
}

// ============================================================
// 03 · Hydra — hora apilada con fluidos laterales y dos puntos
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, r1 = 219f, r2 = 215f, r3 = 201f)
            RealDark.ticks(c, 211f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f)
            RealDark.bolt(c, 207.5f, 65.5f, 0.324f)

            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)

            // Columnas de fluido a los lados (nivel móvil / reloj)
            RealDark.wave(c, 69f, 141f, waveTop(296f, 186f, 110f, if (lv in 0..100) lv else -1), 296f, vColor, clipRect = floatArrayOf(69f, 186f, 141f, 296f))
            RealDark.wave(c, 309f, 381f, waveTop(296f, 195f, 101f, FaceData.watchBattery(context)), 296f, FaceStyle.CYAN, clipRect = floatArrayOf(309f, 195f, 381f, 296f))

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(117f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            val parts = timeText(c).split(":")
            val big = FaceStyle.textPaint(c.px(87f), FaceStyle.WHITE, -1f / 87f)
            canvas.drawText(parts.getOrElse(0) { "00" }.padStart(2, '0'), c.X(225f), c.Y(210f), big)
            canvas.drawText(parts.getOrElse(1) { "00" }, c.X(225f), c.Y(300f), big)
            // Los dos puntos champagne entre los bloques de hora
            canvas.drawCircle(c.X(225f), c.Y(224f), c.px(2.5f), FaceStyle.fillPaint(FaceStyle.CHAMPAGNE))
            canvas.drawCircle(c.X(225f), c.Y(235f), c.px(2.5f), FaceStyle.fillPaint(FaceStyle.CHAMPAGNE))

            RealDark.divider(c, 180f, 342f, 270f, 342f, 166)
            canvas.drawText(pv, c.X(105f), c.Y(334f), FaceStyle.textPaint(c.px(31f), vColor, -0.4f / 31f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(105f), c.Y(354f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.4f / 14f))
            canvas.drawText(FaceData.watchValue(context), c.X(345f), c.Y(334f), FaceStyle.textPaint(c.px(31f), FaceStyle.CYAN, -0.4f / 31f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(345f), c.Y(354f), FaceStyle.textPaint(c.px(14f), FaceStyle.MUTED, 1.4f / 14f))
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, r1 = 219f, r2 = 215f, r3 = 201f, aod = true)
            RealDark.ticks(c, 211f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(117f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            val parts = timeText(c).split(":")
            val big = FaceStyle.textPaint(c.px(87f), FaceStyle.WHITE, -1f / 87f)
            canvas.drawText(parts.getOrElse(0) { "00" }.padStart(2, '0'), c.X(225f), c.Y(210f), big)
            canvas.drawText(parts.getOrElse(1) { "00" }, c.X(225f), c.Y(300f), big)
            canvas.drawCircle(c.X(225f), c.Y(224f), c.px(2.5f), FaceStyle.fillPaint(FaceStyle.WHITE))
            canvas.drawCircle(c.X(225f), c.Y(235f), c.px(2.5f), FaceStyle.fillPaint(FaceStyle.WHITE))
            RealDark.divider(c, 180f, 342f, 270f, 342f, 80)
            val (pv, lv) = FaceData.phoneValue()
            canvas.drawText(pv, c.X(105f), c.Y(334f), FaceStyle.textPaint(c.px(31f), FaceStyle.semantic(lv), -0.4f / 31f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(105f), c.Y(354f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.4f / 14f))
            canvas.drawText(FaceData.watchValue(context), c.X(345f), c.Y(334f), FaceStyle.textPaint(c.px(31f), FaceStyle.WHITE, -0.4f / 31f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(345f), c.Y(354f), FaceStyle.textPaint(c.px(14f), FaceStyle.WHITE, 1.4f / 14f))
        }
    }
}

// ============================================================
// 04 · Spectra — dos columnas con barras y anillos de guiones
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        private fun bar(c: FaceStyle.Ctx, x: Float, pct: Int, color: Int) {
            val canvas = c.canvas
            val left = c.X(x); val top = c.Y(319f)
            canvas.drawRoundRect(left, top, c.X(x + 104f), top + c.px(5f), c.px(2.5f), c.px(2.5f), FaceStyle.fillPaint(FaceStyle.TRACK))
            if (pct in 0..100) {
                val right = c.X(x + 104f * pct / 100f)
                canvas.drawRoundRect(left, top, right, top + c.px(5f), c.px(2.5f), c.px(2.5f), FaceStyle.fillPaint(color))
            }
        }

        /** Anillo de guiones: 60 segmentos, progreso en color desde las 12. */
        private fun dashRing(c: FaceStyle.Ctx, r: Float, w: Float, pct: Int, color: Int) {
            val canvas = c.canvas
            val oval = RectF(c.cx - c.px(r), c.cy - c.px(r), c.cx + c.px(r), c.cy + c.px(r))
            for (i in 0 until 60) {
                val on = pct in 0..100 && i < 60 * pct / 100
                canvas.drawArc(
                    oval, (i * 6 - 87f), 4.2f, false,
                    FaceStyle.strokePaint(c.px(w), if (on) color else FaceStyle.TRACK, Paint.Cap.ROUND)
                )
            }
        }

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, r1 = 219f, r2 = 212f, r3 = -1f, ringW1 = 1f, ringAlpha1 = 191)
            RealDark.bolt(c, 206.5f, 77.5f, 0.3426f)

            val phone = FaceData.phone
            val charging = phone?.charging == true
            val (pv, lv) = FaceData.phoneValue()
            val vColor = if (charging) FaceStyle.GREEN else FaceStyle.semantic(lv)

            dashRing(c, 204f, 4.8f, if (lv in 0..100) lv else -1, vColor)
            dashRing(c, 187f, 3f, FaceData.watchBattery(context).coerceIn(0, 100), FaceStyle.CYAN)

            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(136f), FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(225f), FaceStyle.textPaint(c.px(76f), FaceStyle.WHITE, 1f / 76f))
            RealDark.divider(c, 225f, 260f, 225f, 335f, 153)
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
            Fusion.rings(c, r1 = 219f, r2 = 212f, r3 = -1f, ringW1 = 1f, ringAlpha1 = 90, aod = true)
            canvas.drawText(FaceStyle.dateText(c.zdt), c.X(225f), c.Y(136f), FaceStyle.textPaint(c.px(15f), FaceStyle.WHITE, 1.6f / 15f))
            canvas.drawText(timeText(c), c.X(225f), c.Y(225f), FaceStyle.textPaint(c.px(76f), FaceStyle.WHITE, 1f / 76f))
            RealDark.divider(c, 225f, 260f, 225f, 335f, 70)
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
// 05 · Matrix — panel de datos con escala, guías y barras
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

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
            Fusion.rings(c, r1 = 219f, r2 = 215f, r3 = 205f)
            RealDark.ticks(c, 211f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f)
            RealDark.bolt(c, 209.5f, 52.5f, 0.287f)

            val phone = FaceData.phone
            val charging = phone?.charging == true
            canvas.drawText(timeText(c), c.X(225f), c.Y(142f), FaceStyle.textPaint(c.px(70f), FaceStyle.WHITE, 1f / 70f))
            if (charging) {
                // Rayo verde pequeño junto a CARGANDO
                val p = Path().apply {
                    moveTo(c.X(157f), c.Y(154f)); lineTo(c.X(149f), c.Y(165f)); lineTo(c.X(155f), c.Y(165f))
                    lineTo(c.X(153f), c.Y(173f)); lineTo(c.X(163f), c.Y(161f)); lineTo(c.X(157f), c.Y(161f)); close()
                }
                canvas.drawPath(p, FaceStyle.fillPaint(FaceStyle.GREEN))
            }
            canvas.drawText(
                if (charging) context.getString(com.emjapps.tensio.wear.R.string.label_charging) else context.getString(com.emjapps.tensio.wear.R.string.label_phone),
                c.X(239f), c.Y(167f),
                FaceStyle.textPaint(c.px(14f), if (charging) FaceStyle.GREEN else FaceStyle.MUTED, 1.8f / 14f)
            )
            // Guías verticales de la escala
            listOf(137f, 183f, 229f, 275f, 321f).forEach {
                canvas.drawLine(c.X(it), c.Y(204f), c.X(it), c.Y(292f), FaceStyle.strokePaint(c.px(1f), FaceStyle.TRACK))
            }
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

            RealDark.divider(c, 94f, 305f, 356f, 305f, 166)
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
            Fusion.rings(c, r1 = 219f, r2 = 215f, r3 = 205f, aod = true)
            RealDark.ticks(c, 211f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f, aod = true)
            canvas.drawText(timeText(c), c.X(225f), c.Y(142f), FaceStyle.textPaint(c.px(70f), FaceStyle.WHITE, 1f / 70f))
            val (pv, lv) = FaceData.phoneValue()
            val lab = FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.2f / 13f)
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone), c.X(127f), c.Y(240f), lab)
            canvas.drawText(pv, c.X(371f), c.Y(242f), FaceStyle.textPaint(c.px(24f), FaceStyle.semantic(lv), -0.2f / 24f))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch), c.X(127f), c.Y(282f), lab)
            canvas.drawText(FaceData.watchValue(context), c.X(371f), c.Y(284f), FaceStyle.textPaint(c.px(24f), FaceStyle.WHITE, -0.2f / 24f))
            RealDark.divider(c, 94f, 305f, 356f, 305f, 80)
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
// 06 · Vortex — apilado central con banda y anillo de nivel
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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 333L) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            val canvas = c.canvas
            Fusion.rings(c, r1 = 220f, r2 = 216f, r3 = 206f, r4 = 199f, r5 = 168f)
            RealDark.ticks(c, 212f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f)
            RealDark.bolt(c, 205.5f, 82.5f, 0.3611f)

            val phone = FaceData.phone
            val level = phone?.level ?: -1
            val charging = phone?.charging == true
            val color = FaceStyle.fillColor(level, charging)

            // Banda entre 168 y 199 + anillo de nivel a r=181.5
            canvas.drawCircle(c.cx, c.cy, c.px(183.5f), FaceStyle.fillPaint(0xFF0B0E11.toInt()))
            canvas.drawCircle(c.cx, c.cy, c.px(199f), FaceStyle.strokePaint(c.px(1.1f), FaceStyle.CHAMPAGNE, alpha = 166))
            canvas.drawCircle(c.cx, c.cy, c.px(168f), FaceStyle.strokePaint(c.px(1.15f), FaceStyle.CHAMPAGNE, alpha = 186))
            RealDark.ringLevel(c, 181.5f, if (level in 0..100) level else -1, 2.4f, color, trackW = 1.8f)

            // Onda a todo el ancho
            RealDark.wave(c, 24f, 426f, waveTop(427f, 119f, 308f, level), 427f, color, clipR = 166f)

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
            Fusion.rings(c, r1 = 220f, r2 = 216f, r3 = 206f, r4 = 199f, r5 = 168f, aod = true)
            RealDark.ticks(c, 212f, majorLen = 9f, minorLen = 2f, minorColor = 0xFF282D30.toInt(), majorW = 2.1f, minorW = 1.4f, aod = true)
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
    fun rings(
        c: FaceStyle.Ctx,
        r1: Float = 219f, r2: Float = 215f, r3: Float = 204f,
        r4: Float = -1f, r5: Float = -1f,
        ringW1: Float = 0.9f, ringAlpha1: Int = 173,
        aod: Boolean = false
    ) {
        val canvas = c.canvas
        val champ = if (aod) 70 else 173
        val champ2 = if (aod) 72 else 186
        canvas.drawCircle(c.cx, c.cy, c.px(r1), FaceStyle.strokePaint(c.px(ringW1), FaceStyle.CHAMPAGNE, alpha = if (aod) champ / 2 else ringAlpha1))
        canvas.drawCircle(c.cx, c.cy, c.px(r2), FaceStyle.strokePaint(c.px(1.1f), FaceStyle.TRACK))
        if (r3 > 0f) canvas.drawCircle(c.cx, c.cy, c.px(r3), FaceStyle.strokePaint(c.px(0.85f), FaceStyle.TRACK))
        if (r4 > 0f) canvas.drawCircle(c.cx, c.cy, c.px(r4), FaceStyle.strokePaint(c.px(1f), FaceStyle.CHAMPAGNE, alpha = champ2))
        if (r5 > 0f) canvas.drawCircle(c.cx, c.cy, c.px(r5), FaceStyle.strokePaint(c.px(1.3f), FaceStyle.TRACK))
    }

    /** Subesfera compacta con arco de nivel (modo AOD). */
    fun sub(c: FaceStyle.Ctx, x: Float, yLabel: Float, level: Int, color: Int, label: String, value: String, context: Context, aod: Boolean = false) {
        val canvas = c.canvas
        val ccx = c.X(x)
        val ccy = c.Y(yLabel + 25f)
        val r = c.px(42f)
        canvas.drawCircle(ccx, ccy, r, FaceStyle.strokePaint(c.px(1.2f), FaceStyle.TRACK))
        if (level in 0..100) {
            canvas.drawArc(ccx - r, ccy - r, ccx + r, ccy + r, -90f, level * 3.6f, false, FaceStyle.strokePaint(c.px(2.6f), color, Paint.Cap.ROUND))
        }
        canvas.drawText(label, ccx, c.Y(yLabel), FaceStyle.textPaint(c.px(13f), FaceStyle.WHITE, 1.2f / 13f))
        canvas.drawText(value, ccx, c.Y(yLabel + 25f), FaceStyle.textPaint(c.px(27f), color, -0.3f / 27f))
    }
}
