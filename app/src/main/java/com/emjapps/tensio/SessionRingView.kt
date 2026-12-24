// TENSIO premium — SessionRingView (Historial)
//
// Anillo de progreso de cada sesión del mockup 05_history.svg:
// círculo de fondo con borde, arco punteado proporcional al porcentaje
// FINAL de la sesión y rayo al centro, todo tintado con el color
// semántico original del estado:
//   ≥100 % → verde Power Green (#19D3A2)
//   ≥80 %  → ámbar Electric Amber (#FFB547)
//   <80 %  → cian Energy Cyan (#00B8D9)
package com.emjapps.tensio

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

class SessionRingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    private val cGreen = context.getColor(R.color.battery_full)
    private val cAmber = context.getColor(R.color.battery_warning)
    private val cCyan = context.getColor(R.color.battery_fill_secondary)
    private val cRingBg = context.getColor(R.color.hist_ring_bg)
    private val cRingBorder = context.getColor(R.color.hist_ring_border)

    private var endPct = 0

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cRingBg
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
        color = cRingBorder
    }
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        strokeCap = Paint.Cap.BUTT
        color = cCyan
    }
    private val boltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.6f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = cCyan
    }

    private val arcRect = RectF()
    private val bolt = Path()

    /** endPct: porcentaje final de la sesión (0..100). */
    fun setEndPercent(pct: Int) {
        endPct = pct.coerceIn(0, 100)
        val color = when {
            endPct >= 100 -> cGreen
            endPct >= 80 -> cAmber
            else -> cCyan
        }
        arcPaint.color = color
        boltPaint.color = color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val rOuter = minOf(cx, cy) - dp(1f)

        canvas.drawCircle(cx, cy, rOuter, bgPaint)
        canvas.drawCircle(cx, cy, rOuter, borderPaint)

        // Arco proporcional al % final (desde arriba, en sentido horario)
        val ringR = rOuter - dp(3.5f)
        arcRect.set(cx - ringR, cy - ringR, cx + ringR, cy + ringR)
        val sweep = endPct / 100f * 360f
        if (sweep > 0.5f) {
            canvas.drawArc(arcRect, -90f, sweep, false, arcPaint)
        }

        // Rayo (trazo) centrado — mismo path del kit, escalado al tamaño
        val scale = width * (0.5833f / 24f)
        canvas.save()
        canvas.translate(cx - 12f * scale, cy - 12f * scale)
        canvas.scale(scale, scale)
        bolt.reset()
        bolt.moveTo(13.5f, 2f)
        bolt.lineTo(5.5f, 13f)
        bolt.lineTo(11f, 13f)
        bolt.lineTo(10.5f, 22f)
        bolt.lineTo(19f, 10.5f)
        bolt.lineTo(13f, 10.5f)
        bolt.close()
        canvas.drawPath(bolt, boltPaint)
        canvas.restore()
    }
}
