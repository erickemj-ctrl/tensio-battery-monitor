// TENSIO Battery Monitor — LineChartView (Temperatura)
//
// Gráfica de línea del mockup «Temperatura»: serie de temperatura con
// línea ámbar, área degradada bajo la línea, punto final, rejilla de
// tres líneas con etiquetas de valor y etiquetas de hora (inicio, mitad,
// fin). Datos reales de las muestras locales.
package com.emjapps.tensio

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

class LineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Point(val timeMs: Long, val tenths: Int)

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    private val cGrid = 0xFF282D30.toInt()
    private val cText = context.getColor(R.color.battery_text_muted)
    private val cLine = 0xFFE79B37.toInt()

    private var points: List<Point> = emptyList()

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(0.7f)
        color = cGrid
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cText
        textSize = dp(10f)
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = cLine
    }
    private val areaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cLine
    }
    private val mmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.2f)
        color = cText
    }
    private val mmTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = dp(9f)
        color = cText
    }

    fun setData(newPoints: List<Point>) {
        points = newPoints
        visibility = if (newPoints.isEmpty()) GONE else VISIBLE
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (points.size < 2) return

        val labelW = dp(30f)
        val chartLeft = labelW
        val chartRight = width - dp(12f)
        val chartTop = dp(10f)
        val chartBottom = height - dp(22f)

        // Escala Y con margen y rejilla de3 líneas
        val minV = points.minOf { it.tenths }
        val maxV = points.maxOf { it.tenths }
        val lo = floor((minV - 5f) / 10f) * 10f
        val hi = max(ceil((maxV + 5f) / 10f) * 10f, lo + 20f)
        val yOf = { v: Float -> chartBottom - (chartBottom - chartTop) * (v - lo) / (hi - lo) }

        textPaint.textAlign = Paint.Align.RIGHT
        for (i in 0..2) {
            val v = lo + (hi - lo) * i / 2f
            val y = yOf(v)
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint)
            canvas.drawText("${(v / 10f).toInt()}", chartLeft - dp(6f), y + dp(3f), textPaint)
        }

        // Eje X: tiempo
        val t0 = points.first().timeMs.toFloat()
        val t1 = max(points.last().timeMs.toFloat(), t0 + 1f)
        val xOf = { t: Float -> chartLeft + (chartRight - chartLeft) * (t - t0) / (t1 - t0) }

        // Área + línea
        val line = Path()
        val area = Path()
        points.forEachIndexed { i, p ->
            val x = xOf(p.timeMs.toFloat())
            val y = yOf(p.tenths.toFloat())
            if (i == 0) { line.moveTo(x, y); area.moveTo(x, chartBottom); area.lineTo(x, y) }
            else { line.lineTo(x, y); area.lineTo(x, y) }
        }
        val lastX = xOf(points.last().timeMs.toFloat())
        area.lineTo(lastX, chartBottom)
        area.close()
        areaPaint.shader = LinearGradient(
            0f, chartTop, 0f, chartBottom, 0x55E79B37.toInt(), 0x00E79B37, Shader.TileMode.CLAMP
        )
        canvas.drawPath(area, areaPaint)
        canvas.drawPath(line, linePaint)

        // Punto final
        val lastY = yOf(points.last().tenths.toFloat())
        canvas.drawCircle(lastX, lastY, dp(4f), dotPaint)

        // Máximo y mínimo de la serie (lecturas reales, extremos).
        // Si la serie está plana no hay extremos que marcar.
        if (points.size >= 3) {
            var iMax = 0
            var iMin = 0
            points.forEachIndexed { i, p ->
                if (p.tenths > points[iMax].tenths) iMax = i
                if (p.tenths < points[iMin].tenths) iMin = i
            }
            if (points[iMax].tenths > points[iMin].tenths) {
                val fmtT = SimpleDateFormat("H:mm", Locale.getDefault())
                mmTextPaint.textAlign = Paint.Align.CENTER
                for ((idx, isMax) in listOf(iMax to true, iMin to false)) {
                    if (idx == points.size - 1) continue // el final ya tiene su punto
                    val x = xOf(points[idx].timeMs.toFloat())
                    val y = yOf(points[idx].tenths.toFloat())
                    canvas.drawCircle(x, y, dp(3f), mmPaint)
                    // Valor + hora del extremo, en una línea, siempre
                    // dentro del área del gráfico
                    val label = String.format(
                        Locale.getDefault(), "%.1f° · %s",
                        points[idx].tenths / 10f,
                        fmtT.format(Date(points[idx].timeMs))
                    )
                    val ty = (if (isMax) y - dp(9f) else y + dp(16f))
                        .coerceIn(chartTop + dp(8f), chartBottom + dp(2f))
                    val lx = x.coerceIn(chartLeft + dp(32f), chartRight - dp(32f))
                    canvas.drawText(label, lx, ty, mmTextPaint)
                }
            }
        }

        // Etiquetas de hora: inicio, mitad, fin
        val fmt = SimpleDateFormat("H:mm", Locale.getDefault())
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(fmt.format(Date(points.first().timeMs)), chartLeft, height - dp(6f), textPaint)
        textPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(
            fmt.format(Date(points[points.size / 2].timeMs)),
            (chartLeft + chartRight) / 2f, height - dp(6f), textPaint
        )
        textPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(fmt.format(Date(points.last().timeMs)), chartRight, height - dp(6f), textPaint)
    }
}
