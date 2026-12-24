// TENSIO Battery Monitor — SettingsActivity (Ajustes)
//
// Umbral de temperatura, avisos de conexión/desconexión, idioma de la
// app (ES/EN), estilo del inicio (Anillo/Batería) y privacidad.
// Los avisos de porcentaje (10..100 de10 en10) y sonido/vibración
// viven en la pestaña Alertas.
package com.emjapps.tensio

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.graphics.Color
import androidx.core.content.ContextCompat

class SettingsActivity : Activity() {

    private lateinit var store: StateStore
    private lateinit var tvTempVal: TextView

    // F3: idioma propio de la app (ES/EN) sin tocar el sistema
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        store = PrefsStore(Prefs.get(this))

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }

        // --- Umbral de temperatura ---
        tvTempVal = findViewById(R.id.tv_temp_value)
        val seekTemp: SeekBar = findViewById(R.id.seek_temp)
        seekTemp.progress = store
            .getInt(Prefs.TEMP_THRESHOLD_C, Prefs.DEFAULT_TEMP_C).coerceIn(TEMP_MIN, TEMP_MAX)
        tvTempVal.text = getString(R.string.value_temp, seekTemp.progress)
        seekTemp.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, value: Int, fromUser: Boolean) {
                store.putInt(Prefs.TEMP_THRESHOLD_C, value)
                tvTempVal.text = getString(R.string.value_temp, value)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        // --- Avisos de conexión/desconexión y temperatura ---
        bindSwitch(R.id.switch_plug, Prefs.ENABLE_PLUG, true)
        bindSwitch(R.id.switch_unplug, Prefs.ENABLE_UNPLUG, true)
        bindSwitch(R.id.switch_temp, Prefs.ENABLE_TEMP, true)

        // --- Idioma de la app (ES/EN) ---
        val langEs = findViewById<TextView>(R.id.btn_lang_es)
        val langEn = findViewById<TextView>(R.id.btn_lang_en)
        fun paintLanguage() {
            val selected = LocaleHelper.code(this)
            if (selected == "es") paintChip(langEs, langEn) else paintChip(langEn, langEs)
        }
        paintLanguage()
        val onLang: (String) -> Unit = { code ->
            Prefs.get(this).edit().putString(Prefs.APP_LANGUAGE, code).apply()
            recreate() // aplica el nuevo idioma vía attachBaseContext
        }
        langEs.setOnClickListener { onLang("es") }
        langEn.setOnClickListener { onLang("en") }

        // --- Estilo del home: Anillo / Batería ---
        val styleRing = findViewById<TextView>(R.id.btn_style_ring)
        val styleBattery = findViewById<TextView>(R.id.btn_style_battery)
        fun paintStyle() {
            val sel = Prefs.get(this).getString(Prefs.HOME_STYLE, "ring")
            if (sel == "battery") paintChip(styleBattery, styleRing)
            else paintChip(styleRing, styleBattery)
        }
        paintStyle()
        val onStyle: (String) -> Unit = { style ->
            Prefs.get(this).edit().putString(Prefs.HOME_STYLE, style).apply()
            paintStyle() // el home lo aplica en onResume
        }
        styleRing.setOnClickListener { onStyle("ring") }
        styleBattery.setOnClickListener { onStyle("battery") }

        // --- Privacidad (movida desde el home) ---
        findViewById<TextView>(R.id.btn_privacy).setOnClickListener {
            android.app.AlertDialog.Builder(this)
                .setTitle(R.string.privacy_title)
                .setMessage(R.string.privacy_text)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }

    private fun bindSwitch(id: Int, key: String, def: Boolean) {
        val sw = findViewById<Switch>(id)
        sw.isChecked = store.getBool(key, def)
        sw.setOnCheckedChangeListener { _, checked -> store.putBool(key, checked) }
    }

    /** Pinta un chip como seleccionado y el otro como disponible. */
    private fun paintChip(on: TextView, off: TextView) {
        on.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_selected)
        on.setTextColor(Color.WHITE)
        off.background = ContextCompat.getDrawable(this, R.drawable.bg_button)
        off.setTextColor(getColor(R.color.aurora_muted))
    }

    private companion object {
        const val TEMP_MIN = 35
        const val TEMP_MAX = 50
    }
}
