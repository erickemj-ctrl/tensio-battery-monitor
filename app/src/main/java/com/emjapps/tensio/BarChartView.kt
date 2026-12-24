// TENSIO Battery Monitor — BarChartView (Datos)
//
// Gráfica de barras del mockup premium «Charging Insights»: rejilla de
// cuatro líneas con etiquetas de valor, barras redondeadas en teal
// apagado y la barra máxima resaltada con el degradado champagne
// (#FDE4AD → #E79B37). Datos reales de las sesiones locales.
package com.emjapps.tensio

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

class BarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Bar(val label: String, val value: Int)

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    private val cGrid = context.getColor(R.color.ring_track)
    private val cText = context.getColor(R.color.battery_text_muted)
    private val cBar = 0x7836_7078 or 0xFF000000.toInt() // teal apagado #367078
    private val cHi1 = 0xFFFDE4AD.toInt()
    private val cHi2 = 0xFFE79B37.toInt()

    private var bars: List<Bar> = emptyList()

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(0.7f)
        color = cGrid
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cText
        textSize = dp(9f)
        textAlign = Paint.Align.RIGHT
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cText
        textSize = dp(10f)
        textAlign = Paint.Align.CENTER
    }
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cBar
    }
    private val hiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    fun setData(newBars: List<Bar>) {
        bars = newBars
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (bars.isEmpty()) return

        val labelArea = dp(30f)
        val valueArea = dp(34f)
        val chartTop = dp(8f)
        val chartBottom = height - dp(22f)
        val chartLeft = valueArea
        val chartRight = width - dp(4f)

        // Escala: hasta el máximo redondeado al siguiente30
        val maxValue = max(bars.maxOf { it.value }, 30)
        val scale = ((maxValue + 29) / 30) * 30

        // Rejilla: 4 líneas (0, 1/3, 2/3, máximo)
        for (i in 0..3) {
            val value = scale * i / 3
            val y = chartBottom - (chartBottom - chartTop) * value / scale
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint)
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("$value", chartLeft - dp(6f), y + dp(3f), textPaint)
        }

        // Barras
        val n = bars.size
        val slot = (chartRight - chartLeft) / n
        val barWidth = minOf(slot * 0.55f, dp(26f))
        val maxIdx = bars.indexOfFirst { it.value == bars.maxOf { b -> b.value } }

        // Degradado champagne de la barra destacada
        hiPaint.shader = LinearGradient(
            0f, chartTop, 0f, chartBottom, cHi1, cHi2, Shader.TileMode.CLAMP
        )

        bars.forEachIndexed { i, bar ->
            val cx = chartLeft + slot * (i + 0.5f)
            val h = if (scale > 0) (chartBottom - chartTop) * bar.value / scale else 0f
            val rect = RectF(cx - barWidth / 2f, chartBottom - h, cx + barWidth / 2f, chartBottom)
            canvas.drawRoundRect(rect, dp(5f), dp(5f), if (i == maxIdx) hiPaint else barPaint)
            labelPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(bar.label, cx, chartBottom + dp(15f), labelPaint)
        }
        labelArea.toString() // (área reservada)
    }
}
