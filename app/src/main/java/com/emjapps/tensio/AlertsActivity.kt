// TENSIO Battery Monitor — AlertsActivity (pestaña Alertas)
//
// Mockup premium «Smart Alerts»: próximo aviso con su estado, diez
// alertas de porcentaje (10 % …100 %, de10 en10) con interruptor por
// nivel, y sonido/vibración de los avisos. Todo se guarda en
// preferencias locales y gobierna directamente el motor (AlertEngine).
package com.emjapps.tensio

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.content.IntentFilter

class AlertsActivity : Activity() {

    private lateinit var tvNextLevel: TextView
    private lateinit var tvNextState: TextView

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alerts)

        tvNextLevel = findViewById(R.id.tv_next_level)
        tvNextState = findViewById(R.id.tv_next_state)

        BottomNav.bind(this, R.id.nav_alerts)
        buildLevelRows()
        bindMoreAlerts()
        bindFeedback()
    }

    /** Otros avisos: umbral de temperatura y conexión/desconexión. */
    private fun bindMoreAlerts() {
        val prefs = Prefs.get(this)
        val tvTemp = findViewById<TextView>(R.id.tv_alerts_temp)
        val seek = findViewById<SeekBar>(R.id.seek_alerts_temp)
        seek.progress = prefs.getInt(Prefs.TEMP_THRESHOLD_C, Prefs.DEFAULT_TEMP_C).coerceIn(35, 50)
        tvTemp.text = getString(R.string.value_temp, seek.progress)
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, value: Int, fromUser: Boolean) {
                prefs.edit().putInt(Prefs.TEMP_THRESHOLD_C, value).apply()
                tvTemp.text = getString(R.string.value_temp, value)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
        bindPrefSwitch(R.id.switch_temp, Prefs.ENABLE_TEMP, true)
        bindPrefSwitch(R.id.switch_plug, Prefs.ENABLE_PLUG, true)
        bindPrefSwitch(R.id.switch_popup, Prefs.ENABLE_POPUP, true)

        // --- Cuándo mostrar el popup: selector premium ---
        val tvWhen = findViewById<TextView>(R.id.tv_popup_when)
        fun refreshWhen() {
            val v = Prefs.get(this).getString(Prefs.POPUP_WHEN, "always") ?: "always"
            tvWhen.text = getString(
                when (v) {
                    "programmed" -> R.string.popup_when_programmed
                    "screen_off" -> R.string.popup_when_screen_off
                    "not_using" -> R.string.popup_when_not_using
                    else -> R.string.popup_when_always
                }
            )
        }
        refreshWhen()
        findViewById<View>(R.id.row_popup_when).setOnClickListener {
            val current = Prefs.get(this).getString(Prefs.POPUP_WHEN, "always") ?: "always"
            PremiumPicker.show(
                this,
                getString(R.string.popup_when_title),
                listOf(
                    PremiumPicker.Option("always", getString(R.string.popup_when_always)),
                    PremiumPicker.Option("programmed", getString(R.string.popup_when_programmed)),
                    PremiumPicker.Option("screen_off", getString(R.string.popup_when_screen_off)),
                    PremiumPicker.Option("not_using", getString(R.string.popup_when_not_using))
                ),
                current
            ) { selected ->
                Prefs.get(this).edit().putString(Prefs.POPUP_WHEN, selected).apply()
                refreshWhen()
            }
        }
        // --- Animación de carga: interruptor + estilo (6 conceptos) ---
        bindPrefSwitch(R.id.switch_anim, Prefs.CHARGE_ANIM, true)
        val tvAnimStyle = findViewById<TextView>(R.id.tv_anim_style)
        fun refreshAnimStyle() {
            val v = Prefs.get(this).getString(Prefs.CHARGE_ANIM_STYLE, "fluid") ?: "fluid"
            tvAnimStyle.text = getString(
                when (v) {
                    "ring" -> R.string.style_ring
                    "aurora" -> R.string.style_aurora
                    "battery" -> R.string.style_battery
                    "metal" -> R.string.style_metal
                    "neon" -> R.string.style_neon
                    "obsidian" -> R.string.style_obsidian
                    "hydro" -> R.string.style_hydro
                    "prismatic" -> R.string.style_prismatic
                    "eclipse" -> R.string.style_eclipse
                    else -> R.string.style_fluid
                }
            )
        }
        refreshAnimStyle()
        findViewById<View>(R.id.row_anim_style).setOnClickListener {
            val current = Prefs.get(this).getString(Prefs.CHARGE_ANIM_STYLE, "fluid") ?: "fluid"
            PremiumPicker.show(
                this,
                getString(R.string.charge_anim_style_title),
                listOf(
                    PremiumPicker.Option("fluid", getString(R.string.style_fluid)),
                    PremiumPicker.Option("ring", getString(R.string.style_ring)),
                    PremiumPicker.Option("aurora", getString(R.string.style_aurora)),
                    PremiumPicker.Option("battery", getString(R.string.style_battery)),
                    PremiumPicker.Option("metal", getString(R.string.style_metal)),
                    PremiumPicker.Option("neon", getString(R.string.style_neon)),
                    PremiumPicker.Option("obsidian", getString(R.string.style_obsidian)),
                    PremiumPicker.Option("hydro", getString(R.string.style_hydro)),
                    PremiumPicker.Option("prismatic", getString(R.string.style_prismatic)),
                    PremiumPicker.Option("eclipse", getString(R.string.style_eclipse))
                ),
                current
            ) { selected ->
                Prefs.get(this).edit().putString(Prefs.CHARGE_ANIM_STYLE, selected).apply()
                refreshAnimStyle()
                // Vista previa del estilo elegido (5 s)
                ChargeAnimation.preview(this, selected)
            }
        }

        // --- La animación se cierra: 30 s / 1 min / solo al tocarla ---
        val tvClose = findViewById<TextView>(R.id.tv_close_mode)
        fun refreshClose() {
            tvClose.text = getString(
                when (Prefs.get(this).getString(Prefs.CHARGE_CLOSE, "30s") ?: "30s") {
                    "1min" -> R.string.close_mode_1min
                    "always" -> R.string.close_mode_always
                    else -> R.string.close_mode_30s
                }
            )
        }
        refreshClose()
        findViewById<View>(R.id.row_close_mode).setOnClickListener {
            val current = Prefs.get(this).getString(Prefs.CHARGE_CLOSE, "30s") ?: "30s"
            PremiumPicker.show(
                this,
                getString(R.string.close_mode_title),
                listOf(
                    PremiumPicker.Option("30s", getString(R.string.close_mode_30s)),
                    PremiumPicker.Option("1min", getString(R.string.close_mode_1min)),
                    PremiumPicker.Option("always", getString(R.string.close_mode_always))
                ),
                current
            ) { selected ->
                Prefs.get(this).edit().putString(Prefs.CHARGE_CLOSE, selected).apply()
                refreshClose()
            }
        }

        // --- Notificaciones del reloj: paquete Clásico / Signature ---
        val tvWatchStyle = findViewById<TextView>(R.id.tv_watch_alert_style)
        fun refreshWatchStyle() {
            tvWatchStyle.text = getString(
                if (Prefs.get(this).getString(Prefs.WATCH_ALERT_STYLE, "classic") == "signature")
                    R.string.watch_alert_style_signature
                else R.string.watch_alert_style_classic
            )
        }
        refreshWatchStyle()
        findViewById<View>(R.id.row_watch_alert_style).setOnClickListener {
            val current = Prefs.get(this).getString(Prefs.WATCH_ALERT_STYLE, "classic") ?: "classic"
            PremiumPicker.show(
                this,
                getString(R.string.watch_alert_style_title),
                listOf(
                    PremiumPicker.Option("classic", getString(R.string.watch_alert_style_classic)),
                    PremiumPicker.Option("signature", getString(R.string.watch_alert_style_signature))
                ),
                current
            ) { selected ->
                Prefs.get(this).edit().putString(Prefs.WATCH_ALERT_STYLE, selected).apply()
                refreshWatchStyle()
                WatchSync.pushNow(this) // sincroniza el estilo al reloj al instante
            }
        }
        bindPrefSwitch(R.id.switch_unplug, Prefs.ENABLE_UNPLUG, true)
    }

    private fun bindPrefSwitch(id: Int, key: String, def: Boolean) {
        val sw = findViewById<Switch>(id)
        sw.isChecked = Prefs.get(this).getBoolean(key, def)
        sw.setOnCheckedChangeListener { _, checked ->
            Prefs.get(this).edit().putBoolean(key, checked).apply()
        }
    }

    override fun onResume() {
        super.onResume()
        if (LocaleHelper.code(this) != resources.configuration.locales[0].language) {
            recreate()
            return
        }
        refreshNext()
    }

    /** Diez filas: 10 %, 20 %, … 100 % (encargo: «de10 en10»). */
    private fun buildLevelRows() {
        val list = findViewById<LinearLayout>(R.id.level_list)
        val inflater = LayoutInflater.from(this)
        val store = PrefsStore(Prefs.get(this))
        for (level in 10..100 step 10) {
            val row = inflater.inflate(R.layout.item_alert_level, list, false)
            row.findViewById<TextView>(R.id.tv_level_label).text = "$level%"
            val sw = row.findViewById<Switch>(R.id.switch_level)
            sw.isChecked = store.getBool(Prefs.levelKey(level), level in Prefs.DEFAULT_LEVELS)
            sw.setOnCheckedChangeListener { _, checked ->
                store.putBool(Prefs.levelKey(level), checked)
                refreshNext()
            }
            list.addView(row)
            // Separador bajo cada porcentaje (10…90; el del100 cierra la tarjeta)
            if (level < 100) addDivider(list)
        }
    }

    private fun addDivider(list: LinearLayout) {
        val divider = View(this)
        divider.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
        )
        divider.setBackgroundColor(0xFF282D30.toInt()) // opaco #282D30
        list.addView(divider)
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    /** Sonido y vibración de los avisos (afectan a los canales). */
    private fun bindFeedback() {
        val prefs = Prefs.get(this)
        val sound = findViewById<Switch>(R.id.switch_sound)
        val vibrate = findViewById<Switch>(R.id.switch_vibrate)
        sound.isChecked = prefs.getBoolean(Prefs.ALERT_SOUND, true)
        vibrate.isChecked = prefs.getBoolean(Prefs.ALERT_VIBRATE, false)

        val apply = {
            prefs.edit()
                .putBoolean(Prefs.ALERT_SOUND, sound.isChecked)
                .putBoolean(Prefs.ALERT_VIBRATE, vibrate.isChecked)
                .apply()
            NotificationHelper.applyFeedback(this)
            Unit
        }
        sound.setOnCheckedChangeListener { _, _ -> apply() }
        vibrate.setOnCheckedChangeListener { _, _ -> apply() }
    }

    /** «Próximo aviso /85% / Activo» según niveles y dirección. */
    private fun refreshNext() {
        val sticky = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val snap = sticky?.let { BatterySnapshot.from(it) }
        val charging = (snap?.plugged ?: 0) != 0
        val store = PrefsStore(Prefs.get(this))
        val next = snap?.let {
            SessionTracker.nextLevel(it.percent, charging) { lvl ->
                store.getBool(Prefs.levelKey(lvl), lvl in Prefs.DEFAULT_LEVELS)
            }
        }
        tvNextLevel.text = next?.let { getString(R.string.next_alert_value, it) }
            ?: getString(R.string.next_alert_none)
        tvNextState.setText(if (next != null) R.string.alerts_active else R.string.alerts_inactive)
    }
}
