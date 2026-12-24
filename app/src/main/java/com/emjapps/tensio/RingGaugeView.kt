// TENSIO Battery Monitor — RingGaugeView (home)
//
// Anillo del mockup «Inicio»: escala de60 marcas, pista oscura, arco de
// progreso con tapas redondeadas y halo sutil. El porcentaje real lo
// pasa MainActivity; el color del arco es semántico (cian cargando,
// verde completa, ámbar/coral en niveles bajos, gris descargando).
// El contenido central (rayo, porcentaje, etiqueta) es una vista
// superpuesta en el layout, no se dibuja aquí.
package com.emjapps.tensio

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator

class RingGaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    private val cCyan = context.getColor(R.color.battery_fill_secondary)
    private val cGreen = context.getColor(R.color.battery_full)
    private val cAmber = context.getColor(R.color.battery_warning)
    private val cCoral = context.getColor(R.color.battery_critical)
    private val cGray = context.getColor(R.color.battery_text_muted)
    private val cTrack = context.getColor(R.color.ring_track)
    private val cTick = context.getColor(R.color.ring_tick)
    private val cSurface = context.getColor(R.color.battery_surface)

    private var targetLevel = 0
    private var shownLevel = 0f
    private var charging = false
    private var full = false

    // Escala de alertas (marcas sobre el anillo + campanas)
    private var alertLevels: List<Int> = emptyList()
    private var nextAlertLevel: Int? = null

    /** Callback al tocar una campana de la escala (→ pestaña Alertas). */
    var onBellClick: (() -> Unit)? = null
    private val bellCenters = ArrayList<Pair<Float, Float>>()

    // Animación de color al conectar/desconectar + destello del halo
    private var displayColor = 0
    private var glowAlpha = 55
    private var lastColorState = -1
    private var colorAnim: ValueAnimator? = null
    private var flashAnim: ValueAnimator? = null

    // Estilos: "classic" | "neon" | "segments" | "fluid" (disco central)
    private var style = "classic"
    private var shimmerPos = 0f
    private var shimmerAnim: ValueAnimator? = null

    // Fluido en el disco central (estilo "fluid")
    private var fluidPhase = 0f
    private var fluidAnim: ValueAnimator? = null
    private var fluidColorAnim: ValueAnimator? = null
    private var lastFluidState = -1

    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
        color = cTick
    }
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(9f)
        color = cTrack
        strokeCap = Paint.Cap.ROUND
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(15f)
        strokeCap = Paint.Cap.ROUND
    }
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(9f)
        strokeCap = Paint.Cap.ROUND
    }
    private val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cSurface
    }
    private val alertTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        strokeCap = Paint.Cap.ROUND
        color = context.getColor(R.color.nav_active_amber)
    }
    private val bellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.55f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = context.getColor(R.color.hist_accent)
    }
    private val shimmerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(5f)
        strokeCap = Paint.Cap.ROUND
        color = Color.WHITE
        alpha = 65
    }
    private val fluidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val fluidCrestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
        color = Color.WHITE
        alpha = 70
    }
    private val fluidBubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
        alpha = 45
    }

    private val arcRect = RectF()
    private var animator: ValueAnimator? = null

    /** n: porcentaje real (0..100), c: cargando, f: completa. */
    fun setLevel(n: Int, c: Boolean, f: Boolean) {
        val level = if (n < 0) 0 else n.coerceAtMost(100)
        val changed = level != targetLevel
        targetLevel = level
        charging = c
        full = f

        // Color semántico animado + destello al conectar
        val state = colorState()
        if (state != lastColorState) {
            animateColor(arcColor())
            if (state == 1) flashGlow()
            lastColorState = state
        }
        // El fluido tiene sus propias bandas (60/30): actualizar siempre
        // que cambie de banda de color
        val fState = fluidState()
        if (fState != lastFluidState) {
            animateFluidColor(fluidColor())
            lastFluidState = fState
        }

        if (changed) {
            animator?.cancel()
            animator = ValueAnimator.ofFloat(shownLevel, level.toFloat()).apply {
                duration = ANIM_MS
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener {
                    shownLevel = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else {
            invalidate()
        }
    }

    /**
     * Escala de alertas: una marca sobre el anillo por nivel activado
     * (la del próximo aviso destaca en ámbar) y una campana por marca,
     * un poco por fuera de la línea.
     */
    fun setAlertMarks(levels: List<Int>, next: Int?) {
        alertLevels = levels.filter { it in 1..100 }.sorted()
        nextAlertLevel = next
        invalidate()
    }

    /** Estilo visual: "classic" | "neon" | "segments" | "fluid". */
    fun setStyle(s: String) {
        style = s
        updateShimmer()
        updateFluid()
        animateFluidColor(fluidColor())
        invalidate()
    }

    private fun updateShimmer() {
        if (style == "neon" && shimmerAnim == null && isAttachedToWindow) {
            shimmerAnim = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 1600
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    shimmerPos = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else if (style != "neon" && shimmerAnim != null) {
            shimmerAnim?.cancel()
            shimmerAnim = null
        }
    }

    private fun updateFluid() {
        if (style == "fluid" && fluidAnim == null && isAttachedToWindow) {
            fluidAnim = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
                duration = 2600
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    fluidPhase = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        } else if (style != "fluid" && fluidAnim != null) {
            fluidAnim?.cancel()
            fluidAnim = null
        }
    }

    /** Paleta Fluido: azul cargando, verde >60, ámbar 30-59, rojo ≤29. */
    private fun fluidColor(): Int = FluidFx.colorFor(
        charging, full, targetLevel,
        blue = cCyan, green = cGreen, amber = cAmber, red = cCoral
    )

    /** Bandas del fluido (independientes de las del arco). */
    private fun fluidState(): Int = when {
        full || targetLevel >= 100 -> 0
        charging -> 1
        targetLevel > 60 -> 2
        targetLevel >= 30 -> 3
        else -> 4
    }

    private fun animateFluidColor(to: Int) {
        if (fluidPaint.color == 0 || fluidPaint.color == to) {
            fluidPaint.color = to
            return
        }
        fluidColorAnim?.cancel()
        fluidColorAnim = ValueAnimator.ofObject(
            android.animation.ArgbEvaluator(), fluidPaint.color, to
        ).apply {
            duration = 450
            addUpdateListener {
                fluidPaint.color = it.animatedValue as Int
                invalidate()
            }
            start()
        }
    }

    /** Color semántico del arco (mockup: cian al cargar). */
    private fun arcColor(): Int = when {
        full || targetLevel >= 100 -> cGreen
        charging -> cCyan
        targetLevel <= 10 -> cCoral
        targetLevel <= 20 -> cAmber
        else -> cGray
    }

    /** Banda de color (para detectar cambios de estado). */
    private fun colorState(): Int = when {
        full || targetLevel >= 100 -> 2
        charging -> 1
        targetLevel <= 10 -> 3
        targetLevel <= 20 -> 4
        else -> 5
    }

    /** Transición suave del color del arco al conectar/desconectar. */
    private fun animateColor(to: Int) {
        if (displayColor == 0 || displayColor == to) {
            displayColor = to
            return
        }
        colorAnim?.cancel()
        colorAnim = ValueAnimator.ofObject(
            android.animation.ArgbEvaluator(), displayColor, to
        ).apply {
            duration = 450
            addUpdateListener {
                displayColor = it.animatedValue as Int
                invalidate()
            }
            start()
        }
    }

    /** Destello del halo al conectar el cargador. */
    private fun flashGlow() {
        flashAnim?.cancel()
        flashAnim = ValueAnimator.ofInt(55, 150, 55).apply {
            duration = 700
            addUpdateListener {
                glowAlpha = it.animatedValue as Int
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        // Se reserva margen exterior para las campanas de la escala
        val r = minOf(cx, cy) - dp(20f)

        // Escala exterior:60 marcas
        val tickOuter = r
        val tickInner = r - dp(8f)
        var i = 0
        while (i < TICKS) {
            val ang = Math.toRadians((-90 + i * (360.0 / TICKS)).toDouble())
            val sin = Math.sin(ang).toFloat()
            val cos = Math.cos(ang).toFloat()
            canvas.drawLine(
                cx + cos * tickInner, cy + sin * tickInner,
                cx + cos * tickOuter, cy + sin * tickOuter, tickPaint
            )
            i++
        }

        // Pista + arco de progreso (según estilo)
        val arcR = r - dp(16f)
        arcRect.set(cx - arcR, cy - arcR, cx + arcR, cy + arcR)
        val color = if (displayColor != 0) displayColor else arcColor().also { displayColor = it }
        val sweep = shownLevel / 100f * 360f

        when (style) {
            "segments" -> {
                // 10 bloques tipo gauge con separación
                val gap = 3.5f
                for (i in 0..9) {
                    val start = -90f + i * 36f + gap
                    val segSweep = 36f - gap * 2
                    val filled = (shownLevel / 10f - i).coerceIn(0f, 1f)
                    arcPaint.color = if (filled > 0f) color else cTrack
                    if (filled >= 1f) {
                        canvas.drawArc(arcRect, start, segSweep, false, arcPaint)
                    } else if (filled > 0f) {
                        canvas.drawArc(arcRect, start, segSweep * filled, false, arcPaint)
                    } else {
                        canvas.drawArc(arcRect, start, segSweep, false, arcPaint)
                    }
                }
            }
            else -> {
                canvas.drawOval(arcRect, trackPaint)
                if (sweep > 0.5f) {
                    glowPaint.color = color
                    glowPaint.alpha =
                        if (style == "neon") minOf(140, glowAlpha + 60) else glowAlpha
                    canvas.drawArc(arcRect, -90f, sweep, false, glowPaint)
                    arcPaint.color = color
                    canvas.drawArc(arcRect, -90f, sweep, false, arcPaint)
                    if (style == "neon") {
                        // Destello viajero sobre el arco de progreso
                        val shW = 46f
                        canvas.drawArc(
                            arcRect,
                            -90f + sweep * shimmerPos - shW / 2f,
                            shW, false, shimmerPaint
                        )
                    }
                }
            }
        }

        // Disco interior
        val innerR = arcR - dp(9f) / 2f - dp(3f)
        canvas.drawCircle(cx, cy, innerR, innerPaint)

        // Estilo Fluido: líquido animado dentro del disco central
        if (style == "fluid") {
            val clip = Path().apply { addCircle(cx, cy, innerR, Path.Direction.CW) }
            val surfaceY = (cy + innerR) - 2 * innerR * (shownLevel / 100f)
            val texPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 38 }
            FluidFx.draw(
                canvas, clip,
                cx - innerR, cx + innerR, surfaceY, cy + innerR,
                fluidPhase, dp(5f),
                fluidPaint, fluidCrestPaint, fluidBubblePaint,
                charging && !full,
                FluidFx.texture(context), texPaint
            )
        }

        // Marcas de alerta: una por nivel activado, con campana en cada
        // una colocada un poco por fuera de la línea (sin solaparla)
        bellCenters.clear()
        if (alertLevels.isNotEmpty()) {
            for (level in alertLevels) {
                val ang = Math.toRadians((-90 + level * 360.0 / 100).toDouble())
                val sin = Math.sin(ang).toFloat()
                val cos = Math.cos(ang).toFloat()
                val isNext = level == nextAlertLevel
                canvas.drawLine(
                    cx + cos * (r - dp(2f)), cy + sin * (r - dp(2f)),
                    cx + cos * (r + dp(4f)), cy + sin * (r + dp(4f)),
                    if (isNext) alertTickPaint else tickPaint
                )
                val bx = cx + cos * (r + dp(12f))
                val by = cy + sin * (r + dp(12f))
                BellGlyph.draw(canvas, bx, by, dp(12f), bellPaint)
                bellCenters.add(bx to by)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            val hit = bellCenters.any {
                Math.hypot((it.first - event.x).toDouble(), (it.second - event.y).toDouble()) <=
                    dp(22f)
            }
            // Campana tocada → vibración sutil + pestaña Alertas; fuera
            // de ella, click normal de la vista (abre Charging Screen)
            if (hit) {
                BellGlyph.haptic(context)
                onBellClick?.invoke()
            } else {
                performClick()
            }
        }
        return true
    }

    override fun performClick(): Boolean = super.performClick()

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        updateShimmer()
        updateFluid()
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        colorAnim?.cancel()
        colorAnim = null
        flashAnim?.cancel()
        flashAnim = null
        shimmerAnim?.cancel()
        shimmerAnim = null
        fluidAnim?.cancel()
        fluidAnim = null
        fluidColorAnim?.cancel()
        fluidColorAnim = null
        super.onDetachedFromWindow()
    }

    private companion object {
        const val TICKS = 60
        const val ANIM_MS = 800L
    }
}
