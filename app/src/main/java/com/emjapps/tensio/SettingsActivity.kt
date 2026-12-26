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
            UiSounds.toggle(this, checked) // antes: al activarlo aún no está el silencio
            store.putBool(Prefs.NIGHT_MODE, checked)
            NotificationHelper.applyFeedback(this)
        }

        // --- Aviso por voz: MP3 del kit de voces ---
        val voice = findViewById<Switch>(R.id.switch_voice)
        voice.isChecked = store.getBool(Prefs.VOICE_ENABLED, false)
        voice.setOnCheckedChangeListener { _, checked ->
            UiSounds.toggle(this, checked)
            store.putBool(Prefs.VOICE_ENABLED, checked)
            if (checked) {
                // demostración: el saludo elegido
                val greeting = Prefs.get(this).getString(Prefs.GREETING, "intro") ?: "intro"
                VoicePlayer.play(this, greeting)
            } else VoicePlayer.stop()
        }

        // --- Idioma: selector premium ES/EN ---
        findViewById<View>(R.id.row_language).setOnClickListener {
            PremiumPicker.show(
                this,
                getString(R.string.settings_language),
                listOf(
                    PremiumPicker.Option("es", getString(R.string.lang_es)),
                    PremiumPicker.Option("en", getString(R.string.lang_en))
                ),
                Prefs.get(this).getString(Prefs.APP_LANGUAGE, LocaleHelper.code(this))
                    ?: LocaleHelper.code(this)
            ) { key ->
                Prefs.get(this).edit().putString(Prefs.APP_LANGUAGE, key).apply()
                recreate()
            }
        }

        // --- Tipo de voz: selector moderno Sarah (Femenina) / James (Masculina) ---
        val tvVoiceValue = findViewById<TextView>(R.id.tv_voice_value)
        val cardFemale = findViewById<View>(R.id.card_voice_female)
        val cardMale = findViewById<View>(R.id.card_voice_male)
        val stateFemale = findViewById<TextView>(R.id.tv_voice_female_state)
        val stateMale = findViewById<TextView>(R.id.tv_voice_male_state)

        fun refreshVoiceValue() {
            val male = Prefs.get(this).getString(Prefs.VOICE_GENDER, "female") == "male"
            tvVoiceValue.setText(if (male) R.string.voice_male else R.string.voice_female)
            cardFemale.setBackgroundResource(
                if (male) R.drawable.bg_voice_card else R.drawable.bg_voice_card_sel
            )
            cardMale.setBackgroundResource(
                if (male) R.drawable.bg_voice_card_sel else R.drawable.bg_voice_card
            )
            stateFemale.visibility = if (male) View.INVISIBLE else View.VISIBLE
            stateMale.visibility = if (male) View.VISIBLE else View.INVISIBLE
        }

        fun selectVoice(gender: String) {
            UiSounds.play(this, "confirm")
            Prefs.get(this).edit().putString(Prefs.VOICE_GENDER, gender).putBoolean(Prefs.VOICE_CHOSEN, true).apply()
            refreshVoiceValue()
            // Muestra de la voz elegida (intro del kit)
            VoicePlayer.play(this, "intro", gender)
        }

        refreshVoiceValue()
        cardFemale.setOnClickListener { selectVoice("female") }
        cardMale.setOnClickListener { selectVoice("male") }
        findViewById<View>(R.id.btn_voice_female_test).setOnClickListener {
            VoicePlayer.play(this, "welcome", "female")
        }
        findViewById<View>(R.id.btn_voice_male_test).setOnClickListener {
            VoicePlayer.play(this, "welcome", "male")
        }

        // --- Saludo al conectar: elegir UNO de los tres ---
        val chipIntro = findViewById<TextView>(R.id.chip_greeting_intro)
        val chipWelcome = findViewById<TextView>(R.id.chip_greeting_welcome)
        val chipNone = findViewById<TextView>(R.id.chip_greeting_none)

        fun refreshGreeting() {
            val selected = Prefs.get(this).getString(Prefs.GREETING, "intro") ?: "intro"
            val chips = mapOf(
                chipIntro to "intro",
                chipWelcome to "welcome",
                chipNone to "none"
            )
            chips.forEach { (chip, key) ->
                val on = key == selected
                chip.setBackgroundResource(
                    if (on) R.drawable.bg_period_active else R.drawable.bg_button
                )
                chip.setTextColor(getColor(
                    if (on) R.color.text_primary else R.color.battery_text_muted))
            }
        }

        fun selectGreeting(key: String) {
            UiSounds.play(this, "confirm")
            Prefs.get(this).edit().putString(Prefs.GREETING, key).apply()
            refreshGreeting()
            // Muestra del saludo elegido («Ninguno» no suena)
            if (key != "none") VoicePlayer.play(this, key)
            else VoicePlayer.stop()
        }

        refreshGreeting()
        chipIntro.setOnClickListener { selectGreeting("intro") }
        chipWelcome.setOnClickListener { selectGreeting("welcome") }
        chipNone.setOnClickListener { selectGreeting("none") }

        // --- Widgets / estilos de indicador: 4 estilos del kit ---
        findViewById<View>(R.id.row_widgets).setOnClickListener {
            PremiumPicker.show(
                this,
                getString(R.string.row_widgets),
                listOf(
                    PremiumPicker.Option(
                        "ring", getString(R.string.style_ring),
                        getString(R.string.opt_home_ring), R.drawable.ic_widget
                    ),
                    PremiumPicker.Option(
                        "battery", getString(R.string.style_battery),
                        getString(R.string.opt_home_battery), R.drawable.ic_bolt
                    ),
                    PremiumPicker.Option(
                        "capsule", getString(R.string.style_capsule),
                        getString(R.string.opt_home_capsule), R.drawable.ic_sliders
                    ),
                    PremiumPicker.Option(
                        "circle", getString(R.string.style_circle),
                        getString(R.string.opt_home_circle), R.drawable.ic_temperature
                    )
                ),
                Prefs.get(this).getString(Prefs.HOME_STYLE, "ring") ?: "ring"
            ) { key ->
                Prefs.get(this).edit().putString(Prefs.HOME_STYLE, key).apply()
            }
        }

        // --- Estilos del anillo y la batería (animaciones) ---
        val tvRingStyle = findViewById<TextView>(R.id.tv_ring_style_value)
        val tvBatteryStyle = findViewById<TextView>(R.id.tv_battery_style_value)

        fun refreshStyleValues() {
            val ring = Prefs.get(this).getString(Prefs.RING_STYLE, "classic") ?: "classic"
            val batt = Prefs.get(this).getString(Prefs.BATTERY_STYLE, "classic") ?: "classic"
            tvRingStyle.setText(
                when (ring) {
                    "neon" -> R.string.style_neon
                    "segments" -> R.string.style_segments
                    "fluid" -> R.string.style_fluid
                    else -> R.string.style_classic
                }
            )
            tvBatteryStyle.setText(
                if (batt == "fluid") R.string.style_fluid else R.string.style_classic
            )
        }
        refreshStyleValues()

        findViewById<View>(R.id.row_ring_style).setOnClickListener {
            PremiumPicker.show(
                this,
                getString(R.string.ring_style_title),
                listOf(
                    PremiumPicker.Option(
                        "classic", getString(R.string.style_classic),
                        getString(R.string.opt_classic_arc)
                    ),
                    PremiumPicker.Option(
                        "neon", getString(R.string.style_neon),
                        getString(R.string.opt_neon_arc)
                    ),
                    PremiumPicker.Option(
                        "segments", getString(R.string.style_segments),
                        getString(R.string.opt_segments_arc)
                    ),
                    PremiumPicker.Option(
                        "fluid", getString(R.string.style_fluid),
                        getString(R.string.opt_fluid_arc)
                    )
                ),
                Prefs.get(this).getString(Prefs.RING_STYLE, "classic") ?: "classic"
            ) { key ->
                Prefs.get(this).edit().putString(Prefs.RING_STYLE, key).apply()
                refreshStyleValues()
            }
        }

        findViewById<View>(R.id.row_battery_style).setOnClickListener {
            PremiumPicker.show(
                this,
                getString(R.string.battery_style_title),
                listOf(
                    PremiumPicker.Option(
                        "classic", getString(R.string.style_classic),
                        getString(R.string.opt_classic_fill)
                    ),
                    PremiumPicker.Option(
                        "fluid", getString(R.string.style_fluid),
                        getString(R.string.opt_fluid_fill)
                    )
                ),
                Prefs.get(this).getString(Prefs.BATTERY_STYLE, "classic") ?: "classic"
            ) { key ->
                Prefs.get(this).edit().putString(Prefs.BATTERY_STYLE, key).apply()
                refreshStyleValues()
            }
        }

        // --- Widgets de inicio: galería + cómo añadirlos ---
        findViewById<View>(R.id.row_widgets_add).setOnClickListener {
            startActivity(Intent(this, WidgetsActivity::class.java))
        }

        // --- Sonidos y vibración: probador local ---
        findViewById<View>(R.id.row_sounds).setOnClickListener {
            startActivity(Intent(this, SoundsActivity::class.java))
        }

        // --- Estilo de sonido: variantes del TENSIO_SOUND_KIT ---
        refreshSoundThemeValue()
        findViewById<View>(R.id.row_sound_theme).setOnClickListener {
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
                UiSounds.play(this, "confirm")
                refreshSoundThemeValue()
            }
        }

        // --- Fondos Super AMOLED (galería + aplicar) ---
        findViewById<View>(R.id.row_wallpapers).setOnClickListener {
            startActivity(Intent(this, WallpapersActivity::class.java))
        }

        // --- Reloj (Wear OS) ---
        findViewById<View>(R.id.row_watch).setOnClickListener {
            startActivity(Intent(this, WatchActivity::class.java))
        }

        // --- Apoya el proyecto (Ko-fi) ---
        findViewById<View>(R.id.row_support).setOnClickListener {
            startActivity(
                Intent(Intent.ACTION_VIEW, android.net.Uri.parse(getString(R.string.support_url)))
            )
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

        // --- Acerca de: pantalla premium (identidad + EMJ Apps) ---
        findViewById<View>(R.id.row_about).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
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

    private fun refreshSoundThemeValue() {
        val theme = Prefs.get(this).getString(Prefs.SOUND_THEME, "classic") ?: "classic"
        findViewById<TextView>(R.id.tv_sound_theme_value).setText(
            when (theme) {
                "alerta" -> R.string.theme_alerta
                "futuristic" -> R.string.theme_futuristic
                "soft" -> R.string.theme_soft
                else -> R.string.theme_classic
            }
        )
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
