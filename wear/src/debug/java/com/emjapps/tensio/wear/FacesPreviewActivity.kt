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
        FaceStyle.initTypeface(this)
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
        // Kinetic Signature (6)
        val kineticNames = listOf("kn_01_eclipse", "kn_02_ferro", "kn_03_ripple", "kn_04_iris", "kn_05_flux", "kn_06_gravity")
        for ((idx, name) in kineticNames.withIndex()) {
            val bmp = Bitmap.createBitmap(450, 450, Bitmap.Config.ARGB_8888)
            Kinetic.draw(
                this, FaceStyle.Ctx(Canvas(bmp), Rect(0, 0, 450, 450), ZonedDateTime.now()),
                idx, sample, aod = false, t = 3.5f
            )
            File(outDir, "$name.png").outputStream().use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        // Finest (6)
        val finestNames = listOf("fn_01_sovereign", "fn_02_noir", "fn_03_sapphire", "fn_04_platine", "fn_05_opaline", "fn_06_grand_reserve")
        for ((idx, name) in finestNames.withIndex()) {
            val bmp = Bitmap.createBitmap(450, 450, Bitmap.Config.ARGB_8888)
            Finest.draw(
                this, FaceStyle.Ctx(Canvas(bmp), Rect(0, 0, 450, 450), ZonedDateTime.now()),
                idx, sample, aod = false, t = 3.5f
            )
            File(outDir, "$name.png").outputStream().use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        // Premium original (6)
        val premiumNames = listOf("pr_01_dial", "pr_02_fluid_circle", "pr_03_capsule", "pr_04_neon_segments", "pr_05_amoled_minimal", "pr_06_data_panel")
        for ((idx, name) in premiumNames.withIndex()) {
            val bmp = Bitmap.createBitmap(450, 450, Bitmap.Config.ARGB_8888)
            Premium.ctxRef = this.applicationContext
            Premium.draw(
                this, FaceStyle.Ctx(Canvas(bmp), Rect(0, 0, 450, 450), ZonedDateTime.now()),
                idx, sample, aod = false, t = 3.5f
            )
            File(outDir, "$name.png").outputStream().use {
                bmp.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        finish()
    }
}
