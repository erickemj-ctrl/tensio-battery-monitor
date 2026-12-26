// TENSIO Battery Monitor — WidgetRenderer (widgets de inicio)
//
// Dibuja los widgets del preview del brand kit a Bitmap (RemoteViews
// no admite custom views). Estilo premium: AMOLED, champagne, colores
// semánticos, datos REALES del dispositivo. Se usa desde los providers
// (actualización en vivo desde BatteryMonitorService + periódica) y
// desde la galería de previews de Configuración.
package com.emjapps.tensio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

object WidgetRenderer {

    private fun dp(ctx: Context, v: Float): Float = v * ctx.resources.displayMetrics.density

    /**
     * Paleta de 6 estados del mockup «Estados de carga»: Crítica ≤10,
     * Baja ≤20, Intermedia ≤60, Avanzada ≤80, Umbral <100, Completa 100.
     */
    fun stateColor(ctx: Context, level: Int): Int = when {
        level <= 10 -> ctx.getColor(R.color.battery_critical)
        level <= 20 -> ctx.getColor(R.color.battery_baja)
        level <= 60 -> ctx.getColor(R.color.battery_warning)
        level <= 80 -> ctx.getColor(R.color.battery_fill_secondary)
        level < 100 -> ctx.getColor(R.color.hist_accent)
        else -> ctx.getColor(R.color.battery_full)
    }

    private fun colorOf(ctx: Context, charging: Boolean, full: Boolean, level: Int): Int =
        stateColor(ctx, if (full || level >= 100) 100 else level)

