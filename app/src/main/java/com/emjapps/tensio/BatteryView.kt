// AURORA CHARGE — BatteryView (spec «ChargingBattery» v1.0)
//
// Batería vertical minimalista estilo AMOLED:
//  - terminal superior, cuerpo redondeado con borde de 4 dp;
//  - relleno de abajo hacia arriba con el porcentaje REAL informado
//    por Android (nunca se dibuja un nivel inventado);
//  - rayo blanco con glow verde que pulsa SOLO mientras carga;
//  - estado «completa» en verde al 100 %;
//  - colores de aviso/crítico en batería baja (palette del spec).
//
// Consumo moderado: las animaciones se pausan cuando la ventana no es
// visible. La descripción para TalkBack la asigna MainActivity.
package com.emjapps.tensio

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator

class BatteryView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Paleta del spec (res/values/colors.xml)
    private val cBorder = context.getColor(R.color.battery_border)
    private val cSurface = context.getColor(R.color.battery_surface)
    private val cCyan = context.getColor(R.color.battery_fill_secondary)
    private val cFull = context.getColor(R.color.battery_full)
    private val cWarning = context.getColor(R.color.battery_warning)
    private val cCritical = context.getColor(R.color.battery_critical)
    private val cGray = context.getColor(R.color.battery_text_muted)
    private val cTick = context.getColor(R.color.ring_tick)

    // Estado real: lo decide MainActivity a partir de ACTION_BATTERY_CHANGED
    private var targetLevel = 0
    private var shownLevel = 0f
    private var charging = false
    private var full = false

    private val density = resources.displayMetrics.density
    private fun dp(v: Float): Float = v * density

    // Geometría del spec: cuerpo 112x190 dp, terminal 34x10 dp
    private val bodyW = dp(112f)
    private val bodyH = dp(190f)
    private val termW = dp(34f)
    private val termH = dp(10f)
    private val bodyRadius = dp(22f)
    private val termRadius = dp(5f)
    private val borderWidth = dp(4f)
    private val inset = dp(6f)          // media borde (2) + holgura (4)
    private val innerRadius = dp(17f)
    private val boltBox = dp(48f)
    private val glowRadius = dp(9f)

    // glow.intensity = 0.25 → alfa base 64/255
    private val glowBaseAlpha = (0.25f * 255).toInt()

    private val termPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cBorder
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = borderWidth
        color = cBorder
    }
    private val surfacePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cSurface
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cCyan
    }
    private val extTickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
        color = cTick
    }
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cCyan
        alpha = glowBaseAlpha
        maskFilter = BlurMaskFilter(glowRadius, BlurMaskFilter.Blur.OUTER)
    }
    private val boltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }

    private val bodyRect = RectF()
    private val innerRect = RectF()
    private val termRect = RectF()
    private val fillRect = RectF()
    private val clipPath = Path()
    private val boltPath = Path()

    private var fillAnim: ValueAnimator? = null
    private var pulseAnim: ValueAnimator? = null

    init {
        // El glow usa BlurMaskFilter: requiere capa de software
        // (una sola vista pequeña, coste mínimo).
        setLayerType(LAYER_TYPE_SOFTWARE, null)

        // Rayo «flash_on» (path 24x24) escalado a la caja de 48 dp.
        val s = boltBox / 24f
        boltPath.moveTo(7 * s, 2 * s)
        boltPath.lineTo(7 * s, 13 * s)
        boltPath.lineTo(10 * s, 13 * s)
        boltPath.lineTo(10 * s, 22 * s)
        boltPath.lineTo(17 * s, 10 * s)
        boltPath.lineTo(13 * s, 10 * s)
        boltPath.lineTo(17 * s, 2 * s)
        boltPath.close()
    }

    /**
     * Actualiza el estado visible.
     * @param n porcentaje real (0..100; -1 = desconocido)
     * @param c cargando según BatteryManager
     * @param f carga completa (estado o 100 %)
     */
    fun setLevel(n: Int, c: Boolean, f: Boolean) {
        val level = if (n < 0) 0 else n.coerceAtMost(100)
        val levelChanged = level != targetLevel
        targetLevel = level
        charging = c
        full = f

        // Color semántico igual que el gauge del home (mockup variante
        // «Batería»): cian cargando, verde completa, ámbar/coral en
        // niveles bajos, gris descargando.
        fillPaint.color = when {
            full || targetLevel >= 100 -> cFull
            charging -> cCyan
            targetLevel <= 10 -> cCritical
            targetLevel <= 20 -> cWarning
            else -> cGray
        }

        if (levelChanged) {
            if (charging) {
                // smooth_fill: 1800 ms, ease_in_out hacia el nivel real
                fillAnim?.cancel()
                fillAnim = ValueAnimator.ofFloat(shownLevel, level.toFloat()).apply {
                    duration = FILL_DURATION_MS
                    interpolator = AccelerateDecelerateInterpolator()
                    addUpdateListener {
                        shownLevel = it.animatedValue as Float
                        invalidate()
                    }
                    start()
                }
            } else {
                // animate_only_when_charging: sin animación si no carga
                fillAnim?.cancel()
                shownLevel = level.toFloat()
            }
        }

        updatePulse()
        invalidate()
    }

    private fun updatePulse() {
        val shouldPulse = charging && !full
        if (shouldPulse && pulseAnim == null) {
            pulseAnim = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = PULSE_HALF_MS // ciclo completo = 2200 ms
                repeatMode = ValueAnimator.REVERSE
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener {
                    val p = it.animatedValue as Float
                    // Pulso alrededor de intensity 0.25 (0.6x..1.4x)
                    glowPaint.alpha = (glowBaseAlpha * (0.6f + 0.8f * p)).toInt()
                    invalidate()
                }
                start()
            }
        } else if (!shouldPulse && pulseAnim != null) {
            pulseAnim?.cancel()
            pulseAnim = null
            glowPaint.alpha = glowBaseAlpha
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            resolveSize((bodyW + dp(32f)).toInt(), widthMeasureSpec),
            resolveSize((termH + bodyH).toInt(), heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = (width - bodyW) / 2f

        // Terminal superior
        termRect.set(
            left + (bodyW - termW) / 2f, 0f,
            left + (bodyW + termW) / 2f, termH
        )
        canvas.drawRoundRect(termRect, termRadius, termRadius, termPaint)

        // Cuerpo
        bodyRect.set(left, termH, left + bodyW, termH + bodyH)
        innerRect.set(
            bodyRect.left + inset, bodyRect.top + inset,
            bodyRect.right - inset, bodyRect.bottom - inset
        )

        // Interior (superficie vacía)
        canvas.drawRoundRect(innerRect, innerRadius, innerRadius, surfacePaint)

        // Rellenobottom→top con el nivel real, recortado al interior
        val fillH = innerRect.height() * shownLevel / 100f
        if (fillH > 0.5f) {
            fillRect.set(
                innerRect.left, innerRect.bottom - fillH,
                innerRect.right, innerRect.bottom
            )
            clipPath.reset()
            clipPath.addRoundRect(innerRect, innerRadius, innerRadius, Path.Direction.CW)
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawRect(fillRect, fillPaint)
            canvas.restore()
        }

        // Borde por encima del relleno
        canvas.drawRoundRect(bodyRect, bodyRadius, bodyRadius, borderPaint)

        // Marcas de escala laterales (mockup variante «Batería»):
        // la vista se dimensiona más ancha que el cuerpo para que
        // quepan a la derecha (ver layout:144 dp).
        val tickX1 = bodyRect.right + dp(6f)
        val tickX2 = tickX1 + dp(8f)
        var t = 1
        while (t <= 5) {
            val y = bodyRect.top + bodyRect.height() * t / 6f
            canvas.drawLine(tickX1, y, tickX2, y, extTickPaint)
            t++
        }

        // Rayo: solo mientras carga y sin estar completa
        if (charging && !full) {
            val boltLeft = left + (bodyW - boltBox) / 2f
            val boltTop = termH + (bodyH - boltBox) / 2f
            canvas.save()
            canvas.translate(boltLeft, boltTop)
            canvas.save()
            val scale = 1.18f
            canvas.scale(scale, scale, boltBox / 2f, boltBox / 2f)
            canvas.drawPath(boltPath, glowPaint)
            canvas.restore()
            canvas.drawPath(boltPath, boltPaint)
            canvas.restore()
        }
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) {
            if (fillAnim?.isPaused == true) fillAnim?.resume()
            if (pulseAnim?.isPaused == true) pulseAnim?.resume()
        } else {
            fillAnim?.pause()
            pulseAnim?.pause()
        }
    }

    override fun onDetachedFromWindow() {
        fillAnim?.cancel()
        fillAnim = null
        pulseAnim?.cancel()
        pulseAnim = null
        glowPaint.alpha = glowBaseAlpha
        super.onDetachedFromWindow()
    }

    private companion object {
        const val FILL_DURATION_MS = 1800L   // spec: animation.duration_ms
        const val PULSE_HALF_MS = 1100L      // spec: pulse 2200 ms (ida y vuelta)
    }
}
