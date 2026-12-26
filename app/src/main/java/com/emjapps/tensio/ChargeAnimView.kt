// TENSIO Battery Monitor — ChargeAnimView (animación de carga a pantalla completa)
//
// Los 6 estilos de TENSIO_Charging_Collection dibujados por Canvas con
// animación real (ondas con fase en movimiento, partículas, glow):
//   fluid  · Liquid Fluid  — fluido que sube según el nivel real
//   ring   · Glowing Ring  — anillo luminoso con ticks (lenguaje de los biseles)
//   aurora · Aurora        — cintas de luz champagne/cyan
//   battery· Energy Stream — batería de cristal con fluido + rayos de energía
//   metal  · Liquid Metal  — seda de metal fundido
//   neon   · Retro Neon    — rejilla en perspectiva + ondas neón
// Datos reales (%, ETA honesta); textos compartidos según el mockup.
package com.emjapps.tensio

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import android.animation.ValueAnimator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class ChargeAnimView(context: Context) : View(context) {

    var style: String = "fluid"
    var percent: Int = -1
    var etaMin: Int = -1
    var etaTarget: Int = -1
    var charging: Boolean = true
    var full: Boolean = false

    private val t0 = System.currentTimeMillis()
    private var anim: ValueAnimator? = null

    /** Actualiza los datos reales (pantalla de carga persistente). */
    fun update(percent: Int, etaMin: Int, etaTarget: Int, charging: Boolean, full: Boolean) {
        this.percent = percent
        this.etaMin = etaMin
        this.etaTarget = etaTarget
        this.charging = charging
        this.full = full
        invalidate()
    }

    // ---- pinturas compartidas ----
    private val aa = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gold = 0xFFF2CA81.toInt()
    private val gold2 = 0xFFE79B77.toInt()
    private val cyan = 0xFF29B6D8.toInt()
    private val green = 0xFF42D66B.toInt()
    private val track = 0xFF282D30.toInt()
    private val muted = 0xFF9AA3AA.toInt()

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 12_000L
            repeatCount = ValueAnimator.INFINITE
            addUpdateListener { invalidate() }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        anim?.cancel()
        anim = null
        super.onDetachedFromWindow()
    }

    private fun time(): Float = (System.currentTimeMillis() - t0) / 1000f

    private fun textPaint(size: Float, color: Int, bold: Boolean = false, spacing: Float = 0f) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
            textSize = size
            this.color = color
            letterSpacing = spacing
            textAlign = Paint.Align.CENTER
        }

    private fun goldPaint(size: Float, bold: Boolean = true): Paint =
        textPaint(size, gold, bold).apply {
            shader = LinearGradient(
                0f, 0f, 0f, size * 1.25f,
                0xFFF7DCA8.toInt(), 0xFFEFA97E.toInt(), Shader.TileMode.CLAMP
            )
        }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0 || h <= 0) return
        val t = time()

        when (style) {
            "ring" -> drawRing(canvas, w, h, t)
            "aurora" -> drawAurora(canvas, w, h, t)
            "battery" -> drawBattery(canvas, w, h, t)
            "metal" -> drawMetal(canvas, w, h, t)
            "neon" -> drawNeon(canvas, w, h, t)
            "obsidian" -> drawObsidian(canvas, w, h, t)
            "hydro" -> drawHydro(canvas, w, h, t)
            "prismatic" -> drawPrismatic(canvas, w, h, t)
            "eclipse" -> drawEclipse(canvas, w, h, t)
            else -> drawFluid(canvas, w, h, t)
        }
        drawHintScrim(canvas, w, h)
        drawTextLayer(canvas, w, h)
    }

    // ============================================================
    // Textos compartidos (fecha, %, CARGANDO, ETA, hint)
    // ============================================================
    private fun drawTextLayer(canvas: Canvas, w: Float, h: Float) {
        val fmt = SimpleDateFormat("d MMM · HH:mm", Locale.getDefault())
        canvas.drawText(
            fmt.format(Date()).uppercase(Locale.getDefault()),
            w / 2f, h * 0.075f, textPaint(w * 0.045f, Color.WHITE)
        )

        val yPctBase: Float = when (style) {
            "ring" -> 0.405f
            "battery" -> 0.455f
            "neon" -> 0.315f
            "obsidian" -> 0.495f
            "hydro" -> 0.518f
            "prismatic" -> 0.518f
            "eclipse" -> 0.499f
            else -> 0.435f
        }

        // % gigante con autocompactado (que nunca desborde su contenedor)
        val pctStr = "${percent.coerceIn(0, 100)}%"
        val maxPctW = w * (if (style == "ring") 0.60f else 0.82f)
        val probe = textPaint(w * 0.30f, gold)
        var pctSize = w * (if (style == "ring") 0.26f else 0.30f)
        val measured = probe.measureText(pctStr)
        if (measured > maxPctW) pctSize *= maxPctW / measured
        val pctBase = h * yPctBase
        canvas.drawText(pctStr, w / 2f, pctBase, goldPaint(pctSize))

        // Rayo + CARGANDO (verde): grupo centrado bajo el %, con holgura real
        val label = if (full) context.getString(R.string.status_full)
            .uppercase(Locale.getDefault())
        else context.getString(R.string.status_charging)
            .uppercase(Locale.getDefault())
        val labelPaint = textPaint(w * 0.055f, green, bold = true, spacing = 0.06f)
        val labelW = labelPaint.measureText(label)
        val s = w * 0.055f / 32f
        val boltW = s * 26f
        val gap = s * 12f
        val cx = w / 2f
        val startX = cx - (boltW + gap + labelW) / 2f
        val bx = startX + boltW / 2f
        val yBoltBase = pctBase + pctSize * 0.34f
        val boltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = green; style = Paint.Style.FILL
        }
        val p = Path().apply {
            moveTo(bx + s * 2f, yBoltBase - s * 26f)
            lineTo(bx - s * 16f, yBoltBase + s * 2f)
            lineTo(bx - s * 6f, yBoltBase + s * 2f)
            lineTo(bx - s * 12f, yBoltBase + s * 26f)
            lineTo(bx + s * 8f, yBoltBase - s * 2f)
            lineTo(bx - s * 2f, yBoltBase - s * 2f)
            close()
        }
        canvas.drawPath(p, boltPaint)
        canvas.drawText(label, startX + boltW + gap + labelW / 2f, yBoltBase + s * 8f, labelPaint)

        // ETA honesta: bajo CARGANDO, autocompactada para no desbordar
        val etaText = when {
            etaMin in 1..2000 && etaTarget in 1..100 ->
                context.getString(R.string.charge_anim_eta, etaMin, etaTarget)
            etaMin in 1..2000 -> context.getString(R.string.eta_minutes, etaMin)
            else -> "—"
        }
        var etaSize = w * 0.058f
        val etaProbe = textPaint(etaSize, Color.WHITE)
        val etaW = etaProbe.measureText(etaText)
        val maxEtaW = w * (if (style == "ring") 0.58f else 0.84f)
        if (etaW > maxEtaW) etaSize *= maxEtaW / etaW
        canvas.drawText(
            etaText, w / 2f, yBoltBase + w * 0.125f,
            textPaint(etaSize, Color.WHITE)
        )

        canvas.drawText(
            context.getString(R.string.charge_anim_close),
            w / 2f, h * 0.925f, textPaint(w * 0.042f, muted)
        )
    }

    /** Fondo tenue bajo «Toca para cerrar»: garantiza legibilidad sobre arte. */
    private fun drawHintScrim(canvas: Canvas, w: Float, h: Float) {
        canvas.drawRect(
            0f, h * 0.86f, w, h,
            Paint().apply {
                shader = LinearGradient(
                    0f, h * 0.86f, 0f, h,
                    Color.TRANSPARENT, 0xB0000000.toInt(), Shader.TileMode.CLAMP
                )
            }
        )
    }

    // ============================================================
    // 1 · Liquid Fluid — el fluido sube según el nivel real
    // ============================================================
    private fun drawFluid(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        val pct = percent.coerceIn(0, 100)
        val baseY = h * 0.93f
        val topY = h * 0.12f
        val surface = baseY - (baseY - topY) * pct / 100f

        // Cuerpo del fluido (degradado teal profundo)
        val body = Path()
        body.moveTo(0f, surface)
        var x = 0f
        while (x <= w) {
            body.lineTo(x, surface + wave(t, x, w, 0.9f, h * 0.012f))
            x += w / 32f
        }
        body.lineTo(w, h); body.lineTo(0f, h); body.close()
        canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, surface, 0f, h,
                0x802AA9B8.toInt(), 0xCC0B4F58.toInt(), Shader.TileMode.CLAMP
            )
        })

        // Superficie: cresta dorada + línea blanca de brillo
        val crest = Path()
        crest.moveTo(0f, surface)
        x = 0f
        while (x <= w) {
            crest.lineTo(x, surface + wave(t, x, w, 0.9f, h * 0.012f))
            x += w / 32f
        }
        canvas.drawPath(crest, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = h * 0.006f; color = gold
            shader = LinearGradient(0f, 0f, w, 0f, gold, cyan, Shader.TileMode.CLAMP)
        })
        canvas.drawPath(crest, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = h * 0.0018f; color = 0xCCFFFFFF.toInt()
        })

        // Filamentos dorados (seda) en el tercio inferior (nunca bajo textos)
        for (k in 0 until 3) {
            val yy = h * (0.63f + 0.11f * k)
            val silk = Path()
            silk.moveTo(0f, yy)
            x = 0f
            while (x <= w) {
                silk.lineTo(x, yy + wave(t + k * 1.7f, x, w, 1.2f, h * 0.018f))
                x += w / 28f
            }
            canvas.drawPath(silk, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = h * 0.0035f
                color = gold; alpha = 95 - k * 25
            })
        }

        // Burbujas ascendentes (posición analítica: sin estado)
        for (i in 0 until 18) {
            val seed = i * 0.618f
            val bx = ((seed * 7f) % 1f) * w
            val speed = h * (0.02f + (i % 5) * 0.007f)
            val span = h - surface + h * 0.1f
            val by = surface + (h * 0.12f + ((seed * 13f) % 1f) * span - speed * t % span + span) % span
            val r = w * (0.004f + (i % 4) * 0.0022f)
            canvas.drawCircle(bx, by, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = r * 0.45f; color = 0x66FFFFFF.toInt()
            })
        }
    }

    private fun wave(t: Float, x: Float, w: Float, freq: Float, amp: Float): Float =
        (sin(2.0 * PI * freq * x / w + t * 0.9).toFloat() * amp +
            sin(2.0 * PI * (freq * 0.55f) * x / w - t * 0.6).toFloat() * amp * 0.5f)

    // ============================================================
    // 2 · Glowing Ring — anillo con ticks (biseles TENSIO) + chispas
    // ============================================================
    private fun drawRing(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        val cx = w / 2f
        val cy = h * 0.40f
        val r = w * 0.34f
        val pct = percent.coerceIn(0, 100)

        // Ticks del bisel (12 mayores champagne + 48 menores)
        for (i in 0 until 60) {
            val a = 2.0 * PI * i / 60.0 - PI / 2
            val major = i % 5 == 0
            val rOut = r * 1.22f
            val len = if (major) r * 0.07f else r * 0.03f
            val cosA = cos(a).toFloat(); val sinA = sin(a).toFloat()
            canvas.drawLine(
                cx + (rOut - len) * cosA, cy + (rOut - len) * sinA,
                cx + rOut * cosA, cy + rOut * sinA,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    strokeWidth = if (major) r * 0.012f else r * 0.006f
                    color = if (major) gold else track
                    strokeCap = Paint.Cap.ROUND
                    alpha = if (major) 230 else 255
                }
            )
        }

        // Anillo base + progreso con glow por capas
        val oval = RectF(cx - r, cy - r, cx + r, cy + r)
        canvas.drawArc(oval, 0f, 360f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = r * 0.11f; color = track
        })
        val progPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, gold, gold2, Shader.TileMode.CLAMP)
        }
        for ((width, alpha) in listOf(r * 0.16f to 40, r * 0.11f to 110, r * 0.055f to 255)) {
            progPaint.strokeWidth = width
            progPaint.alpha = alpha
            canvas.drawArc(oval, -90f, 360f * pct / 100f, false, progPaint)
        }

        // Chispas ascendentes alrededor
        for (i in 0 until 14) {
            val seed = i * 0.377f
            val a = (seed * 2 * PI).toFloat() + t * 0.05f
            val rr = r * (1.25f + 0.18f * sin(t * 0.7f + i))
            val sx = cx + rr * cos(a)
            val sy = cy + rr * sin(a) - (t * h * 0.012f + seed * h) % (h * 0.28f)
            val alpha = (110 + 110 * sin(t * 2f + i * 1.3f)).toInt().coerceIn(30, 230)
            canvas.drawCircle(sx, sy, w * 0.0045f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = gold; this.alpha = alpha
            })
        }
    }

    // ============================================================
    // 3 · Aurora — cintas de luz champagne/cyan
    // ============================================================
    private fun drawAurora(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        val bands = listOf(
            Triple(h * 0.16f, 0xFFE9B978.toInt(), 0.9f),
            Triple(h * 0.24f, 0xFF5AC8DE.toInt(), 1.25f),
            Triple(h * 0.74f, 0xFF5AC8DE.toInt(), 1.05f),
            Triple(h * 0.82f, 0xFFE9B978.toInt(), 0.8f)
        )
        bands.forEachIndexed { i, (baseY, color, freq) ->
            // Glow por capas: de gruesa/opaca (lejos del borde) a fina/brillante
            val layers = listOf(0.085f to 26f, 0.05f to 62f, 0.022f to 135f)
            layers.forEachIndexed { layer, (thickF, alpha) ->
                val thick = h * thickF
                val path = Path()
                path.moveTo(0f, baseY + wave(t * (0.7f + i * 0.12f) + i * 2f, 0f, w, freq, h * 0.06f))
                var x = 0f
                while (x <= w) {
                    path.lineTo(x, baseY + wave(t * (0.7f + i * 0.12f) + i * 2f, x, w, freq, h * 0.06f))
                    x += w / 24f
                }
                for (j in 0..24) {
                    val xx = w - j * w / 24f
                    path.lineTo(xx, baseY + thick + wave(t * (0.7f + i * 0.12f) + i * 2f + 1.2f, xx, w, freq, h * 0.05f))
                }
                path.close()
                canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.color = color
                    this.alpha = alpha.toInt()
                })
            }
        }
    }

    // ============================================================
    // 4 · Energy Stream — batería de cristal + fluido + rayos
    // ============================================================
    private fun drawBattery(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        val pct = percent.coerceIn(0, 100)
        val left = w * 0.14f
        val right = w * 0.86f
        val top = h * 0.135f
        val bottom = h * 0.85f
        val rad = w * 0.05f
        val rect = RectF(left, top, right, bottom)

        // Cristal: relleno tenue + doble filo dorado con glow
        canvas.drawRoundRect(rect, rad, rad, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x0D29B6D8.toInt()
        })
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(left, top, right, bottom, gold, gold2, Shader.TileMode.CLAMP)
        }
        for ((width, alpha) in listOf(w * 0.030f to 36, w * 0.016f to 90, w * 0.008f to 235)) {
            edge.strokeWidth = width; edge.alpha = alpha
            canvas.drawRoundRect(rect, rad, rad, edge)
        }
        // Terminal superior
        canvas.drawRoundRect(
            RectF(w * 0.42f, top - h * 0.033f, w * 0.58f, top + h * 0.008f),
            w * 0.02f, w * 0.02f, edge
        )

        // Fluido interior: superficie a la altura del nivel (oro → cyan)
        val inner = RectF(left + w * 0.012f, top + h * 0.012f, right - w * 0.012f, bottom - h * 0.012f)
        val surface = inner.bottom - inner.height() * pct / 100f
        canvas.save()
        canvas.clipRect(inner)
        val body = Path()
        body.moveTo(inner.left, surface)
        var x = inner.left
        while (x <= inner.right) {
            body.lineTo(x, surface + wave(t, x, w, 1.1f, h * 0.009f))
            x += w / 32f
        }
        body.lineTo(inner.right, inner.bottom); body.lineTo(inner.left, inner.bottom); body.close()
        canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                inner.left, 0f, inner.right, 0f,
                0x55F2CA81.toInt(), 0x6629B6D8.toInt(), Shader.TileMode.CLAMP
            )
        })
        val crest = Path()
        crest.moveTo(inner.left, surface)
        x = inner.left
        while (x <= inner.right) {
            crest.lineTo(x, surface + wave(t, x, w, 1.1f, h * 0.009f))
            x += w / 32f
        }
        canvas.drawPath(crest, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = h * 0.004f
            shader = LinearGradient(inner.left, 0f, inner.right, 0f, gold, cyan, Shader.TileMode.CLAMP)
        })

        // Rayos de energía ascendentes
        for (i in 0 until 22) {
            val seed = i * 0.413f
            val sx = inner.left + ((seed * 7f) % 1f) * inner.width()
            val speed = h * (0.05f + (i % 4) * 0.012f)
            val span = inner.height() * 1.25f
            val yy = inner.bottom - ((seed * 11f) % 1f) * span + (speed * t) % span
            val len = h * (0.05f + (i % 3) * 0.02f)
            val col = if (i % 3 == 0) cyan else gold
            canvas.drawLine(
                sx, yy, sx, yy - len,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    strokeWidth = w * 0.0022f; color = col
                    alpha = (160 * (1f - (inner.bottom - yy + len) / span)).toInt().coerceIn(20, 180)
                }
            )
            canvas.drawCircle(sx, yy - len, w * 0.004f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = col; alpha = 200
            })
        }
        // Charco de luz inferior
        canvas.drawRect(
            inner.left, inner.bottom - h * 0.09f, inner.right, inner.bottom,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    w / 2f, inner.bottom, w * 0.42f,
                    0x66F2CA81.toInt(), Color.TRANSPARENT, Shader.TileMode.CLAMP
                )
            }
        )
        canvas.restore()
    }

    // ============================================================
    // 5 · Liquid Metal — seda de metal fundido
    // ============================================================
    private fun drawMetal(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        listOf(h * 0.20f to 1f, h * 0.80f to -1f).forEachIndexed { i, (baseY, dir) ->
            for (k in 0 until 3) {
                val thick = h * (0.16f - k * 0.035f)
                val path = Path()
                path.moveTo(0f, baseY + wave(t * 0.5f * dir + k, 0f, w, 0.8f, h * 0.05f))
                var x = 0f
                while (x <= w) {
                    path.lineTo(x, baseY + wave(t * 0.5f * dir + k, x, w, 0.8f, h * 0.05f))
                    x += w / 28f
                }
                val closeY = baseY - thick * dir
                for (j in 0..28) {
                    val xx = w - j * w / 28f
                    path.lineTo(xx, closeY + wave(t * 0.5f * dir + k + 2f, xx, w, 0.9f, h * 0.045f))
                }
                path.close()
                canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, baseY - thick, 0f, baseY + thick,
                        0x00E2A265.toInt(), 0xE6B06A34.toInt(), Shader.TileMode.CLAMP
                    )
                    alpha = 210
                })
            }
            // Especular: halo + línea brillante sobre la cresta
            val spec = Path()
            spec.moveTo(0f, baseY + wave(t * 0.5f * dir, 0f, w, 0.8f, h * 0.05f))
            var x = 0f
            while (x <= w) {
                spec.lineTo(x, baseY + wave(t * 0.5f * dir, x, w, 0.8f, h * 0.05f))
                x += w / 28f
            }
            canvas.drawPath(spec, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = h * 0.012f
                color = 0xFFD99A5C.toInt(); alpha = 70
            })
            canvas.drawPath(spec, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = h * 0.0034f
                color = 0xFFFFE8C8.toInt(); alpha = 235
            })
        }
    }

    // ============================================================
    // 6 · Retro Neon — rejilla en perspectiva + ondas neón
    // ============================================================
    private fun drawNeon(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        val horizon = h * 0.58f
        val vpx = w / 2f

        // Rejilla en perspectiva (cyan tenue)
        val grid = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = w * 0.0016f; color = cyan; alpha = 90
        }
        for (i in 1..10) {
            val f = i / 10f
            val y = horizon + (h - horizon) * f * f
            canvas.drawLine(0f, y, w, y, grid)
        }
        for (i in -6..6) {
            canvas.drawLine(vpx + i * w * 0.02f, horizon, vpx + i * w * 0.33f, h, grid)
        }
        // Horizonte luminoso
        canvas.drawLine(0f, horizon, w, horizon, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = h * 0.003f; color = cyan
        })
        canvas.drawRect(0f, horizon - h * 0.02f, w, horizon, Paint().apply {
            shader = LinearGradient(0f, horizon - h * 0.02f, 0f, horizon, 0x5529B6D8.toInt(), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        })

        // Haces de ondas (oro + cyan) con líneas apiladas
        for (bundle in 0 until 2) {
            val color = if (bundle == 0) gold else cyan
            val baseY = horizon + h * (0.12f + bundle * 0.10f)
            for (k in 0 until 10) {
                val line = Path()
                line.moveTo(0f, baseY + k * h * 0.006f + wave(t * 0.8f + bundle * 3f, 0f, w, 1.35f, h * 0.05f))
                var x = 0f
                while (x <= w) {
                    line.lineTo(x, baseY + k * h * 0.006f + wave(t * 0.8f + bundle * 3f, x, w, 1.35f, h * 0.05f))
                    x += w / 28f
                }
                canvas.drawPath(line, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE; strokeWidth = w * 0.0016f
                    this.color = color; alpha = 200 - k * 16
                })
            }
        }
    }

    // ============================================================
    // ELITE 01 · Obsidian Perimeter — perímetro facetado + escala 100
    // ============================================================
    private fun drawObsidian(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        val pct = percent.coerceIn(0, 100)
        val sx = w / 900f; val sy = h / 1950f

        // Perímetro facetado (esquinas achaflanadas) en dos capas
        fun facet(inset: Float, color: Int, width: Float, alpha: Int) {
            val p = Path().apply {
                val a = inset
                moveTo((82 + a) * sx, (8 + a) * sy)
                lineTo((818 - a) * sx, (8 + a) * sy)
                lineTo((892 - a) * sx, (82 + a) * sy)
                lineTo((892 - a) * sx, (1868 - a) * sy)
                lineTo((818 - a) * sx, (1942 - a) * sy)
                lineTo((82 + a) * sx, (1942 - a) * sy)
                lineTo((8 + a) * sx, (1868 - a) * sy)
                lineTo((8 + a) * sx, (82 + a) * sy)
                close()
            }
            canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = width
                this.color = color; this.alpha = alpha
            })
        }
        facet(0f, 0xFF6B563C.toInt(), w * 0.010f, 220)
        facet(13f, gold, w * 0.0022f, 120)

        // Facetes de esquina (destellos tenues)
        val corners = listOf(
            floatArrayOf(8f, 82f, 82f, 8f, 105f, 24f, 30f, 105f),
            floatArrayOf(818f, 8f, 892f, 82f, 870f, 105f, 795f, 24f),
            floatArrayOf(892f, 1868f, 818f, 1942f, 795f, 1926f, 870f, 1845f),
            floatArrayOf(82f, 1942f, 8f, 1868f, 30f, 1845f, 105f, 1926f)
        )
        corners.forEach { c ->
            val p = Path().apply {
                moveTo(c[0] * sx, c[1] * sy); lineTo(c[2] * sx, c[3] * sy)
                lineTo(c[4] * sx, c[5] * sy); lineTo(c[6] * sx, c[7] * sy); close()
            }
            canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = gold; alpha = 42
            })
        }

        // Ruta del perímetro (rounded-rect desde el centro superior)
        val track = Path().apply {
            moveTo(450f * sx, 20f * sy)
            lineTo(736f * sx, 20f * sy)
            arcTo(RectF(591f * sx, 20f * sy, 881f * sx, 310f * sy), 270f, 90f)
            lineTo(881f * sx, 1785f * sy)
            arcTo(RectF(591f * sx, 1640f * sy, 881f * sx, 1930f * sy), 0f, 90f)
            lineTo(164f * sx, 1930f * sy)
            arcTo(RectF(19f * sx, 1640f * sy, 309f * sx, 1930f * sy), 90f, 90f)
            lineTo(19f * sx, 165f * sy)
            arcTo(RectF(19f * sx, 20f * sy, 309f * sx, 310f * sy), 180f, 90f)
            close()
        }
        canvas.drawPath(track, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = w * 0.007f; color = 0xFF2A2E30.toInt()
        })

        // Escala de 100 marcas alrededor del perímetro
        val pm = android.graphics.PathMeasure(track, false)
        val pos = FloatArray(2); val tan = FloatArray(2)
        for (i in 0 until 100) {
            if (!pm.getPosTan(pm.length * i / 100f, pos, tan)) continue
            val major = i % 5 == 0
            val len = w * (if (major) 0.016f else 0.008f)
            canvas.drawLine(
                pos[0] - tan[1] * len, pos[1] + tan[0] * len,
                pos[0] + tan[1] * len, pos[1] - tan[0] * len,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    strokeWidth = w * (if (major) 0.0045f else 0.0022f)
                    color = if (major) gold else 0xFF5C6A72.toInt()
                    strokeCap = Paint.Cap.ROUND
                }
            )
        }

        // Progreso del perímetro (con glow)
        val out = Path()
        pm.getSegment(0f, pm.length * pct / 100f, out, true)
        val prog = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(0f, 0f, w, h, gold, gold2, Shader.TileMode.CLAMP)
        }
        prog.strokeWidth = w * 0.016f; prog.alpha = 45
        canvas.drawPath(out, prog)
        prog.strokeWidth = w * 0.007f; prog.alpha = 255
        canvas.drawPath(out, prog)

        // Divisor cyan con glow entre % y CARGANDO
        canvas.drawRoundRect(
            292f * sx, 1081f * sy, 608f * sx, 1093f * sy, 6f * sx, 6f * sx,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cyan; alpha = 60 }
        )
        canvas.drawRoundRect(
            278f * sx, 1084f * sy, 622f * sx, 1090f * sy, 2f * sx, 2f * sx,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF8FE8FF.toInt(); alpha = 230 }
        )
    }

    // ============================================================
    // ELITE 02 · Hydro Chronograph — bisel circular con líquido
    // ============================================================
    private fun drawHydro(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        val pct = percent.coerceIn(0, 100)
        val cx = w / 2f
        val cy = h * 0.487f
        val u = w / 900f

        // Bisel circular multicapa (bronce)
        fun ring(r: Float, sw: Float, color: Int, alpha: Int = 255, fill: Int = Color.TRANSPARENT) {
            canvas.drawCircle(cx, cy, r * u, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = if (fill == Color.TRANSPARENT) Paint.Style.STROKE else Paint.Style.FILL
                if (fill == Color.TRANSPARENT) { strokeWidth = sw * u } else { this.color = fill }
                if (fill == Color.TRANSPARENT) { this.color = color; this.alpha = alpha }
            })
        }
        ring(442f, 6f, 0xFF8A6A48.toInt())
        ring(432f, 2f, gold, 140)
        ring(425f, 10f, 0xFF7A5C3E.toInt())
        ring(417f, 1f, 0xFF5C4A35.toInt(), 165)
        ring(414f, 1f, 0xFF5C4A35.toInt(), 165)
        ring(410f, 1f, 0xFF5C4A35.toInt(), 165)
        ring(405f, 1f, 0xFF3F342A.toInt(), 165)
        ring(400f, 2f, 0xFF312821.toInt(), 255, 0xFF040403.toInt())
        ring(377f, 4f, 0xFF8A6A48.toInt(), 255, 0xFF060909.toInt())
        ring(373f, 1f, 0xFF15191A.toInt())

        // Líquido dentro de la lente (nivel en altura)
        val lensR = 373f * u
        canvas.save()
        val clip = Path().apply { addCircle(cx, cy, lensR, Path.Direction.CW) }
        canvas.clipPath(clip)
        val surface = cy + lensR - 2 * lensR * pct / 100f
        val body = Path()
        body.moveTo(cx - lensR, surface)
        var x = cx - lensR
        while (x <= cx + lensR) {
            body.lineTo(x, surface + wave(t, x - cx + lensR, 2 * lensR, 1.1f, h * 0.008f))
            x += w / 32f
        }
        body.lineTo(cx + lensR, cy + lensR); body.lineTo(cx - lensR, cy + lensR); body.close()
        canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, surface, 0f, cy + lensR, 0x802AA9B8.toInt(), 0xCC0B4F58.toInt(), Shader.TileMode.CLAMP)
        })
        // Cresta + ondas de reparto
        for (k in 0..5) {
            val yy = surface + (cy + lensR - surface) * k / 5f
            val line = Path()
            line.moveTo(cx - lensR, yy)
            x = cx - lensR
            while (x <= cx + lensR) {
                line.lineTo(x, yy + wave(t + k * 0.9f, x - cx + lensR, 2 * lensR, 1.1f, h * 0.008f))
                x += w / 30f
            }
            canvas.drawPath(line, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = if (k == 0) h * 0.004f else h * 0.0016f
                color = if (k == 0) gold else cyan
                alpha = if (k == 0) 235 else 60
            })
        }
        // Burbujas
        for (i in 0 until 12) {
            val seed = i * 0.437f
            val bx = cx + ((seed * 7f) % 1f - 0.5f) * lensR * 1.7f
            val speed = h * (0.02f + (i % 4) * 0.008f)
            val span = 2 * lensR
            val by = cy + lensR - ((seed * 11f) % 1f) * span + (speed * t) % span
            canvas.drawCircle(bx, by, w * (0.004f + (i % 3) * 0.002f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = w * 0.0018f
                color = cyan; alpha = 128
            })
        }
        canvas.restore()
    }

    // ============================================================
    // ELITE 03 · Prismatic Reservoir — cápsula de vidrio + carriles
    // ============================================================
    private fun drawPrismatic(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        val pct = percent.coerceIn(0, 100)
        val sx = w / 900f; val sy = h / 1950f

        // Cápsula multicapa (bronce + grafito + lente)
        fun capsule(inset: Float, stroke: Int, sw: Float, alpha: Int, fill: Int, radius: Float) {
            val r = RectF(
                (125 + inset) * sx, (167 + inset) * sy,
                (775 - inset) * sx, (1763 - inset) * sy
            )
            canvas.drawRoundRect(r, radius * sx, radius * sy, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                if (fill != Color.TRANSPARENT) { this.color = fill } else { style = Paint.Style.STROKE }
                if (fill == Color.TRANSPARENT) { strokeWidth = sw; this.color = stroke; this.alpha = alpha }
            })
        }
        capsule(0f, 0xFF8A6A48.toInt(), 4f * sx, 255, 0xFF060707.toInt(), 325f)
        capsule(8f, 0xFFB79A72.toInt(), 3f * sx, 180, Color.TRANSPARENT, 317f)
        capsule(17f, 0xFF8A6A48.toInt(), 8f * sx, 255, 0xFF0C0E0F.toInt(), 308f)
        capsule(26f, 0xFFB79A72.toInt(), 4f * sx, 150, 0xFF090A0B.toInt(), 299f)
        capsule(36f, 0xFFB79A72.toInt(), 4f * sx, 130, 0xFF020607.toInt(), 289f)
        capsule(41f, 0xFF171A1B.toInt(), 1f * sx, 255, 0xFF020607.toInt(), 284f)

        // Carriles luminosos verticales
        for (side in 0..1) {
            val x = if (side == 0) 172f * sx else 728f * sx
            canvas.drawLine(
                x, 320f * sy, x, 1620f * sy,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    strokeWidth = w * 0.006f
                    shader = LinearGradient(
                        0f, 320f * sy, 0f, 1620f * sy,
                        intArrayOf(Color.TRANSPARENT, gold, Color.TRANSPARENT),
                        floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP
                    )
                    alpha = 110
                }
            )
        }

        // Fluido interior (nivel en altura) + ondas + burbujas
        val innerL = 166f * sx; val innerT = 213f * sy
        val innerR = 734f * sx; val innerB = 1717f * sy
        canvas.save()
        val capsuleClip = Path().apply {
            addRoundRect(RectF(innerL, innerT, innerR, innerB), 284f * sx, 284f * sy, Path.Direction.CW)
        }
        canvas.clipPath(capsuleClip)
        val surface = innerB - (innerB - innerT) * pct / 100f
        val body = Path()
        body.moveTo(innerL, surface)
        var x = innerL
        while (x <= innerR) {
            body.lineTo(x, surface + wave(t, x, w, 1.1f, h * 0.008f))
            x += w / 32f
        }
        body.lineTo(innerR, innerB); body.lineTo(innerL, innerB); body.close()
        canvas.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, surface, 0f, innerB, 0x802AA9B8.toInt(), 0xCC0B4F58.toInt(), Shader.TileMode.CLAMP)
        })
        for (k in 0..5) {
            val yy = surface + (innerB - surface) * k / 5f
            val line = Path()
            line.moveTo(innerL, yy)
            x = innerL
            while (x <= innerR) {
                line.lineTo(x, yy + wave(t + k * 0.9f, x, w, 1.1f, h * 0.008f))
                x += w / 30f
            }
            canvas.drawPath(line, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = if (k == 0) h * 0.004f else h * 0.0016f
                color = if (k == 0) gold else cyan
                alpha = if (k == 0) 235 else 55
            })
        }
        for (i in 0 until 14) {
            val seed = i * 0.413f
            val bx = innerL + ((seed * 7f) % 1f) * (innerR - innerL)
            val speed = h * (0.02f + (i % 4) * 0.008f)
            val span = innerB - innerT
            val by = innerB - ((seed * 11f) % 1f) * span + (speed * t) % span
            val r = w * (0.004f + (i % 3) * 0.0022f)
            canvas.drawCircle(bx, by, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = r * 0.4f
                color = cyan; alpha = 128
            })
        }
        canvas.restore()
    }

    // ============================================================
    // ELITE 04 · Magnetic Eclipse — anillo de 270° + filamentos
    // ============================================================
    private fun drawEclipse(canvas: Canvas, w: Float, h: Float, t: Float) {
        canvas.drawColor(Color.BLACK)
        val pct = percent.coerceIn(0, 100)
        val cx = w / 2f
        val cy = h * 0.474f
        val u = w / 900f

        // Filamentos de energía girando alrededor del anillo
        for (i in 0 until 12) {
            val p = Path()
            for (k in 0..30) {
                val f = k / 30f
                val a = Math.toRadians((-110.0 + 360.0 * f) + i * 9.0 + t * 6.0)
                val rr = (398f + 62f * sin(2.2f * f * Math.PI.toFloat() + i * 0.7f + t * 0.55f)) * u
                val x = cx + rr * cos(a).toFloat()
                val y = cy + rr * sin(a).toFloat()
                if (k == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            canvas.drawPath(p, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = w * 0.0016f
                shader = LinearGradient(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f, gold, gold2, Shader.TileMode.CLAMP)
                alpha = 34 + (i % 3) * 14
            })
        }

        // Anillos del eclipse
        canvas.drawCircle(cx, cy, 421f * u, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 1.6f * u; color = 0xFF8A6A48.toInt(); alpha = 180
        })
        canvas.drawCircle(cx, cy, 400f * u, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 2f * u; color = gold; alpha = 150
        })
        canvas.drawCircle(cx, cy, 383f * u, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL; color = 0xFF040505.toInt()
        })
        canvas.drawCircle(cx, cy, 383f * u, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 4f * u; color = 0xFF3B3A33.toInt()
        })
        canvas.drawCircle(cx, cy, 374f * u, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL; color = Color.BLACK
        })
        canvas.drawCircle(cx, cy, 355f * u, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 2f * u; color = 0xFF262B2D.toInt()
        })

        // Anillo de progreso 270° (hueco inferior)
        val oval = RectF(cx - 334f * u, cy - 334f * u, cx + 334f * u, cy + 334f * u)
        canvas.drawArc(oval, 135f, 270f, false, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 14f * u; color = 0xFF202324.toInt(); strokeCap = Paint.Cap.ROUND
        })
        val prog = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(cx - 334f * u, cy - 334f * u, cx + 334f * u, cy + 334f * u, gold, gold2, Shader.TileMode.CLAMP)
        }
        prog.strokeWidth = 26f * u; prog.alpha = 42
        canvas.drawArc(oval, 135f, 270f * pct / 100f, false, prog)
        prog.strokeWidth = 14f * u; prog.alpha = 255
        canvas.drawArc(oval, 135f, 270f * pct / 100f, false, prog)

        // Partículas doradas
        for (i in 0 until 18) {
            val seed = i * 0.377f
            val a = (seed * 2 * Math.PI + t * 0.04).toFloat()
            val rr = (330f + 110f * ((seed * 13f) % 1f)) * u
            val alpha = (80 + 120 * sin(t * 1.7f + i * 1.1f)).toInt().coerceIn(25, 210)
            canvas.drawCircle(cx + rr * cos(a), cy + rr * sin(a), w * 0.0028f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = gold; this.alpha = alpha
            })
        }
    }
}
