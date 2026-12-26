// TENSIO Wear — Signature Alerts (paquete de notificaciones premium)
//
// Los 8 diseños de TENSIO_Signature_Alerts (450×450): combinan Real
// Fluid, Fluid Watch II, Finest y AMOLED Minimal. Datos reales; botón
// píldora de referencia (tocar la pantalla cierra la alerta). Entrada
// suave + reflejo breve (≤2,4 s), sin bucles permanentes en la alerta.
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.sin

object SignatureAlerts {

    private val CHAMP = 0xFFF2CA81.toInt()
    private val COPPER = 0xFFE79B77.toInt()
    private val CYAN = 0xFF29B6D8.toInt()
    private val GREEN = 0xFF42D66B.toInt()
    private val CORAL = 0xFFFF5C68.toInt()
    private val AMBER = 0xFFFFB547.toInt()
    private val MUT = 0xFF9AA3AA.toInt()
    private val RING = 0xFF2A2E30.toInt()

    /**
     * Dibuja la alerta Signature. type: LEVEL, FULL, TEMP, PLUGGED,
     * UNPLUGGED, STALE (dato no actualizado) o WATCH_LOW.
     */
    fun draw(context: Context, c: FaceStyle.Ctx, alert: FaceAlert.Alert) {
        val canvas = c.canvas
        canvas.drawColor(Color.BLACK)
        val critical = alert.type == "LEVEL" && (alert.value in 1..20 || alert.percent in 0..20)
        val pct = alert.percent.coerceIn(0, 100)

        when {
            alert.type == "FULL" -> full(context, c, pct, t(alert))
            alert.type == "TEMP" -> temp(context, c, alert, t(alert))
            alert.type == "PLUGGED" -> charging(context, c, pct, alert, t(alert))
            alert.type == "UNPLUGGED" -> interrupted(context, c, pct, t(alert))
            alert.type == "STALE" -> stale(context, c, alert)
            alert.type == "WATCH_LOW" -> watchLow(context, c, pct, t(alert))
            critical -> criticalScreen(context, c, pct, t(alert))
            else -> target(context, c, pct, t(alert))
        }
    }

    /** Tiempo desde la alerta (para la entrada animada de ≤2,4 s). */
    private fun t(alert: FaceAlert.Alert): Float =
        ((android.os.SystemClock.uptimeMillis() - alert.createdAt) / 1000f).coerceIn(0f, 2.4f)

    // ---- Componentes comunes ----

