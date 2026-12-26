// TENSIO Wear — las 6 esferas «Real Fluid» (Aqua Vault, Blackwater,
// Mercury, Vortex, Prism, Tidal) + base común con datos reales.
package com.emjapps.tensio.wear

import android.content.Context
import android.os.SystemClock
import android.view.SurfaceHolder
import androidx.wear.watchface.ComplicationSlotsManager
import androidx.wear.watchface.WatchState
import androidx.wear.watchface.style.CurrentUserStyleRepository

/** Datos reales del móvil (o "-" honesto sin dato) para el motor Real Fluid. */
fun liveFluidData(context: Context): FluidData {
    val p = FaceData.phone
    val stale = FaceData.phoneStale()
    val level = p?.level ?: -1
    val (pv, _) = FaceData.phoneValue()
    val eta = p?.etaMin ?: -1
    val target = p?.etaTarget ?: -1
    val etaText = if (eta in 1..2000 && target in 1..100) {
        context.getString(com.emjapps.tensio.wear.R.string.fluid_eta, eta, target)
    } else "-"
    return FluidData(
        phoneLevel = level,
        phonePct = pv,
        charging = p?.charging == true && !stale,
        etaText = etaText,
        watchPct = FaceData.watchValue(context),
        stale = stale
    )
}

/** Base común: dibuja el material Real Fluid con el estado indicado. */
abstract class RealFluidBaseService(private val variant: Int) : BaseFaceService() {

    override fun createRenderer(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository
    ): FaceRenderer = R(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, variant)

    private class R(
        context: Context, surfaceHolder: SurfaceHolder, watchState: WatchState,
        complicationSlotsManager: ComplicationSlotsManager,
        currentUserStyleRepository: CurrentUserStyleRepository,
        private val variant: Int
    ) : FaceRenderer(context, surfaceHolder, watchState, complicationSlotsManager, currentUserStyleRepository, 33L) {

        private val mat get() = RealFluid.MATS[variant]!!

        override fun drawNormal(c: FaceStyle.Ctx) {
            RealFluid.draw(
                context, c, mat, liveFluidData(context), variant,
                aod = false, t = SystemClock.uptimeMillis() / 1000f
            )
        }

        override fun drawAod(c: FaceStyle.Ctx) {
            RealFluid.draw(
                context, c, mat, liveFluidData(context), variant,
                aod = true, t = 0f
            )
        }
    }
}

// ---- Real Fluid: seis acabados de material ----
class AquaVaultFluidFaceService : RealFluidBaseService(0)   // Agua cian + caústicas
class BlackwaterFluidFaceService : RealFluidBaseService(1)  // Obsidiana líquida
class MercuryFluidFaceService : RealFluidBaseService(2)     // Champagne metálico
class VortexFluidFaceService : RealFluidBaseService(3)      // Corrientes circulares
class PrismFluidFaceService : RealFluidBaseService(4)       // Doble densidad oro/cian
class TidalFluidFaceService : RealFluidBaseService(5)       // Oleaje de doble capa
