// TENSIO Wear — las 6 esferas «Kinetic Signature»
//
// Geometría de TENSIO_Kinetic_Signature (450×450): bisel r224, disco
// r200, arco cuantitativo r206 (3.6°×nivel, color semántico). Eclipse,
// Iris y Flux usan arco; Ferro, Ripple y Gravity codifican además el
// nivel con líquido (y=425−4·nivel). Órbitas decorativas = no son nivel.
// Estados: carga (movimiento principal + barrido 7 s), reposo (×2.4
// rotaciones / ×1.8 ondas), AOD estático. Datos reales.
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.os.SystemClock
import android.view.SurfaceHolder
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object Kinetic {

    private const val SPEED = 2f // ritmo vivo (los ciclos del spec van 2x)

    private val COPPER = 0xFFE79B77.toInt()
    private val CHAMP = 0xFFF2CA81.toInt()
    private val CYAN = 0xFF29B6D8.toInt()
    private val DISC = 0xFF000000.toInt()

    /** Dibuja la esfera. variant: 0=Eclipse 1=Ferro 2=Ripple 3=Iris 4=Flux 5=Gravity. */
    fun draw(
        context: Context, c: FaceStyle.Ctx, variant: Int, data: FluidData,
        aod: Boolean, t: Float
    ) {
        val canvas = c.canvas
        canvas.drawColor(Color.BLACK)
        val level = data.phoneLevel.coerceIn(0, 100)

        if (!aod) {
            val idle = if (data.charging) 1f else 1.8f
            val idleRot = if (data.charging) 1f else 2.4f
            // Base: disco interior + anillos
            canvas.drawCircle(c.cx, c.cy, c.px(200f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DISC })
            when (variant) {
                0 -> eclipse(c, t, idleRot)
                1 -> ferro(c, t, idle, level)
                2 -> ripple(c, t, idle, level)
                3 -> iris(c, t, idle)
                4 -> flux(c, t, idle, idleRot)
                5 -> gravity(c, t, idle, idleRot, level)
            }
            // Bisel exterior + arco cuantitativo r206
            canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.strokePaint(c.px(1.2f), 0xFF141719.toInt()))
            canvas.drawCircle(c.cx, c.cy, c.px(218f), FaceStyle.strokePaint(c.px(1.4f), CHAMP, alpha = 110))
            bezelTicks(c)
            progressArc(c, level, 206f, 2.6f)
            if (data.charging) sweep(c, t, 218f)
        } else {
            progressArc(c, level, 206f, 1.6f, aod = true)
        }

        texts(context, c, variant, data, aod)
    }

    // ---- Componentes comunes ----
    private fun bezelTicks(c: FaceStyle.Ctx) {
        c.canvas.save()
        c.canvas.translate(c.cx, c.cy)
        for (i in 0 until 60) {
            c.canvas.save()
            c.canvas.rotate((i * 6).toFloat())
            val hour = i % 5 == 0
            c.canvas.drawLine(
                c.px(if (hour) 210f else 213f), 0f, c.px(216f), 0f,
                FaceStyle.strokePaint(c.px(if (hour) 1.8f else 0.9f), if (hour) CHAMP else 0xFF3A4247.toInt(), Paint.Cap.ROUND, if (hour) 200 else 130)
            )
            c.canvas.restore()
        }
        c.canvas.restore()
    }

    private fun progressArc(c: FaceStyle.Ctx, level: Int, r: Float, w: Float, aod: Boolean = false) {
        val canvas = c.canvas
        val oval = RectF(c.cx - c.px(r), c.cy - c.px(r), c.cx + c.px(r), c.cy + c.px(r))
        canvas.drawArc(oval, -90f, 360f, false,
            FaceStyle.strokePaint(c.px(w * 0.8f), 0xFF202324.toInt(), Paint.Cap.ROUND))
        if (level >= 0) {
            val color = FaceStyle.semantic(level)
            if (!aod) canvas.drawArc(oval, -90f, 3.6f * level, false,
                FaceStyle.strokePaint(c.px(w * 1.8f), color, Paint.Cap.ROUND, 50))
            canvas.drawArc(oval, -90f, 3.6f * level, false,
                FaceStyle.strokePaint(c.px(w), color, Paint.Cap.ROUND))
        }
    }

    private fun sweep(c: FaceStyle.Ctx, t: Float, r: Float) {
        val phase = ((t * SPEED) % 7f) / 7f
        val oval = RectF(c.cx - c.px(r), c.cy - c.px(r), c.cx + c.px(r), c.cy + c.px(r))
        c.canvas.drawArc(oval, -90f + 360f * phase, 50f, false,
            FaceStyle.strokePaint(c.px(2.2f), CHAMP, Paint.Cap.ROUND, 150))
    }

    /** Cámara de fluido simple (Ferro/Ripple/Gravity): nivel por altura. */
    private fun chamberBase(c: FaceStyle.Ctx, level: Int, t: Float, amp: Float, color: Int, highlight: Int) {
        if (level <= 0) return
        val canvas = c.canvas
        val clipR = c.px(200f)
        canvas.save()
        canvas.clipPath(Path().apply { addCircle(c.cx, c.cy, clipR, Path.Direction.CW) })
        val surfaceY = c.Y(425f - 4f * level)
        val body = Path()
        body.moveTo(c.cx - clipR, surfaceY)
        var x = c.cx - clipR
        while (x <= c.cx + clipR) {
            body.lineTo(x, surfaceY + waveY(x, 2 * clipR, t, amp))
            x += clipR / 14f
        }
        body.lineTo(c.cx + clipR, c.cy + clipR)
        body.lineTo(c.cx - clipR, c.cy + clipR)
        body.close()
        canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, surfaceY, 0f, c.cy + clipR, color, DISC, Shader.TileMode.CLAMP)
            alpha = 235
        })
        val crest = Path()
        crest.moveTo(c.cx - clipR, surfaceY)
        x = c.cx - clipR
        while (x <= c.cx + clipR) {
            crest.lineTo(x, surfaceY + waveY(x, 2 * clipR, t, amp))
            x += clipR / 14f
        }
        canvas.drawPath(crest, FaceStyle.strokePaint(c.px(2f), highlight, Paint.Cap.ROUND, 190))
        canvas.restore()
    }

    private fun waveY(x: Float, w: Float, t: Float, amp: Float): Float =
        (sin(2f * PI.toFloat() * 1.1f * x / w + t) * amp +
            sin(2f * PI.toFloat() * 0.6f * x / w - t * 0.7f) * amp * 0.5f)

    // ---- 0 · Eclipse: coronas + esfera + satélite (sin líquido) ----
    private fun eclipse(c: FaceStyle.Ctx, t: Float, idle: Float) {
        val canvas = c.canvas
        val ts = t * SPEED / idle
        // Banda de bronce bruñido (el anillo de la referencia)
        val band = Path().apply { addCircle(c.cx, c.cy, c.px(196f), Path.Direction.CW) }
        band.fillType = Path.FillType.EVEN_ODD
        band.addPath(Path().apply { addCircle(c.cx, c.cy, c.px(152f), Path.Direction.CW) })
        canvas.drawPath(band, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = SweepGradient(c.cx, c.cy,
                intArrayOf(0xFFB0854E.toInt(), 0xFF4A3220.toInt(), 0xFFD8A868.toInt(), 0xFF3A2618.toInt(), 0xFFB0854E.toInt()),
                floatArrayOf(0f, 0.25f, 0.55f, 0.8f, 1f))
        })
        // sombra del eclipse
        canvas.drawPath(band, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = SweepGradient(c.cx, c.cy,
                intArrayOf(0x00000000, 0x88000000.toInt(), 0x00000000),
                floatArrayOf(0f, 0.42f, 0.75f))
        })
        // Coronas rotatorias 17 s (arcos rotos finos, como la referencia)
        canvas.save()
        canvas.translate(c.cx, c.cy)
        canvas.rotate(360f * (ts % 17f) / 17f)
        val rings = listOf(
            Triple(166f, COPPER, 0.8f) to floatArrayOf(20f, 90f, 200f, 40f, 300f, 25f),
            Triple(178f, CHAMP, 0.9f) to floatArrayOf(60f, 70f, 190f, 55f),
            Triple(190f, CYAN, 0.7f) to floatArrayOf(0f, 45f, 140f, 60f, 250f, 40f)
        )
        for ((ring, segs) in rings) {
            val (r, col, w) = ring
            var i = 0
            while (i + 1 < segs.size) {
                canvas.drawArc(
                    RectF(-c.px(r), -c.px(r), c.px(r), c.px(r)),
                    segs[i], segs[i + 1], false,
                    FaceStyle.strokePaint(c.px(w), col, Paint.Cap.ROUND, 175)
                )
                i += 2
            }
        }
        canvas.restore()
        // Esfera metálica 12 s (sentido opuesto)
        val sa = -2f * PI.toFloat() * (ts % 12f) / 12f + PI.toFloat()
        val sr = c.px(178f)
        canvas.drawCircle(c.cx + sr * cos(sa), c.cy + sr * sin(sa), c.px(15f),
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialShade(c, c.cx + sr * cos(sa), c.cy + sr * sin(sa), 15f)
            })
        canvas.drawCircle(c.cx + sr * cos(sa), c.cy + sr * sin(sa), c.px(15f),
            FaceStyle.strokePaint(c.px(1f), CHAMP, alpha = 120))
        // Satélite cian 9 s
        val ta = 2f * PI.toFloat() * (ts % 9f) / 9f - PI.toFloat() / 2f
        val tr = c.px(190f)
        canvas.drawCircle(c.cx + tr * cos(ta), c.cy + tr * sin(ta), c.px(6f),
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = CYAN; alpha = 235 })
    }

    private fun RadialShade(c: FaceStyle.Ctx, x: Float, y: Float, r: Float): Shader =
        android.graphics.RadialGradient(
            x - r * 0.35f, y - r * 0.35f, r * 1.35f,
            0xFFFFE0B8.toInt(), 0xFF8A5A32.toInt(), Shader.TileMode.CLAMP
        )

    // ---- 1 · Ferro: menisco de picos magnéticos (nivel) ----
    private fun ferro(c: FaceStyle.Ctx, t: Float, idle: Float, level: Int) {
        val canvas = c.canvas
        val ts = t * SPEED / idle
        if (level <= 0) return
        val clipR = c.px(200f)
        canvas.save()
        canvas.clipPath(Path().apply { addCircle(c.cx, c.cy, clipR, Path.Direction.CW) })
        val baseY = c.Y(425f - 4f * level)
        val body = Path()
        body.moveTo(c.cx - clipR, baseY)
        var x = c.cx - clipR
        while (x <= c.cx + clipR) {
            // ~14 picos cuya amplitud cambia por fase (máx 28 px)
            val k = (x - (c.cx - clipR)) / (2 * clipR)
            val spikeAmp = c.px(28f) * (0.35f + 0.65f * ((sin(2f * PI.toFloat() * 14f * k + ts * 1.1f) + 1f) / 2f))
            val y = baseY + waveY(x, 2 * clipR, ts * 0.8f, c.px(8f)) - spikeAmp *
                ((sin(2f * PI.toFloat() * 14f * k + ts * 1.1f) + 1f) / 2f)
            body.lineTo(x, y)
            x += clipR / 40f
        }
        body.lineTo(c.cx + clipR, c.cy + clipR)
        body.lineTo(c.cx - clipR, c.cy + clipR)
        body.close()
        canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, baseY - c.px(30f), 0f, c.cy + clipR, 0xFF0B1418.toInt(), DISC, Shader.TileMode.CLAMP)
        })
        // filo brillante sobre el menisco (gloss del fluido negro)
        canvas.drawPath(body, FaceStyle.strokePaint(c.px(1.2f), 0xFF9FD8E8.toInt(), Paint.Cap.ROUND, 140))
        // Reflejos curvos bajo el menisco
        for (k in 0 until 3) {
            val yy = baseY + c.px(34f + 30f * k)
            val p = Path()
            p.moveTo(c.cx - clipR, yy)
            x = c.cx - clipR
            while (x <= c.cx + clipR) {
                p.lineTo(x, yy + waveY(x + k * 40f, 2 * clipR, ts * 0.7f + k, c.px(5f)))
                x += clipR / 16f
            }
            canvas.drawPath(p, FaceStyle.strokePaint(c.px(1f), CHAMP, Paint.Cap.ROUND, 40))
        }
        canvas.restore()
    }

    // ---- 2 · Ripple: siete frentes expansivos dentro del volumen ----
    private fun ripple(c: FaceStyle.Ctx, t: Float, idle: Float, level: Int) {
        chamberBase(c, level, t * SPEED / idle, c.px(8f), 0xFF0E3A4A.toInt(), CYAN)
        val canvas = c.canvas
        val ts = t * SPEED / idle
        val clipR = c.px(200f)
        canvas.save()
        canvas.clipPath(Path().apply { addCircle(c.cx, c.cy, clipR, Path.Direction.CW) })
        val ox = c.X(225f); val oy = c.Y(309f)
        for (i in 0 until 7) {
            val ph = ((ts % 7.4f) / 7.4f + i / 7f) % 1f
            val r = c.px(7f + 183f * ph)
            val alpha = ((1f - ph) * 120f).toInt().coerceIn(0, 120)
            canvas.drawCircle(ox, oy, r, FaceStyle.strokePaint(c.px(1.6f), CYAN, Paint.Cap.ROUND, alpha))
        }
        canvas.restore()
    }

    // ---- 3 · Iris: nueve hojas de diafragma ----
    private fun iris(c: FaceStyle.Ctx, t: Float, idle: Float) {
        val canvas = c.canvas
        val ts = t * SPEED / idle
        val open = c.px(114f + 24f * ((sin(2f * PI.toFloat() * ts / 7.6f) + 1f) / 2f))
        for (i in 0 until 9) {
            canvas.save()
            canvas.translate(c.cx, c.cy)
            canvas.rotate(i * 40f + 14f * sin(2f * PI.toFloat() * ts / 7.6f + i * 0.5f))
            val leaf = Path().apply {
                moveTo(open, 0f)
                cubicTo(open + c.px(36f), -c.px(52f), c.px(150f), -c.px(74f), c.px(196f), -c.px(30f))
                cubicTo(c.px(160f), c.px(10f), c.px(78f), c.px(30f), open, 0f)
                close()
            }
            canvas.drawPath(leaf, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(open, 0f, c.px(196f), 0f, 0xFF20272B.toInt(), 0xFF0A0E11.toInt(), Shader.TileMode.CLAMP)
            })
            canvas.drawPath(leaf, FaceStyle.strokePaint(c.px(1f), CHAMP, alpha = 90))
            canvas.restore()
        }
    }

    // ---- 4 · Flux: nueve cintas ópticas + dos trazas orbitales ----
    private fun flux(c: FaceStyle.Ctx, t: Float, idle: Float, idleRot: Float) {
        val canvas = c.canvas
        val ts = t * SPEED / idle
        val tor = t * SPEED / idleRot
        for (i in 0 until 9) {
            val base = 2f * PI.toFloat() * i / 9f
            val p = Path()
            for (k in 0..36) {
                val a = base + 2f * PI.toFloat() * k / 36f
                val rr = c.px(120f + 42f * sin(2f * PI.toFloat() * ts / 8.4f + a * 3f + i))
                val x = c.cx + rr * cos(a)
                val y = c.cy + rr * sin(a)
                if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            canvas.drawPath(p, FaceStyle.strokePaint(c.px(1.2f), if (i % 4 == 0) CYAN else CHAMP, alpha = 155))
        }
        // Trazas orbitales (9.2 s)
        for (i in 0 until 2) {
            val a = 2f * PI.toFloat() * tor / 9.2f + i * PI.toFloat()
            val rr = c.px(168f + 12f * i)
            for (tail in 0 until 8) {
                val aa = a - tail * 0.05f
                canvas.drawCircle(
                    c.cx + rr * cos(aa), c.cy + rr * sin(aa), c.px(3.2f - tail * 0.3f),
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (i == 0) CHAMP else CYAN; alpha = 200 - tail * 24
                    }
                )
            }
        }
    }

    // ---- 5 · Gravity: gotas cristalinas en órbita + fluido (nivel) ----
    private fun gravity(c: FaceStyle.Ctx, t: Float, idle: Float, idleRot: Float, level: Int) {
        chamberBase(c, level, t * SPEED / idle, c.px(8f), 0xFF123A46.toInt(), CHAMP)
        val canvas = c.canvas
        val tor = t * SPEED / idleRot
        val drops = listOf(
            Triple(150f, 16f, 22f), Triple(172f, 13f, 26f),
            Triple(186f, 10f, 18f), Triple(132f, 8f, 26f), Triple(165f, 11f, 20f)
        )
        for ((i, d) in drops.withIndex()) {
            val (r0, size, period) = d
            val dir = if (i % 2 == 0) 1f else -1f
            val a = dir * 2f * PI.toFloat() * tor / period + i
            val x = c.cx + c.px(r0) * cos(a)
            val y = c.cy + c.px(r0) * sin(a)
            canvas.drawCircle(x, y, c.px(size / 2f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialShade(c, x, y, size / 2f); alpha = 200
            })
        }
        // Microgotas ascendentes dentro del fluido
        for (i in 0 until 6) {
            val seed = i * 0.41f
            val bx = c.cx + ((seed * 7f) % 1f - 0.5f) * c.px(180f)
            val by = c.cy + c.px(190f) - ((seed * 11f) % 1f) * c.px(300f) + (t * SPEED * c.px(14f)) % c.px(300f)
            canvas.drawCircle(bx, by, c.px(2.4f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = c.px(1f); color = CHAMP; alpha = 110
            })
        }
    }

    // ---- Textos (composición Kinetic) ----
    private fun texts(context: Context, c: FaceStyle.Ctx, variant: Int, data: FluidData, aod: Boolean) {
        val canvas = c.canvas
        val labColor = if (aod) FaceStyle.WHITE else FaceStyle.MUTED
        canvas.drawText("TENSIO", c.X(225f), c.Y(92f),
            FaceStyle.textPaint(c.px(12f), labColor, 2.6f / 12f))
        val fmt = java.time.format.DateTimeFormatter.ofPattern("HH:mm", java.util.Locale.getDefault())
        canvas.drawText(fmt.format(c.zdt), c.X(225f), c.Y(122f),
            FaceStyle.textPaint(c.px(40f), FaceStyle.WHITE, -0.4f / 40f))

        val lab = FaceStyle.textPaint(c.px(13f), labColor, 1.8f / 13f)
        canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_phone),
            c.X(225f), c.Y(205f), lab)
        canvas.drawText(data.phonePct, c.X(225f), c.Y(270f),
            FaceStyle.textPaint(c.px(58f), FaceStyle.WHITE, -0.5f / 58f))

        if (!aod && data.charging) {
            val stPaint = FaceStyle.textPaint(c.px(14f), FaceStyle.GREEN, 0.06f)
            val stText = context.getString(com.emjapps.tensio.wear.R.string.label_charging)
                .uppercase(java.util.Locale.getDefault())
            val stW = stPaint.measureText(stText)
            val s = c.px(14f) / 32f
            val startX = c.X(225f) - (s * 26f + s * 12f + stW) / 2f
            val bx = startX + s * 13f
            val bolt = Path().apply {
                moveTo(bx + s * 2f, c.Y(307f) - s * 26f)
                lineTo(bx - s * 16f, c.Y(307f) + s * 2f)
                lineTo(bx - s * 6f, c.Y(307f) + s * 2f)
                lineTo(bx - s * 12f, c.Y(307f) + s * 26f)
                lineTo(bx + s * 8f, c.Y(307f) - s * 2f)
                lineTo(bx - s * 2f, c.Y(307f) - s * 2f)
                close()
            }
            canvas.drawPath(bolt, FaceStyle.fillPaint(FaceStyle.GREEN))
            canvas.drawText(stText, startX + s * 26f + s * 12f + stW / 2f, c.Y(307f) + s * 8f, stPaint)
        }

        canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_watch),
            c.X(225f), c.Y(345f), lab)
        canvas.drawText(data.watchPct, c.X(225f), c.Y(378f),
            FaceStyle.textPaint(c.px(30f), FaceStyle.WHITE, -0.3f / 30f))

        if (!aod) {
            val name = when (variant) {
                0 -> "ECLIPSE"; 1 -> "FERRO"; 2 -> "RIPPLE"
                3 -> "IRIS"; 4 -> "FLUX"; else -> "GRAVITY"
            }
            canvas.drawText(name, c.X(225f), c.Y(415f),
                FaceStyle.textPaint(c.px(11f), CHAMP, 2.4f / 11f))
        }
    }
}

/** Base común: Kinetic Signature con datos reales. */
abstract class KineticFaceService(private val variant: Int) : BaseFaceService() {

    override fun createRenderer(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = R(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, variant)

    private class R(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository,
        private val variant: Int
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 40L) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            Kinetic.draw(context, c, variant, liveFluidData(context), aod = false, t = SystemClock.uptimeMillis() / 1000f)
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            Kinetic.draw(context, c, variant, liveFluidData(context), aod = true, t = 0f)
        }
    }
}

// ---- Kinetic Signature: seis efectos cinéticos ----
class EclipseKineticFaceService : KineticFaceService(0)  // coronas + esfera + satélite
class FerroFaceService : KineticFaceService(1)           // ferrofluido (nivel)
class RippleFaceService : KineticFaceService(2)          // frentes expansivos (nivel)
class IrisFaceService : KineticFaceService(3)            // diafragma de 9 hojas
class FluxFaceService : KineticFaceService(4)            // cintas ópticas + trazas
class GravityFaceService : KineticFaceService(5)         // gotas en órbita (nivel)
