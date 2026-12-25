// TENSIO — instalador del reloj (sabor SIDELOAD)
// Aloja el APK del reloj dentro del APK de TENSIO y lo instala en el
// reloj SIN PC mediante un cliente ADB embebido (binario oficial de
// Android, Termux android-tools, Apache-2.0). Solo existe en la
// distribución «sideload»: la distribución «play» usa su stub, para
// cumplir la política de Google Play (que prohíbe instalar APKs externos).
package com.emjapps.tensio

import android.content.Context
import android.os.Build
import android.util.Log
import java.io.File
import java.util.concurrent.TimeUnit

object WatchInstaller {

    /** En la distribución sideload el instalador está disponible. */
    const val available = true

    private const val TAG = "TensioWatchInstaller"
    private const val WEAR_APK = "TENSIO-Wear.apk"

    /** El cliente ADB embebido es ARM64: se desactiva en CPUs sin soporte. */
    fun supportsAdb(): Boolean = Build.SUPPORTED_ABIS.any { it.contains("arm64") }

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

    /**
     * Ejecuta el cliente ADB embebido (libadb.so + sus bibliotecas, extraídas
     * por el instalador del sistema en nativeLibraryDir). Devuelve la salida
     * combinada; nunca lanza excepciones.
     */
    fun runAdb(context: Context, args: List<String>): String = try {
        val libDir = context.applicationInfo.nativeLibraryDir
        val bin = File(libDir, "libadb.so")
        if (!bin.exists()) return "error: libadb.so no encontrado"
        val home = File(context.filesDir, "adbhome").apply { mkdirs() }
        val tmp = File(context.filesDir, "tmp").apply { mkdirs() }
        val pb = ProcessBuilder(listOf(bin.absolutePath) + args)
        pb.environment()["LD_LIBRARY_PATH"] = libDir
        pb.environment()["HOME"] = home.absolutePath
        // El servidor adb necesita escribir su log en un TMPDIR escribible
        pb.environment()["TMPDIR"] = tmp.absolutePath
        pb.redirectErrorStream(true)
        val process = pb.start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        process.waitFor(60, TimeUnit.SECONDS)
        Log.d(TAG, "adb ${args.joinToString(" ")} → $output")
        output.trim()
    } catch (e: Exception) {
        Log.w(TAG, "ejecución de adb falló", e)
        "error: ${e.message}"
    }
}
