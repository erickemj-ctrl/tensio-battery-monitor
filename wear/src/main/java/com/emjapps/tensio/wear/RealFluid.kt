// TENSIO Wear — motor «Real Fluid» + las 6 esferas de la colección
//
// Geometría de TENSIO_Real_Fluid_Watch (motion_spec.json, lienzo 450×450):
// bisel de precisión (ticks + arco cuantitativo a r=206.3, ángulo=3.6°×nivel),
// depósito circular recortado a r=200 con nivel por ALTURA (y=425−4·nivel),
// ondas con ciclo por material, burbujas + barrido champagne al cargar,
// velo de contraste y UI de TENSIO. Estados semánticos = FaceStyle.semantic.
// Datos reales; AOD sin animación.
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
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

/** Datos reales que la esfera muestra (inyectables para QA). */
data class FluidData(
    val phoneLevel: Int,        // 0..100 o -1 sin dato
    val phonePct: String,       // "75%" o "-"
    val charging: Boolean,
    val etaText: String,        // "18 min hasta el 85%" o "-"
    val watchPct: String,       // "68%" o "-"
    val stale: Boolean = false  // dato caducado (reloj desconectado del móvil)
)

object RealFluid {

    /** Multiplicador de velocidad del movimiento (el spec es el diseño base). */
    private const val MOTION_SPEED = 2f

    /** Material por variante (colores + ciclo de onda en segundos). */
    data class Mat(val base: Int, val highlight: Int, val accent: Int, val cycleS: Float)

    val MATS = mapOf(
        0 to Mat(0xFF1A6B7C.toInt(), 0xFF65D4E3.toInt(), 0xFF082F40.toInt(), 7.2f),  // Aqua Vault
        1 to Mat(0xFF0E4A57.toInt(), 0xFF29B6D8.toInt(), 0xFF071419.toInt(), 9.6f),  // Blackwater
        2 to Mat(0xFF9A6E3F.toInt(), 0xFFF2CA81.toInt(), 0xFF2E1D12.toInt(), 10f),   // Mercury
        3 to Mat(0xFF12495F.toInt(), 0xFF29B6D8.toInt(), 0xFF071F32.toInt(), 8.4f),  // Vortex
        4 to Mat(0xFF1A6272.toInt(), 0xFFF2CA81.toInt(), 0xFF0C2633.toInt(), 9f),    // Prism
        5 to Mat(0xFF195E75.toInt(), 0xFF65DBE2.toInt(), 0xFF082637.toInt(), 6.4f)   // Tidal
    )

    /**
     * Dibuja la esfera completa. variant: 0-5 (material Real Fluid).
     * mechanism: mecanismo opcional (serie Mechanical) bajo el velo.
     * aod: modo ambiente (sin animación ni glows). t: segundos en curso.
     */
    fun draw(
        context: Context,
        c: FaceStyle.Ctx, mat: Mat, data: FluidData, variant: Int,
        aod: Boolean, t: Float,
        mechanism: ((FaceStyle.Ctx, Float, Boolean) -> Unit)? = null
    ) {
        val canvas = c.canvas
        canvas.drawColor(Color.BLACK)
        val level = data.phoneLevel.coerceIn(0, 100)

        if (!aod) {
            bezel(c, mat, level, data.charging, t)
            chamber(c, mat, data, variant, level, t)
            // Mecanismo (serie Mechanical): sobre el fluido, bajo el velo
            mechanism?.invoke(c, t, data.charging)
            veil(c)
        } else {
            // AOD: arco fino fijo + sin efectos
            val r = c.px(206.3f)
            val oval = RectF(c.cx - r, c.cy - r, c.cx + r, c.cy + r)
            canvas.drawArc(oval, -90f, 360f, false,
                FaceStyle.strokePaint(c.px(1.4f), 0xFF202324.toInt()))
            if (level >= 0) canvas.drawArc(oval, -90f, 3.6f * level, false,
                FaceStyle.strokePaint(c.px(1.8f), FaceStyle.semantic(level), Paint.Cap.ROUND))
        }

        texts(context, c, mat, data, aod)
    }

    // ---- Bisel: ticks + arco cuantitativo + barrido de carga ----
    private fun bezel(c: FaceStyle.Ctx, mat: Mat, level: Int, charging: Boolean, t: Float) {
        val canvas = c.canvas
        canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.strokePaint(c.px(1.2f), 0xFF141719.toInt()))
        canvas.drawCircle(c.cx, c.cy, c.px(218f), FaceStyle.strokePaint(c.px(1.6f), mat.highlight, alpha = 90))

