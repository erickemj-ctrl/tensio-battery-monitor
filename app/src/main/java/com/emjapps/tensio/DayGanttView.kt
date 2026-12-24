// TENSIO Battery Monitor — DayGanttView (Historial)
//
// Gráfico tipo Gantt de carga: una fila por sesión, con la barra
// posicionada sobre un eje de24 horas (inicio→fin), etiqueta de
// horario a la izquierda y duración + temperatura a la derecha. El
// color de la barra sigue la semántica del % final (verde100 %, ámbar
// ≥80 %, cian resto), igual que los anillos de sesión. Datos reales de
// las sesiones locales.
package com.emjapps.tensio

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

class DayGanttView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Row(
        val label: String,     // horario de inicio
        val startHour: Float,  // 0..24
        val endHour: Float,    // 0..24 (limitado)
        val info: String,      // duración + temperatura
        val color: Int
    )

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    private val cGrid = 0xFF282D30.toInt()
    private val cText = context.getColor(R.color.battery_text_muted)

    private var rows: List<Row> = emptyList()

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(0.7f)
        color = cGrid
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cText
        textSize = dp(10f)
    }
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

    fun setData(newRows: List<Row>) {
        rows = newRows
        visibility = if (newRows.isEmpty()) GONE else VISIBLE
        requestLayout()
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val axisH = dp(24f)
        val rowH = dp(42f)
        val height = (axisH + rows.size * rowH).toInt()
        setMeasuredDimension(
            resolveSize(MeasureSpec.getSize(widthMeasureSpec), widthMeasureSpec),
            resolveSize(max(height, dp(24f).toInt()), heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (rows.isEmpty()) return

        val labelW = dp(88f)
        val infoW = dp(132f)
        val axisH = dp(24f)
        val rowH = dp(42f)
        val chartLeft = labelW
        val chartRight = width - infoW
        val chartW = chartRight - chartLeft

        // Eje superior: 00 04 08 12 16 20 24 + rejilla vertical
        textPaint.textAlign = Paint.Align.CENTER
        for (h in 0..24 step 4) {
            val x = chartLeft + chartW * h / 24f
            val y = axisH + rows.size * rowH
            canvas.drawLine(x, axisH * 0.6f, x, y, gridPaint)
            val label = if (h < 10) "0$h" else "$h"
            canvas.drawText(label, x, axisH * 0.45f, textPaint)
        }

        // Filas: una por sesión
        rows.forEachIndexed { i, row ->
            val cy = axisH + rowH * (i + 0.5f)

            // Horario a la izquierda
            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(row.label, chartLeft - dp(10f), cy + dp(4f), textPaint)

            // Barra (inicio→fin sobre el eje de24 h)
            val start = chartLeft + chartW * row.startHour.coerceIn(0f, 24f) / 24f
            val end = chartLeft + chartW * row.endHour.coerceIn(0f, 24f) / 24f
            val barH = dp(18f)
            val rect = RectF(start, cy - barH / 2f, max(end, start + dp(6f)), cy + barH / 2f)
            barPaint.color = row.color
            canvas.drawRoundRect(rect, dp(6f), dp(6f), barPaint)

            // Info a la derecha (duración + temperatura)
            textPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(row.info, chartRight + dp(10f), cy + dp(4f), textPaint)
        }
    }
}
