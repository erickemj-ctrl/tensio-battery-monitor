// TENSIO Battery Monitor — ChargingActivity (Charging Screen)
//
// Mockup premium «Charging Screen»: sesión en curso con pill de fuente,
// batería con halo ámbar, nivel real, ETA honesta («Estimados hasta el
// N %») y tarjeta temperatura/duración. Pantalla de detalle con botón
// atrás; se abre tocando la batería del home. Datos locales y reales.
package com.emjapps.tensio

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.util.Locale

class ChargingActivity : Activity() {

    private var lastPercent = -1
    private var lastPlugged = 0
    private var lastTempTenths = -1

    private lateinit var batteryView: BatteryView
    private lateinit var tvPercent: TextView
    private lateinit var tvTitle: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var pillDot: View
    private lateinit var tvSource: TextView
    private lateinit var tvEta: TextView
    private lateinit var tvEtaLabel: TextView
    private lateinit var tvTemp: TextView
    private lateinit var tvDuration: TextView
    private lateinit var tvNext: TextView
    private lateinit var tvNextState: TextView
    private lateinit var tvSession: TextView

    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() { refreshDynamic(); handler.postDelayed(this, 30_000L) }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == Intent.ACTION_BATTERY_CHANGED) render(intent)
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_charging)

        batteryView = findViewById(R.id.battery_view_c)
        batteryView.setStyle(
            Prefs.get(this).getString(Prefs.BATTERY_STYLE, "classic") ?: "classic"
        )
        tvPercent = findViewById(R.id.tv_charge_percent)
        tvTitle = findViewById(R.id.tv_charging_title)
        tvSubtitle = findViewById(R.id.tv_charging_subtitle)
        pillDot = findViewById(R.id.pill_dot_c)
        tvSource = findViewById(R.id.tv_charge_source)
        tvEta = findViewById(R.id.tv_charge_eta)
        tvEtaLabel = findViewById(R.id.tv_charge_eta_label)
        tvTemp = findViewById(R.id.tv_charge_temp)
        tvDuration = findViewById(R.id.tv_charge_duration)
        tvNext = findViewById(R.id.tv_charge_next)
        tvNextState = findViewById(R.id.tv_charge_next_state)
        tvSession = findViewById(R.id.tv_charge_session)

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<View>(R.id.card_charge_temp).setOnClickListener {
            startActivity(Intent(this, TemperatureActivity::class.java))
        }
        // Campanas de la escala de alertas → pestaña Alertas
        batteryView.onBellClick = { startActivity(Intent(this, AlertsActivity::class.java)) }
        findViewById<View>(R.id.btn_charge_detail).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    override fun onStart() {
        super.onStart()
        val sticky = ContextCompat.registerReceiver(
            this, batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        sticky?.let { render(it) }
        handler.postDelayed(ticker, 1_000L)
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(batteryReceiver)
        handler.removeCallbacks(ticker)
    }

    private fun render(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else -1
        lastPercent = percent
        lastPlugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        lastTempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, 0)
        val charging = lastPlugged != 0
        val full = status == BatteryManager.BATTERY_STATUS_FULL || percent == 100

        // Título honesto según el estado real de la sesión
        when {
            charging && !full -> {
                tvTitle.setText(R.string.charging_title)
                tvSubtitle.setText(R.string.charging_subtitle)
            }
            full -> {
                tvTitle.setText(R.string.status_full)
                tvSubtitle.setText(R.string.charging_subtitle)
            }
            else -> {
                tvTitle.setText(R.string.status_discharging)
                tvSubtitle.setText(R.string.charging_subtitle_off)
            }
        }

        batteryView.setLevel(percent, charging, full)
        batteryView.contentDescription = when {
            percent < 0 -> getString(R.string.cd_battery_idle, "—")
            full -> getString(R.string.cd_battery_full, percent.toString())
            charging -> getString(R.string.cd_battery_charging, percent.toString())
            else -> getString(R.string.cd_battery_idle, percent.toString())
        }
        tvPercent.text = if (percent >= 0) "$percent%" else "—"

        // Pill de fuente (mockup: «USB conectado»)
        if (lastPlugged != 0) {
            val short = when {
                lastPlugged and BatteryManager.BATTERY_PLUGGED_AC != 0 -> getString(R.string.source_ac)
                lastPlugged and BatteryManager.BATTERY_PLUGGED_USB != 0 -> getString(R.string.source_usb)
                lastPlugged and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 -> getString(R.string.source_wireless)
                else -> getString(R.string.source_dock)
            }
            tvSource.text = getString(R.string.source_connected, short)
        } else {
            tvSource.text = getString(R.string.source_none)
        }

        tvTemp.text = if (lastTempTenths > 0)
            String.format(Locale.getDefault(), "%.1f °C", lastTempTenths / 10.0) else "—"
        refreshDynamic()
    }

    private fun refreshDynamic() {
        // ETA: «Estimados hasta el N %» (solo con ritmo observable)
        val p = Prefs.get(this)
        val enabledLevels = (10..100 step 10).filter {
            p.getBoolean(Prefs.levelKey(it), it in Prefs.DEFAULT_LEVELS)
        }
        val enabled: (Int) -> Boolean = { lvl ->
            p.getBoolean(Prefs.levelKey(lvl), lvl in Prefs.DEFAULT_LEVELS)
        }
        val charging = lastPlugged != 0
        val next = SessionTracker.nextLevel(lastPercent, charging, enabled)
        val target = next ?: 100

        // Escala de alertas junto a la batería (marcas + campanas)
        batteryView.setAlertMarks(enabledLevels, next)

        val eta = if (charging && lastPercent in 0..99) {
            SessionTracker.computeEtaMinutes(
                SessionTracker.etaSamples(this), target, System.currentTimeMillis()
            )
        } else null
        if (eta != null) {
            tvEta.text = getString(R.string.eta_minutes, eta)
            tvEtaLabel.text = getString(R.string.charging_eta, target)
            tvEta.visibility = View.VISIBLE
            tvEtaLabel.visibility = View.VISIBLE
        } else {
            tvEta.visibility = View.GONE
            tvEtaLabel.visibility = View.GONE
        }

        // Próximo aviso y estado
        tvNext.text = next?.let { getString(R.string.next_alert_value, it) }
            ?: getString(R.string.next_alert_none)
        tvNextState.setText(if (next != null) R.string.alerts_active else R.string.alerts_inactive)

        // Duración y puntos de la sesión
        val session = SessionTracker.currentSession(this, lastPercent)
        tvDuration.text = if (session != null)
            getString(R.string.eta_minutes, session.minutes)
        else "—"
        tvSession.text = if (session != null)
            getString(R.string.session_value, session.minutes, session.points)
        else "—"
    }
}