        // Marcas minuto a minuto (mayores en horas, champagne)
        canvas.save()
        canvas.translate(c.cx, c.cy)
        for (i in 0 until 60) {
            canvas.save()
            canvas.rotate((i * 6).toFloat())
            val hour = i % 5 == 0
            canvas.drawLine(
                c.px(if (hour) 209f else 212f), 0f, c.px(217f), 0f,
                FaceStyle.strokePaint(
                    c.px(if (hour) 2f else 1f),
                    if (hour) FaceStyle.CHAMPAGNE else mat.highlight,
                    Paint.Cap.ROUND,
                    if (hour) 220 else 95
                )
            )
            canvas.restore()
        }
        canvas.restore()

        // Arco cuantitativo (batería móvil) a r=206.3
        val r = c.px(206.3f)
        val oval = RectF(c.cx - r, c.cy - r, c.cx + r, c.cy + r)
        canvas.drawArc(oval, -90f, 360f, false,
            FaceStyle.strokePaint(c.px(2.4f), 0xFF202324.toInt(), Paint.Cap.ROUND))
        if (level >= 0) {
            val color = FaceStyle.semantic(level)
            canvas.drawArc(oval, -90f, 3.6f * level, false,
                FaceStyle.strokePaint(c.px(4.5f), color, Paint.Cap.ROUND, 55))
            canvas.drawArc(oval, -90f, 3.6f * level, false,
                FaceStyle.strokePaint(c.px(2.4f), color, Paint.Cap.ROUND))
        }

