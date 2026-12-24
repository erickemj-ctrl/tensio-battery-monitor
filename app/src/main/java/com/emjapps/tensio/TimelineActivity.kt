// TENSIO Battery Monitor — TimelineActivity (Línea de tiempo)
//
// Pantalla propia con la línea de tiempo de carga del día (sustituye
// al Gantt de Historial): barras verticales por sesión (duración real,
// +pp ganados), navegación por día y resumen (sesiones, total, carga
// ganada). Datos reales del historial local; sin datos, estado vacío
// honesto. Sin conexión, sin cuentas.
package com.emjapps.tensio

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Context
import android.os.BatteryManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TimelineActivity : Activity() {

    private lateinit var bars: SessionBarsView
    private lateinit var tvEmpty: TextView
    private lateinit var tvDay: TextView
    private lateinit var tvSessions: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvGained: TextView

    // Día seleccionado (medianoche local)
    private var dayStart: Long = todayStart()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_timeline)

        bars = findViewById(R.id.timeline_bars)
        tvEmpty = findViewById(R.id.tv_timeline_empty)
        tvDay = findViewById(R.id.tv_timeline_day)
        tvSessions = findViewById(R.id.tv_timeline_sessions)
        tvTotal = findViewById(R.id.tv_timeline_total)
        tvGained = findViewById(R.id.tv_timeline_gained)

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<View>(R.id.btn_day_prev).setOnClickListener {
            dayStart -= 24L * 3600_000L
            refresh()
        }
        findViewById<View>(R.id.btn_day_next).setOnClickListener {
            dayStart += 24L * 3600_000L
            refresh()
        }
        tvDay.setOnClickListener { openDatePicker() }
    }

    override fun onResume() {
        super.onResume()
        if (LocaleHelper.code(this) != resources.configuration.locales[0].language) {
            recreate()
            return
        }
        refresh()
    }

    private fun openDatePicker() {
        val c = Calendar.getInstance().apply { timeInMillis = dayStart }
        DatePickerDialog(
            this,
            { _, y, m, d ->
                dayStart = Calendar.getInstance()
                    .apply { set(y, m, d, 0, 0, 0); set(Calendar.MILLISECOND, 0) }
                    .timeInMillis
                refresh()
            },
            c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)
        ).apply { datePicker.maxDate = System.currentTimeMillis() }.show()
    }

    private fun refresh() {
        val dayFmt = SimpleDateFormat("EEE · d MMM yyyy", Locale.getDefault())
        tvDay.text = dayFmt.format(Date(dayStart))

        val dayEnd = dayStart + 24L * 3600_000L
        val entries = SessionTracker.history(this)
            .filter { it.startMs in dayStart until dayEnd }

        // Sesión en curso del mismo día (datos reales parciales). Solo la
        // activa: la última cerrada ya está en el historial.
        val sticky = registerReceiver(null, android.content.IntentFilter(
            android.content.Intent.ACTION_BATTERY_CHANGED
        ))
        val level = sticky?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = sticky?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else -1
        val current = SessionTracker.currentSession(this, percent)
        val all = if (current != null && current.active &&
            current.startMs in dayStart until dayEnd
        ) {
            entries + current
        } else entries

        if (all.isEmpty()) {
            bars.setData(emptyList())
            bars.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
            tvSessions.text = "0"
            tvTotal.text = "0m"
            tvGained.text = "+0 pp"
            return
        }

        tvEmpty.visibility = View.GONE
        bars.visibility = View.VISIBLE
        bars.setData(all.map {
            SessionBarsView.Bar(it.startMs, it.minutes, it.points, it.active)
        })

        tvSessions.text = all.size.toString()
        tvTotal.text = "${all.sumOf { it.minutes }}m"
        tvGained.text = "+${all.sumOf { it.points }} pp"
    }

    private companion object {
        fun todayStart(): Long = Calendar.getInstance()
            .apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
            .timeInMillis
    }
}