    /** Gauge circular (dial 2x2 y charging 4x2). */
    fun dial(
        ctx: Context,
        sizePx: Int,
        level: Int,
        charging: Boolean,
        full: Boolean,
        centerLabel: String,
        brand: String? = null
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Franja inferior reservada para la marca (evita solapes)
        val brandStrip = if (brand != null) dp(ctx, 16f) else 0f
        val cx = sizePx / 2f
        val cy = (sizePx - brandStrip) / 2f
        val tint = colorOf(ctx, charging, full, level)

        // Escala de marcas exterior
        val r = min(cx, cy) - dp(ctx, 4f)
        val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 1.4f)
            color = ctx.getColor(R.color.ring_tick)
        }
        var i = 0
        while (i < 36) {
            val a = Math.toRadians((i * 10.0))
            c.drawLine(
                cx + cos(a).toFloat() * (r - dp(ctx, 7f)),
                cy + sin(a).toFloat() * (r - dp(ctx, 7f)),
                cx + cos(a).toFloat() * r,
                cy + sin(a).toFloat() * r, tick
            )
            i++
        }

        // Pista + arco
        val arcR = r - dp(ctx, 14f)
        val rect = RectF(cx - arcR, cy - arcR, cx + arcR, cy + arcR)
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 7f)
            color = ctx.getColor(R.color.ring_track)
        }
        c.drawOval(rect, track)
        val arc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 7f)
            strokeCap = Paint.Cap.ROUND
            color = tint
        }
        val sweep = level.coerceIn(0, 100) / 100f * 360f
        if (sweep > 0.5f) c.drawArc(rect, -90f, sweep, false, arc)

        // Disco interior
        val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = ctx.getColor(R.color.battery_surface)
        }
        c.drawCircle(cx, cy, arcR - dp(ctx, 7f), inner)

        // Porcentaje
        labelPaint.apply {
            color = Color.WHITE
            textSize = dp(ctx, 34f)
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        c.drawText("$level%", cx, cy + dp(ctx, 6f), labelPaint)

        // Estado (autoajustable: nunca se sale del anillo; se reinicia
        // el letterSpacing porque la marca lo cambia en cada frame)
        labelPaint.apply {
            color = ctx.getColor(R.color.battery_text_muted)
            textSize = dp(ctx, 11f)
            typeface = Typeface.DEFAULT
            letterSpacing = 0f
        }
        val maxLabelW = 2 * (r - dp(ctx, 26f))
        val labelW = labelPaint.measureText(centerLabel)
        if (labelW > maxLabelW && labelW > 0f) {
            labelPaint.textSize = dp(ctx, 11f) * maxLabelW / labelW
        }
        c.drawText(centerLabel, cx, cy + dp(ctx, 22f), labelPaint)

        // Marca
        if (brand != null) {
            labelPaint.apply {
                color = ctx.getColor(R.color.hist_accent)
                textSize = dp(ctx, 9f)
                letterSpacing = 0.3f
            }
            c.drawText(brand, cx, sizePx - dp(ctx, 5f), labelPaint)
        }
        return bmp
    }

    /** Batería vertical (vertical 2x2). */
    fun vertical(
        ctx: Context,
        w: Int,
        h: Int,
        level: Int,
        charging: Boolean,
        full: Boolean,
        brand: String? = null
    ): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val tint = colorOf(ctx, charging, full, level)

        // Geometría adaptativa: marca reservada abajo, % bajo el cuerpo
        val brandStrip = if (brand != null) dp(ctx, 15f) else dp(ctx, 4f)
        val pctH = dp(ctx, 26f)
        val bodyH = min(dp(ctx, 84f), h - brandStrip - pctH - dp(ctx, 12f))
        val bodyW = bodyH * 0.62f
        val left = (w - bodyW) / 2f
        val top = dp(ctx, 8f)
        val body = RectF(left, top, left + bodyW, top + bodyH)

        // Terminal
        val term = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ctx.getColor(R.color.battery_border)
        }
        c.drawRoundRect(
            RectF(left + bodyW / 2f - dp(ctx, 10f), top - dp(ctx, 6f),
                left + bodyW / 2f + dp(ctx, 10f), top + dp(ctx, 1f)),
            dp(ctx, 3f), dp(ctx, 3f), term
        )

        // Cuerpo + relleno
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 3f)
            color = ctx.getColor(R.color.battery_border)
        }
        val surface = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ctx.getColor(R.color.battery_surface)
        }
        c.drawRoundRect(body, dp(ctx, 12f), dp(ctx, 12f), surface)
        val inset = dp(ctx, 5f)
        val inner = RectF(body.left + inset, body.top + inset, body.right - inset, body.bottom - inset)
        val fillH = inner.height() * level.coerceIn(0, 100) / 100f
        if (fillH > 1f) {
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tint }
            c.save()
            val clip = Path().apply { addRoundRect(inner, dp(ctx, 8f), dp(ctx, 8f), Path.Direction.CW) }
            c.clipPath(clip)
            c.drawRect(inner.left, inner.bottom - fillH, inner.right, inner.bottom, fill)
            c.restore()
        }
        c.drawRoundRect(body, dp(ctx, 12f), dp(ctx, 12f), stroke)

        // Porcentaje (justo bajo el cuerpo, sin solapes)
        val t = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = dp(ctx, 20f)
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        c.drawText("$level%", w / 2f, top + bodyH + dp(ctx, 22f), t)

        if (brand != null) {
            t.apply {
                color = ctx.getColor(R.color.hist_accent)
                textSize = dp(ctx, 9f)
                letterSpacing = 0.3f
            }
            c.drawText(brand, w / 2f, h - dp(ctx, 4f), t)
        }
        return bmp
    }

    /** Barra de nivel (level 4x1). */
    fun bar(ctx: Context, w: Int, h: Int, level: Int, charging: Boolean, full: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val tint = colorOf(ctx, charging, full, level)
        val track = RectF(0f, h * 0.25f, w.toFloat(), h * 0.75f)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ctx.getColor(R.color.ring_track) }
        c.drawRoundRect(track, h * 0.25f, h * 0.25f, bg)
        val fillW = track.width() * level.coerceIn(0, 100) / 100f
        if (fillW > 1f) {
            val fg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), 0f, tint,
                    Color.argb(120, Color.red(tint), Color.green(tint), Color.blue(tint)),
                    Shader.TileMode.CLAMP
                )
            }
            c.drawRoundRect(RectF(0f, track.top, fillW, track.bottom), h * 0.25f, h * 0.25f, fg)
        }
        return bmp
    }

    /** Sparkline de temperatura (temperature 4x1). */
    fun sparkline(ctx: Context, w: Int, h: Int, points: List<Pair<Long, Int>>): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        if (points.size < 2) return bmp
        val lo = points.minOf { it.second }.toFloat()
        val hi = max(points.maxOf { it.second }.toFloat(), lo + 10f)
        val t0 = points.first().first.toFloat()
        val t1 = max(points.last().first.toFloat(), t0 + 1f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 2.2f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = ctx.getColor(R.color.hist_accent)
        }
        val path = Path()
        points.forEachIndexed { i, pt ->
            val x = (pt.first - t0) / (t1 - t0) * (w - dp(ctx, 6f)) + dp(ctx, 3f)
            val y = h - dp(ctx, 3f) - (pt.second - lo) / (hi - lo) * (h - dp(ctx, 8f))
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        c.drawPath(path, p)
        return bmp
    }

    /** Color del fluido por estado (misma paleta que en la app). */
    private fun fluidTint(
        ctx: Context, charging: Boolean, full: Boolean, level: Int
    ): Int = FluidFx.colorFor(
        charging, full, level,
        blue = ctx.getColor(R.color.battery_fill_secondary),
        green = ctx.getColor(R.color.battery_full),
        amber = ctx.getColor(R.color.battery_warning),
        red = ctx.getColor(R.color.battery_critical)
    )

    /** Círculo con fluido (fluid circle 2x2, fila «Círculo» del kit). */
    fun fluidCircle(
        ctx: Context,
        sizePx: Int,
        level: Int,
        charging: Boolean,
        full: Boolean
    ): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val r = min(cx, cy) - dp(ctx, 4f)

        // Fondo del círculo
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ctx.getColor(R.color.battery_surface)
        }
        c.drawCircle(cx, cy, r, bg)

        // Fluido recortado al círculo
        val tint = fluidTint(ctx, charging, full, level)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tint }
        val crest = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 1.5f)
            color = Color.WHITE
            alpha = 70
        }
        val bubbles = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 45
        }
        val clip = Path().apply { addCircle(cx, cy, r, Path.Direction.CW) }
        val surfaceY = (cy + r) - 2 * r * level.coerceIn(0, 100) / 100f
        val texPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 38 }
        FluidFx.draw(
            c, clip, cx - r, cx + r, surfaceY, cy + r,
            0.9f, dp(ctx, 5f), body, crest, bubbles, charging && !full,
            FluidFx.texture(ctx), texPaint
        )

        // Borde sutil
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 2f)
            color = ctx.getColor(R.color.battery_border)
        }
        c.drawCircle(cx, cy, r, stroke)

        // Chip central con el porcentaje (mockup «Círculo»)
        val chipW = dp(ctx, 62f)
        val chipH = dp(ctx, 30f)
        val chip = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(215, 12, 15, 18)
        }
        c.drawRoundRect(
            RectF(cx - chipW / 2f, cy - chipH / 2f, cx + chipW / 2f, cy + chipH / 2f),
            dp(ctx, 10f), dp(ctx, 10f), chip
        )
        val t = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = dp(ctx, 17f)
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        c.drawText("$level%", cx, cy + dp(ctx, 6f), t)
        return bmp
    }

    /**
     * Cápsula segmentada (mockup «Cápsula»): píldora con N segmentos
     * redondeados, rellenos según el nivel (el parcial, a fracción).
     */
    fun capsule(
        ctx: Context,
        w: Int,
        h: Int,
        level: Int,
        charging: Boolean,
        full: Boolean
    ): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val pillH = min(h.toFloat(), dp(ctx, 34f))
        val top = (h - pillH) / 2f
        val rect = RectF(0f, top, w.toFloat(), top + pillH)
        val rad = pillH / 2f

        // Pista
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ctx.getColor(R.color.ring_track)
        }
        c.drawRoundRect(rect, rad, rad, track)

        // Segmentos dentro de la píldora
        val tint = colorOf(ctx, charging, full, level)
        val seg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tint }
        val empty = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ctx.getColor(R.color.battery_border)
        }
        val n = 12
        val pad = dp(ctx, 7f)
        val gap = dp(ctx, 2.5f)
        val segW = (rect.width() - pad * 2 - gap * (n - 1)) / n
        val segH = pillH - pad * 2
        val filled = level.coerceIn(0, 100) / 100f * n
        for (i in 0 until n) {
            val x = rect.left + pad + i * (segW + gap)
            val sr = RectF(x, top + pad, x + segW, top + pad + segH)
            val frac = (filled - i).coerceIn(0f, 1f)
            when {
                frac >= 1f -> c.drawRoundRect(sr, segW / 2f, segW / 2f, seg)
                frac > 0f -> {
                    c.drawRoundRect(sr, segW / 2f, segW / 2f, empty)
                    c.save()
                    val clip = Path().apply { addRect(sr.left, sr.top, sr.left + segW * frac, sr.bottom, Path.Direction.CW) }
                    c.clipPath(clip)
                    c.drawRoundRect(sr, segW / 2f, segW / 2f, seg)
                    c.restore()
                }
                else -> c.drawRoundRect(sr, segW / 2f, segW / 2f, empty)
            }
        }

        // Borde sutil
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 1.5f)
            color = ctx.getColor(R.color.battery_border)
        }
        c.drawRoundRect(rect, rad, rad, stroke)
        return bmp
    }

    /** Cápsula con fluido (fluid capsule 4x1). */
    fun fluidCapsule(
        ctx: Context,
        w: Int,
        h: Int,
        level: Int,
        charging: Boolean,
        full: Boolean
    ): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val pillH = min(h.toFloat(), dp(ctx, 34f))
        val top = (h - pillH) / 2f
        val rect = RectF(0f, top, w.toFloat(), top + pillH)
        val rad = pillH / 2f

        // Pista
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ctx.getColor(R.color.ring_track)
        }
        c.drawRoundRect(rect, rad, rad, track)

        // Fluido recortado a la cápsula
        val tint = fluidTint(ctx, charging, full, level)
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = tint }
        val crest = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 1.5f)
            color = Color.WHITE
            alpha = 70
        }
        val bubbles = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = 45
        }
        val clip = Path().apply { addRoundRect(rect, rad, rad, Path.Direction.CW) }
        val fillW = rect.width() * level.coerceIn(0, 100) / 100f
        if (fillW > 1f) {
            val surfaceY = top + pillH / 2f
            val texPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 38 }
            FluidFx.draw(
                c, clip, 0f, fillW, surfaceY, top + pillH,
                0.6f, dp(ctx, 3f), body, crest, bubbles, charging && !full,
                FluidFx.texture(ctx), texPaint
            )
        }

        // Borde sutil
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 1.5f)
            color = ctx.getColor(R.color.battery_border)
        }
        c.drawRoundRect(rect, rad, rad, stroke)
        return bmp
    }

    /**
     * Panel fluido estilo «animación de carga» (widget Fluid): fluido
     * subiendo según el nivel real, cresta dorada, burbujas al cargar y
     * el % en degradado champagne.
     */
    fun fluidPanel(
        ctx: Context, w: Int, h: Int, level: Int, charging: Boolean, full: Boolean, stateText: String
    ): Bitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val rad = dp(ctx, 24f)
        val rect = RectF(0f, 0f, w.toFloat(), h.toFloat())
        val clip = Path().apply { addRoundRect(rect, rad, rad, Path.Direction.CW) }
        c.save()
        c.clipPath(clip)
        c.drawColor(Color.rgb(6, 10, 12))

        val lvl = level.coerceIn(0, 100)
        val surfaceY = h - h * lvl / 100f
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, surfaceY, 0f, h.toFloat(),
                Color.rgb(0x2A, 0x9B, 0xB8), Color.rgb(0x0B, 0x4F, 0x58), Shader.TileMode.CLAMP
            )
        }
        val crest = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 3f)
            shader = LinearGradient(
                0f, 0f, w.toFloat(), 0f,
                Color.rgb(0xF2, 0xCA, 0x81), Color.rgb(0x29, 0xB6, 0xD8), Shader.TileMode.CLAMP
            )
        }
        val bubbles = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = dp(ctx, 1.2f)
            color = Color.WHITE; alpha = 110
        }
        // Fase según la hora: la onda cambia entre actualizaciones
        val phase = (System.currentTimeMillis() % 12_000L) / 12_000f * 2f * PI.toFloat()
        FluidFx.draw(
            c, clip, 0f, w.toFloat(), surfaceY, h.toFloat(),
            phase, dp(ctx, 6f), body, crest, bubbles, charging && !full,
            FluidFx.texture(ctx), Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 26 }
        )
        c.restore()

        // % gigante en degradado champagne + estado
        val pctSize = h * 0.30f
        val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            textSize = pctSize
            textAlign = Paint.Align.CENTER
            shader = LinearGradient(0f, h * 0.30f - pctSize, 0f, h * 0.30f,
                Color.rgb(0xF7, 0xDC, 0xA8), Color.rgb(0xEF, 0xA9, 0x7E), Shader.TileMode.CLAMP)
        }
        c.drawText("$lvl%", w / 2f, h * 0.42f, pctPaint)

        val stPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            textSize = h * 0.085f
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.06f
            color = if (charging || full) Color.rgb(0x42, 0xD6, 0x6B) else Color.WHITE
        }
        c.drawText(stateText.uppercase(Locale.getDefault()), w / 2f, h * 0.54f, stPaint)

        // Borde sutil del panel
        c.drawRoundRect(rect, rad, rad, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(ctx, 1.5f)
            color = ctx.getColor(R.color.battery_border)
        })
        return bmp
    }
}
