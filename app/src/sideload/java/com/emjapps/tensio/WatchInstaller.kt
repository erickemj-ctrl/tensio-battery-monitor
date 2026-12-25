// TENSIO — instalador del reloj (sabor SIDELOAD)
// Aloja el APK del reloj dentro del APK de TENSIO y lo prepara para el
// usuario sin PC. Solo existe en la distribución «sideload» (web/GitHub):
// la distribución «play» usa su propio stub sin instalador, para cumplir
// la política de Google Play.
package com.emjapps.tensio

import android.content.Context
import android.util.Log
import java.io.File

object WatchInstaller {

    /** En la distribución sideload el instalador está disponible. */
    const val available = true

    private const val TAG = "TensioWatchInstaller"
    private const val WEAR_APK = "TENSIO-Wear.apk"

    /**
     * Extrae el APK del reloj incrustado en los assets a la caché de la app
     * y devuelve el fichero (null si no está disponible).
     */
    fun extractWearApk(context: Context): File? = try {
        val out = File(context.cacheDir, WEAR_APK)
        context.assets.open(WEAR_APK).use { input ->
            out.outputStream().use { output -> input.copyTo(output) }
        }
        Log.d(TAG, "APK del reloj extraído: ${out.length()} bytes")
        out
    } catch (e: Exception) {
        Log.w(TAG, "no se pudo extraer el APK del reloj", e)
        null
    }
}
