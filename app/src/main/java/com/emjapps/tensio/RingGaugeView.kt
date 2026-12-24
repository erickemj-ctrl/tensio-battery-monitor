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
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator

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

    private val arcRect = RectF()
    private var animator: ValueAnimator? = null

    /** n: porcentaje real (0..100), c: cargando, f: completa. */
    fun setLevel(n: Int, c: Boolean, f: Boolean) {
        val level = if (n < 0) 0 else n.coerceAtMost(100)
        val changed = level != targetLevel
        targetLevel = level
        charging = c
        full = f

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

    /** Color semántico del arco (mockup: cian al cargar). */
    private fun arcColor(): Int = when {
        full || targetLevel >= 100 -> cGreen
        charging -> cCyan
        targetLevel <= 10 -> cCoral
        targetLevel <= 20 -> cAmber
        else -> cGray
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = minOf(cx, cy) - dp(2f)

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

        // Pista + arco de progreso
        val arcR = r - dp(16f)
        arcRect.set(cx - arcR, cy - arcR, cx + arcR, cy + arcR)
        canvas.drawOval(arcRect, trackPaint)

        val sweep = shownLevel / 100f * 360f
        if (sweep > 0.5f) {
            val color = arcColor()
            glowPaint.color = color
            glowPaint.alpha = 55
            canvas.drawArc(arcRect, -90f, sweep, false, glowPaint)
            arcPaint.color = color
            canvas.drawArc(arcRect, -90f, sweep, false, arcPaint)
        }

        // Disco interior
        val innerR = arcR - dp(9f) / 2f - dp(3f)
        canvas.drawCircle(cx, cy, innerR, innerPaint)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    private companion object {
        const val TICKS = 60
        const val ANIM_MS = 800L
    }
}
