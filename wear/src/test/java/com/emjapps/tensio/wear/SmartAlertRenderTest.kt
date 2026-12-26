// TENSIO Wear — test de renderizado de Smart Alerts
//
// Dibuja las 6 alertas sobre un Bitmap 450×450 y las exporta a PNG
// (build/reports/alerts/) para inspección visual contra los mockups de
// TENSIO_Wear_Smart_Alerts. No es un test de lógica: es una cámara de
// render para QA visual.
package com.emjapps.tensio.wear

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File
import java.time.ZonedDateTime

/**
 * Smoke-test de render: valida que las 6 alertas se dibujan sin excepciones.
 * La verificación visual de píxeles se hace en dispositivo con
 * AlertsPreviewActivity (Robolectric NATIVE no está disponible en Windows).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class SmartAlertRenderTest {

    @Test
    fun renderAllSixAlerts() {
        val context = RuntimeEnvironment.getApplication()
        val outDir = File("build/reports/alerts").apply { mkdirs() }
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
            val ctx = FaceStyle.Ctx(Canvas(bmp), Rect(0, 0, 450, 450), ZonedDateTime.now())
            SmartAlertRenderer.draw(context, ctx, alert)
            File(outDir, "$name.png").outputStream().use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
