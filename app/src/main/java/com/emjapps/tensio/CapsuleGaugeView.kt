// TENSIO Battery Monitor — CapsuleGaugeView (home, estilo «Cápsula»)
//
// Indicador segmentado del mockup «Estados de carga»: píldora con
// segmentos redondeados que se rellenan con el nivel real (el parcial,
// a fracción), color por los 6 estados (Crítica…Completa) con
// transición suave. % grande debajo. Datos reales; sin invención.
package com.emjapps.tensio

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator

class CapsuleGaugeView @JvmOverloads constructor(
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

    private var fillColor = 0
    private var levelAnim: ValueAnimator? = null
    private var colorAnim: ValueAnimator? = null

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.ring_track)
    }
    private val segPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.battery_border)
    }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
        color = context.getColor(R.color.battery_border)
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.text_primary)
        textAlign = Paint.Align.CENTER
    }

    /** n: porcentaje real (0..100), c: cargando, f: completa. */
    fun setLevel(n: Int, c: Boolean, f: Boolean) {
        val level = if (n < 0) 0 else n.coerceAtMost(100)
        val changed = level != targetLevel
        targetLevel = level
        charging = c
        full = f

        val tint = stateTint()
        if (fillColor == 0) fillColor = tint else animateColor(tint)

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

    /** Paleta de 6 estados (mockup «Estados de carga»). */
    private fun stateTint(): Int {
        val lvl = if (full || targetLevel >= 100) 100 else targetLevel
        return WidgetRenderer.stateColor(context, lvl)
    }

    private fun animateColor(to: Int) {
        if (fillColor == to) return
        colorAnim?.cancel()
        colorAnim = ValueAnimator.ofObject(
            android.animation.ArgbEvaluator(), fillColor, to
        ).apply {
            duration = 450
            addUpdateListener {
                fillColor = it.animatedValue as Int
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val pillH = dp(52f)
        val rect = RectF(dp(14f), (height - pillH) / 2f - dp(28f), width - dp(14f),
            (height - pillH) / 2f + dp(24f))
        val rad = pillH / 2f

        canvas.drawRoundRect(rect, rad, rad, trackPaint)

        // Segmentos rellenos según el nivel real
        val n = 12
        val pad = dp(10f)
        val gap = dp(3.5f)
        val segW = (rect.width() - pad * 2 - gap * (n - 1)) / n
        val segH = rect.height() - pad * 2
        val filled = shownLevel / 100f * n
        segPaint.color = fillColor
        for (i in 0 until n) {
            val x = rect.left + pad + i * (segW + gap)
            val sr = RectF(x, rect.top + pad, x + segW, rect.top + pad + segH)
            val frac = (filled - i).coerceIn(0f, 1f)
            when {
                frac >= 1f -> canvas.drawRoundRect(sr, segW / 2f, segW / 2f, segPaint)
                frac > 0f -> {
                    canvas.drawRoundRect(sr, segW / 2f, segW / 2f, emptyPaint)
                    canvas.save()
                    val clip = Path().apply {
                        addRect(sr.left, sr.top, sr.left + segW * frac, sr.bottom, Path.Direction.CW)
                    }
                    canvas.clipPath(clip)
                    canvas.drawRoundRect(sr, segW / 2f, segW / 2f, segPaint)
                    canvas.restore()
                }
                else -> canvas.drawRoundRect(sr, segW / 2f, segW / 2f, emptyPaint)
            }
        }
        canvas.drawRoundRect(rect, rad, rad, strokePaint)

        // Porcentaje
        textPaint.textSize = dp(42f)
        textPaint.isFakeBoldText = true
        canvas.drawText("${targetLevel}%", width / 2f, rect.bottom + dp(56f), textPaint)
    }

    override fun onDetachedFromWindow() {
        levelAnim?.cancel(); levelAnim = null
        colorAnim?.cancel(); colorAnim = null
        super.onDetachedFromWindow()
    }
}
