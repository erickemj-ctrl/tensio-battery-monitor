// TENSIO Wear — las 6 esferas «Fluid Watch II · Mechanical Series»
//
// La cámara de fluido de Real Fluid + mecanismos de relojería industrial
// (TENSIO_Fluid_Watch_2/motion_spec.json): TURBINE, PISTON, GYRO,
// GEARFLOW, REACTOR y HELIX. Los movimientos comunican estado de carga
// (reposo = 1.8x/2.4x más lento según mecanismo); no son simulaciones
// físicas reales.
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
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

object Mechanisms {

    private val GOLD = 0xFFC89A5F.toInt()
    private val GOLD_HI = 0xFFF2CA81.toInt()
    private val DARK = 0xF20B1216.toInt()
    private val CHAMBER = 0xF606090C.toInt()

    // ---- 1 · TURBINE — impulsor de 12 alabes (envolvente r121, 4.5 s/vuelta) ----
    fun turbine(c: FaceStyle.Ctx, t: Float, charging: Boolean) {
        val canvas = c.canvas
        val period = if (charging) 4.5f else 4.5f * 2.4f
        val cx = c.X(225f); val cy = c.Y(277f)
        val r = c.px(121f)
        // Cámara con profundidad (borde en sombra, fondo cálido)
        canvas.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, r,
                0xFF12191D.toInt(), 0xFF04070A.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, cy, r, FaceStyle.strokePaint(c.px(1.6f), GOLD, alpha = 170))
        canvas.drawCircle(cx, cy, r * 0.93f, FaceStyle.strokePaint(c.px(0.8f), GOLD, alpha = 70))
        val ang = 360f * (t % period) / period
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(ang)
        for (i in 0 until 12) {
            canvas.save()
            canvas.rotate(i * 30f)
            val p = Path().apply {
                moveTo(0f, 0f)
                cubicTo(c.px(30f), -c.px(22f), c.px(78f), -c.px(34f), c.px(106f), -c.px(8f))
                cubicTo(c.px(88f), c.px(28f), c.px(36f), c.px(30f), 0f, 0f)
                close()
            }
            canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, 0f, c.px(106f), -c.px(8f),
                    intArrayOf(0xFF8A6538.toInt(), 0xFFB0854E.toInt(), 0xFF241811.toInt()),
                    floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
            })
            canvas.drawPath(p, FaceStyle.strokePaint(c.px(1.5f), GOLD_HI, alpha = 225))
            canvas.restore()
        }
        canvas.restore()
        // buje con volumen
        canvas.drawCircle(cx, cy, c.px(18f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx - c.px(5f), cy - c.px(5f), c.px(22f),
                0xFF8A6A42.toInt(), 0xFF141719.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, cy, c.px(18f), FaceStyle.strokePaint(c.px(1.4f), GOLD_HI, alpha = 200))
    }

    // ---- 2 · PISTON — dos pistones hidráulicos (±27px, 5.6 s, reposo 1.8x) ----
    fun piston(c: FaceStyle.Ctx, t: Float, charging: Boolean) {
        val canvas = c.canvas
        val period = if (charging) 2.8f else 2.8f * 1.8f
        val off = c.px(27f) * sin(2f * PI.toFloat() * t / period)
        for (side in 0..1) {
            val cx = if (side == 0) c.X(83f) else c.X(367f)
            val cy = c.Y(240f)
            val d = if (side == 0) off else -off
            // cilindro (cámara y139-341) con sombreado cilíndrico
            canvas.drawRoundRect(
                cx - c.px(15f), c.Y(139f), cx + c.px(15f), c.Y(341f),
                c.px(7f), c.px(7f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(cx - c.px(15f), 0f, cx + c.px(15f), 0f,
                        intArrayOf(0xFF050A0D.toInt(), 0xFF1B2E36.toInt(), 0xFF050A0D.toInt()),
                        floatArrayOf(0f, 0.42f, 1f), Shader.TileMode.CLAMP)
                }
            )
            canvas.drawRoundRect(
                cx - c.px(15f), c.Y(139f), cx + c.px(15f), c.Y(341f),
                c.px(7f), c.px(7f), FaceStyle.strokePaint(c.px(1.6f), GOLD, alpha = 180)
            )
            // vástago + cabeza del pistón (dentro de la guía)
            canvas.drawLine(cx, c.Y(139f), cx, cy + d,
                FaceStyle.strokePaint(c.px(4.6f), 0xFF6B4F2E.toInt(), Paint.Cap.ROUND, 230))
            canvas.drawLine(cx - c.px(1.2f), c.Y(139f), cx - c.px(1.2f), cy + d,
                FaceStyle.strokePaint(c.px(1.3f), GOLD_HI, Paint.Cap.ROUND, 200))
            canvas.drawRoundRect(
                cx - c.px(11f), cy + d - c.px(18f), cx + c.px(11f), cy + d + c.px(18f),
                c.px(5f), c.px(5f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(0f, cy + d - c.px(18f), 0f, cy + d + c.px(18f),
                        0xFF8A7350.toInt(), 0xFF1A2226.toInt(), Shader.TileMode.CLAMP)
                }
            )
            canvas.drawRoundRect(
                cx - c.px(11f), cy + d - c.px(18f), cx + c.px(11f), cy + d + c.px(18f),
                c.px(5f), c.px(5f), FaceStyle.strokePaint(c.px(1.3f), GOLD_HI, alpha = 200)
            )
            // anillos del pistón
            for (k in -1..1) {
                canvas.drawLine(
                    cx - c.px(10f), cy + d + k * c.px(9f), cx + c.px(10f), cy + d + k * c.px(9f),
                    FaceStyle.strokePaint(c.px(1f), GOLD, alpha = 130)
                )
            }
        }
    }

    // ---- 3 · GYRO — tres anillos cardánicos tipo toro (167x112 / 151x114 / 134x89) ----
    fun gyro(c: FaceStyle.Ctx, t: Float, charging: Boolean) {
        val canvas = c.canvas
        val m = if (charging) 1f else 1.8f
        val cx = c.X(225f); val cy = c.Y(225f)
        val specs = listOf(
            Triple(167f, 112f, 0f) to (10f to 4.9f),
            Triple(151f, 114f, 60f) to (20f to 5.9f),
            Triple(134f, 89f, 120f) to (31f to 6.9f)
        )
        for ((geo, mov) in specs) {
            val (rx, ry, base) = geo
            val (amp, per) = mov
            val a = base + amp * sin(2f * PI.toFloat() * t / (per * m))
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(a)
            val oval = RectF(-c.px(rx), -c.px(ry), c.px(rx), c.px(ry))
            // toro metálico: base oscura + reflexo metálico giratorio
            canvas.drawOval(oval, FaceStyle.strokePaint(c.px(15f), 0xFF171C20.toInt()))
            canvas.drawOval(oval, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = c.px(15f); alpha = 165
                shader = SweepGradient(0f, 0f,
                    intArrayOf(0xFF8A6A42.toInt(), 0xFF2E2419.toInt(), 0xFFC89A5F.toInt(), 0xFF3A2D20.toInt(), 0xFF8A6A42.toInt()),
                    floatArrayOf(0f, 0.22f, 0.5f, 0.78f, 1f))
            })
            canvas.drawOval(oval, FaceStyle.strokePaint(c.px(15f), 0xFF0A0E11.toInt(), alpha = 85))
            canvas.drawOval(RectF(-c.px(rx) - c.px(6f), -c.px(ry) - c.px(6f), c.px(rx) + c.px(6f), c.px(ry) + c.px(6f)),
                FaceStyle.strokePaint(c.px(1.4f), GOLD_HI, alpha = 170))
            canvas.drawOval(RectF(-c.px(rx) + c.px(6f), -c.px(ry) + c.px(6f), c.px(rx) - c.px(6f), c.px(ry) - c.px(6f)),
                FaceStyle.strokePaint(c.px(1.2f), GOLD, alpha = 120))
            // remaches del anillo
            for (k in 0 until 4) {
                val ra = 2f * PI.toFloat() * k / 4f + 0.4f
                val bx = c.px(rx) * cos(ra); val by = c.px(ry) * sin(ra)
                canvas.drawCircle(bx, by, c.px(7f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(bx - c.px(2f), by - c.px(2f), c.px(9f),
                        0xFF6B563C.toInt(), 0xFF141719.toInt(), Shader.TileMode.CLAMP)
                })
                canvas.drawCircle(bx, by, c.px(7f), FaceStyle.strokePaint(c.px(1f), GOLD_HI, alpha = 150))
            }
            canvas.restore()
        }
    }

    // ---- 4 · GEARFLOW — 5 engranajes (24/15/12 dientes, sentido alterno) ----
    fun gearflow(c: FaceStyle.Ctx, t: Float, charging: Boolean) {
        val canvas = c.canvas
        val m = if (charging) 1f else 2.4f
        // Central 24 dientes + dos laterales 15 + dos exteriores 12
        gear(c, c.X(225f), c.Y(285f), c.px(52f), 24, 360f * t / (6f * m))
        gear(c, c.X(126f), c.Y(318f), c.px(36f), 15, -360f * t / (3.75f * m))
        gear(c, c.X(324f), c.Y(318f), c.px(36f), 15, -360f * t / (3.75f * m))
        gear(c, c.X(128f), c.Y(238f), c.px(29f), 12, 360f * t / (3f * m))
        gear(c, c.X(322f), c.Y(238f), c.px(29f), 12, 360f * t / (3f * m))
    }

    private fun gear(c: FaceStyle.Ctx, cx: Float, cy: Float, r: Float, teeth: Int, angleDeg: Float) {
        val canvas = c.canvas
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(angleDeg)
        // dientes
        for (i in 0 until teeth) {
            canvas.save()
            canvas.rotate(360f * i / teeth)
            canvas.drawRoundRect(
                r - c.px(1.5f), -r * 0.16f, r + c.px(7f), r * 0.16f,
                c.px(2f), c.px(2f), FaceStyle.fillPaint(0xFF7A5C36.toInt())
            )
            canvas.drawRoundRect(
                r - c.px(1.5f), -r * 0.16f, r + c.px(7f), r * 0.16f,
                c.px(2f), c.px(2f), FaceStyle.strokePaint(c.px(1.2f), GOLD_HI, alpha = 210)
            )
            canvas.restore()
        }
        canvas.drawCircle(0f, 0f, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(0f, 0f, r,
                intArrayOf(0xFF3A2C1C.toInt(), 0xFF6B5232.toInt(), 0xFF241A10.toInt()),
                floatArrayOf(0f, 0.62f, 1f), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(0f, 0f, r, FaceStyle.strokePaint(c.px(2f), GOLD_HI, alpha = 215))
        canvas.drawCircle(0f, 0f, r * 0.62f, FaceStyle.strokePaint(c.px(1f), GOLD, alpha = 120))
        canvas.drawCircle(0f, 0f, r * 0.28f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(-r * 0.08f, -r * 0.08f, r * 0.34f,
                0xFF8A6A42.toInt(), 0xFF141719.toInt(), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(0f, 0f, r * 0.28f, FaceStyle.strokePaint(c.px(1.1f), GOLD_HI, alpha = 190))
        canvas.restore()
    }

    // ---- 5 · REACTOR — 16 celdas radiales (onda 3.2 s, desfase 0.2 s) ----
    fun reactor(c: FaceStyle.Ctx, t: Float, charging: Boolean) {
        val canvas = c.canvas
        val cx = c.X(225f); val cy = c.Y(292f)
        for (i in 0 until 16) {
            val a = 2f * PI.toFloat() * i / 16f
            val brightness = if (charging) {
                val ph = 2f * PI.toFloat() * (t / 1.6f - i * 0.1f / 1.6f)
                0.35f + 0.65f * ((sin(ph) + 1f) / 2f)
            } else 0.45f
            canvas.save()
            canvas.translate(cx + c.px(150f) * cos(a), cy + c.px(150f) * sin(a))
            canvas.rotate(Math.toDegrees(a.toDouble()).toFloat() + 90f)
            val cell = Path().apply {
                addRoundRect(
                    RectF(-c.px(11f), -c.px(24f), c.px(11f), c.px(24f)),
                    c.px(5f), c.px(5f), Path.Direction.CW
                )
            }
            canvas.drawPath(cell, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, -c.px(24f), 0f, c.px(24f),
                    0xFF2E7CA8.toInt(), 0xFF0B2C42.toInt(), Shader.TileMode.CLAMP)
                alpha = (70 + 175 * brightness).toInt()
            })
            canvas.drawPath(cell, FaceStyle.strokePaint(c.px(1.1f), GOLD_HI, alpha = (80 + 140 * brightness).toInt()))
            canvas.restore()
        }
    }

    // ---- 6 · HELIX — dos bombas de tornillo (paso 23px, 3.6 s, opuestas) ----
    fun helix(c: FaceStyle.Ctx, t: Float, charging: Boolean) {
        val canvas = c.canvas
        val period = if (charging) 1.8f else 1.8f * 2.4f
        for (side in 0..1) {
            val cx = if (side == 0) c.X(85f) else c.X(365f)
            val cy = c.Y(285f)
            val dir = if (side == 0) 1f else -1f
            // carcasa con sombreado cilíndrico
            canvas.drawRoundRect(
                cx - c.px(19f), cy - c.px(88f), cx + c.px(19f), cy + c.px(88f),
                c.px(8f), c.px(8f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(cx - c.px(19f), 0f, cx + c.px(19f), 0f,
                        intArrayOf(0xFF050A0D.toInt(), 0xFF1B2E36.toInt(), 0xFF050A0D.toInt()),
                        floatArrayOf(0f, 0.42f, 1f), Shader.TileMode.CLAMP)
                }
            )
            canvas.drawRoundRect(
                cx - c.px(19f), cy - c.px(88f), cx + c.px(19f), cy + c.px(88f),
                c.px(8f), c.px(8f), FaceStyle.strokePaint(c.px(1.6f), GOLD, alpha = 180)
            )
            // hélice: espiras transladadas continuamente
            val pitch = c.px(23f)
            val off = dir * pitch * (t % period) / period
            for (k in -1..8) {
                val y = cy - c.px(88f) + k * pitch + off
                val p = Path().apply {
                    moveTo(cx - c.px(16f), y)
                    lineTo(cx + c.px(16f), y - pitch * 0.42f)
                }
                canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; strokeWidth = c.px(2.4f); strokeCap = Paint.Cap.ROUND; alpha = 195
                    shader = LinearGradient(cx - c.px(16f), y, cx + c.px(16f), y - pitch * 0.42f,
                        0xFFFFE9C6.toInt(), 0xFF8A6238.toInt(), Shader.TileMode.CLAMP)
                })
                val p2 = Path().apply {
                    moveTo(cx - c.px(16f), y + pitch * 0.42f)
                    lineTo(cx + c.px(16f), y)
                }
                canvas.drawPath(p2, FaceStyle.strokePaint(c.px(1.2f), GOLD, Paint.Cap.ROUND, 110))
            }
            // eje
            canvas.drawLine(cx, cy - c.px(88f), cx, cy + c.px(88f),
                FaceStyle.strokePaint(c.px(2.4f), GOLD, Paint.Cap.ROUND, 140))
        }
    }
}

