// TENSIO Battery Monitor — FluidCircleView (home, estilo «Círculo»)
//
// Indicador líquido del mockup «Estados de carga» (fila «Círculo»):
// círculo que se llena de fluido con oleaje animado, crestas y
// burbujas. Color por la paleta fluida (azul cargando, verde >60,
// ámbar 30–59, rojo ≤29). Chip central con el % real.
package com.emjapps.tensio

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator

class FluidCircleView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    private var targetLevel = 0
    private var shownLevel = 0f
    private var charging = false
    private var full = false

    private var phase = 0f
    private var phaseAnim: ValueAnimator? = null
    private var levelAnim: ValueAnimator? = null

    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val crestPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.8f)
        color = Color.WHITE
        alpha = 70
    }
    private val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        alpha = 45
    }
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.battery_surface)
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = context.getColor(R.color.battery_border)
    }
    private val chipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(215, 12, 15, 18)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    /** n: porcentaje real (0..100), c: cargando, f: completa. */
    fun setLevel(n: Int, c: Boolean, f: Boolean) {
        val level = if (n < 0) 0 else n.coerceAtMost(100)
        val changed = level != targetLevel
        targetLevel = level
        charging = c
        full = f

        bodyPaint.color = FluidFx.colorFor(
            charging, full, targetLevel,
            blue = context.getColor(R.color.battery_fill_secondary),
            green = context.getColor(R.color.battery_full),
            amber = context.getColor(R.color.battery_warning),
            red = context.getColor(R.color.battery_critical)
        )

        if (changed) {
            levelAnim?.cancel()
            if (charging) {
                levelAnim = ValueAnimator.ofFloat(shownLevel, level.toFloat()).apply {
                    duration = 1200
                    interpolator = AccelerateDecelerateInterpolator()
                    addUpdateListener {
                        shownLevel = it.animatedValue as Float
                        invalidate()
                    }
                    start()
                }
            } else {
                shownLevel = level.toFloat()
                invalidate()
            }
        } else {
            invalidate()
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (phaseAnim == null) {
            phaseAnim = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
                duration = 2600
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    phase = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }
    }

    override fun onDetachedFromWindow() {
        phaseAnim?.cancel(); phaseAnim = null
        levelAnim?.cancel(); levelAnim = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f - dp(10f)
        val r = minOf(cx, cy) - dp(12f)

        // Fondo del círculo
        canvas.drawCircle(cx, cy, r, bgPaint)

        // Fluido recortado al círculo
        val clip = Path().apply { addCircle(cx, cy, r, Path.Direction.CW) }
        val surfaceY = (cy + r) - 2 * r * shownLevel / 100f
        val texPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 38 }
        FluidFx.draw(
            canvas, clip, cx - r, cx + r, surfaceY, cy + r,
            phase, dp(5f), bodyPaint, crestPaint, bubblePaint, charging && !full,
            FluidFx.texture(context), texPaint
        )

        canvas.drawCircle(cx, cy, r, strokePaint)

        // Chip central con el porcentaje
        val chipW = dp(96f)
        val chipH = dp(44f)
        canvas.drawRoundRect(
            RectF(cx - chipW / 2f, cy - chipH / 2f, cx + chipW / 2f, cy + chipH / 2f),
            dp(14f), dp(14f), chipPaint
        )
        textPaint.textSize = dp(28f)
        canvas.drawText("${targetLevel}%", cx, cy + dp(10f), textPaint)
    }
}
