// TENSIO — instalador del reloj (sabor SIDELOAD)
// Aloja el APK del reloj dentro del APK de TENSIO y lo instala en el
// reloj SIN PC mediante un cliente ADB embebido (binario oficial de
// Android, Termux android-tools, Apache-2.0). Solo existe en la
// distribución «sideload»: la distribución «play» usa su stub, para
// cumplir la política de Google Play (que prohíbe instalar APKs externos).
package com.emjapps.tensio

import android.content.Context
import android.net.ConnectivityManager
import android.os.Build
import android.util.Log
import java.io.File
import java.net.InetAddress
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
     * Enlaza el proceso a la red que llega al reloj (p. ej. la red del
     * punto de acceso del móvil). Android enruta los sockets por la red
     * por defecto; sin este enlace, la IP del reloj no tiene ruta.
     */
    private fun bindToTargetNetwork(context: Context, targetIp: String?): Boolean {
        if (targetIp == null) return false
        return try {
            val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
            val target = InetAddress.getByName(targetIp)
            for (net in cm.allNetworks) {
                val lp = cm.getLinkProperties(net) ?: continue
                // Solo rutas específicas (subnet del reloj): la ruta por
                // defecto coincide con cualquier IP y nos dejaría en la
                // red equivocada.
                if (lp.routes.any {
                        !it.isDefaultRoute && runCatching { it.matches(target) }.getOrDefault(false)
                    }) {
                    val ok = cm.bindProcessToNetwork(net)
                    Log.d(TAG, "red enlazada a ${lp.interfaceName} → $ok")
                    return ok
                }
            }
            false
        } catch (e: Exception) {
            Log.w(TAG, "no se pudo enlazar la red", e)
            false
        }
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

        // Enlazar a la red que llega al reloj (autodetección por IP)
        val ip = args.firstOrNull { it.contains(':') }?.substringBefore(':')
            ?: args.lastOrNull { it.matches(Regex("^\\d{1,3}(\\.\\d{1,3}){3}$")) }
        val bound = bindToTargetNetwork(context, ip)

        val pb = ProcessBuilder(listOf(bin.absolutePath) + args)
        pb.environment()["LD_LIBRARY_PATH"] = libDir
        pb.environment()["HOME"] = home.absolutePath
        // El servidor adb necesita escribir su log en un TMPDIR escribible
        pb.environment()["TMPDIR"] = tmp.absolutePath
        pb.redirectErrorStream(true)
        val process = pb.start()
        val output = StringBuilder()
        val reader = Thread {
            try {
                process.inputStream.bufferedReader().forEachLine { output.appendLine(it) }
            } catch (e: Exception) { /* fin del flujo */ }
        }
        reader.start()
        val finished = process.waitFor(90, TimeUnit.SECONDS)
        reader.join(2000)
        if (!finished) process.destroyForcibly()
        if (bound) {
            try {
                context.getSystemService(ConnectivityManager::class.java)
                    ?.bindProcessToNetwork(null)
            } catch (e: Exception) { /* restaurar red por defecto */ }
        }
        val text = if (finished) output.toString().trim() else "error: tiempo de espera agotado"
        Log.d(TAG, "adb ${args.joinToString(" ")} → $text")
        text
    } catch (e: Exception) {
        Log.w(TAG, "ejecución de adb falló", e)
        "error: ${e.message}"
    }
}
