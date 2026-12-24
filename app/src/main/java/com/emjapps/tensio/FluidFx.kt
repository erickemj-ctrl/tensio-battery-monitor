// TENSIO Battery Monitor — FluidFx (estilo Fluido)
//
// Motor compartido de relleno líquido: oleaje senoidal con crestas,
// burbujas ascendentes y textura opcional. Se usa en la batería
// (relleno rectangular) y en el anillo (disco central circular).
// Paleta de estados: azul cargando, verde >60 %, ámbar 30–59 %,
// rojo ≤29 %.
package com.emjapps.tensio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.sin

object FluidFx {

    // Textura opcional (fluid_texture.png si se aporta al proyecto)
    private var textureCache: Bitmap? = null
    private var textureLoaded = false

    /** Carga fluid_texture una sola vez; null si no existe. */
    fun texture(ctx: Context): Bitmap? {
        if (!textureLoaded) {
            textureLoaded = true
            val id = ctx.resources.getIdentifier("fluid_texture", "drawable", ctx.packageName)
            textureCache =
                if (id == 0) null
                else android.graphics.BitmapFactory.decodeResource(ctx.resources, id)
        }
        return textureCache
    }

    /** Paleta de estados del fluido. */
    fun colorFor(
        charging: Boolean, full: Boolean, level: Int,
        blue: Int, green: Int, amber: Int, red: Int
    ): Int = when {
        full || level >= 100 -> green
        charging -> blue
        level > 60 -> green
        level >= 30 -> amber
        else -> red
    }

    /**
     * Dibuja el fluido recortado a [clip]: cuerpo con oleaje, crestas,
     * burbujas (si [bubblesOn]) y textura opcional desplazándose.
     */
    fun draw(
        canvas: Canvas,
        clip: Path,
        left: Float,
        right: Float,
        surfaceY: Float,
        bottomY: Float,
        phase: Float,
        waveH: Float,
        body: Paint,
        crest: Paint,
        bubbles: Paint?,
        bubblesOn: Boolean,
        texture: Bitmap? = null,
        texturePaint: Paint? = null
    ) {
        canvas.save()
        canvas.clipPath(clip)

        val waveLen = (right - left) * 0.85f
        fun waveY(x: Float): Float =
            surfaceY + sin(phase + x / waveLen * 2 * PI).toFloat() * waveH

        // Cuerpo del fluido hasta el fondo
        val wave = Path()
        wave.moveTo(left, surfaceY)
        var x = left
        while (x <= right + waveH) {
            wave.lineTo(x, waveY(x))
            x += waveH * 1.2f
        }
        wave.lineTo(right, bottomY)
        wave.lineTo(left, bottomY)
        wave.close()
        canvas.drawPath(wave, body)

        // Textura opcional (fluid_texture.png), desplazando con la ola
        if (texture != null && texturePaint != null) {
            val h = bottomY - surfaceY
            if (h > 0f) {
                val w = texture.width * (h / texture.height.toFloat())
                val off = (phase / (2 * PI)).toFloat() * w
                var tx = left - (off % w)
                while (tx < right) {
                    canvas.drawBitmap(
                        texture, null,
                        RectF(tx, bottomY - h, tx + w, bottomY), texturePaint
                    )
                    tx += w
                }
            }
        }

        // Cresta clara sobre la superficie
        val crestPath = Path()
        crestPath.moveTo(left, surfaceY)
        x = left
        while (x <= right + waveH) {
            crestPath.lineTo(x, waveY(x))
            x += waveH * 1.2f
        }
        canvas.drawPath(crestPath, crest)

        // Burbujas ascendentes
        if (bubblesOn && bubbles != null) {
            val h = (bottomY - surfaceY).coerceAtLeast(1f)
            for (i in 0..3) {
                val t = ((phase / (2 * PI)).toFloat() * 0.9f + i * 0.23f) % 1f
                val bx = left + (right - left) * (0.18f + i * 0.22f)
                val by = bottomY - t * h
                canvas.drawCircle(bx, by, waveH * (0.3f + (i % 2) * 0.2f), bubbles)
            }
        }

        canvas.restore()
    }
}
