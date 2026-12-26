// TENSIO — pantalla «Reloj» (companion Wear OS) + instalador Fase A
// Estado de conexión, sincronización, instalación guiada del reloj
// (APK incrustado + cliente ADB embebido: parear, conectar e instalar
// sin PC) y verificación por handshake.
package com.emjapps.tensio

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

class WatchActivity : Activity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_watch)

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }

        // Guardián: garantiza el servicio de monitoreo (y por tanto el envío
        // de datos al reloj) aunque el sistema o una prueba lo hayan detenido
        BatteryMonitorService.start(this)

        // Estado de conexión con el reloj + handshake de la app del reloj
        refreshStatus()

        // Sincronizar ahora: envía la lectura actual al reloj
        findViewById<View>(R.id.btn_sync).setOnClickListener {
            val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val snapshot = intent?.let { BatterySnapshot.from(it) }
            if (snapshot != null) {
                WatchSync.push(this, snapshot)
                Toast.makeText(this, R.string.watch_sync_ok, Toast.LENGTH_SHORT).show()
            }
            refreshStatus()
        }

        setupInstaller()
    }

    private fun refreshStatus() {
        val tv = findViewById<TextView>(R.id.tv_status)
        tv.text = getString(R.string.watch_status_checking)
        WatchSync.connectedWatchNames(this) { names ->
            tv.text = if (names.isEmpty()) {
                getString(R.string.watch_status_none)
            } else {
                getString(R.string.watch_status_connected) + "\n" + names.joinToString("\n")
            }
        }
        // Handshake: ¿la app del reloj está instalada y responde?
        val wear = findViewById<TextView>(R.id.tv_wear_status)
        wear.text = getString(R.string.watch_wear_checking)
        try {
            com.google.android.gms.wearable.Wearable.getDataClient(this).dataItems
                .addOnSuccessListener { buffer ->
                    var version: String? = null
                    for (item in buffer) {
                        if (item.uri.path == PATH_WEAR_HELLO) {
                            try {
                                version = com.google.android.gms.wearable.DataMapItem
                                    .fromDataItem(item).dataMap.getString("version")
                            } catch (e: Exception) { /* ignorar */ }
                        }
                    }
                    buffer.release()
                    wear.text = if (version != null) {
                        getString(R.string.watch_wear_status_installed, version)
                    } else {
                        getString(R.string.watch_wear_status_missing)
                    }
                }
                .addOnFailureListener {
                    wear.text = getString(R.string.watch_wear_status_missing)
                }
        } catch (e: Exception) {
            wear.text = getString(R.string.watch_wear_status_missing)
        }
    }

    // ================= Instalador (sabor sideload) =================

    private fun setupInstaller() {
        val block = findViewById<View>(R.id.installer_block)
        if (!WatchInstaller.available) {
            block.visibility = View.GONE
            return
        }
        val out = findViewById<TextView>(R.id.tv_conn_result)

        // recordar IP (y puerto) del reloj: la próxima vez solo el puerto
        val sp = Prefs.get(this)
        val savedHost = sp.getString(Prefs.WATCH_HOST, "") ?: ""
        var savedPort = sp.getString(Prefs.WATCH_PORT, "") ?: ""
        var savedIp = savedHost
        if (savedHost.contains(":")) {
            // migración de formatos antiguos "IP:puerto"
            savedIp = savedHost.substringBefore(":")
            if (savedPort.isEmpty()) savedPort = savedHost.substringAfter(":", "")
        }
        findViewById<EditText>(R.id.et_host).setText(savedIp)
        findViewById<EditText>(R.id.et_port).setText(savedPort)
        // pareo: la MISMA IP persistida + su propio puerto + código
        var pairPort = sp.getString(Prefs.WATCH_PAIR_PORT, "") ?: ""
        var pairCode = sp.getString(Prefs.WATCH_PAIR_CODE, "") ?: ""
        if (pairPort.isEmpty() && pairCode.isEmpty()) {
            // migración del formato antiguo "IP:puerto CODIGO"
            val legacy = (sp.getString(Prefs.WATCH_PAIR, "") ?: "").trim().split(Regex("\\s+"))
            if (legacy.size >= 2) {
                pairPort = legacy[0].substringAfter(":", "")
                pairCode = legacy[1]
            }
        }
        findViewById<EditText>(R.id.et_pair_port).setText(pairPort)
        findViewById<EditText>(R.id.et_pair_code).setText(pairCode)

        if (!WatchInstaller.supportsAdb()) {
            findViewById<View>(R.id.btn_pair).visibility = View.GONE
            findViewById<View>(R.id.btn_install).visibility = View.GONE
            out.text = getString(R.string.watch_adb_unsupported)
        }

        // Guardar el APK del reloj en el móvil (para transferirlo)
        findViewById<View>(R.id.btn_extract).setOnClickListener {
            out.text = getString(R.string.watch_extract_running)
            val apk = WatchInstaller.extractWearApk(this)
            val saved = apk?.let { saveToDownloads(it) }
            out.text = if (saved != null) {
                getString(R.string.watch_extract_ok, saved)
            } else {
                getString(R.string.watch_extract_fail)
            }
        }

        // Probar conexión con el puerto de depuración del reloj
        findViewById<View>(R.id.btn_test_conn).setOnClickListener {
            val host = findViewById<EditText>(R.id.et_host).text.toString().trim()
            val port = findViewById<EditText>(R.id.et_port).text.toString().trim().toIntOrNull() ?: 0
            if (host.isEmpty() || port !in 1..65535) {
                out.text = getString(R.string.watch_conn_bad_format)
                return@setOnClickListener
            }
            out.text = getString(R.string.watch_conn_running)
            Thread {
                val ok = try {
                    Socket().use { s ->
                        s.connect(InetSocketAddress(host, port), 3000)
                        true
                    }
                } catch (e: Exception) {
                    false
                }
                runOnUiThread {
                    out.text = getString(if (ok) R.string.watch_conn_ok else R.string.watch_conn_fail)
                }
            }.start()
        }

        // Parear con el reloj (adb pair IP:puerto CÓDIGO)
        findViewById<View>(R.id.btn_pair).setOnClickListener {
            val ip = findViewById<EditText>(R.id.et_host).text.toString().trim()
            val pairPort = findViewById<EditText>(R.id.et_pair_port).text.toString().trim()
            val code = findViewById<EditText>(R.id.et_pair_code).text.toString().trim()
            if (ip.isEmpty() || pairPort.isEmpty() || code.isEmpty()) {
                out.text = getString(R.string.watch_conn_bad_format)
                return@setOnClickListener
            }
            Prefs.get(this).edit()
                .putString(Prefs.WATCH_HOST, ip)
                .putString(Prefs.WATCH_PAIR_PORT, pairPort)
                .putString(Prefs.WATCH_PAIR_CODE, code)
                .apply()
            out.text = getString(R.string.watch_install_running)
            Thread {
                val res = WatchInstaller.runAdb(this, listOf("pair", "$ip:$pairPort", code))
                runOnUiThread { out.text = res }
            }.start()
        }

        // Parear (si hay código) + conectar + instalar: todo en UN toque
        findViewById<View>(R.id.btn_install).setOnClickListener {
            val ip = findViewById<EditText>(R.id.et_host).text.toString().trim()
            val port = findViewById<EditText>(R.id.et_port).text.toString().trim()
            val pairPort = findViewById<EditText>(R.id.et_pair_port).text.toString().trim()
            val code = findViewById<EditText>(R.id.et_pair_code).text.toString().trim()
            if (ip.isEmpty() || port.isEmpty()) {
                out.text = getString(R.string.watch_conn_bad_format)
                return@setOnClickListener
            }
            val host = "$ip:$port"
            // recordar IP (compartida y fija) + puertos + código
            Prefs.get(this).edit()
                .putString(Prefs.WATCH_HOST, ip)
                .putString(Prefs.WATCH_PORT, port)
                .putString(Prefs.WATCH_PAIR_PORT, pairPort)
                .putString(Prefs.WATCH_PAIR_CODE, code)
                .apply()
            out.text = getString(R.string.watch_install_running)
            Thread {
                val log = StringBuilder()
                if (pairPort.isNotEmpty() && code.isNotEmpty()) {
                    // 1) pareo: adb pair IP:puerto CODIGO (puerto de ASOCIAR)
                    log.append(WatchInstaller.runAdb(this, listOf("pair", "$ip:$pairPort", code))).append("\n")
                }
                // 2) conexión + instalación (puerto de CONEXIÓN, puede diferir)
                val apk = WatchInstaller.extractWearApk(this)
                log.append(WatchInstaller.runAdb(this, listOf("connect", host))).append("\n")
                if (apk != null) {
                    val args = listOf("-s", host, "install", "-r", apk.absolutePath)
                    var res = WatchInstaller.runAdb(this, args)
                    log.append(res)
                    // Auto-reparación: si hay una versión con firma distinta,
                    // desinstalar e instalar limpio (también ocurre al migrar
                    // de build de prueba a release).
                    if (res.contains("UPDATE_INCOMPATIBLE") || res.contains("INSTALL_FAILED_VERSION_DOWNGRADE")) {
                        log.append("\n").append(WatchInstaller.runAdb(this, listOf("-s", host, "uninstall", "com.emjapps.tensio")))
                        res = WatchInstaller.runAdb(this, args)
                        log.append("\n").append(res)
                    }
                } else {
                    log.append(getString(R.string.watch_extract_fail))
                }
                val ok = log.contains("Success")
                if (ok) {
                    // Permisos de alerta vía adb: sin POST_NOTIFICATIONS,
                    // Android 13+ descarta la notificación y el full-screen
                    // intent que despierta la pantalla nunca se dispara
                    log.append("\n--- permisos de alerta ---\n")
                    log.append(
                        WatchInstaller.runAdb(
                            this,
                            listOf("-s", host, "shell", "pm", "grant", "com.emjapps.tensio",
                                "android.permission.POST_NOTIFICATIONS")
                        )
                    ).append("\n")
                    log.append(
                        WatchInstaller.runAdb(
                            this,
                            listOf("-s", host, "shell", "cmd", "appops", "set", "com.emjapps.tensio",
                                "USE_FULL_SCREEN_INTENT", "allow")
                        )
                    ).append("\n")
                    // Prueba de encendido: lanza la actividad de alerta y
                    // comprueba si la pantalla queda despierta
                    log.append(
                        WatchInstaller.runAdb(
                            this,
                            listOf("-s", host, "shell", "am", "start", "-n",
                                "com.emjapps.tensio/com.emjapps.tensio.wear.AlertWakeupActivity")
                        )
                    ).append("\n")
                    log.append(
                        WatchInstaller.runAdb(
                            this,
                            listOf("-s", host, "shell", "sh", "-c", "dumpsys power | grep mWakefulness")
                        )
                    ).append("\n")
                }
                runOnUiThread {
                    out.text = if (ok) {
                        getString(R.string.watch_install_ok) + "\n\n" + log.toString().takeLast(300)
                    } else {
                        log.toString().takeLast(400)
                    }
                }
            }.start()
        }
    }

    /** Guarda el APK en la carpeta Descargas del usuario. Devuelve el nombre o null. */
    private fun saveToDownloads(file: File): String? = try {
        val name = "TENSIO-Wear-v2.0.apk"
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
            }
            val uri: Uri? = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            uri?.let {
                contentResolver.openOutputStream(it)?.use { o -> file.inputStream().use { it.copyTo(o) } }
                name
            }
        } else {
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            dir.mkdirs()
            val dest = File(dir, name)
            file.copyTo(dest, overwrite = true)
            name
        }
    } catch (e: Exception) {
        null
    }

    companion object {
        private const val PATH_WEAR_HELLO = "/tensio/wear_hello"
    }
}
