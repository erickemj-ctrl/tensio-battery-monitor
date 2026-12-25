// TENSIO — instalador del reloj (sabor PLAY)
// Distribución para Google Play: sin APK incrustado, sin binarios y sin
// instalador (la instalación en el reloj la gestiona la propia tienda).
// Stub que mantiene la interfaz del sabor sideload.
package com.emjapps.tensio

import android.content.Context
import java.io.File

object WatchInstaller {

    /** En la distribución Play el instalador NO está disponible. */
    const val available = false

    fun supportsAdb(): Boolean = false

    fun extractWearApk(context: Context): File? = null

    fun runAdb(context: Context, args: List<String>): String = "no disponible"
}
