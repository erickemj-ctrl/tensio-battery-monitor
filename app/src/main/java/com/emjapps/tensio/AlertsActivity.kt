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
        bindFeedback()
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
        var first = true
        for (level in 10..100 step 10) {
            if (!first) {
                addDivider(list)
            }
            first = false
            val row = inflater.inflate(R.layout.item_alert_level, list, false)
            row.findViewById<TextView>(R.id.tv_level_label).text = "$level%"
            val sw = row.findViewById<Switch>(R.id.switch_level)
            sw.isChecked = store.getBool(Prefs.levelKey(level), level in Prefs.DEFAULT_LEVELS)
            sw.setOnCheckedChangeListener { _, checked ->
                store.putBool(Prefs.levelKey(level), checked)
                refreshNext()
            }
            list.addView(row)
        }
    }

    private fun addDivider(list: LinearLayout) {
        val divider = View(this)
        divider.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)
        )
        divider.setBackgroundColor(0x282D30)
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
            NotificationHelper.applyFeedback(this, sound.isChecked, vibrate.isChecked)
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
