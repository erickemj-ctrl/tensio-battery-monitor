// TENSIO Battery Monitor — DataActivity (pestaña Datos)
//
// Mockup premium «Charging Insights»: selector de periodo (7/30/90
// días), tarjetas de sesiones y duración media, gráfica de barras de
// duración de carga por día/semana e incremento medio en puntos
// porcentuales. Todo calculado sobre el historial local real.
package com.emjapps.tensio

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DataActivity : Activity() {

    private lateinit var tvSessions: TextView
    private lateinit var tvSub: TextView
    private lateinit var tvAvg: TextView
    private lateinit var tvPp: TextView
    private lateinit var chart: BarChartView
    private var periodDays = 7

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data)

        tvSessions = findViewById(R.id.tv_data_sessions)
        tvSub = findViewById(R.id.tv_data_sub)
        tvAvg = findViewById(R.id.tv_data_avg)
        tvPp = findViewById(R.id.tv_data_pp)
        chart = findViewById(R.id.bar_chart)
        periodDays = Prefs.get(this).getInt(Prefs.DATA_PERIOD, 7)

        BottomNav.bind(this, R.id.nav_data)

        // Apps y salud: ciclos de carga + apps que consumen
        findViewById<View>(R.id.health_entry).setOnClickListener {
            startActivity(Intent(this, HealthActivity::class.java))
        }
        val soon = Toast.makeText(this, R.string.soon, Toast.LENGTH_SHORT)
        findViewById<View>(R.id.btn_data_calendar).setOnClickListener { soon.show() }

        findViewById<View>(R.id.period_7).setOnClickListener { setPeriod(7) }
        findViewById<View>(R.id.period_30).setOnClickListener { setPeriod(30) }
        findViewById<View>(R.id.period_90).setOnClickListener { setPeriod(90) }
    }

    override fun onResume() {
        super.onResume()
        if (LocaleHelper.code(this) != resources.configuration.locales[0].language) {
            recreate()
            return
        }
        populate()
        paintPeriod()
    }

    private fun setPeriod(days: Int) {
        periodDays = days
        Prefs.get(this).edit().putInt(Prefs.DATA_PERIOD, days).apply()
        populate()
        paintPeriod()
    }

    private fun paintPeriod() {
        val on = Color.WHITE
        val off = getColor(R.color.battery_text_muted)
        fun paint(id: Int, active: Boolean) {
            val v = findViewById<TextView>(id)
            if (active) {
                v.setBackgroundResource(R.drawable.bg_period_active)
                v.setTextColor(getColor(R.color.period_active_text))
            } else {
                v.background = null
                v.setTextColor(off)
            }
            v.setTypeface(null, if (active) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
            @Suppress("UNUSED_EXPRESSION") on
        }
        paint(R.id.period_7, periodDays == 7)
        paint(R.id.period_30, periodDays == 30)
        paint(R.id.period_90, periodDays == 90)
    }

    private fun populate() {
        val now = System.currentTimeMillis()
        val all = SessionTracker.history(this)
        val cutoff = now - periodDays * 24L * 3600_000L
        val filtered = all.filter { it.startMs >= cutoff }

        // Tarjetas
        tvSessions.text = filtered.size.toString()
        tvSub.text = getString(R.string.data_period_sub, periodDays)
        tvAvg.text = if (filtered.isEmpty()) "—"
        else getString(R.string.eta_minutes, filtered.map { it.minutes }.average().toInt())
        val pp = SessionTracker.avgPoints(filtered)
        tvPp.text = if (pp == null) "—" else getString(R.string.data_pp, pp)

        // Gráfica:7 días por día;30/90 por semanas
        val bars = if (periodDays == 7) {
            val dayFormat = SimpleDateFormat("EEEEE", Locale.getDefault())
            SessionTracker.dailyTotals(all, 7, now).map { (dayStart, minutes) ->
                BarChartView.Bar(dayFormat.format(Date(dayStart)), minutes)
            }
        } else {
            val weeks = (periodDays + 6) / 7
            SessionTracker.weeklyTotals(all, weeks, now).mapIndexed { i, (_, minutes) ->
                BarChartView.Bar(getString(R.string.data_week_label, i + 1), minutes)
            }
        }
        chart.setData(bars)
    }
}