/** Base común de la serie Mechanical: material fluido + mecanismo. */
abstract class MechanicalFaceService(
    private val variant: Int,
    private val mechanism: (FaceStyle.Ctx, Float, Boolean) -> Unit
) : BaseFaceService() {

    override fun createRenderer(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = R(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, variant, mechanism)

    private class R(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository,
        private val variant: Int,
        private val mechanism: (FaceStyle.Ctx, Float, Boolean) -> Unit
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 33L) {

        override fun drawNormal(c: FaceStyle.Ctx) {
            RealFluid.draw(
                context, c, RealFluid.MATS[variant]!!, liveFluidData(context), variant,
                aod = false, t = SystemClock.uptimeMillis() / 1000f, mechanism = mechanism
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            RealFluid.draw(
                context, c, RealFluid.MATS[variant]!!, liveFluidData(context), variant,
                aod = true, t = 0f
            )
        }
    }
}

// ---- Fluid Watch II: seis mecanismos ----
class TurbineFaceService : MechanicalFaceService(3, Mechanisms::turbine)   // base Vortex
class PistonFaceService : MechanicalFaceService(1, Mechanisms::piston)     // base Blackwater
class GyroFaceService : MechanicalFaceService(1, Mechanisms::gyro)         // base Blackwater (fluido oscuro)
class GearflowFaceService : MechanicalFaceService(0, Mechanisms::gearflow) // base Aqua Vault
class ReactorFaceService : MechanicalFaceService(4, Mechanisms::reactor)   // base Prism
class HelixFaceService : MechanicalFaceService(5, Mechanisms::helix)       // base Tidal