    private fun brandRings(c: FaceStyle.Ctx, color: Int, alpha: Int = 150) {
        c.canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.strokePaint(c.px(1f), 0xFF141719.toInt()))
        c.canvas.drawCircle(c.cx, c.cy, c.px(216f), FaceStyle.strokePaint(c.px(1.4f), color, alpha = alpha))
        c.canvas.drawCircle(c.cx, c.cy, c.px(207f), FaceStyle.strokePaint(c.px(0.8f), RING))
    }

    private fun pill(c: FaceStyle.Ctx, cx: Float, y: Float, w: Float, label: String, accent: Int) {
        val rect = RectF(c.X(cx - w / 2f), c.Y(y - 20f), c.X(cx + w / 2f), c.Y(y + 20f))
        c.canvas.drawRoundRect(rect, c.px(20f), c.px(20f), FaceStyle.fillPaint(0xF012161A.toInt()))
        c.canvas.drawRoundRect(rect, c.px(20f), c.px(20f), FaceStyle.strokePaint(c.px(1f), accent, alpha = 120))
        c.canvas.drawText(label, c.X(cx), c.Y(y + 7f), FaceStyle.textPaint(c.px(17f), accent))
    }

    private fun bigPct(c: FaceStyle.Ctx, pct: Int, y: Float, color: Int, t: Float) {
        // entrada suave 550 ms
        val k = (t / 0.55f).coerceIn(0f, 1f)
        c.canvas.drawText("$pct%", c.X(225f), c.Y(y),
            FaceStyle.textPaint(c.px(88f * (0.92f + 0.08f * k)), color, -1f / 88f))
    }

    private fun goldWave(c: FaceStyle.Ctx, t: Float) {
        // Onda champagne decorativa (ornamental, no cuantitativa)
        val canvas = c.canvas
        val clipR = c.px(214f)
        canvas.save()
        canvas.clipPath(Path().apply { addCircle(c.cx, c.cy, clipR, Path.Direction.CW) })
        val baseY = c.Y(255f)
        val body = Path()
        body.moveTo(c.cx - clipR, baseY)
        var x = c.cx - clipR
        while (x <= c.cx + clipR) {
            body.lineTo(x, baseY + sin((x - (c.cx - clipR)) / (2 * clipR) * 2f * PI.toFloat() + t * 1.6f) * c.px(9f))
            x += c.px(12f)
        }
        body.lineTo(c.cx + clipR, c.cy + clipR)
        body.lineTo(c.cx - clipR, c.cy + clipR)
        body.close()
        canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, baseY, 0f, c.cy + clipR,
                0xFFC79456.toInt(), 0xFF6B4A28.toInt(), Shader.TileMode.CLAMP)
            alpha = 225
        })
        val crest = Path()
        crest.moveTo(c.cx - clipR, baseY)
        x = c.cx - clipR
        while (x <= c.cx + clipR) {
            crest.lineTo(x, baseY + sin((x - (c.cx - clipR)) / (2 * clipR) * 2f * PI.toFloat() + t * 1.6f) * c.px(9f))
            x += c.px(12f)
        }
        canvas.drawPath(crest, FaceStyle.strokePaint(c.px(1.6f), 0xFFFFE0B0.toInt(), Paint.Cap.ROUND, 200))
        canvas.restore()
    }

    private fun boltIcon(c: FaceStyle.Ctx, cx: Float, cy: Float, size: Float, color: Int) {
        val s = size / 32f
        val p = Path().apply {
            moveTo(cx + s * 2f, cy - s * 26f)
            lineTo(cx - s * 16f, cy + s * 2f)
            lineTo(cx - s * 6f, cy + s * 2f)
            lineTo(cx - s * 12f, cy + s * 26f)
            lineTo(cx + s * 8f, cy - s * 2f)
            lineTo(cx - s * 2f, cy - s * 2f)
            close()
        }
        c.canvas.drawPath(p, FaceStyle.fillPaint(color))
    }

    private fun checkIcon(c: FaceStyle.Ctx, cx: Float, cy: Float, size: Float, color: Int) {
        val s = size / 32f
        c.canvas.drawCircle(cx, cy, s * 22f, FaceStyle.strokePaint(s * 3f, color, Paint.Cap.ROUND))
        val p = Path().apply {
            moveTo(cx - s * 10f, cy)
            lineTo(cx - s * 2f, cy + s * 9f)
            lineTo(cx + s * 12f, cy - s * 9f)
        }
        c.canvas.drawPath(p, FaceStyle.strokePaint(s * 3.4f, color, Paint.Cap.ROUND))
    }

    // ---- 01 · Carga completa: fluido verde + check + borde champagne ----
    private fun full(context: Context, c: FaceStyle.Ctx, pct: Int, t: Float) {
        brandRings(c, CHAMP, 180)
        goldWave(c, t) // fluido (verde arriba, champagne abajo según kit)
        val canvas = c.canvas
        // velo para legibilidad
        canvas.drawRect(0f, c.Y(110f), c.px(450f), c.Y(320f), Paint().apply {
            shader = LinearGradient(0f, c.Y(110f), 0f, c.Y(320f), 0x00000000, 0x99000000.toInt(), Shader.TileMode.CLAMP)
        })
        checkIcon(c, c.X(225f), c.Y(95f), c.px(30f), GREEN)
        canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_title_full),
            c.X(225f), c.Y(150f), FaceStyle.textPaint(c.px(26f), CHAMP, 2.2f / 26f))
        bigPct(c, pct, 235f, CHAMP, t)
        canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_detail_full),
            c.X(225f), c.Y(285f), FaceStyle.textPaint(c.px(19f), Color.WHITE))
        pill(c, 225f, 370f, 130f, context.getString(com.emjapps.tensio.wear.R.string.sig_btn_close), CHAMP)
    }

    // ---- 02 · Objetivo alcanzado: bisel calibrado + arco verde ----
    private fun target(context: Context, c: FaceStyle.Ctx, pct: Int, t: Float) {
        brandRings(c, CHAMP)
        // bisel calibrado: 60 marcas + arco verde del nivel
        c.canvas.save()
        c.canvas.translate(c.cx, c.cy)
        for (i in 0 until 60) {
            c.canvas.save(); c.canvas.rotate((i * 6).toFloat())
            val hour = i % 5 == 0
            c.canvas.drawLine(
                c.px(if (hour) 196f else 200f), 0f, c.px(205f), 0f,
                FaceStyle.strokePaint(c.px(if (hour) 2f else 0.9f), if (hour) CHAMP else MUT, Paint.Cap.ROUND, if (hour) 210 else 110)
            )
            c.canvas.restore()
        }
        c.canvas.restore()
        val r = c.px(188f)
        val oval = RectF(c.cx - r, c.cy - r, c.cx + r, c.cy + r)
        c.canvas.drawArc(oval, -90f, 360f, false, FaceStyle.strokePaint(c.px(3f), RING))
        c.canvas.drawArc(oval, -90f, 3.6f * pct, false, FaceStyle.strokePaint(c.px(4f), GREEN, Paint.Cap.ROUND, 60))
        c.canvas.drawArc(oval, -90f, 3.6f * pct, false, FaceStyle.strokePaint(c.px(3f), GREEN, Paint.Cap.ROUND))
        checkIcon(c, c.X(225f), c.Y(120f), c.px(26f), GREEN)
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_title_target),
            c.X(225f), c.Y(172f), FaceStyle.textPaint(c.px(26f), CHAMP, 2.2f / 26f))
        bigPct(c, pct, 262f, CHAMP, t)
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_detail_target),
            c.X(225f), c.Y(312f), FaceStyle.textPaint(c.px(19f), Color.WHITE))
        pill(c, 225f, 372f, 130f, context.getString(com.emjapps.tensio.wear.R.string.sig_btn_close), CHAMP)
    }

    // ---- 03 · Batería crítica: arco coral + luz mínima ----
    private fun criticalScreen(context: Context, c: FaceStyle.Ctx, pct: Int, t: Float) {
        brandRings(c, CORAL, 120)
        val r = c.px(190f)
        val oval = RectF(c.cx - r, c.cy - r, c.cx + r, c.cy + r)
        c.canvas.drawArc(oval, -90f, 360f, false, FaceStyle.strokePaint(c.px(2.5f), RING))
        val sweep = 3.6f * pct.coerceIn(0, 100)
        c.canvas.drawArc(oval, -90f, sweep, false, FaceStyle.strokePaint(c.px(4f), CORAL, Paint.Cap.ROUND, 70))
        c.canvas.drawArc(oval, -90f, sweep, false, FaceStyle.strokePaint(c.px(2.8f), CORAL, Paint.Cap.ROUND))
        // luz mínima: halo coral tenue tras el porcentaje
        c.canvas.drawCircle(c.cx, c.Y(215f), c.px(120f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(c.cx, c.Y(215f), c.px(120f), 0x22FF5C68.toInt(), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        })
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_title_critical),
            c.X(225f), c.Y(150f), FaceStyle.textPaint(c.px(26f), CORAL, 2.2f / 26f))
        bigPct(c, pct, 238f, Color.WHITE, t)
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_detail_critical),
            c.X(225f), c.Y(290f), FaceStyle.textPaint(c.px(19f), Color.WHITE))
        pill(c, 225f, 368f, 130f, context.getString(com.emjapps.tensio.wear.R.string.sig_btn_close), CORAL)
    }

    // ---- 04 · Temperatura elevada: anillo instrumental + termómetro ----
    private fun temp(context: Context, c: FaceStyle.Ctx, alert: FaceAlert.Alert, t: Float) {
        brandRings(c, AMBER, 150)
        // anillo instrumental (marcas de instrumento)
        c.canvas.save()
        c.canvas.translate(c.cx, c.cy)
        for (i in 0 until 40) {
            c.canvas.save(); c.canvas.rotate((i * 9).toFloat())
            val major = i % 5 == 0
            c.canvas.drawLine(
                c.px(if (major) 186f else 191f), 0f, c.px(199f), 0f,
                FaceStyle.strokePaint(c.px(if (major) 2f else 1f), if (major) AMBER else MUT, Paint.Cap.ROUND, if (major) 220 else 110)
            )
            c.canvas.restore()
        }
        c.canvas.restore()
        // termómetro ámbar/coral
        val tx = c.X(225f); val ty = c.Y(120f)
        c.canvas.drawRoundRect(tx - c.px(5f), ty - c.px(22f), tx + c.px(5f), ty + c.px(12f),
            c.px(5f), c.px(5f), FaceStyle.strokePaint(c.px(3f), AMBER, Paint.Cap.ROUND))
        c.canvas.drawCircle(tx, ty + c.px(20f), c.px(9f), FaceStyle.strokePaint(c.px(3f), CORAL, Paint.Cap.ROUND))
        c.canvas.drawCircle(tx, ty + c.px(20f), c.px(4f), FaceStyle.fillPaint(CORAL))
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_title_temp),
            c.X(225f), c.Y(185f), FaceStyle.textPaint(c.px(25f), AMBER, 2f / 25f))
        val v = String.format(java.util.Locale.US, "%.1f°", alert.value / 10.0)
        c.canvas.drawText(v, c.X(225f), c.Y(255f), FaceStyle.textPaint(c.px(72f), Color.WHITE, -1f / 72f))
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_detail_temp),
            c.X(225f), c.Y(305f), FaceStyle.textPaint(c.px(19f), Color.WHITE))
        pill(c, 225f, 370f, 130f, context.getString(com.emjapps.tensio.wear.R.string.sig_btn_close), AMBER)
    }

    // ---- 05 · Carga interrumpida: anillos parciales cian + pausa ----
    private fun interrupted(context: Context, c: FaceStyle.Ctx, pct: Int, t: Float) {
        brandRings(c, CYAN, 120)
        // dos arcos parciales cian (pausa)
        val r = c.px(200f)
        val oval = RectF(c.cx - r, c.cy - r, c.cx + r, c.cy + r)
        c.canvas.drawArc(oval, 140f, 110f, false, FaceStyle.strokePaint(c.px(3.5f), CYAN, Paint.Cap.ROUND, 220))
        c.canvas.drawArc(oval, -20f, 100f, false, FaceStyle.strokePaint(c.px(3.5f), CYAN, Paint.Cap.ROUND, 220))
        // icono pausa
        c.canvas.drawRoundRect(c.X(216f), c.Y(105f), c.X(222f), c.Y(131f), c.px(3f), c.px(3f), FaceStyle.fillPaint(CYAN))
        c.canvas.drawRoundRect(c.X(228f), c.Y(105f), c.X(234f), c.Y(131f), c.px(3f), c.px(3f), FaceStyle.fillPaint(CYAN))
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_title_interrupted),
            c.X(225f), c.Y(175f), FaceStyle.textPaint(c.px(24f), CYAN, 1.8f / 24f))
        bigPct(c, pct, 258f, Color.WHITE, t)
        c.canvas.drawText(
            "${context.getString(com.emjapps.tensio.wear.R.string.label_phone)} · ${context.getString(com.emjapps.tensio.wear.R.string.sig_detail_interrupted)}",
            c.X(225f), c.Y(308f), FaceStyle.textPaint(c.px(18f), MUT)
        )
        pill(c, 225f, 370f, 150f, context.getString(com.emjapps.tensio.wear.R.string.sig_btn_status), CYAN)
    }

    // ---- 06 · Móvil desconectado: eslabón interrumpido + dato no actualizado ----
    private fun stale(context: Context, c: FaceStyle.Ctx, alert: FaceAlert.Alert) {
        brandRings(c, MUT, 110)
        // eslabón interrumpido (dos mitades con hueco)
        val cy = c.Y(120f)
        for (side in 0..1) {
            val dir = if (side == 0) -1f else 1f
            val p = Path().apply {
                moveTo(c.X(225f) + dir * c.px(8f), cy - c.px(12f))
                lineTo(c.X(225f) + dir * c.px(30f), cy - c.px(12f))
                arcTo(RectF(c.X(225f) + dir * c.px(30f) - c.px(12f), cy - c.px(24f), c.X(225f) + dir * c.px(30f) + c.px(12f), cy), if (side == 0) 180f else 270f, 180f)
                lineTo(c.X(225f) + dir * c.px(8f), cy + c.px(12f))
            }
            c.canvas.drawPath(p, FaceStyle.strokePaint(c.px(5f), MUT, Paint.Cap.ROUND, 200))
        }
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_title_stale),
            c.X(225f), c.Y(190f), FaceStyle.textPaint(c.px(25f), MUT, 2f / 25f))
        val shown = alert.value.takeIf { it in 0..100 }?.let { "$it%" } ?: "—"
        c.canvas.drawText(shown, c.X(225f), c.Y(262f), FaceStyle.textPaint(c.px(72f), 0xFF6B757C.toInt(), -1f / 72f))
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_detail_stale),
            c.X(225f), c.Y(312f), FaceStyle.textPaint(c.px(18f), MUT))
        pill(c, 225f, 370f, 150f, context.getString(com.emjapps.tensio.wear.R.string.sig_btn_status), MUT)
    }

    // ---- 07 · Batería baja del reloj: cápsula ámbar en bisel oscuro ----
    private fun watchLow(context: Context, c: FaceStyle.Ctx, pct: Int, t: Float) {
        // bisel oscuro grueso
        c.canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.fillPaint(0xFF0B0E10.toInt()))
        c.canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.strokePaint(c.px(1.2f), RING))
        c.canvas.drawCircle(c.cx, c.cy, c.px(198f), FaceStyle.strokePaint(c.px(2f), 0xFF20262B.toInt()))
        c.canvas.save()
        c.canvas.translate(c.cx, c.cy)
        for (i in 0 until 12) {
            c.canvas.save(); c.canvas.rotate((i * 30).toFloat())
            c.canvas.drawLine(c.px(190f), 0f, c.px(197f), 0f,
                FaceStyle.strokePaint(c.px(2f), CHAMP, Paint.Cap.ROUND, 170))
            c.canvas.restore()
        }
        c.canvas.restore()
        // cápsula ámbar con el nivel del reloj
        val cap = RectF(c.X(175f), c.Y(120f), c.X(275f), c.Y(300f))
        c.canvas.drawRoundRect(cap, c.px(50f), c.px(50f), FaceStyle.fillPaint(0xFF12161A.toInt()))
        c.canvas.drawRoundRect(cap, c.px(50f), c.px(50f), FaceStyle.strokePaint(c.px(2f), AMBER))
        val fillH = 180f * pct.coerceIn(0, 100) / 100f
        if (fillH > 2f) {
            c.canvas.drawRoundRect(
                RectF(c.X(180f), c.Y(300f - fillH), c.X(270f), c.Y(295f)),
                c.px(40f), c.px(40f),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(0f, c.Y(300f - fillH), 0f, c.Y(295f), AMBER, 0xCCB06A34.toInt(), Shader.TileMode.CLAMP)
                }
            )
        }
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_title_watchlow),
            c.X(225f), c.Y(345f), FaceStyle.textPaint(c.px(22f), AMBER, 1.8f / 22f))
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_detail_watchlow, pct),
            c.X(225f), c.Y(380f), FaceStyle.textPaint(c.px(18f), Color.WHITE))
    }

    // ---- 08 · Cargando: bisel metálico + acento cian + onda champagne ----
    private fun charging(context: Context, c: FaceStyle.Ctx, pct: Int, alert: FaceAlert.Alert, t: Float) {
        // bisel metálico multicapa
        c.canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.strokePaint(c.px(1f), 0xFF141719.toInt()))
        c.canvas.drawCircle(c.cx, c.cy, c.px(218f), FaceStyle.strokePaint(c.px(3.2f), COPPER, alpha = 170))
        c.canvas.drawCircle(c.cx, c.cy, c.px(210f), FaceStyle.strokePaint(c.px(1f), 0xFF3A2A18.toInt()))
        c.canvas.drawCircle(c.cx, c.cy, c.px(203f), FaceStyle.strokePaint(c.px(0.8f), RING))
        // acento cian (arco breve superior izquierdo)
        val ar = c.px(210f)
        val aoval = RectF(c.cx - ar, c.cy - ar, c.cx + ar, c.cy + ar)
        c.canvas.drawArc(aoval, 182f, 62f, false, FaceStyle.strokePaint(c.px(2.6f), CYAN, Paint.Cap.ROUND, 220))

        boltIcon(c, c.X(225f), c.Y(105f), c.px(30f), CHAMP)
        c.canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.sig_title_charging),
            c.X(225f), c.Y(152f), FaceStyle.textPaint(c.px(24f), CHAMP, 2.2f / 24f))
        bigPct(c, pct, 245f, CHAMP, t)
        goldWave(c, t)
        // ETA sobre la onda
        val etaText = if (alert.value in 1..2000 && alert.type == "PLUGGED") {
            val eta = FaceData.phone?.etaMin ?: -1
            val target = FaceData.phone?.etaTarget ?: -1
            if (eta in 1..2000 && target in 1..100)
                context.getString(com.emjapps.tensio.wear.R.string.smart_plugged_eta, eta, target)
            else context.getString(com.emjapps.tensio.wear.R.string.sig_detail_charging)
        } else context.getString(com.emjapps.tensio.wear.R.string.sig_detail_charging)
        c.canvas.drawText(etaText, c.X(225f), c.Y(300f), FaceStyle.textPaint(c.px(19f), Color.WHITE))
        pill(c, 225f, 372f, 130f, context.getString(com.emjapps.tensio.wear.R.string.sig_btn_close), CHAMP)
    }
}
