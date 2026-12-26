// TENSIO Wear — previsualización de Smart Alerts (solo debug / QA)
//
// Dibuja las 6 alertas sobre Bitmaps 450×450 y las exporta a
// getExternalFilesDir()/alerts/ para inspección visual en desarrollo
// (se descargan con adb pull). No forma parte del producto: vive en
// src/debug y no se empaqueta en release.
package com.emjapps.tensio.wear

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Bundle
import java.io.File
import java.time.ZonedDateTime

class AlertsPreviewActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FaceStyle.initTypeface(this)
        val outDir = File(getExternalFilesDir(null), "alerts").apply { mkdirs() }
        val cases = listOf(
            "01_threshold" to FaceAlert.Alert("LEVEL", 85, 85),
            "02_critical" to FaceAlert.Alert("LEVEL", 10, 10),
            "03_temperature" to FaceAlert.Alert("TEMP", 420, 85),
            "04_full" to FaceAlert.Alert("FULL", 100, 100),
            "05_connected" to FaceAlert.Alert("PLUGGED", 0, 75),
            "06_disconnected" to FaceAlert.Alert("UNPLUGGED", 0, 85)
        )
        for ((name, alert) in cases) {
            val bmp = Bitmap.createBitmap(450, 450, Bitmap.Config.ARGB_8888)
            SmartAlertRenderer.draw(
                this, FaceStyle.Ctx(Canvas(bmp), Rect(0, 0, 450, 450), ZonedDateTime.now()), alert
            )
            File(outDir, "$name.png").outputStream().use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        // Paquete Signature (8 estados)
        val sigCases = listOf(
            "sig_01_full" to FaceAlert.Alert("FULL", 100, 100),
            "sig_02_target" to FaceAlert.Alert("LEVEL", 85, 85),
            "sig_03_critical" to FaceAlert.Alert("LEVEL", 5, 5),
            "sig_04_temp" to FaceAlert.Alert("TEMP", 432, 85),
            "sig_05_interrupted" to FaceAlert.Alert("UNPLUGGED", 0, 62),
            "sig_06_stale" to FaceAlert.Alert("STALE", 75, 75),
            "sig_07_watchlow" to FaceAlert.Alert("WATCH_LOW", 15, 15),
            "sig_08_charging" to FaceAlert.Alert("PLUGGED", 0, 75)
        )
        for ((name, alert) in sigCases) {
            val bmp = Bitmap.createBitmap(450, 450, Bitmap.Config.ARGB_8888)
            SignatureAlerts.draw(
                this, FaceStyle.Ctx(Canvas(bmp), Rect(0, 0, 450, 450), ZonedDateTime.now()), alert
            )
            File(outDir, "$name.png").outputStream().use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        finish()
    }
}
