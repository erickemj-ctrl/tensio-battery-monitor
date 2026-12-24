// TENSIO Battery Monitor — SettingsActivity (Configuración)
//
// Mockup premium «Configuración»: Preferencias (Idioma, Modo nocturno,
// Aviso por voz, Widgets/estilos de batería), Datos y privacidad
// (Exportar historial CSV, Borrar historial, Privacidad) y Acerca de.
// La navegación es por pestañas (barra inferior), sin botón atrás.
package com.emjapps.tensio

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsActivity : Activity() {

    private lateinit var store: StateStore

    // F3: idioma propio de la app (ES/EN) sin tocar el sistema
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        store = PrefsStore(Prefs.get(this))

        BottomNav.bind(this, R.id.nav_settings)
        refreshLanguageValue()

        // --- Modo nocturno: alertas silenciosas ---
        val night = findViewById<Switch>(R.id.switch_night)
        night.isChecked = store.getBool(Prefs.NIGHT_MODE, true)
        night.setOnCheckedChangeListener { _, checked ->
            store.putBool(Prefs.NIGHT_MODE, checked)
            NotificationHelper.applyFeedback(this)
        }

        // --- Aviso por voz: MP3 del kit de voces ---
        val voice = findViewById<Switch>(R.id.switch_voice)
        voice.isChecked = store.getBool(Prefs.VOICE_ENABLED, false)
        voice.setOnCheckedChangeListener { _, checked ->
            store.putBool(Prefs.VOICE_ENABLED, checked)
            if (checked) VoicePlayer.play(this, "full") // demostración
            else VoicePlayer.stop()
        }

        // --- Idioma: diálogo ES/EN ---
        findViewById<View>(R.id.row_language).setOnClickListener {
            val langs = arrayOf(getString(R.string.lang_es), getString(R.string.lang_en))
            AlertDialog.Builder(this)
                .setTitle(R.string.settings_language)
                .setItems(langs) { _, which ->
                    Prefs.get(this).edit()
                        .putString(Prefs.APP_LANGUAGE, if (which == 0) "es" else "en")
                        .apply()
                    recreate()
                }
                .show()
        }

        // --- Tipo de voz: Femenina / Masculina ---
        val tvVoiceValue = findViewById<TextView>(R.id.tv_voice_value)
        fun refreshVoiceValue() {
            val male = Prefs.get(this).getString(Prefs.VOICE_GENDER, "female") == "male"
            tvVoiceValue.setText(if (male) R.string.voice_male else R.string.voice_female)
        }
        refreshVoiceValue()
        findViewById<View>(R.id.row_voice_type).setOnClickListener {
            val genders = arrayOf(getString(R.string.voice_female), getString(R.string.voice_male))
            AlertDialog.Builder(this)
                .setTitle(R.string.row_voice_type)
                .setItems(genders) { _, which ->
                    Prefs.get(this).edit()
                        .putString(Prefs.VOICE_GENDER, if (which == 0) "female" else "male")
                        .apply()
                    refreshVoiceValue()
                    // Muestra de la voz elegida
                    if (Prefs.get(this).getBoolean(Prefs.VOICE_ENABLED, false)) {
                        VoicePlayer.play(this, "full")
                    }
                }
                .show()
        }

        // --- Widgets / estilos de batería: Anillo o Batería ---
        findViewById<View>(R.id.row_widgets).setOnClickListener {
            val styles = arrayOf(getString(R.string.style_ring), getString(R.string.style_battery))
            AlertDialog.Builder(this)
                .setTitle(R.string.row_widgets)
                .setItems(styles) { _, which ->
                    Prefs.get(this).edit()
                        .putString(Prefs.HOME_STYLE, if (which == 0) "ring" else "battery")
                        .apply()
                    Toast.makeText(this, styles[which], Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        // --- Exportar historial (CSV local + compartir) ---
        findViewById<View>(R.id.row_export).setOnClickListener { exportHistory() }

        // --- Borrar historial (confirmación) ---
        findViewById<View>(R.id.row_delete).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_msg)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    Prefs.get(this).edit().remove(Prefs.HISTORY).apply()
                    Toast.makeText(this, R.string.delete_done, Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }

        // --- Privacidad ---
        findViewById<View>(R.id.row_privacy).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.privacy_title)
                .setMessage(R.string.privacy_text)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }

        // --- Acerca de ---
        findViewById<View>(R.id.row_about).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.row_about)
                .setMessage(R.string.about_text)
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        if (LocaleHelper.code(this) != resources.configuration.locales[0].language) {
            recreate()
            return
        }
        refreshLanguageValue()
    }

    private fun refreshLanguageValue() {
        findViewById<TextView>(R.id.tv_language_value).text =
            if (LocaleHelper.code(this) == "en") getString(R.string.lang_en)
            else getString(R.string.lang_es)
    }

    /** Exporta las sesiones a CSV en almacenamiento privado-externo. */
    private fun exportHistory() {
        val entries = SessionTracker.history(this)
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val csv = StringBuilder("fecha_inicio,duracion_min,inicio_pct,fin_pct,temp_c\n")
        for (e in entries) {
            val temp = if (e.tempTenths > 0)
                String.format(Locale.US, "%.1f", e.tempTenths / 10.0) else ""
            csv.append("${fmt.format(Date(e.startMs))},${e.minutes},${e.startPct},${e.endPct},$temp\n")
        }
        val dir = getExternalFilesDir(android.os.Environment.DIRECTORY_DOCUMENTS)
        val file = File(dir, "tensio_history.csv")
        runCatching {
            file.writeText(csv.toString())
            AlertDialog.Builder(this)
                .setTitle(R.string.export_done)
                .setMessage(file.absolutePath)
                .setPositiveButton(R.string.share) { _, _ -> shareCsv(file) }
                .setNegativeButton(android.R.string.ok, null)
                .show()
        }.onFailure {
            Toast.makeText(this, R.string.soon, Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareCsv(file: File) {
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(share, getString(R.string.share)))
    }
}
