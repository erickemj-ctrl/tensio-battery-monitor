// TENSIO Battery Monitor — BellGlyph
//
// Campana del kit premium (icono alerts.svg) dibujada en Canvas con
// trazo; la comparten la batería vertical (escala de alertas) y el
// anillo del home (marcas de nivel en el perímetro).
package com.emjapps.tensio

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator

object BellGlyph {

    private val path = Path().apply {
        // Unidades de 24×24 (icono premium)
        moveTo(5f, 17f); lineTo(7f, 14f); lineTo(7f, 10f)
        quadTo(7f, 5f, 12f, 5f); quadTo(17f, 5f, 17f, 10f)
        lineTo(17f, 14f); lineTo(19f, 17f); close()
        moveTo(10f, 20f); quadTo(12f, 22f, 14f, 20f)
        moveTo(12f, 2f); lineTo(12f, 3f)
    }

    /** Dibuja la campana de `sizePx` centrada en (cx, cy). */
    fun draw(canvas: Canvas, cx: Float, cy: Float, sizePx: Float, paint: Paint) {
        val scale = sizePx / 24f
        canvas.save()
        canvas.translate(cx - sizePx / 2f, cy - sizePx / 2f)
        canvas.scale(scale, scale)
        val oldWidth = paint.strokeWidth
        paint.strokeWidth = 1.55f // grosor en unidades del icono
        canvas.drawPath(path, paint)
        paint.strokeWidth = oldWidth
        canvas.restore()
    }

    /**
     * Vibración sutil al tocar una campana (25 ms). Respeta el modo
     * nocturno: sin vibración si está activo.
     */
    fun haptic(context: android.content.Context) {
        if (Prefs.get(context).getBoolean(Prefs.NIGHT_MODE, true)) return
        runCatching {
            val vibrator = context.getSystemService(android.content.Context.VIBRATOR_SERVICE)
                as? Vibrator ?: return
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(25, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                vibrator.vibrate(25)
            }
        }
    }
}
