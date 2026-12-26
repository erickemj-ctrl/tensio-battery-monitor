// TENSIO Wear — las 6 esferas «Watch Faces Premium · colección original»
//
// Geometría de TENSIO_WATCH_FACES_PREMIUM (450×450): Dial analógica
// (arco r210 = 3.6°×nivel), Fluid Circle (cámara r168, nivel
// y=393−3.36·%), Capsule (cápsula lateral x247 con nivel desde y291),
// Neon Segments (40 segmentos de 9° a r204 con fracción final parcial),
// AMOLED Minimal (mínima superficie encendida) y Data Panel (4 tarjetas
// con datos reales). AOD: hora y baterías, sin adornos (máx. 3 colores).
package com.emjapps.tensio.wear

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.SystemClock
import android.view.SurfaceHolder
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object Premium {

    private val CHAMP = 0xFFF2CA81.toInt()
    private val CYAN = 0xFF29B6D8.toInt()
    private val TRACK = 0xFF282D30.toInt()
    private val MUT = 0xFF9AA3AA.toInt()
    private val PANEL = 0xFF12161A.toInt()

    /** variant: 0=Dial 1=FluidCircle 2=Capsule 3=NeonSegments 4=AmoledMinimal 5=DataPanel */
    fun draw(context: Context, c: FaceStyle.Ctx, variant: Int, data: FluidData, aod: Boolean, t: Float) {
        val canvas = c.canvas
        canvas.drawColor(Color.BLACK)
        when (variant) {
            0 -> dial(c, data, aod, t)
            1 -> fluidCircle(c, data, aod, t)
            2 -> capsule(c, data, aod, t)
            3 -> neonSegments(c, data, aod, t)
            4 -> amoledMinimal(c, data, aod)
            5 -> dataPanel(context, c, data, aod)
        }
    }

    private fun monogram(c: FaceStyle.Ctx, y: Float, size: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        FaceStyle.drawMonogram(c.canvas, c.X(225f) - c.px(size) / 2f, c.Y(y), c.px(size), p)
    }

    private fun dateText(c: FaceStyle.Ctx): String = FaceStyle.dateText(c.zdt)

    private fun timeText(c: FaceStyle.Ctx): String =
        java.time.format.DateTimeFormatter.ofPattern("HH:mm", java.util.Locale.getDefault()).format(c.zdt)

    // ---- 0 · TENSIO Dial — analógica con arco r210 ----
    private fun dial(c: FaceStyle.Ctx, data: FluidData, aod: Boolean, t: Float) {
        val canvas = c.canvas
        val level = data.phoneLevel.coerceIn(0, 100)

        if (!aod) {
            // Pista + arco cuantitativo r210 (270° al 75%)
            val r210 = c.px(210f)
            val oval = RectF(c.cx - r210, c.cy - r210, c.cx + r210, c.cy + r210)
            canvas.drawArc(oval, 0f, 360f, false, FaceStyle.strokePaint(c.px(4f), TRACK, Paint.Cap.BUTT))
            if (level >= 0) {
                canvas.drawArc(oval, -90f, 3.6f * level, false,
                    FaceStyle.strokePaint(c.px(4f), FaceStyle.semantic(level), Paint.Cap.BUTT))
                // barrido decorativo tenue en carga (8 s)
                if (data.charging) {
                    val ph = ((t * 2f) % 8f) / 8f
                    canvas.drawArc(oval, -90f + 360f * ph, 26f, false,
                        FaceStyle.strokePaint(c.px(4f), CHAMP, Paint.Cap.BUTT, 70))
                }
            }
            canvas.drawCircle(c.cx, c.cy, c.px(203f), FaceStyle.strokePaint(c.px(1f), TRACK))

            // Graduación: marcas minuto grises + índices horas champagne
            canvas.save()
            canvas.translate(c.cx, c.cy)
            for (i in 0 until 60) {
                canvas.save()
                canvas.rotate((i * 6).toFloat())
                val hour = i % 5 == 0
                canvas.drawLine(
                    c.px(if (hour) 186f else 196f), 0f, c.px(202f), 0f,
                    FaceStyle.strokePaint(c.px(if (hour) 2.4f else 1f), if (hour) CHAMP else MUT, Paint.Cap.ROUND, if (hour) 230 else 120)
                )
                canvas.restore()
            }
            canvas.restore()

            // Numeros 12/3/6/9
            val num = FaceStyle.textPaint(c.px(18f), Color.WHITE)
            canvas.drawText("12", c.X(225f), c.Y(64f), num)
            canvas.drawText("3", c.X(390f), c.Y(233f), num)
            canvas.drawText("6", c.X(225f), c.Y(403f), num)
            canvas.drawText("9", c.X(60f), c.Y(233f), num)

            monogram(c, 76f, 36f)
            canvas.drawText(dateText(c), c.X(225f), c.Y(144f),
                FaceStyle.textPaint(c.px(18f), MUT))

            // Manecillas (hora blanca, minuto champagne)
            val hAng = Math.toRadians(((c.zdt.hour % 12) * 30 + c.zdt.minute * 0.5 - 90).toDouble())
            val mAng = Math.toRadians((c.zdt.minute * 6 - 90).toDouble())
            canvas.drawLine(c.cx, c.cy,
                c.cx + c.px(110f) * cos(hAng).toFloat(), c.cy + c.px(110f) * sin(hAng).toFloat(),
                FaceStyle.strokePaint(c.px(10f), Color.WHITE, Paint.Cap.ROUND))
            canvas.drawLine(c.cx, c.cy,
                c.cx + c.px(158f) * cos(mAng).toFloat(), c.cy + c.px(158f) * sin(mAng).toFloat(),
                FaceStyle.strokePaint(c.px(6.5f), CHAMP, Paint.Cap.ROUND))
            canvas.drawCircle(c.cx, c.cy, c.px(5f), FaceStyle.fillPaint(CHAMP))
        } else {
            levelRingThin(c, data)
            canvas.drawText(timeText(c), c.X(225f), c.Y(225f), FaceStyle.textPaint(c.px(72f), Color.WHITE))
        }

        if (!aod) {
            statCard(c, 87f, 317f, 126f, 65f, 150f, 339f, 368f, data.phonePct, FaceStyle.semantic(data.phoneLevel))
            statCard(c, 237f, 317f, 126f, 65f, 300f, 339f, 368f, data.watchPct, CYAN)
        } else {
            simpleStats(c, data)
        }
    }

    /** Tarjeta de batería (label + valor) al estilo Premium. */
    private fun statCard(c: FaceStyle.Ctx, x: Float, y: Float, w: Float, h: Float, tx: Float, ly: Float, vy: Float, value: String, color: Int) {
        val canvas = c.canvas
        val rect = RectF(c.X(x), c.Y(y), c.X(x + w), c.Y(y + h))
        canvas.drawRoundRect(rect, c.px(17f), c.px(17f), FaceStyle.fillPaint(PANEL))
        canvas.drawRoundRect(rect, c.px(17f), c.px(17f), FaceStyle.strokePaint(c.px(1f), TRACK))
        canvas.drawText(
            if (tx == 150f || tx == 155f) context2(c).labelPhone() else context2(c).labelWatch(),
            c.X(tx), c.Y(ly), FaceStyle.textPaint(c.px(16f), MUT)
        )
        canvas.drawText(value, c.X(tx), c.Y(vy), FaceStyle.textPaint(c.px(30f), color))
    }

    // ---- 1 · Fluid Circle — cámara r168 (nivel y=393−3.36·%) ----
    private fun fluidCircle(c: FaceStyle.Ctx, data: FluidData, aod: Boolean, t: Float) {
        val canvas = c.canvas
        val level = data.phoneLevel.coerceIn(0, 100)

        if (!aod) {
            canvas.drawCircle(c.cx, c.cy, c.px(184f), FaceStyle.strokePaint(c.px(1.5f), TRACK))
            canvas.drawCircle(c.cx, c.cy, c.px(171f), FaceStyle.strokePaint(c.px(1f), CHAMP, alpha = 140))

            // Fluido (dos ondas, períodos 7.5/9 s)
            if (level > 0) {
                val clipR = c.px(168f)
                canvas.save()
                canvas.clipPath(Path().apply { addCircle(c.cx, c.cy, clipR, Path.Direction.CW) })
                val surfaceY = c.Y(393f - 3.36f * level)
                val body = Path()
                body.moveTo(c.cx - clipR, surfaceY)
                var x = c.cx - clipR
                while (x <= c.cx + clipR) {
                    body.lineTo(x, surfaceY + twoWaves(x, 2 * clipR, t, c.px(9f)))
                    x += clipR / 16f
                }
                body.lineTo(c.cx + clipR, c.cy + clipR)
                body.lineTo(c.cx - clipR, c.cy + clipR)
                body.close()
                canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(0f, surfaceY, 0f, c.cy + clipR,
                        0xFF0A2E36.toInt(), 0xFF051417.toInt(), Shader.TileMode.CLAMP)
                })
                val crest = Path()
                crest.moveTo(c.cx - clipR, surfaceY)
                x = c.cx - clipR
                while (x <= c.cx + clipR) {
                    crest.lineTo(x, surfaceY + twoWaves(x, 2 * clipR, t, c.px(9f)))
                    x += clipR / 16f
                }
                canvas.drawPath(crest, FaceStyle.strokePaint(c.px(1.2f), 0xFF65D4E3.toInt(), Paint.Cap.ROUND, 175))
                // dos líneas de corriente finas sobre la superficie (detalle del mockup)
                for ((k, off) in listOf(16f to 2.2f, 34f to 4.1f)) {
                    val flow = Path()
                    flow.moveTo(c.cx - clipR, surfaceY - c.px(k))
                    x = c.cx - clipR
                    while (x <= c.cx + clipR) {
                        flow.lineTo(x, surfaceY - c.px(k) + twoWaves(x, 2 * clipR, t + off, c.px(9f)))
                        x += clipR / 16f
                    }
                    canvas.drawPath(flow, FaceStyle.strokePaint(
                        c.px(1.1f), FaceStyle.CYAN, Paint.Cap.ROUND, if (k < 20f) 185 else 125))
                }
                // velo para legibilidad de hora/etiquetas
                canvas.drawRect(c.cx - clipR, c.Y(180f), c.cx + clipR, c.Y(330f),
                    Paint().apply {
                        shader = LinearGradient(0f, c.Y(180f), 0f, c.Y(330f), 0x00000000, 0x99000000.toInt(), Shader.TileMode.CLAMP)
                    })
                canvas.restore()
            }
            monogram(c, 74f, 30f)
        } else {
            levelRingThin(c, data)
        }

        canvas.drawText(dateText(c), c.X(225f), c.Y(132f), FaceStyle.textPaint(c.px(18f), if (aod) Color.WHITE else MUT))
        canvas.drawText(timeText(c), c.X(225f), c.Y(239f), FaceStyle.textPaint(c.px(77f), Color.WHITE))
        canvas.drawText(data.phonePct, c.X(225f), c.Y(278f),
            FaceStyle.textPaint(c.px(37f), FaceStyle.semantic(data.phoneLevel)))
        canvas.drawText(context2(c).labelPhone(), c.X(225f), c.Y(300f), FaceStyle.textPaint(c.px(16f), if (aod) Color.WHITE else MUT))
        if (!aod) {
            val pill = RectF(c.X(151f), c.Y(331f), c.X(299f), c.Y(373f))
            canvas.drawRoundRect(pill, c.px(20f), c.px(20f), FaceStyle.fillPaint(PANEL))
            canvas.drawRoundRect(pill, c.px(20f), c.px(20f), FaceStyle.strokePaint(c.px(1f), TRACK))
        }
        canvas.drawText(context2(c).labelWatch(), c.X(168f), c.Y(358f), FaceStyle.textPaint(c.px(14f), if (aod) Color.WHITE else MUT))
        canvas.drawText(data.watchPct, c.X(280f), c.Y(359f), FaceStyle.textPaint(c.px(25f), CYAN))
    }

    /** Dos ondas desfasadas (7.5 s y 9 s) — propuesta del documento. */
    private fun twoWaves(x: Float, w: Float, t: Float, amp: Float): Float =
        (sin(2f * PI.toFloat() * 1.1f * x / w + t * 2f * PI.toFloat() / 7.5f) * amp * 0.6f +
            sin(2f * PI.toFloat() * 0.7f * x / w + t * 2f * PI.toFloat() / 9f + 1.1f) * amp * 0.55f)

    // ---- 2 · Capsule — cápsula lateral con nivel desde y291 ----
    private fun capsule(c: FaceStyle.Ctx, data: FluidData, aod: Boolean, t: Float) {
        val canvas = c.canvas
        val level = data.phoneLevel.coerceIn(0, 100)

        // Hora partida (09 / 41)
        val parts = timeText(c).split(":")
        canvas.drawText(parts.getOrElse(0) { "00" }, c.X(131f), c.Y(194f), FaceStyle.textPaint(c.px(78f), Color.WHITE))
        canvas.drawText(parts.getOrElse(1) { "00" }, c.X(131f), c.Y(282f), FaceStyle.textPaint(c.px(78f), Color.WHITE))
        canvas.drawText(dateText(c), c.X(225f), c.Y(104f), FaceStyle.textPaint(c.px(17f), if (aod) Color.WHITE else MUT))

        // Cápsula (terminal + cuerpo + interior + fluido)
        if (!aod) {
            canvas.drawRoundRect(RectF(c.X(269f), c.Y(119f), c.X(305f), c.Y(128f)), c.px(4f), c.px(4f), FaceStyle.fillPaint(TRACK))
        }
        val body = RectF(c.X(247f), c.Y(133f), c.X(327f), c.Y(299f))
        canvas.drawRoundRect(body, c.px(23f), c.px(23f), FaceStyle.fillPaint(PANEL))
        canvas.drawRoundRect(body, c.px(23f), c.px(23f), FaceStyle.strokePaint(c.px(2f), TRACK))
        val inner = RectF(c.X(255f), c.Y(141f), c.X(319f), c.Y(291f))
        canvas.drawRoundRect(inner, c.px(17f), c.px(17f), FaceStyle.fillPaint(0xFF191D20.toInt()))
        if (level > 0) {
            // nivel desde y291 hacia arriba (75% → y178.5)
            val fluidTop = 291f - 150f * level / 100f
            val fluid = RectF(c.X(255f), c.Y(fluidTop + 4f), c.X(319f), c.Y(291f))
            canvas.drawRoundRect(fluid, c.px(14f), c.px(14f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, c.Y(fluidTop), 0f, c.Y(291f),
                    FaceStyle.semantic(level), 0xCC0E3A46.toInt(), Shader.TileMode.CLAMP)
                alpha = 237
            })
            if (!aod) {
                // menisco de 4 px con oleaje sutil (7 s)
                val men = Path()
                men.moveTo(c.X(255f), c.Y(fluidTop + 2f))
                var x = 255f
                while (x <= 319f) {
                    men.lineTo(c.X(x), c.Y(fluidTop + 2f) + sin((x - 255f) / 64f * 2f * PI.toFloat() + t * 2f * PI.toFloat() / 7f).toFloat() * c.px(4f))
                    x += 4f
                }
                canvas.drawPath(men, FaceStyle.strokePaint(c.px(1.6f), 0xFF9FE8F2.toInt(), Paint.Cap.ROUND, 190))
            }
        }

        canvas.drawText(data.phonePct, c.X(287f), c.Y(326f), FaceStyle.textPaint(c.px(31f), FaceStyle.semantic(data.phoneLevel)))
        canvas.drawText(context2(c).labelPhone(), c.X(287f), c.Y(348f), FaceStyle.textPaint(c.px(16f), if (aod) Color.WHITE else MUT))
        if (!aod) {
            val pill = RectF(c.X(142f), c.Y(360f), c.X(308f), c.Y(404f))
            canvas.drawRoundRect(pill, c.px(21f), c.px(21f), FaceStyle.fillPaint(PANEL))
            canvas.drawRoundRect(pill, c.px(21f), c.px(21f), FaceStyle.strokePaint(c.px(1f), TRACK))
        }
        canvas.drawText(context2(c).labelWatch(), c.X(160f), c.Y(388f), FaceStyle.textPaint(c.px(15f), if (aod) Color.WHITE else MUT))
        canvas.drawText(data.watchPct, c.X(289f), c.Y(389f), FaceStyle.textPaint(c.px(26f), CYAN))
    }

    // ---- 3 · Neon Segments — 40 segmentos de 9° a r204 ----
    private fun neonSegments(c: FaceStyle.Ctx, data: FluidData, aod: Boolean, t: Float) {
        val canvas = c.canvas
        val level = data.phoneLevel.coerceIn(0, 100)
        val n = 40
        val filled = n * level / 100f

        if (!aod) {
            for (i in 0 until n) {
                val on = i < filled
                val partial = i == filled.toInt() && filled % 1f > 0f
                val sweep = if (on && data.charging) {
                    0.45f + 0.55f * ((sin(2f * PI.toFloat() * t / 7f - i * 0.25f) + 1f) / 2f)
                } else 1f
                val alpha = when {
                    on -> (255 * sweep).toInt().coerceIn(120, 255)
                    partial -> 130
                    else -> 60
                }
                val color = if (on || partial) {
                    if (i % 2 == 0) FaceStyle.semantic(level) else CHAMP
                } else TRACK
                val oval = RectF(c.cx - c.px(204f), c.cy - c.px(204f), c.cx + c.px(204f), c.cy + c.px(204f))
                canvas.drawArc(oval, -90f + i * 9f + 1.05f, if (partial) 6.9f * (filled % 1f) else 6.9f, false,
                    FaceStyle.strokePaint(c.px(6.5f), color, Paint.Cap.ROUND, alpha))
            }
            monogram(c, 76f, 34f)
        } else {
            levelRingThin(c, data)
        }

        canvas.drawText(dateText(c), c.X(225f), c.Y(139f), FaceStyle.textPaint(c.px(18f), if (aod) Color.WHITE else MUT))
        canvas.drawText(timeText(c), c.X(225f), c.Y(238f), FaceStyle.textPaint(c.px(79f), Color.WHITE))
        if (!aod) {
            canvas.drawLine(c.X(180f), c.Y(262f), c.X(270f), c.Y(262f), FaceStyle.strokePaint(c.px(1f), MUT, Paint.Cap.ROUND, 90))
            statCard(c, 92f, 284f, 126f, 68f, 155f, 306f, 335f, data.phonePct, FaceStyle.semantic(data.phoneLevel))
            statCard(c, 232f, 284f, 126f, 68f, 295f, 306f, 335f, data.watchPct, CYAN)
        } else {
            simpleStats(c, data)
        }
    }

    // ---- 4 · AMOLED Minimal — mínima superficie encendida ----
    private fun amoledMinimal(c: FaceStyle.Ctx, data: FluidData, aod: Boolean) {
        val canvas = c.canvas
        canvas.drawText(dateText(c), c.X(225f), c.Y(139f), FaceStyle.textPaint(c.px(18f), if (aod) Color.WHITE else MUT))
        canvas.drawText(timeText(c), c.X(225f), c.Y(240f), FaceStyle.textPaint(c.px(89f), Color.WHITE))
        if (!aod) {
            val pill = RectF(c.X(100f), c.Y(278f), c.X(350f), c.Y(328f))
            canvas.drawRoundRect(pill, c.px(25f), c.px(25f), FaceStyle.fillPaint(PANEL))
            canvas.drawRoundRect(pill, c.px(25f), c.px(25f), FaceStyle.strokePaint(c.px(1f), TRACK))
            // punto de estado
            canvas.drawCircle(c.X(118f), c.Y(303f), c.px(5f),
                FaceStyle.fillPaint(if (!data.stale && (data.charging || data.phoneLevel >= 100)) FaceStyle.GREEN else FaceStyle.semantic(data.phoneLevel)))
        }
        canvas.drawText(context2(c).labelPhone(), c.X(139f), c.Y(310f), FaceStyle.textPaint(c.px(16f), if (aod) Color.WHITE else MUT))
        canvas.drawText(data.phonePct, c.X(329f), c.Y(313f), FaceStyle.textPaint(c.px(30f), FaceStyle.semantic(data.phoneLevel)))
        canvas.drawText("${context2(c).labelWatch()} ${data.watchPct}", c.X(215f), c.Y(364f), FaceStyle.textPaint(c.px(19f), if (aod) Color.WHITE else MUT))
    }

    // ---- 5 · Data Panel — 4 tarjetas con datos reales ----
    private fun dataPanel(context: Context, c: FaceStyle.Ctx, data: FluidData, aod: Boolean) {
        val canvas = c.canvas
        canvas.drawText(timeText(c), c.X(225f), c.Y(146f), FaceStyle.textPaint(c.px(68f), Color.WHITE))
        if (!aod && !data.stale && (data.charging || data.phoneLevel >= 100)) {
            val pill = RectF(c.X(122f), c.Y(161f), c.X(328f), c.Y(193f))
            canvas.drawRoundRect(pill, c.px(16f), c.px(16f), FaceStyle.fillPaint(PANEL))
            canvas.drawRoundRect(pill, c.px(16f), c.px(16f), FaceStyle.strokePaint(c.px(1f), TRACK))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_charging).uppercase(java.util.Locale.getDefault()),
                c.X(230f), c.Y(182f), FaceStyle.textPaint(c.px(17f), FaceStyle.GREEN, 0.08f))
        }
        if (!aod) {
            dataCard(c, 63f, 207f, 155f, 69f)
            dataCard(c, 232f, 207f, 155f, 69f)
            dataCard(c, 82f, 287f, 137f, 69f)
            dataCard(c, 231f, 287f, 137f, 69f)
        }
        canvas.drawText(context2(c).labelPhone(), c.X(140.5f), c.Y(230f), FaceStyle.textPaint(c.px(16f), if (aod) Color.WHITE else MUT))
        canvas.drawText(data.phonePct, c.X(140.5f), c.Y(261f), FaceStyle.textPaint(c.px(32f), FaceStyle.semantic(data.phoneLevel)))
        canvas.drawText(context2(c).labelWatch(), c.X(309.5f), c.Y(230f), FaceStyle.textPaint(c.px(16f), if (aod) Color.WHITE else MUT))
        canvas.drawText(data.watchPct, c.X(309.5f), c.Y(261f), FaceStyle.textPaint(c.px(32f), CYAN))
        if (!aod) {
            // ETA: valor corto + subtítulo (evita desbordes como la referencia)
            val et = data.etaText.trim()
            val sp = et.split(" ", limit = 3)
            val numeric = sp.size == 3 && sp[0].all { it.isDigit() }
            val etaVal = if (numeric) "${sp[0]} ${sp[1]}" else et
            val etaSub = if (numeric) sp[2] else context.getString(com.emjapps.tensio.wear.R.string.label_eta_generic)
            canvas.drawText(etaSub, c.X(150.5f), c.Y(310f), FaceStyle.textPaint(c.px(14f), MUT))
            canvas.drawText(etaVal, c.X(150.5f), c.Y(341f), FaceStyle.textPaint(c.px(32f), CHAMP))
            canvas.drawText(context.getString(com.emjapps.tensio.wear.R.string.label_temp), c.X(299.5f), c.Y(310f), FaceStyle.textPaint(c.px(16f), MUT))
            canvas.drawText(FaceData.tempValue(), c.X(299.5f), c.Y(341f), FaceStyle.textPaint(c.px(32f), Color.WHITE))
        }
        canvas.drawText(dateText(c), c.X(225f), c.Y(391f), FaceStyle.textPaint(c.px(17f), if (aod) Color.WHITE else MUT))
    }

    private fun dataCard(c: FaceStyle.Ctx, x: Float, y: Float, w: Float, h: Float) {
        val rect = RectF(c.X(x), c.Y(y), c.X(x + w), c.Y(y + h))
        c.canvas.drawRoundRect(rect, c.px(15f), c.px(15f), FaceStyle.fillPaint(PANEL))
        c.canvas.drawRoundRect(rect, c.px(15f), c.px(15f), FaceStyle.strokePaint(c.px(1f), TRACK))
    }

    // ---- utilidades ----
    private fun levelRingThin(c: FaceStyle.Ctx, data: FluidData) {
        val level = data.phoneLevel.coerceIn(0, 100)
        val r = c.px(206f)
        val oval = RectF(c.cx - r, c.cy - r, c.cx + r, c.cy + r)
        c.canvas.drawArc(oval, -90f, 360f, false, FaceStyle.strokePaint(c.px(1.2f), TRACK))
        if (level >= 0) c.canvas.drawArc(oval, -90f, 3.6f * level, false,
            FaceStyle.strokePaint(c.px(1.6f), FaceStyle.semantic(level), Paint.Cap.ROUND))
    }

    private fun simpleStats(c: FaceStyle.Ctx, data: FluidData) {
        c.canvas.drawText(
            "${context2(c).labelPhone()} ${data.phonePct}   ${context2(c).labelWatch()} ${data.watchPct}",
            c.X(225f), c.Y(320f), FaceStyle.textPaint(c.px(20f), Color.WHITE)
        )
    }

    // contexto temporal para strings (lo inyecta el renderer al dibujar)
    internal var ctxRef: Context? = null
    private fun context2(c: FaceStyle.Ctx): Context =
        ctxRef ?: throw IllegalStateException("Premium.ctxRef requerido")

    private fun Context.labelPhone() = getString(com.emjapps.tensio.wear.R.string.label_phone)
    private fun Context.labelWatch() = getString(com.emjapps.tensio.wear.R.string.label_watch)
}

/** Base común: colección Premium original con datos reales. */
abstract class PremiumFaceService(private val variant: Int) : BaseFaceService() {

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
            Premium.ctxRef = context.applicationContext
            Premium.draw(context, c, variant, premiumData(context), aod = false, t = SystemClock.uptimeMillis() / 1000f)
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            Premium.ctxRef = context.applicationContext
            Premium.draw(context, c, variant, premiumData(context), aod = true, t = 0f)
        }

        private fun premiumData(context: Context): FluidData {
            val d = liveFluidData(context)
            return d
        }
    }
}

// ---- Watch Faces Premium: seis diseños originales ----
class PremiumDialFaceService : PremiumFaceService(0)      // analógica, arco r210
class FluidCircleFaceService : PremiumFaceService(1)      // cámara r168 (nivel)
class PremiumCapsuleFaceService : PremiumFaceService(2)   // cápsula lateral (nivel)
class NeonSegmentsFaceService : PremiumFaceService(3)     // 40 segmentos con fracción
class AmoledMinimalFaceService : PremiumFaceService(4)    // mínima superficie
class DataPanelFaceService : PremiumFaceService(5)        // 4 tarjetas de datos
