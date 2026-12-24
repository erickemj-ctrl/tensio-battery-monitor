// TENSIO Battery Monitor — SoundsActivity (probador de sonidos)
//
// Muestra en local de los 14 avisos incluidos en la app
// (TENSIO_SOUND_KIT, ya copiados a res/raw): cada fila reproduce su
// sonido y hay una prueba de vibración. Es una herramienta manual de
// sonido: suena aunque el modo nocturno esté activo. Sin red.
package com.emjapps.tensio

import android.app.Activity
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView

class SoundsActivity : Activity() {

    // Orden = orden de R.array.sound_names
    private val raws = intArrayOf(
        R.raw.app_startup,
        R.raw.charge_threshold,
        R.raw.charge_complete,
        R.raw.power_connect,
        R.raw.power_disconnect,
        R.raw.thermal_warning,
        R.raw.battery_low,
        R.raw.battery_critical,
        R.raw.night_alert,
        R.raw.notification,
        R.raw.error,
        R.raw.ui_confirm,
        R.raw.ui_toggle_on,
        R.raw.ui_toggle_off
    )
    private val files = arrayOf(
        "app_startup", "charge_threshold", "charge_complete", "power_connect",
        "power_disconnect", "thermal_warning", "battery_low", "battery_critical",
        "night_alert", "notification", "error", "ui_confirm",
        "ui_toggle_on", "ui_toggle_off"
    )

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sounds)

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<TextView>(R.id.btn_vibrate_test).setOnClickListener { testVibration() }

        val names = resources.getStringArray(R.array.sound_names)
        val list = findViewById<LinearLayout>(R.id.sounds_list)
        val inflater = LayoutInflater.from(this)
        for (i in raws.indices) {
            val row = inflater.inflate(R.layout.item_sound_row, list, false)
            row.findViewById<TextView>(R.id.sound_name).text =
                names.getOrElse(i) { files[i] }
            row.findViewById<TextView>(R.id.sound_file).text = "${files[i]}.ogg"
            row.findViewById<TextView>(R.id.btn_sound_play).setOnClickListener {
                UiSounds.playRaw(this, raws[i], 0.5f, force = true)
            }
            list.addView(row)
        }
    }

    private fun testVibration() {
        runCatching {
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            @Suppress("DEPRECATION")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                vibrator.vibrate(60)
            }
        }
    }
}
