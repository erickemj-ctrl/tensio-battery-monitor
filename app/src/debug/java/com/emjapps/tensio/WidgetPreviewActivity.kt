// TENSIO — previsualización de widgets (solo QA / debug)
//
// Renderiza el Panel Fluido a PNG con datos de muestra para inspección
// visual en desarrollo. No forma parte del producto.
package com.emjapps.tensio

import android.app.Activity
import android.os.Bundle
import java.io.File

class WidgetPreviewActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val outDir = File(getExternalFilesDir(null), "widgets").apply { mkdirs() }
        val data = TensioWidgets.readData(this)
        val cases = listOf(
            "fluid_420" to Triple(420, 420, data.level),
            "fluid_wide" to Triple(640, 360, data.level)
        )
        for ((name, cfg) in cases) {
            val bmp = WidgetRenderer.fluidPanel(
                this, cfg.first, cfg.second, cfg.third,
                data.charging, data.full, data.stateLabel
            )
            File(outDir, "$name.png").outputStream().use {
                bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        finish()
    }
}
