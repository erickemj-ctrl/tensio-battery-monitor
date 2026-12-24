// TENSIO Battery Monitor — TempDialView (Temperatura)
//
// Dial animado del mockup «Temperatura»: anillo de pista, arco ámbar
// con el ratio REAL temperatura/umbral (elegido por el usuario),
// anillo de marcas que rota lentamente y halo que respira. Sustituye
// al círculo estático para que el centro no se vea vacío. La lectura
// numérica es una vista superpuesta en el layout.
package com.emjapps.tensio

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator

class TempDialView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    private val cTrack = context.getColor(R.color.ring_track)
    private val cTick = context.getColor(R.color.ring_tick)
    private val cArc = context.getColor(R.color.hist_accent)

    private var ratio = 0f           // temp/umbral (0..1), real
    private var shownRatio = 0f
    private var peakRatio: Float? = null // pico de la sesión (0..1)
    private var rotation = 0f        // grados del anillo rotatorio
    private var breathe = 0f         // 0..1, halo que respira

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = cTrack
    }
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
        strokeCap = Paint.Cap.ROUND
        color = cTick
    }
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3.5f)
        strokeCap = Paint.Cap.ROUND
        color = cArc
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val peakDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = context.getColor(R.color.text_primary)
    }
    private val peakHaloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.2f)
        color = cTrack
    }

    private val arcRect = RectF()
    private var anim: ValueAnimator? = null
    private var rotAnim: ValueAnimator? = null

    /** ratioReal = temperatura actual / umbral elegido (0..1). */
    fun setRatio(ratioReal: Float, animate: Boolean = true) {
        ratio = ratioReal.coerceIn(0f, 1f)
        if (!animate) {
            shownRatio = ratio
            invalidate()
            return
        }
        anim?.cancel()
        anim = ValueAnimator.ofFloat(shownRatio, ratio).apply {
            duration = 900
            addUpdateListener {
                shownRatio = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    /** Pico de la sesión (mismo ratio), marcado sobre el anillo. */
    fun setPeak(ratioReal: Float?) {
        peakRatio = ratioReal?.coerceIn(0f, 1f)
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // Rotación lenta del anillo de marcas + halo que respira
        rotAnim = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 24_000L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                rotation = it.animatedValue as Float
                breathe = ((rotation % 360f) / 360f)
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        anim?.cancel(); anim = null
        rotAnim?.cancel(); rotAnim = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = minOf(cx, cy) - dp(8f)

        // Halo que respira detrás del dial (muy sutil)
        val breatheAlpha = (10 + 10 * kotlin.math.sin(breathe * 2 * Math.PI).toFloat()).toInt()
        glowPaint.shader = RadialGradient(
            cx, cy, r,
            0x22E79B77, (breatheAlpha shl 24) or 0x00E79B77,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, r, glowPaint)

        // Anillo de marcas giratorio (24 marcas)
        val tickInner = r - dp(9f)
        val tickOuter = r - dp(3f)
        var i = 0
        while (i < 24) {
            val ang = Math.toRadians((rotation + i * 15.0))
            val sin = Math.sin(ang).toFloat()
            val cos = Math.cos(ang).toFloat()
            canvas.drawLine(
                cx + cos * tickInner, cy + sin * tickInner,
                cx + cos * tickOuter, cy + sin * tickOuter, tickPaint
            )
            i++
        }

        // Pista + arco del ratio real temperatura/umbral
        arcRect.set(cx - r, cy - r, cx + r, cy + r)
        canvas.drawOval(arcRect, trackPaint)
        val sweep = shownRatio * 360f
        if (sweep > 0.5f) {
            canvas.drawArc(arcRect, -90f, sweep, false, arcPaint)
        }

        // Pico de la sesión: punto marcado sobre el anillo
        peakRatio?.let { p ->
            val ang = Math.toRadians((-90 + p * 360.0))
            val px = cx + Math.cos(ang).toFloat() * r
            val py = cy + Math.sin(ang).toFloat() * r
            canvas.drawCircle(px, py, dp(2.2f), peakDotPaint)
            canvas.drawCircle(px, py, dp(4.2f), peakHaloPaint)
        }
    }
}
