// TENSIO Wear — previsualización de esferas Real Fluid / Mechanical (solo QA)
//
// Dibuja las 12 esferas de las series animadas sobre Bitmaps 450×450 con
// datos de muestra (75 % / 68 % / «18 min hasta el 85%») y las exporta a
// getExternalFilesDir()/faces/ para inspección visual. Solo debug.
package com.emjapps.tensio.wear

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Bundle
import java.io.File
import java.time.ZonedDateTime

class FacesPreviewActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val outDir = File(getExternalFilesDir(null), "faces").apply { mkdirs() }
        val sample = FluidData(
            phoneLevel = 75, phonePct = "75%", charging = true,
            etaText = "18 min hasta el 85%", watchPct = "68%"
        )
        val cases: List<Triple<String, Int, ((FaceStyle.Ctx, Float, Boolean) -> Unit)?>> = listOf(
            Triple("rf_01_aqua_vault", 0, null),
            Triple("rf_02_blackwater", 1, null),
            Triple("rf_03_mercury", 2, null),
            Triple("rf_04_vortex", 3, null),
            Triple("rf_05_prism", 4, null),
            Triple("rf_06_tidal", 5, null),
            Triple("mc_01_turbine", 3, Mechanisms::turbine),
            Triple("mc_02_piston", 1, Mechanisms::piston),
            Triple("mc_03_gyro", 2, Mechanisms::gyro),
            Triple("mc_04_gearflow", 0, Mechanisms::gearflow),
            Triple("mc_05_reactor", 4, Mechanisms::reactor),
            Triple("mc_06_helix", 5, Mechanisms::helix)
        )
        for ((name, variant, mech) in cases) {
            val bmp = Bitmap.createBitmap(450, 450, Bitmap.Config.ARGB_8888)
            RealFluid.draw(
                this, FaceStyle.Ctx(Canvas(bmp), Rect(0, 0, 450, 450), ZonedDateTime.now()),
                RealFluid.MATS[variant]!!, sample, variant,
                aod = false, t = 3.5f, mechanism = mech
            )
            File(outDir, "$name.png").outputStream().use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        finish()
    }
}
