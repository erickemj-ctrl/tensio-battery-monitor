// TENSIO Wear — verificación de fidelidad §8 (solo debug / QA)
//
// Renderiza los diseños con DATOS Y HORA CONGELADOS (75 % móvil, 68 %
// reloj, hora/fecha de referencia de cada kit) para compararlos con los
// PNG de referencia, más la matriz de niveles §8.4 (0..100) sobre una
// variante representativa por familia y las capturas AOD.
// Salida: getExternalFilesDir()/verify/{ref,matrix,aod}/
package com.emjapps.tensio.wear

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import android.os.Bundle
import java.io.File
import java.time.ZonedDateTime

class WearVerifyActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = File(getExternalFilesDir(null), "verify")
        val refDir = File(root, "ref").apply { mkdirs() }
        val matDir = File(root, "matrix").apply { mkdirs() }
        val aodDir = File(root, "aod").apply { mkdirs() }

        // Datos congelados de referencia (75/68/ETA del kit)
        val sample = FluidData(75, "75%", true, "18 min hasta el 85%", "68%")
        // Hora/fecha de referencia por familia (misma que los PNG del kit)
        val zdtDefault = ZonedDateTime.of(2026, 12, 25, 10, 8, 0, 0, java.time.ZoneId.systemDefault())
        val zdtPremium = ZonedDateTime.of(2026, 12, 24, 9, 41, 0, 0, java.time.ZoneId.systemDefault())

        fun render(zdt: ZonedDateTime, draw: (FaceStyle.Ctx) -> Unit): Bitmap {
            val bmp = Bitmap.createBitmap(450, 450, Bitmap.Config.ARGB_8888)
            draw(FaceStyle.Ctx(Canvas(bmp), Rect(0, 0, 450, 450), zdt))
            return bmp
        }
        fun save(bmp: Bitmap, dir: File, name: String) {
            File(dir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }

        // ---- 1) Renders de referencia (30 diseños con draw independiente) ----
        // Real Fluid 41-46 + Mechanical 51-56
        val rfNames = listOf("preview_41", "preview_42", "preview_43", "preview_44", "preview_45", "preview_46")
        for ((i, n) in rfNames.withIndex()) {
            save(render(zdtDefault) { c -> RealFluid.draw(this, c, RealFluid.MATS[i]!!, sample, i, aod = false, t = 3.5f) }, refDir, n)
        }
        val mechs = listOf<(FaceStyle.Ctx, Float, Boolean) -> Unit>(
            Mechanisms::turbine, Mechanisms::piston, Mechanisms::gyro,
            Mechanisms::gearflow, Mechanisms::reactor, Mechanisms::helix
        )
        val mcBase = listOf(3, 1, 2, 0, 4, 5) // materiales asignados a cada mecanismo
        val mcNames = listOf("preview_51", "preview_52", "preview_53", "preview_54", "preview_55", "preview_56")
        for (i in 0 until 6) {
            save(render(zdtDefault) { c -> RealFluid.draw(this, c, RealFluid.MATS[mcBase[i]]!!, sample, mcBase[i], aod = false, t = 3.5f, mechanism = mechs[i]) }, refDir, mcNames[i])
        }
        // Kinetic 61-66
        for (i in 0 until 6) {
            save(render(zdtDefault) { c -> Kinetic.draw(this, c, i, sample, aod = false, t = 3.5f) }, refDir, "preview_${61 + i}")
        }
        // Finest 71-76
        for (i in 0 until 6) {
            save(render(zdtDefault) { c -> Finest.draw(this, c, i, sample, aod = false, t = 3.5f) }, refDir, "preview_${71 + i}")
        }
        // Premium 81-86 (hora de referencia 09:41)
        Premium.ctxRef = this.applicationContext
        for (i in 0 until 6) {
            save(render(zdtPremium) { c -> Premium.draw(this, c, i, sample, aod = false, t = 3.5f) }, refDir, "preview_${81 + i}")
        }

        // ---- 2) Matriz de niveles §8.4 (representantes por familia) ----
        val levels = intArrayOf(0, 5, 10, 11, 20, 21, 60, 61, 75, 80, 81, 99, 100)
        for (lvl in levels) {
            val d = FluidData(lvl, "$lvl%", true, "18 min hasta el 85%", "68%")
            save(render(zdtDefault) { c -> RealFluid.draw(this, c, RealFluid.MATS[0]!!, d, 0, aod = false, t = 3.5f) }, matDir, "rf_aqua_L$lvl")
            save(render(zdtDefault) { c -> RealFluid.draw(this, c, RealFluid.MATS[3]!!, d, 3, aod = false, t = 3.5f, mechanism = Mechanisms::turbine) }, matDir, "mc_turbine_L$lvl")
            save(render(zdtDefault) { c -> Kinetic.draw(this, c, 1, d, aod = false, t = 3.5f) }, matDir, "kn_ferro_L$lvl")
            save(render(zdtDefault) { c -> Finest.draw(this, c, 2, d, aod = false, t = 3.5f) }, matDir, "fn_sapphire_L$lvl")
            save(render(zdtPremium) { c -> Premium.draw(this, c, 0, d, aod = false, t = 3.5f) }, matDir, "pr_dial_L$lvl")
            save(render(zdtPremium) { c -> Premium.draw(this, c, 3, d, aod = false, t = 3.5f) }, matDir, "pr_neon_L$lvl")
        }

        // ---- 3) AOD (representantes por colección, máx. 3 colores) ----
        save(render(zdtDefault) { c -> RealFluid.draw(this, c, RealFluid.MATS[0]!!, sample, 0, aod = true, t = 0f) }, aodDir, "rf_aqua_aod")
        save(render(zdtDefault) { c -> Kinetic.draw(this, c, 0, sample, aod = true, t = 0f) }, aodDir, "kn_eclipse_aod")
        save(render(zdtDefault) { c -> Finest.draw(this, c, 0, sample, aod = true, t = 0f) }, aodDir, "fn_sovereign_aod")
        Premium.ctxRef = this.applicationContext
        save(render(zdtPremium) { c -> Premium.draw(this, c, 0, sample, aod = true, t = 0f) }, aodDir, "pr_dial_aod")

        finish()
    }
}
