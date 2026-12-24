// TENSIO — pantalla «Reloj» (companion Wear OS)
// Estado de conexión con el reloj, sincronización manual de la batería
// y guía honesta de instalación de la esfera en el reloj.
package com.emjapps.tensio

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast

class WatchActivity : Activity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_watch)

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }

        // Estado de conexión con el reloj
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
    }
}
