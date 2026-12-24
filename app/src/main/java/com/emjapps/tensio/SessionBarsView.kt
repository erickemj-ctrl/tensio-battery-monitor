// TENSIO Battery Monitor — SessionBarsView (Timeline)
//
// Gráfico de barras verticales por sesión de carga (sustituye al
// Gantt, poco legible): una barra redondeada por sesión ordenada por
// hora, altura = duración real (min), relleno degradado champagne y
// cian si la sesión sigue activa. Etiqueta de hora bajo cada barra y
// minutos/+pp encima. Rejilla horizontal con valores. Datos reales del
// historial local; sin datos, la actividad muestra el estado vacío.
package com.emjapps.tensio

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

class SessionBarsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Bar(
        val startMs: Long,
        val minutes: Int,
        val points: Int,
        val active: Boolean
    )

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    private val cGrid = 0xFF282D30.toInt()
    private val cText = context.getColor(R.color.battery_text_muted)
    private val cChampagneTop = 0xFFF2CA81.toInt()
    private val cChampagneBottom = 0xFFB8860B.toInt() // más oscuro abajo
    private val cCyan = context.getColor(R.color.battery_fill_secondary)

    private var bars: List<Bar> = emptyList()

    // Animación de entrada: las barras crecen escalonadas al cargar
    private var grow = 1f
    private var growAnim: ValueAnimator? = null

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(0.7f)
        color = cGrid
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cText
        textSize = dp(9.5f)
    }
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val barStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1f)
    }

    fun setData(newBars: List<Bar>) {
        bars = newBars.sortedBy { it.startMs }
        visibility = if (bars.isEmpty()) GONE else VISIBLE
        if (bars.isNotEmpty()) startEntrance() else invalidate()
    }

    /** Barras creciendo desde la base, una tras otra (≤900 ms). */
    private fun startEntrance() {
        growAnim?.cancel()
        val end = 1f + ENTRANCE_STEP * (bars.size - 1)
        growAnim = ValueAnimator.ofFloat(0f, end).apply {
            duration = (350 + ENTRANCE_STEP * 1000 * bars.size).toLong().coerceAtMost(900)
            addUpdateListener {
                grow = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (bars.isEmpty()) return

        val chartLeft = dp(34f)
        val chartRight = width - dp(10f)
        val chartTop = dp(16f)
        val chartBottom = height - dp(26f)

        // Escala Y (minutos) con rejilla de 3 líneas
        val maxMin = max(bars.maxOf { it.minutes }, 10)
        val hi = ceil(maxMin / 10f) * 10f
        textPaint.textAlign = Paint.Align.RIGHT
        for (i in 0..2) {
            val v = hi * i / 2f
            val y = chartBottom - (chartBottom - chartTop) * (v / hi)
            canvas.drawLine(chartLeft, y, chartRight, y, gridPaint)
            canvas.drawText("${v.toInt()}", chartLeft - dp(6f), y + dp(3f), textPaint)
        }

        // Barras: posición uniforme, ancho proporcional al nº de sesiones
        val slot = (chartRight - chartLeft) / bars.size
        val barW = minOf(dp(34f), slot * 0.62f)
        val fmt = SimpleDateFormat("H:mm", Locale.getDefault())

        // Etiquetas: se omiten si no caben en su hueco (evita solapes)
        val labelW = textPaint.measureText("00:00")
        val step = max(1, ceil((labelW * 1.2f) / slot).toInt())

        bars.forEachIndexed { i, bar ->
            val frac = (grow - i * ENTRANCE_STEP).coerceIn(0f, 1f)
            val cx = chartLeft + slot * (i + 0.5f)
            val h = (chartBottom - chartTop) * (bar.minutes / hi) * frac
            val top = chartBottom - max(h, dp(10f) * frac)
            val rect = RectF(cx - barW / 2f, top, cx + barW / 2f, chartBottom)

            // Degradado champagne (cian si la sesión está activa)
            barPaint.shader = LinearGradient(
                0f, top, 0f, chartBottom,
                if (bar.active) cCyan else cChampagneTop,
                if (bar.active) 0x8829B6D8.toInt() else cChampagneBottom,
                Shader.TileMode.CLAMP
            )
            barStroke.color = if (bar.active) cCyan else cChampagneTop
            canvas.drawRoundRect(rect, dp(6f), dp(6f), barPaint)
            canvas.drawRoundRect(rect, dp(6f), dp(6f), barStroke)

            if (i % step == 0 && frac >= 1f) {
                // Minutos encima (con +pp si ganó carga y cabe)
                textPaint.textAlign = Paint.Align.CENTER
                textPaint.color = context.getColor(R.color.text_primary)
                var label = "${bar.minutes}m"
                if (bar.points > 0) {
                    val full = "$label · +${bar.points}"
                    if (textPaint.measureText(full) <= slot) label = full
                }
                canvas.drawText(label, cx, top - dp(6f), textPaint)

                // Hora de inicio bajo la barra
                textPaint.color = cText
                canvas.drawText(fmt.format(Date(bar.startMs)), cx, height - dp(8f), textPaint)
            }
        }
    }

    override fun onDetachedFromWindow() {
        growAnim?.cancel()
        growAnim = null
        super.onDetachedFromWindow()
    }

    private companion object {
        const val ENTRANCE_STEP = 0.12f // desfase entre barras al entrar
    }
}
