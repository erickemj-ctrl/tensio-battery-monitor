// TENSIO Battery Monitor — TemperatureActivity (Temperatura)
//
// Mockup premium «Temperatura»: dial con la lectura actual, evolución
// de temperatura de la sesión (gráfica de línea) y alerta de
// temperatura con su umbral (informativa). Detalle con botón atrás;
// se abre tocando la tarjeta de temperatura del home. Datos reales de
// las muestras locales.
package com.emjapps.tensio

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.view.View
import android.widget.Switch
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TemperatureActivity : Activity() {

    private lateinit var tvBig: TextView
    private lateinit var chart: LineChartView
    private lateinit var dial: TempDialView
    private lateinit var tvThreshold: TextView
    private lateinit var tvPeak: TextView
    private var lastTempTenths = -1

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
        setContentView(R.layout.activity_temperature)

        tvBig = findViewById(R.id.tv_temp_big)
        chart = findViewById(R.id.temp_chart)
        dial = findViewById(R.id.temp_dial)
        tvThreshold = findViewById(R.id.tv_temp_threshold)
        tvPeak = findViewById(R.id.tv_temp_peak)

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }

        // Alerta de temperatura (misma preferencia que Alertas)
        val sw = findViewById<Switch>(R.id.switch_temp_alert)
        val prefs = Prefs.get(this)
        sw.isChecked = prefs.getBoolean(Prefs.ENABLE_TEMP, true)
        sw.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(Prefs.ENABLE_TEMP, checked).apply()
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
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(batteryReceiver)
    }

    override fun onResume() {
        super.onResume()
        if (LocaleHelper.code(this) != resources.configuration.locales[0].language) {
            recreate()
            return
        }
        refreshChart()
    }

    private fun render(intent: Intent) {
        lastTempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
        tvBig.text = if (lastTempTenths > 0)
            String.format(Locale.getDefault(), "%.1f°", lastTempTenths / 10.0) else "—"
        refreshChart()
    }

    private fun refreshChart() {
        val samples = SessionTracker.tempSamples(this)
            .filter { it.second > 0 }
            .map { LineChartView.Point(it.first, it.second) }
        chart.setData(samples)
        val threshold = Prefs.get(this).getInt(Prefs.TEMP_THRESHOLD_C, Prefs.DEFAULT_TEMP_C)
        tvThreshold.text = getString(R.string.temp_alert_threshold, threshold)
        // Dial animado: ratio real temperatura/umbral + pico marcado
        if (lastTempTenths > 0 && threshold > 0) {
            dial.setRatio((lastTempTenths / 10f) / threshold)
        }
        val peak = samples.maxByOrNull { it.tenths }
        if (peak != null && threshold > 0) {
            dial.setPeak((peak.tenths / 10f) / threshold)
            tvPeak.text = getString(
                R.string.temp_peak,
                String.format(Locale.getDefault(), "%.1f°", peak.tenths / 10.0),
                SimpleDateFormat("H:mm", Locale.getDefault()).format(Date(peak.timeMs))
            )
            tvPeak.visibility = View.VISIBLE
        } else {
            dial.setPeak(null)
            tvPeak.visibility = View.GONE
        }
    }
}
