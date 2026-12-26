// TENSIO Wear — Smart Alerts (avisos inteligentes a pantalla completa)
//
// Los 6 diseños de TENSIO_Wear_Smart_Alerts (lienzo 450×450, continuidad
// estética Real Dark): bisel con ticks + arco de progreso por evento
// (ámbar completo en temperatura, no cuantitativo), jerarquía
// «MÓVIL → valor → título → detalle → icono» y fluido decorativo.
// Datos reales; el significado cambia con texto e icono además del color.
package com.emjapps.tensio.wear

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader

object SmartAlertRenderer {

    private enum class Icon { CHECK, WARNING, THERMO, BOLT, PLUG }

    private data class Style(
        val color: Int,
        val titleColor: Int,
        val titleRes: Int,
        val detailRes: Int,
        val icon: Icon,
        val fullRing: Boolean = false
    )

    private val GREEN = 0xFF42D66B.toInt()
    private val CORAL = 0xFFFF5C68.toInt()
    private val AMBER = 0xFFFFB547.toInt()
    private val CYAN = 0xFF29B6D8.toInt()
    private val CHAMP = 0xFFF2CA81.toInt()
    private val TRACK = 0xFF202324.toInt()
    private val EDGE = 0xFF282D30.toInt()

    /** Estilo según el evento. LEVEL ≤ 20 es zona crítica (batería baja). */
    private fun styleFor(alert: FaceAlert.Alert): Style = when (alert.type) {
        "TEMP" -> Style(AMBER, AMBER, com.emjapps.tensio.wear.R.string.smart_title_temp,
            com.emjapps.tensio.wear.R.string.smart_detail_temp, Icon.THERMO, fullRing = true)
        "FULL" -> Style(GREEN, GREEN, com.emjapps.tensio.wear.R.string.smart_title_full,
            com.emjapps.tensio.wear.R.string.smart_detail_full, Icon.CHECK)
        "PLUGGED" -> Style(CYAN, CYAN, com.emjapps.tensio.wear.R.string.smart_title_plugged,
            com.emjapps.tensio.wear.R.string.smart_detail_plugged, Icon.BOLT)
        "UNPLUGGED" -> Style(CHAMP, CHAMP, com.emjapps.tensio.wear.R.string.smart_title_unplugged,
            com.emjapps.tensio.wear.R.string.smart_detail_unplugged, Icon.PLUG)
        "CRITICAL" -> Style(CORAL, CORAL, com.emjapps.tensio.wear.R.string.smart_title_critical,
            com.emjapps.tensio.wear.R.string.smart_detail_critical, Icon.WARNING)
        else -> {
            val critical = alert.value in 1..20 || alert.percent in 0..20
            if (critical) Style(CORAL, CORAL, com.emjapps.tensio.wear.R.string.smart_title_critical,
                com.emjapps.tensio.wear.R.string.smart_detail_critical, Icon.WARNING)
            else Style(GREEN, CHAMP, com.emjapps.tensio.wear.R.string.smart_title_threshold,
                com.emjapps.tensio.wear.R.string.smart_detail_threshold, Icon.CHECK)
        }
    }

