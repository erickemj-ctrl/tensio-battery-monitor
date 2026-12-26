// TENSIO Wear — las 6 esferas «TENSIO Finest» (colección insignia)
//
// Geometría de TENSIO_Finest (450×450): bisel exterior r224, disco
// r200, arco cuantitativo r206 (3.6°×nivel, semántico). Alta relojería:
// champagne pulido, ónice guilloché, zafiro facetado, platino satinado,
// nácar y oro líquido. Composición centrada en la HORA (marca y=119,
// móvil y=166, hora y=239, reloj y=280, estado y=311). Sin neón ni
// mecanismos excesivos. Sapphire y Grand Reserve llevan líquido (nivel
// y=425−4·%). AOD estático. Datos reales.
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
import android.graphics.SweepGradient
import android.os.SystemClock
import android.view.SurfaceHolder
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object Finest {

    private const val SPEED = 2f

    private val CHAMP = 0xFFF2CA81.toInt()
    private val COPPER = 0xFFE79B77.toInt()
    private val CYAN = 0xFF29B6D8.toInt()
    private val DISC = 0xFF000000.toInt()

    /** variant: 0=Sovereign 1=Noir 2=Sapphire 3=Platine 4=Opaline 5=GrandReserve */
    fun draw(context: Context, c: FaceStyle.Ctx, variant: Int, data: FluidData, aod: Boolean, t: Float) {
        val canvas = c.canvas
        canvas.drawColor(Color.BLACK)
        val level = data.phoneLevel.coerceIn(0, 100)

        if (!aod) {
            val idle = if (data.charging) 1f else 1.8f
            val idleRot = if (data.charging) 1f else 2.4f
            when (variant) {
                0 -> sovereign(c, t, idleRot)
                1 -> noir(c, t, idleRot)
                2 -> sapphire(c, t, idle, idleRot, level)
                3 -> platine(c, t, idleRot)
                4 -> opaline(c, t, idle, idleRot)
                5 -> grandReserve(c, t, idle, level)
            }
            // Bisel exterior fino + arco cuantitativo r206
            canvas.drawCircle(c.cx, c.cy, c.px(224f), FaceStyle.strokePaint(c.px(1f), 0xFF141719.toInt()))
            progressArc(c, level, 206f, 2.2f)
            if (data.charging) sweep(c, t)
        } else {
            progressArc(c, level, 206f, 1.6f, aod = true)
        }

        texts(context, c, data, aod)
    }

    private fun progressArc(c: FaceStyle.Ctx, level: Int, r: Float, w: Float, aod: Boolean = false) {
        val oval = RectF(c.cx - c.px(r), c.cy - c.px(r), c.cx + c.px(r), c.cy + c.px(r))
        c.canvas.drawArc(oval, -90f, 360f, false,
            FaceStyle.strokePaint(c.px(w * 0.8f), 0xFF202324.toInt(), Paint.Cap.ROUND))
            if (level >= 0) {
            val color = FaceStyle.semantic(level)
            if (!aod) c.canvas.drawArc(oval, -90f, 3.6f * level, false,
                FaceStyle.strokePaint(c.px(w * 1.4f), color, Paint.Cap.ROUND, 28))
            c.canvas.drawArc(oval, -90f, 3.6f * level, false,
                FaceStyle.strokePaint(c.px(w), color, Paint.Cap.ROUND))
        }
    }

    private fun sweep(c: FaceStyle.Ctx, t: Float) {
        val phase = ((t * SPEED) % 7f) / 7f
        val oval = RectF(c.cx - c.px(206f), c.cy - c.px(206f), c.cx + c.px(206f), c.cy + c.px(206f))
        c.canvas.drawArc(oval, -90f + 360f * phase, 40f, false,
            FaceStyle.strokePaint(c.px(1.6f), CHAMP, Paint.Cap.ROUND, 90))
    }

    // ---- 0 · Sovereign: 96 estrías solares + reflejos circulares ----
    private fun sovereign(c: FaceStyle.Ctx, t: Float, idle: Float) {
        val canvas = c.canvas
        val ts = t * SPEED / idle
        // Banda de oro cepillado r133-196 con ILUMINACIÓN DIRECCIONAL
        // (champán brillante arriba-izquierda → bronce profundo abajo-derecha,
        // como la referencia del kit)
        val band = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = SweepGradient(
                c.cx, c.cy,
                intArrayOf(
                    0xFFB98A52.toInt(),  // 0° derecha
                    0xFF5A3D22.toInt(),  // 45° abajo-derecha (bronce profundo)
                    0xFF6B4A28.toInt(),  // 90° abajo
                    0xFF9C7040.toInt(),  // 135° abajo-izquierda
                    0xFFE2C292.toInt(),  // 180° izquierda
                    0xFFFFE9C6.toInt(),  // 225° arriba-izquierda (champán)
                    0xFFEFD0A0.toInt(),  // 270° arriba
                    0xFFC89761.toInt(),  // 315° arriba-derecha
                    0xFFB98A52.toInt()   // 360°
                ),
                floatArrayOf(0f, 0.125f, 0.25f, 0.375f, 0.5f, 0.625f, 0.75f, 0.875f, 1f)
            )
        }
        val outer = Path().apply { addCircle(c.cx, c.cy, c.px(196f), Path.Direction.CW) }
        val inner = Path().apply { addCircle(c.cx, c.cy, c.px(133f), Path.Direction.CW) }
        outer.fillType = Path.FillType.EVEN_ODD
        outer.addPath(inner)
        canvas.drawPath(outer, band)
        // Perfil cóncavo: bordes interno/externo en sombra, banda central clara
        val rOut = c.px(196f)
        canvas.drawPath(outer, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                c.cx, c.cy, rOut,
                intArrayOf(0x77000000, 0x00000000, 0x00000000, 0x66000000),
                floatArrayOf(0.675f, 0.80f, 0.90f, 1f),
                Shader.TileMode.CLAMP
            )
        })
        // 96 estrías radiales (el cepillado) moduladas por la luz
        canvas.save()
        canvas.translate(c.cx, c.cy)
        for (i in 0 until 96) {
            val a = i * 3.75f
            canvas.save()
            canvas.rotate(a)
            val lit = 0.5f + 0.5f * cos(Math.toRadians((a - 225.0))).toFloat()
            val lineColor = if (lit > 0.55f) 0xFFFFF2D8.toInt() else 0xFF3A2A18.toInt()
            val lineAlpha = if (lit > 0.55f) {
                (70 + 150 * (lit - 0.55f) / 0.45f).toInt()
            } else {
                (60 + 90 * (0.55f - lit) / 0.55f).toInt()
            }
            canvas.drawLine(
                c.px(136f), 0f, c.px(193f), 0f,
                FaceStyle.strokePaint(c.px(1.1f), lineColor, alpha = lineAlpha)
            )
            canvas.restore()
        }
        canvas.restore()
        // Reflejo especular circular (16 s/vuelta)
        val ang = 360f * (ts % 16f) / 16f
        canvas.save()
        canvas.rotate(ang, c.cx, c.cy)
        val rMid = c.px(164.5f)
        canvas.drawArc(
            RectF(c.cx - rMid, c.cy - rMid, c.cx + rMid, c.cy + rMid),
            -60f, 90f, false,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = c.px(58f); alpha = 60
                shader = LinearGradient(c.cx - rMid, c.cy - rMid, c.cx + rMid, c.cy + rMid,
                    0xFFFFE9C6.toInt(), 0x00F2CA81.toInt(), Shader.TileMode.CLAMP)
            }
        )
        canvas.restore()
        // Centro negro + anillos finos
        canvas.drawCircle(c.cx, c.cy, c.px(133f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DISC })
        for (i in 0..3) {
            val r = 126f - i * 6f
            canvas.drawCircle(c.cx, c.cy, c.px(r), FaceStyle.strokePaint(c.px(0.6f), 0xFF2A2420.toInt(), alpha = 150))
        }
    }

    // ---- 1 · Noir: ónice con guilloché de 35 contornos + roseta ----
    private fun noir(c: FaceStyle.Ctx, t: Float, idle: Float) {
        val canvas = c.canvas
        val ts = t * SPEED / idle
        canvas.drawCircle(c.cx, c.cy, c.px(196f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF000000.toInt() })
        // Guilloché: 60 contornos finos (roseta) girando 48 s
        canvas.save()
        canvas.translate(c.cx, c.cy)
        canvas.rotate(360f * (ts % 48f) / 48f)
        for (i in 0 until 60) {
            val rr = c.px(106f + i * 1.5f)
            val p = Path()
            for (k in 0..48) {
                val a = 2f * PI.toFloat() * k / 48f
                val r2 = rr * (1f + 0.06f * sin(a * 5f + i * 0.35f))
                val x = r2 * cos(a); val y = r2 * sin(a)
                if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            canvas.drawPath(p, FaceStyle.strokePaint(c.px(0.35f), 0xFF2E3D46.toInt(), alpha = 170))
        }
        canvas.restore()
        // Índices champagne finos + cian cortos intermedios
        canvas.save()
        canvas.translate(c.cx, c.cy)
        for (i in 0 until 12) {
            canvas.save()
            canvas.rotate(i * 30f)
            canvas.drawLine(c.px(190f), 0f, c.px(198f), 0f,
                FaceStyle.strokePaint(c.px(1.4f), CHAMP, Paint.Cap.ROUND, 190))
            canvas.restore()
            canvas.save()
            canvas.rotate(i * 30f + 15f)
            canvas.drawLine(c.px(193f), 0f, c.px(198f), 0f,
                FaceStyle.strokePaint(c.px(1f), CYAN, Paint.Cap.ROUND, 170))
            canvas.restore()
        }
        // Aro champagne fino + cian (como la referencia)
        canvas.drawCircle(0f, 0f, c.px(201f), FaceStyle.strokePaint(c.px(0.8f), CHAMP, alpha = 120))
        canvas.restore()
        // Destello independiente (23 s)
        val ga = 360f * (ts % 23f) / 23f
        canvas.save()
        canvas.rotate(ga, c.cx, c.cy)
        val gr = c.px(158f)
        canvas.drawArc(RectF(c.cx - gr, c.cy - gr, c.cx + gr, c.cy + gr), -20f, 34f, false,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = c.px(10f); alpha = 40
                shader = LinearGradient(c.cx - gr, c.cy - gr, c.cx + gr, c.cy + gr,
                    0x00F2CA81.toInt(), 0x88F2CA81.toInt(), Shader.TileMode.CLAMP)
            })
        canvas.restore()
    }

    // ---- 2 · Sapphire: bisel de 16 facetas + cámara líquida azul ----
    private fun sapphire(c: FaceStyle.Ctx, t: Float, idle: Float, idleRot: Float, level: Int) {
        val canvas = c.canvas
        val ts = t * SPEED / idle
        // Cristal facetado azul r118-191: teselado de 32 triángulos alternos
        // (16 grandes apuntando al centro + 16 pequeños hacia fuera), como el SVG
        val sweepAng = 360f * (t * SPEED / idleRot % 13.5f) / 13.5f
        for (k in 0 until 32) {
            val inward = k % 2 == 0
            val base = (k / 2) * 22.5f
            val p = Path()
            if (inward) {
                p.moveTo(c.cx + c.px(118f) * cos(Math.toRadians((base + 11.25).toDouble()).toFloat()),
                    c.cy + c.px(118f) * sin(Math.toRadians((base + 11.25).toDouble()).toFloat()))
                p.lineTo(c.cx + c.px(191f) * cos(Math.toRadians(base.toDouble()).toFloat()),
                    c.cy + c.px(191f) * sin(Math.toRadians(base.toDouble()).toFloat()))
                p.lineTo(c.cx + c.px(191f) * cos(Math.toRadians((base + 22.5).toDouble()).toFloat()),
                    c.cy + c.px(191f) * sin(Math.toRadians((base + 22.5).toDouble()).toFloat()))
            } else {
                p.moveTo(c.cx + c.px(191f) * cos(Math.toRadians((base + 22.5).toDouble()).toFloat()),
                    c.cy + c.px(191f) * sin(Math.toRadians((base + 22.5).toDouble()).toFloat()))
                p.lineTo(c.cx + c.px(118f) * cos(Math.toRadians((base + 11.25).toDouble()).toFloat()),
                    c.cy + c.px(118f) * sin(Math.toRadians((base + 11.25).toDouble()).toFloat()))
                p.lineTo(c.cx + c.px(118f) * cos(Math.toRadians((base + 33.75).toDouble()).toFloat()),
                    c.cy + c.px(118f) * sin(Math.toRadians((base + 33.75).toDouble()).toFloat()))
            }
            p.close()
            val mid = if (inward) base + 11.25f else base + 22.5f
            val lit = 0.5f + 0.5f * cos(Math.toRadians((mid - sweepAng).toDouble())).toFloat()
            val top = if (inward) 0xFF3E8CB4.toInt() else 0xFF255F82.toInt()
            val bottom = if (inward) 0xFF16415F.toInt() else 0xFF0D2B40.toInt()
            val rIn = if (inward) 118f else 191f
            val rOut = if (inward) 191f else 118f
            canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    c.cx + c.px(rIn) * cos(Math.toRadians(mid.toDouble()).toFloat()),
                    c.cy + c.px(rIn) * sin(Math.toRadians(mid.toDouble()).toFloat()),
                    c.cx + c.px(rOut) * cos(Math.toRadians(mid.toDouble()).toFloat()),
                    c.cy + c.px(rOut) * sin(Math.toRadians(mid.toDouble()).toFloat()),
                    top, bottom, Shader.TileMode.CLAMP
                )
                alpha = (135 + 95 * lit).toInt()
            })
            canvas.drawPath(p, FaceStyle.strokePaint(c.px(0.7f), 0xFF9FE2F5.toInt(), alpha = 115))
        }
        // Aro exterior pulido (acero, como la referencia)
        canvas.drawCircle(c.cx, c.cy, c.px(196f), FaceStyle.strokePaint(c.px(1.6f), 0xFF9AA3AA.toInt(), alpha = 210))
        canvas.drawCircle(c.cx, c.cy, c.px(192f), FaceStyle.strokePaint(c.px(0.8f), 0xFF3A4247.toInt(), alpha = 200))
        // Disco negro con degradado teal sutil + anillos finos (la referencia
        // es cristal + disco oscuro, sin cámara líquida)
        canvas.drawCircle(c.cx, c.cy, c.px(122f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(c.cx, c.cy, c.px(122f),
                0xFF0A1C28.toInt(), DISC, Shader.TileMode.CLAMP)
        })
        for (i in 0..3) {
            val r = 115f - i * 5f
            canvas.drawCircle(c.cx, c.cy, c.px(r), FaceStyle.strokePaint(c.px(0.5f), 0xFF1C3A4C.toInt(), alpha = 150))
        }
    }

    // ---- 3 · Platine: anillos escalonados + reflejo viajante ----
    private fun platine(c: FaceStyle.Ctx, t: Float, idle: Float) {
        val canvas = c.canvas
        val ts = t * SPEED / idle
        val steps = listOf(196f to 0xFF3A3E42.toInt(), 182f to 0xFF24282B.toInt(), 168f to 0xFF33373B.toInt(), 133f to 0xFF1A1D1F.toInt())
        for ((r, col) in steps) {
            canvas.drawCircle(c.cx, c.cy, c.px(r), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col })
        }
        for (i in 0..21) {
            val r = 133f + i * 3f
            canvas.drawCircle(c.cx, c.cy, c.px(r), FaceStyle.strokePaint(c.px(0.4f), 0xFF4A4F53.toInt(), alpha = 70))
        }
        // Costuras entre placas de cromo (12) con arista clara
        canvas.save()
        canvas.translate(c.cx, c.cy)
        for (i in 0 until 12) {
            canvas.save()
            canvas.rotate(i * 30f)
            canvas.drawLine(c.px(136f), 0f, c.px(194f), 0f,
                FaceStyle.strokePaint(c.px(1.3f), 0xFF0B0D0E.toInt(), alpha = 230))
            canvas.drawLine(c.px(136f), c.px(1.8f), c.px(194f), c.px(1.8f),
                FaceStyle.strokePaint(c.px(0.7f), 0xFF7E878D.toInt(), alpha = 140))
            canvas.restore()
        }
        canvas.restore()
        // Reflejo viajante (20 s/vuelta) + bandas de cromo estáticas
        canvas.save()
        canvas.translate(c.cx, c.cy)
        canvas.rotate(-18f)
        for ((start, span, al) in listOf(Triple(-75f, 44f, 85), Triple(28f, 26f, 60), Triple(150f, 32f, 50))) {
            val rb = c.px(164.5f)
            canvas.drawArc(RectF(-rb, -rb, rb, rb), start, span, false,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; strokeWidth = c.px(50f); alpha = al
                    shader = LinearGradient(-rb, -rb, rb, rb,
                        0x00FFFFFF.toInt(), 0x99FFFFFF.toInt(), Shader.TileMode.CLAMP)
                })
        }
        canvas.restore()
        val ang = 360f * (ts % 20f) / 20f
        canvas.save()
        canvas.rotate(ang, c.cx, c.cy)
        val rr = c.px(164.5f)
        canvas.drawArc(RectF(c.cx - rr, c.cy - rr, c.cx + rr, c.cy + rr), -40f, 70f, false,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = c.px(52f); alpha = 85
                shader = LinearGradient(c.cx - rr, c.cy - rr, c.cx + rr, c.cy + rr,
                    0x00FFFFFF.toInt(), 0x88FFFFFF.toInt(), Shader.TileMode.CLAMP)
            })
        canvas.restore()
        canvas.drawCircle(c.cx, c.cy, c.px(133f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = DISC })
        for (i in 0..3) {
            val r = 126f - i * 5f
            canvas.drawCircle(c.cx, c.cy, c.px(r), FaceStyle.strokePaint(c.px(0.5f), 0xFF2C3033.toInt(), alpha = 150))
        }
    }

    // ---- 4 · Opaline: nácar oscuro con guilloché iridiscente denso ----
    private fun opaline(c: FaceStyle.Ctx, t: Float, idle: Float, idleRot: Float) {
        val canvas = c.canvas
        val ts = t * SPEED / idle
        val tor = t * SPEED / idleRot
        canvas.drawCircle(c.cx, c.cy, c.px(196f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                c.cx, c.cy, c.px(196f),
                0xFF20242C.toInt(), 0xFF05060A.toInt(), Shader.TileMode.CLAMP
            )
        })
        // Aro exterior cobre/oro (como la referencia)
        val rim = Path().apply { addCircle(c.cx, c.cy, c.px(208f), Path.Direction.CW) }
        rim.fillType = Path.FillType.EVEN_ODD
        rim.addPath(Path().apply { addCircle(c.cx, c.cy, c.px(196f), Path.Direction.CW) })
        canvas.drawPath(rim, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = SweepGradient(
                c.cx, c.cy,
                intArrayOf(
                    0xFFC08552.toInt(), 0xFF6E4326.toInt(), 0xFFB98A5E.toInt(),
                    0xFFFFE0B0.toInt(), 0xFFC08552.toInt()
                ),
                floatArrayOf(0f, 0.18f, 0.45f, 0.62f, 1f)
            )
        })
        // Guilloché: ~40 contornos entrelazados iridiscentes (refracción 15 s)
        val cols = intArrayOf(CHAMP, COPPER, 0xFFB79A72.toInt(), 0xFFD8B98C.toInt(), CYAN)
        canvas.save()
        canvas.translate(c.cx, c.cy)
        canvas.rotate(360f * (tor % 24f) / 24f)
        for (i in 0 until 40) {
            val rr = c.px(104f + i * 2.15f)
            val p = Path()
            for (k in 0..48) {
                val a = 2f * PI.toFloat() * k / 48f
                val r2 = rr * (1f + 0.05f * sin(a * 4f + i * 0.38f + ts * 0.35f))
                val x = r2 * cos(a); val y = r2 * sin(a)
                if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close()
            canvas.drawPath(p, FaceStyle.strokePaint(c.px(0.55f), cols[i % 5], alpha = 85))
        }
        canvas.restore()
        // Zonas de color del ópalo (oro arriba-izq, teal a la derecha, cobre abajo)
        for ((ox, oy, col) in listOf(
            Triple(-0.5f, -0.5f, 0x22F2CA81.toInt()),
            Triple(0.62f, 0.12f, 0x1E29B6D8.toInt()),
            Triple(0f, 0.68f, 0x1EE79B77.toInt())
        )) {
            val zx = c.cx + c.px(150f * ox); val zy = c.cy + c.px(150f * oy)
            canvas.drawCircle(zx, zy, c.px(175f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(zx, zy, c.px(175f), col, 0x00000000, Shader.TileMode.CLAMP)
            })
        }
        // Velo central para la lectura
        canvas.drawCircle(c.cx, c.cy, c.px(128f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                c.cx, c.cy, c.px(128f),
                0xB005060A.toInt(), 0x0005060A.toInt(), Shader.TileMode.CLAMP
            )
        })
        // Destello fino (24 s)
        val ga = 360f * (ts % 24f) / 24f
        canvas.save()
        canvas.rotate(ga, c.cx, c.cy)
        val gr = c.px(160f)
        canvas.drawArc(RectF(c.cx - gr, c.cy - gr, c.cx + gr, c.cy + gr), -14f, 28f, false,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = c.px(9f); alpha = 55
                shader = LinearGradient(c.cx - gr, c.cy - gr, c.cx + gr, c.cy + gr,
                    0x00FFFFFF.toInt(), 0x77FFFFFF.toInt(), Shader.TileMode.CLAMP)
            })
        canvas.restore()
    }

    // ---- 5 · Grand Reserve: anillo flautado + cámara de oro líquido (nivel) ----
    private fun grandReserve(c: FaceStyle.Ctx, t: Float, idle: Float, level: Int) {
        val canvas = c.canvas
        val ts = t * SPEED / idle

        // Cámara de oro líquido r200 (nivel por altura, como la referencia)
        liquidChamber(c, level, ts, c.px(6f), 0xFF8A5E2C.toInt(), 0xFFE8C898.toInt(), clipR = 200f)
        // Franjas de seda dentro del líquido (oleaje viscoso 11.2 s)
        if (level > 0) {
            canvas.save()
            canvas.clipPath(Path().apply { addCircle(c.cx, c.cy, c.px(200f), Path.Direction.CW) })
            val surfaceY = c.Y(425f - 4f * level)
            for (k in 0 until 4) {
                val yy = surfaceY + c.px(34f + 30f * k)
                val p = Path()
                p.moveTo(c.cx - c.px(200f), yy)
                var x = c.cx - c.px(200f)
                while (x <= c.cx + c.px(200f)) {
                    p.lineTo(x, yy + waveY(x, 2 * c.px(200f), ts * 0.8f + k, c.px(7f)))
                    x += c.px(12f)
                }
                canvas.drawPath(p, FaceStyle.strokePaint(c.px(1.1f), 0xFFFFE0B0.toInt(), Paint.Cap.ROUND, 40))
            }
            // Luz oscilante ±31° en 7.8 s sobre la cámara
            val la = 31f * sin(2f * PI.toFloat() * ts / 7.8f)
            canvas.save()
            canvas.translate(c.cx, c.cy)
            canvas.rotate(la)
            val lr = c.px(186f)
            canvas.drawArc(RectF(-lr, -lr, lr, lr), -70f, 40f, false,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; strokeWidth = c.px(16f); alpha = 55
                    shader = LinearGradient(-lr, -lr, lr, lr, 0x00FFFFFF.toInt(), 0x88FFF3D8.toInt(), Shader.TileMode.CLAMP)
                })
            canvas.restore()
            canvas.restore()
        }

        // Bisel champagne flautado: anillo exterior fino r202-222
        val band = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                c.cx - c.px(222f), c.cy - c.px(222f), c.cx + c.px(222f), c.cy + c.px(222f),
                0xFFE8C078.toInt(), 0xFF8A6238.toInt(), Shader.TileMode.CLAMP
            )
        }
        val outer = Path().apply { addCircle(c.cx, c.cy, c.px(222f), Path.Direction.CW) }
        outer.fillType = Path.FillType.EVEN_ODD
        outer.addPath(Path().apply { addCircle(c.cx, c.cy, c.px(202f), Path.Direction.CW) })
        canvas.drawPath(outer, band)
        canvas.save()
        canvas.translate(c.cx, c.cy)
        for (i in 0 until 72) {
            canvas.save()
            canvas.rotate(i * 5f)
            canvas.drawLine(c.px(203f), 0f, c.px(221f), 0f,
                FaceStyle.strokePaint(c.px(1f), 0xFF5A3E20.toInt(), alpha = 120))
            canvas.restore()
        }
        canvas.restore()
    }

    /** Cámara de fluido con nivel (Sapphire / Grand Reserve). */
    private fun liquidChamber(
        c: FaceStyle.Ctx, level: Int, t: Float, amp: Float,
        bodyColor: Int, crestColor: Int, clipR: Float = 200f
    ) {
        if (level <= 0) return
        val canvas = c.canvas
        canvas.save()
        val clip = Path().apply { addCircle(c.cx, c.cy, c.px(clipR), Path.Direction.CW) }
        canvas.clipPath(clip)
        val surfaceY = c.Y(425f - 4f * level)
        val body = Path()
        body.moveTo(c.cx - c.px(clipR), surfaceY)
        var x = c.cx - c.px(clipR)
        while (x <= c.cx + c.px(clipR)) {
            body.lineTo(x, surfaceY + waveY(x, 2 * c.px(clipR), t, amp))
            x += c.px(clipR) / 16f
        }
        body.lineTo(c.cx + c.px(clipR), c.cy + c.px(clipR))
        body.lineTo(c.cx - c.px(clipR), c.cy + c.px(clipR))
        body.close()
        canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, surfaceY, 0f, c.cy + c.px(clipR), bodyColor, DISC, Shader.TileMode.CLAMP)
        })
        val crest = Path()
        crest.moveTo(c.cx - c.px(clipR), surfaceY)
        x = c.cx - c.px(clipR)
        while (x <= c.cx + c.px(clipR)) {
            crest.lineTo(x, surfaceY + waveY(x, 2 * c.px(clipR), t, amp))
            x += c.px(clipR) / 16f
        }
        canvas.drawPath(crest, FaceStyle.strokePaint(c.px(1.8f), crestColor, Paint.Cap.ROUND, 190))
        canvas.restore()
    }

    private fun waveY(x: Float, w: Float, t: Float, amp: Float): Float =
        (sin(2f * PI.toFloat() * 1.1f * x / w + t) * amp +
            sin(2f * PI.toFloat() * 0.6f * x / w - t * 0.7f) * amp * 0.5f)

    // ---- Textos: composición Finest (hora protagonista) ----
    private fun texts(context: Context, c: FaceStyle.Ctx, data: FluidData, aod: Boolean) {
        val canvas = c.canvas
        val brandColor = if (aod) FaceStyle.WHITE else CHAMP
        canvas.drawText("TENSIO FINEST", c.X(225f), c.Y(119f),
            FaceStyle.textPaint(c.px(12f), brandColor, 2.6f / 12f))
        canvas.drawText("${data.phonePct} ${context.getString(com.emjapps.tensio.wear.R.string.label_phone)}",
            c.X(225f), c.Y(166f), FaceStyle.textPaint(c.px(20f), FaceStyle.WHITE, 1.2f / 20f))
        val fmt = java.time.format.DateTimeFormatter.ofPattern("HH:mm", java.util.Locale.getDefault())
        canvas.drawText(fmt.format(c.zdt), c.X(225f), c.Y(239f),
            FaceStyle.textPaint(c.px(72f), FaceStyle.WHITE, -0.5f / 72f))
        canvas.drawText("${context.getString(com.emjapps.tensio.wear.R.string.label_watch)} ${data.watchPct}",
            c.X(225f), c.Y(280f), FaceStyle.textPaint(c.px(16f), FaceStyle.WHITE, 1.2f / 16f))
        if (!aod && data.charging) {
            val stText = context.getString(com.emjapps.tensio.wear.R.string.label_charging)
                .uppercase(java.util.Locale.getDefault())
            canvas.drawText(stText, c.X(225f), c.Y(311f),
                FaceStyle.textPaint(c.px(10f), FaceStyle.GREEN, 1.6f / 10f))
        }
    }
}

/** Base común: TENSIO Finest con datos reales. */
abstract class FinestFaceService(private val variant: Int) : BaseFaceService() {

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
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 50L) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            Finest.draw(context, c, variant, liveFluidData(context), aod = false, t = SystemClock.uptimeMillis() / 1000f)
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            Finest.draw(context, c, variant, liveFluidData(context), aod = true, t = 0f)
        }
    }
}

// ---- TENSIO Finest: seis acabados de alta relojería ----
class SovereignFaceService : FinestFaceService(0)     // oro cepillado, 96 estrías
class NoirFaceService : FinestFaceService(1)          // ónice guilloché (35 contornos)
class SapphireFaceService : FinestFaceService(2)      // zafiro de 16 facetas + líquido
class PlatineFaceService : FinestFaceService(3)       // platino satinado
class OpalineFaceService : FinestFaceService(4)       // nácar con 9 cintas
class GrandReserveFaceService : FinestFaceService(5)  // oro líquido + luz oscilante
