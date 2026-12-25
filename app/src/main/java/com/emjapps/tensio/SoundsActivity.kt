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

        // --- Estilo de sonido: 4 variantes del TENSIO_SOUND_KIT ---
        val btnTheme = findViewById<TextView>(R.id.btn_sound_theme)
        fun refreshTheme() {
            val theme = Prefs.get(this).getString(Prefs.SOUND_THEME, "classic") ?: "classic"
            val name = getString(
                when (theme) {
                    "alerta" -> R.string.theme_alerta
                    "futuristic" -> R.string.theme_futuristic
                    "soft" -> R.string.theme_soft
                    else -> R.string.theme_classic
                }
            )
            btnTheme.text = "${getString(R.string.sound_theme_title)}: $name"
        }
        refreshTheme()
        btnTheme.setOnClickListener {
            val current = Prefs.get(this).getString(Prefs.SOUND_THEME, "classic") ?: "classic"
            PremiumPicker.show(
                this,
                getString(R.string.sound_theme_title),
                listOf(
                    PremiumPicker.Option("classic", getString(R.string.theme_classic)),
                    PremiumPicker.Option("alerta", getString(R.string.theme_alerta)),
                    PremiumPicker.Option("futuristic", getString(R.string.theme_futuristic)),
                    PremiumPicker.Option("soft", getString(R.string.theme_soft))
                ),
                current
            ) { key ->
                Prefs.get(this).edit().putString(Prefs.SOUND_THEME, key).apply()
                UiSounds.refresh()
                recreate()
            }
        }

        val names = resources.getStringArray(R.array.sound_names)
        val list = findViewById<LinearLayout>(R.id.sounds_list)
        val inflater = LayoutInflater.from(this)
        for (i in files.indices) {
            val row = inflater.inflate(R.layout.item_sound_row, list, false)
            row.findViewById<TextView>(R.id.sound_name).text =
                names.getOrElse(i) { files[i] }
            row.findViewById<TextView>(R.id.sound_file).text =
                "${files[i]}${themeSuffix()}.ogg"
            row.findViewById<TextView>(R.id.btn_sound_play).setOnClickListener {
                UiSounds.playRaw(this, UiSounds.rawFor(this, files[i]), 0.5f, force = true)
            }
            list.addView(row)
        }
    }

    /** Sufijo de variante actual del kit ("_alerta", "_futuristic", "_soft"). */
    private fun themeSuffix(): String {
        val theme = Prefs.get(this).getString(Prefs.SOUND_THEME, "classic") ?: "classic"
        return if (theme == "classic") "" else "_$theme"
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