    /**
     * Dibuja la alerta a pantalla completa. Devuelve true si el tipo fue
     * reconocido (si no, el caller muestra el popup genérico).
     */
    fun draw(context: android.content.Context, c: FaceStyle.Ctx, alert: FaceAlert.Alert) {
        val canvas = c.canvas
        val st = styleFor(alert)
        val level = when {
            st.fullRing -> 100
            alert.percent in 0..100 -> alert.percent
            else -> -1
        }

        // Fondo AMOLED
        canvas.drawColor(Color.BLACK)

        // ---- Bisel: ticks + anillos + arco de progreso por evento ----
        bezel(c, st.color, level, st.fullRing)

        // ---- Fluido decorativo (posición fija: no es un segundo medidor) ----
        val clipR = c.px(187f)
        canvas.save()
        val clip = Path().apply { addCircle(c.cx, c.cy, clipR, Path.Direction.CW) }
        canvas.clipPath(clip)
        listOf(352f to 30, 362f to 52).forEach { (yBase, alpha) ->
            val surface = c.Y(yBase)
            val body = Path()
            body.moveTo(c.cx - clipR, surface)
            var x = c.cx - clipR
            while (x <= c.cx + clipR) {
                body.lineTo(x, surface + waveY(x - (c.cx - clipR), 2 * clipR, yBase, c.px(15f)))
                x += c.px(12f)
            }
            body.lineTo(c.cx + clipR, c.cy + clipR)
            body.lineTo(c.cx - clipR, c.cy + clipR)
            body.close()
            canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = st.color; this.alpha = alpha
            })
        }
        // Cresta sutil de la capa frontal
        val crestY = c.Y(362f)
        val crest = Path()
        crest.moveTo(c.cx - clipR, crestY)
        var xc = c.cx - clipR
        while (xc <= c.cx + clipR) {
            crest.lineTo(xc, crestY + waveY(xc - (c.cx - clipR), 2 * clipR, 362f, c.px(15f)))
            xc += c.px(12f)
        }
        canvas.drawPath(crest, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = c.px(1f); this.color = st.color; alpha = 60
        })
        canvas.restore()

        // ---- Jerarquía: dispositivo · valor · título · detalle · icono ----
        // Dispositivo
        canvas.drawText(
            context.getString(com.emjapps.tensio.wear.R.string.label_phone),
            c.X(225f), c.Y(110f),
            FaceStyle.textPaint(c.px(22f), FaceStyle.WHITE, 2.2f / 22f).apply {
                isFakeBoldText = true
            }
        )

        // Valor principal (número blanco + símbolo champagne)
        val valueText: String
        val symbol: String
        if (alert.type == "TEMP") {
            valueText = String.format(java.util.Locale.US, "%.1f", alert.value / 10.0)
            symbol = "°"
        } else {
            valueText = alert.percent.coerceIn(0, 100).toString()
            symbol = "%"
        }
        val vp = FaceStyle.textPaint(c.px(88f), FaceStyle.WHITE, -1f / 88f)
        val sp = FaceStyle.textPaint(c.px(88f), CHAMP, -1f / 88f)
        val total = vp.measureText(valueText) + sp.measureText(symbol)
        val startX = c.X(225f) - total / 2f
        canvas.drawText(valueText, startX + vp.measureText(valueText) / 2f, c.Y(207f), vp)
        canvas.drawText(symbol, startX + vp.measureText(valueText) + sp.measureText(symbol) / 2f, c.Y(207f), sp)

        // Título del evento (color propio + texto, no solo color)
        canvas.drawText(
            context.getString(st.titleRes),
            c.X(225f), c.Y(250f),
            FaceStyle.textPaint(c.px(20f), st.titleColor, 2f / 20f).apply {
                isFakeBoldText = true
            }
        )

        // Detalle breve (ETA real si aplica)
        val detail = if (alert.type == "PLUGGED") {
            val eta = FaceData.phone?.etaMin ?: -1
            val target = FaceData.phone?.etaTarget ?: -1
            if (eta in 1..2000 && target in 1..100) {
                context.getString(com.emjapps.tensio.wear.R.string.smart_plugged_eta, eta, target)
            } else context.getString(st.detailRes)
        } else context.getString(st.detailRes)
        canvas.drawText(detail, c.X(225f), c.Y(281f), FaceStyle.textPaint(c.px(18f), FaceStyle.WHITE))

        // Icono de estado
        drawIcon(c, st.icon, st.color, c.Y(345f))
    }

    private fun waveY(x: Float, width: Float, phase: Float, amp: Float): Float =
        (kotlin.math.sin(2.0 * Math.PI * 1.2f * x / width + phase).toFloat() * amp +
            kotlin.math.sin(2.0 * Math.PI * 0.7f * x / width - phase).toFloat() * amp * 0.5f)

    private fun bezel(c: FaceStyle.Ctx, color: Int, level: Int, fullRing: Boolean) {
        val canvas = c.canvas
        // Lente interior (fondo)
        canvas.drawCircle(c.cx, c.cy, c.px(194f), FaceStyle.fillPaint(0xFF050708.toInt()))
        canvas.drawCircle(c.cx, c.cy, c.px(194f), FaceStyle.strokePaint(c.px(1f), 0xFF15181A.toInt()))

        // Anillos exteriores (bisel metálico estilo Real Dark)
        canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.strokePaint(c.px(1f), 0xFF141719.toInt()))
        canvas.drawCircle(c.cx, c.cy, c.px(218f), FaceStyle.strokePaint(c.px(3.2f), CHAMP, alpha = 150))
        canvas.drawCircle(c.cx, c.cy, c.px(213f), FaceStyle.strokePaint(c.px(2f), 0xFF191D20.toInt()))
        canvas.drawCircle(c.cx, c.cy, c.px(207f), FaceStyle.strokePaint(c.px(0.85f), EDGE))

        // Ticks del bisel (12 mayores + 48 menores) entre 207 y 213
        canvas.save()
        canvas.translate(c.cx, c.cy)
        for (i in 0 until 60) {
            canvas.save()
            canvas.rotate((i * 6).toFloat())
            val major = i % 5 == 0
            canvas.drawLine(
                c.px(if (major) 205.5f else 208f), 0f, c.px(212f), 0f,
                FaceStyle.strokePaint(c.px(if (major) 1.8f else 1f), if (major) 0xFF6B7780.toInt() else EDGE, Paint.Cap.ROUND)
            )
            canvas.restore()
        }
        canvas.restore()

        // Arco de progreso a r=198 (temperatura: anillo completo no cuantitativo)
        val r = c.px(198f)
        val oval = RectF(c.cx - r, c.cy - r, c.cx + r, c.cy + r)
        canvas.drawArc(oval, -90f, 360f, false, FaceStyle.strokePaint(c.px(8f), 0xFF25282A.toInt(), Paint.Cap.ROUND))
        if (fullRing || level in 0..100) {
            val sweep = if (fullRing) 360f else 360f * level / 100f
            canvas.drawArc(oval, -90f, sweep, false,
                FaceStyle.strokePaint(c.px(12f), color, Paint.Cap.ROUND, 46))
            canvas.drawArc(oval, -90f, sweep, false,
                FaceStyle.strokePaint(c.px(8.2f), color, Paint.Cap.ROUND))
        }
    }

    private fun drawIcon(c: FaceStyle.Ctx, icon: Icon, color: Int, cy: Float) {
        val canvas = c.canvas
        val cx = c.X(225f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color; style = Paint.Style.STROKE
            strokeWidth = c.px(3.2f); strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; style = Paint.Style.FILL }
        when (icon) {
            Icon.CHECK -> {
                canvas.drawCircle(cx, cy, c.px(22f), p)
                val chk = Path().apply {
                    moveTo(cx - c.px(10f), cy)
                    lineTo(cx - c.px(2.5f), cy + c.px(8f))
                    lineTo(cx + c.px(11f), cy - c.px(8f))
                }
                canvas.drawPath(chk, p)
            }
            Icon.WARNING -> {
                val tri = Path().apply {
                    moveTo(cx, cy - c.px(23f))
                    lineTo(cx + c.px(24f), cy + c.px(18f))
                    lineTo(cx - c.px(24f), cy + c.px(18f))
                    close()
                }
                canvas.drawPath(tri, p)
                canvas.drawLine(cx, cy - c.px(9f), cx, cy + c.px(5f), p)
                canvas.drawCircle(cx, cy + c.px(12f), c.px(1.8f), fill)
            }
            Icon.THERMO -> {
                canvas.drawRoundRect(
                    cx - c.px(5f), cy - c.px(24f), cx + c.px(5f), cy + c.px(8f),
                    c.px(5f), c.px(5f), p
                )
                canvas.drawCircle(cx, cy + c.px(16f), c.px(9f), p)
                canvas.drawCircle(cx, cy + c.px(16f), c.px(4f), fill)
            }
            Icon.BOLT -> {
                val bolt = Path().apply {
                    moveTo(cx + c.px(5f), cy - c.px(24f))
                    lineTo(cx - c.px(13f), cy + c.px(3f))
                    lineTo(cx - c.px(2f), cy + c.px(3f))
                    lineTo(cx - c.px(6f), cy + c.px(24f))
                    lineTo(cx + c.px(13f), cy - c.px(5f))
                    lineTo(cx + c.px(2f), cy - c.px(5f))
                    close()
                }
                canvas.drawPath(bolt, fill)
            }
            Icon.PLUG -> {
                // Enchufe desenchufado: cuerpo + dos pines + cable curvado
                canvas.drawRoundRect(
                    cx - c.px(12f), cy - c.px(10f), cx + c.px(12f), cy + c.px(16f),
                    c.px(5f), c.px(5f), p
                )
                canvas.drawLine(cx - c.px(6f), cy - c.px(22f), cx - c.px(6f), cy - c.px(10f), p)
                canvas.drawLine(cx + c.px(6f), cy - c.px(22f), cx + c.px(6f), cy - c.px(10f), p)
                val cable = Path().apply {
                    moveTo(cx, cy + c.px(16f))
                    cubicTo(
                        cx + c.px(2f), cy + c.px(26f),
                        cx + c.px(16f), cy + c.px(24f),
                        cx + c.px(18f), cy + c.px(14f)
                    )
                }
                canvas.drawPath(cable, p)
            }
        }
    }
}