        // Barrido decorativo de carga alrededor del borde (cada 6 s)
        if (charging) {
            val phase = ((t * MOTION_SPEED) % 6f) / 6f
            val sweep = 55f
            val start = -90f + 360f * phase
            val sr = c.px(218f)
            val so = RectF(c.cx - sr, c.cy - sr, c.cx + sr, c.cy + sr)
            canvas.drawArc(so, start, sweep, false,
                FaceStyle.strokePaint(c.px(2.4f), FaceStyle.CHAMPAGNE, Paint.Cap.ROUND, 170))
            canvas.drawArc(so, start + 6f, sweep - 12f, false,
                FaceStyle.strokePaint(c.px(1f), 0xFFFFF1D6.toInt(), Paint.Cap.ROUND, 230))
        }
    }

    // ---- Depósito de fluido (nivel por altura: y = 425 − 4·nivel) ----
    private fun chamber(
        c: FaceStyle.Ctx, mat: Mat, data: FluidData, variant: Int,
        level: Int, t: Float
    ) {
        val canvas = c.canvas
        val clipR = c.px(200f)
        canvas.save()
        val clip = Path().apply { addCircle(c.cx, c.cy, clipR, Path.Direction.CW) }
        canvas.clipPath(clip)

        val cycle = if (data.charging) 1f else 1.7f // reposo: 1.7x más lento
        val w = 2 * clipR
        val surfaceY = c.Y(425f - 4f * level)

        if (level > 0) {
            // Cuerpo del fluido (degradado base -> accent + banda de superficie)
            val body = Path()
            body.moveTo(c.cx - clipR, surfaceY)
            var x = c.cx - clipR
            while (x <= c.cx + clipR) {
                body.lineTo(x, surfaceY + waveY(x, w, t, mat.cycleS * cycle, c.px(9f), variant))
                x += w / 30f
            }
            body.lineTo(c.cx + clipR, c.cy + clipR)
            body.lineTo(c.cx - clipR, c.cy + clipR)
            body.close()
            canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, surfaceY, 0f, c.cy + clipR,
                    intArrayOf(mat.base, mat.accent, mat.accent),
                    floatArrayOf(0f, 0.62f, 1f), Shader.TileMode.CLAMP
                )
            })
            // Banda de luz bajo la superficie (riqueza del material)
            canvas.drawRect(
                c.cx - clipR, surfaceY, c.cx + clipR, surfaceY + c.px(26f),
                Paint().apply {
                    shader = LinearGradient(0f, surfaceY, 0f, surfaceY + c.px(26f),
                        Color.argb(70, 255, 255, 255), Color.TRANSPARENT, Shader.TileMode.CLAMP)
                }
            )

            // Superficie: línea de menisco + brillo
            val surf = Path()
            surf.moveTo(c.cx - clipR, surfaceY)
            x = c.cx - clipR
            while (x <= c.cx + clipR) {
                surf.lineTo(x, surfaceY + waveY(x, w, t, mat.cycleS * cycle, c.px(9f), variant))
                x += w / 30f
            }
            canvas.drawPath(surf, FaceStyle.strokePaint(c.px(3.2f), mat.highlight, Paint.Cap.ROUND, 120))
            canvas.drawPath(surf, FaceStyle.strokePaint(c.px(1.2f), mat.highlight, Paint.Cap.ROUND, 220))

            // Textura por variante bajo la superficie
            variantTexture(c, mat, variant, surfaceY, w, t, cycle)

            // Burbujas ascendentes al cargar (máx. 12)
            if (data.charging) {
                for (i in 0 until 11) {
                    val seed = i * 0.377f
                    val bx = c.cx + ((seed * 7f) % 1f - 0.5f) * w * 0.86f
                    val speed = (c.px(28f) + c.px(9f) * (i % 4)) / cycle * MOTION_SPEED
                    val span = (c.cy + clipR) - surfaceY + c.px(30f)
                    val by = (c.cy + clipR) - (((seed * 13f) % 1f) * span + speed * t) % span
                    if (by < surfaceY) continue
                    val rr = c.px(2.2f + (i % 3) * 1.1f)
                    canvas.drawCircle(bx, by, rr, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE; strokeWidth = rr * 0.5f
                        color = mat.highlight; alpha = 120
                    })
                }
            }
        }
        canvas.restore()
    }

    /** Onda de superficie con fase; variant modula el perfil. */
    private fun waveY(x: Float, w: Float, t: Float, cycleS: Float, amp: Float, variant: Int): Float {
        val ph = 2f * PI.toFloat() * t * MOTION_SPEED / cycleS
        val a = amp * 1.25f * (0.5f + 0.35f * sin(ph * 0.6f))
        val freq = if (variant == 5) 1.35f else 1.1f
        return (sin(2f * PI.toFloat() * freq * x / w + ph) * a +
            sin(2f * PI.toFloat() * freq * 0.55f * x / w - ph * 0.7f) * a * 0.55f)
    }

    /** Caústicas / vetas / corrientes por variante (recortadas al fluido). */
    private fun variantTexture(
        c: FaceStyle.Ctx, mat: Mat, variant: Int, surfaceY: Float,
        w: Float, t: Float, cycle: Float
    ) {
        val canvas = c.canvas
        when (variant) {
            0 -> { // Aqua Vault: caústicas (arcos de luz)
                for (k in 0 until 5) {
                    val yy = surfaceY + c.px(48f + 38f * k)
                    val p = Path()
                    p.moveTo(c.cx - c.px(180f), yy)
                    p.quadTo(c.cx, yy - c.px(16f), c.cx + c.px(180f), yy)
                    canvas.drawPath(p, FaceStyle.strokePaint(c.px(1.2f), mat.highlight, alpha = 52))
                }
            }
            1 -> { // Blackwater: menisco de bajo contraste (una lámina tenue)
                val yy = surfaceY + c.px(70f)
                canvas.drawRect(
                    c.cx - c.px(200f), yy, c.cx + c.px(200f), yy + c.px(34f),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mat.highlight; alpha = 12 }
                )
            }
            2 -> { // Mercury: franjas especulares viscosas
                for (k in 0 until 4) {
                    val yy = surfaceY + c.px(34f + 34f * k)
                    val p = Path()
                    p.moveTo(c.cx - c.px(200f), yy)
                    var x = -200f
                    while (x <= 200f) {
                        p.lineTo(c.cx + c.px(x), yy + waveY(x + 200f, w, t + k * 1.1f, 11f, c.px(6f), 2))
                        x += 18f
                    }
                    canvas.drawPath(p, FaceStyle.strokePaint(c.px(if (k == 0) 2.2f else 1.1f), mat.highlight, alpha = if (k == 0) 130 else 60))
                }
            }
            3 -> { // Vortex: corrientes circulares sumergidas
                for (k in 0 until 3) {
                    val rr = c.px(64f + 46f * k)
                    canvas.drawOval(
                        RectF(c.cx - rr, surfaceY + c.px(40f) + rr * 0.36f, c.cx + rr, surfaceY + c.px(40f) + rr * 0.9f),
                        FaceStyle.strokePaint(c.px(1.3f), mat.highlight, alpha = 34)
                    )
                }
            }
            4 -> { // Prism: doble densidad oro/cian
                val mid = surfaceY + c.px(70f)
                canvas.drawRect(
                    c.cx - c.px(200f), mid, c.cx + c.px(200f), c.cy + c.px(200f),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply { color = FaceStyle.CHAMPAGNE; alpha = 16 }
                )
                val p = Path()
                p.moveTo(c.cx - c.px(200f), mid)
                var x = -200f
                while (x <= 200f) {
                    p.lineTo(c.cx + c.px(x), mid + waveY(x + 200f, w, t * 1.2f, 9f, c.px(7f), 4))
                    x += 18f
                }
                canvas.drawPath(p, FaceStyle.strokePaint(c.px(1.4f), FaceStyle.CHAMPAGNE, alpha = 70))
            }
            5 -> { // Tidal: doble capa de oleaje desplazada
                val p = Path()
                p.moveTo(c.cx - c.px(200f), surfaceY + c.px(26f))
                var x = -200f
                while (x <= 200f) {
                    p.lineTo(c.cx + c.px(x), surfaceY + c.px(26f) + waveY(x + 200f, w, t + 2.4f, 6.4f, c.px(8f), 5))
                    x += 18f
                }
                canvas.drawPath(p, FaceStyle.strokePaint(c.px(1.6f), mat.highlight, Paint.Cap.ROUND, 110))
            }
        }
    }

    /** Velo oscuro para preservar contraste tras los textos. */
    private fun veil(c: FaceStyle.Ctx) {
        c.canvas.drawRect(
            c.cx - c.px(200f), c.Y(180f), c.cx + c.px(200f), c.Y(430f),
            Paint().apply {
                shader = LinearGradient(
                    0f, c.Y(180f), 0f, c.Y(430f),
                    0x00000000, 0x8C000000.toInt(), Shader.TileMode.CLAMP
                )
            }
        )
    }

    // ---- UI de TENSIO (datos reales) ----
    private fun texts(context: Context, c: FaceStyle.Ctx, mat: Mat, data: FluidData, aod: Boolean) {
        val canvas = c.canvas
        // AOD: máximo 3 colores (negro/blanco/semántico) — sin grises ni champagne
        val labColor = if (aod) FaceStyle.WHITE else FaceStyle.MUTED
        // Marca + hora
        canvas.drawText(
            "TENSIO", c.X(225f), c.Y(68f),
            FaceStyle.textPaint(c.px(12f), labColor, 2.6f / 12f)
        )
        val timeFmt = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
        canvas.drawText(timeFmt.format(c.zdt), c.X(225f), c.Y(112f),
            FaceStyle.textPaint(c.px(46f), FaceStyle.WHITE, -0.4f / 46f))

        // Bloque central
        val lab = FaceStyle.textPaint(c.px(13f), labColor, 1.8f / 13f)
        canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone),
            c.X(225f), c.Y(210f), lab)
        canvas.drawText(data.phonePct, c.X(225f), c.Y(272f),
            FaceStyle.textPaint(c.px(58f), FaceStyle.WHITE, -0.5f / 58f))

        if (!aod) {
            // Rayo + estado (verde #42D66B)
            val stPaint = FaceStyle.textPaint(c.px(14f), FaceStyle.GREEN, 0.06f)
            val stText = context.getString(com.emjapps.tensio.wear.R.string.label_charging)
                .uppercase(Locale.getDefault())
            val stW = stPaint.measureText(stText)
            val s = c.px(14f) / 32f
            val startX = c.X(225f) - (s * 26f + s * 12f + stW) / 2f
            val bx = startX + s * 13f
            val bolt = Path().apply {
                moveTo(bx + s * 2f, c.Y(308f) - s * 26f)
                lineTo(bx - s * 16f, c.Y(308f) + s * 2f)
                lineTo(bx - s * 6f, c.Y(308f) + s * 2f)
                lineTo(bx - s * 12f, c.Y(308f) + s * 26f)
                lineTo(bx + s * 8f, c.Y(308f) - s * 2f)
                lineTo(bx - s * 2f, c.Y(308f) - s * 2f)
                close()
            }
            canvas.drawPath(bolt, FaceStyle.fillPaint(FaceStyle.GREEN))
            canvas.drawText(stText, startX + s * 26f + s * 12f + stW / 2f, c.Y(308f) + s * 8f, stPaint)

            canvas.drawText(data.etaText, c.X(225f), c.Y(340f),
                FaceStyle.textPaint(c.px(15f), FaceStyle.MUTED))
        }

        // Reloj
        canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch),
            c.X(225f), c.Y(382f), lab)
        canvas.drawText(data.watchPct, c.X(225f), c.Y(410f),
            FaceStyle.textPaint(c.px(22f), FaceStyle.WHITE, -0.2f / 22f))
    }
}
