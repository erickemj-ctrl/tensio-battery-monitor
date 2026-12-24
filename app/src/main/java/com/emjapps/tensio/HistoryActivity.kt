// TENSIO premium — HistoryActivity (pestaña Historial)
//
// Lista de sesiones de carga guardadas localmente por SessionTracker,
// según el mockup premium 05_history.svg: resumen de los últimos7 días
// y tarjetas con anillo de progreso, rango %, temperatura y duración.
// Los datos son locales y reales; nada sale del dispositivo.
package com.emjapps.tensio

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HistoryActivity : Activity() {

    private lateinit var sessionList: LinearLayout
    private lateinit var emptyView: TextView
    private lateinit var weekLabel: TextView
    private lateinit var weekCount: TextView
    private lateinit var weekWord: TextView
    private lateinit var weekAvg: TextView
    private lateinit var filterBar: View
    private lateinit var tvFilterChip: TextView
    private lateinit var ganttCard: View
    private lateinit var ganttView: DayGanttView

    /** Inicio del día filtrado (null = sin filtro, últimos7 días). */
    private var filterDayStart: Long? = null

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        sessionList = findViewById(R.id.session_list)
        emptyView = findViewById(R.id.tv_hist_empty)
        weekLabel = findViewById(R.id.tv_week_label)
        weekCount = findViewById(R.id.tv_week_count)
        weekWord = findViewById(R.id.tv_week_word)
        weekAvg = findViewById(R.id.tv_week_avg)
        filterBar = findViewById(R.id.filter_bar)
        tvFilterChip = findViewById(R.id.tv_filter_chip)
        ganttCard = findViewById(R.id.gantt_card)
        ganttView = findViewById(R.id.gantt_view)

        BottomNav.bind(this, R.id.nav_history)

        // Botón calendario: filtrar por un día concreto
        findViewById<View>(R.id.btn_hist_calendar).setOnClickListener { openDatePicker() }
        findViewById<TextView>(R.id.tv_filter_clear).setOnClickListener {
            filterDayStart = null
            populate()
        }
    }

    private fun openDatePicker() {
        val initial = Calendar.getInstance().apply {
            filterDayStart?.let { timeInMillis = it }
        }
        DatePickerDialog(
            this,
            { _, year, month, day ->
                val dayStart = Calendar.getInstance().apply {
                    set(year, month, day, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                filterDayStart = dayStart
                populate()
            },
            initial.get(Calendar.YEAR),
            initial.get(Calendar.MONTH),
            initial.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    override fun onResume() {
        super.onResume()
        if (LocaleHelper.code(this) != resources.configuration.locales[0].language) {
            recreate()
            return
        }
        populate()
    }

    private fun populate() {
        val now = System.currentTimeMillis()
        val all = SessionTracker.history(this).sortedByDescending { it.startMs }

        // Filtro por día (botón calendario)
        val dayStart = filterDayStart
        val entries = if (dayStart != null) {
            val dayEnd = dayStart + 24L * 3600_000L
            all.filter { it.startMs in dayStart until dayEnd }
        } else all

        if (dayStart != null) {
            filterBar.visibility = View.VISIBLE
            tvFilterChip.text = getString(
                R.string.hist_filter_day,
                SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(dayStart))
            )
            weekLabel.setText(R.string.hist_selected_day)
            weekCount.text = entries.size.toString()
            weekWord.setText(if (entries.size == 1) R.string.hist_session_singular else R.string.hist_sessions_word)
            val avg = entries.map { it.minutes }.average()
            if (entries.isEmpty()) {
                weekAvg.visibility = View.GONE
            } else {
                weekAvg.text = getString(R.string.hist_avg, avg.toInt())
                weekAvg.visibility = View.VISIBLE
            }
        } else {
            filterBar.visibility = View.GONE
            weekLabel.setText(R.string.hist_last7)
            val (count, avg) = SessionTracker.lastWeekSummary(all, now)
            weekCount.text = count.toString()
            weekWord.setText(if (count == 1) R.string.hist_session_singular else R.string.hist_sessions_word)
            if (avg != null) {
                weekAvg.text = getString(R.string.hist_avg, avg)
                weekAvg.visibility = View.VISIBLE
            } else {
                weekAvg.visibility = View.GONE
            }
        }

        sessionList.removeAllViews()
        if (entries.isEmpty()) {
            emptyView.setText(
                if (dayStart != null) R.string.hist_no_sessions_day else R.string.hist_empty
            )
            emptyView.visibility = View.VISIBLE
            ganttCard.visibility = View.GONE
            return
        }
        emptyView.visibility = View.GONE

        // Gantt: línea de tiempo de las sesiones visibles
        ganttCard.visibility = View.VISIBLE
        buildGantt(entries)

        val inflater = LayoutInflater.from(this)
        for (session in entries) {
            val item = inflater.inflate(R.layout.item_session, sessionList, false)
            item.findViewById<TextView>(R.id.tv_sess_date).text = formatSessionDate(session.startMs)
            item.findViewById<TextView>(R.id.tv_sess_range).text =
                "${session.startPct} →${session.endPct}%"
            item.findViewById<TextView>(R.id.tv_sess_temp).text =
                if (session.tempTenths > 0)
                    String.format(Locale.getDefault(), "%.1f °C", session.tempTenths / 10.0)
                else "—"
            item.findViewById<TextView>(R.id.tv_sess_duration).text =
                getString(R.string.eta_minutes, session.minutes)
            item.findViewById<SessionRingView>(R.id.sess_ring).setEndPercent(session.endPct)

            val soon = Toast.makeText(this, R.string.soon, Toast.LENGTH_SHORT)
            item.setOnClickListener { soon.show() }
            sessionList.addView(item)
        }
    }

    /**
     * Gantt: una fila por sesión visible, con la barra sobre el eje de
     * 24 horas, horario a la izquierda y duración + temperatura a la
     * derecha; color según el % final de la sesión.
     */
    private fun buildGantt(entries: List<SessionTracker.SessionUi>) {
        val dayFiltered = filterDayStart != null
        val rows = entries.reversed().map { e ->
            val cal = Calendar.getInstance().apply { timeInMillis = e.startMs }
            val startHour = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60f
            val endHour = (startHour + e.minutes / 60f).coerceAtMost(24f)
            val label = SimpleDateFormat(
                if (dayFiltered) "HH:mm" else "d MMM HH:mm", Locale.getDefault()
            ).format(Date(e.startMs))
            val temp = if (e.tempTenths > 0)
                String.format(Locale.getDefault(), "%.1f °C", e.tempTenths / 10.0)
            else "—"
            val info = if (e.points > 0)
                getString(R.string.gantt_row_info_pp, e.minutes, temp, e.points)
            else
                getString(R.string.gantt_row_info, e.minutes, temp)
            val color = when {
                e.endPct >= 100 -> getColor(R.color.battery_full)
                e.endPct >= 80 -> getColor(R.color.battery_warning)
                else -> getColor(R.color.battery_fill_secondary)
            }
            DayGanttView.Row(label, startHour, endHour, info, color)
        }
        ganttView.setData(rows)
    }

    /** «Hoy,8:15» / «Ayer,21:04» / «lun,20:46» según el mockup. */
    private fun formatSessionDate(ms: Long): String {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ms))
        val today = Calendar.getInstance()
        val when_ = Calendar.getInstance().apply { timeInMillis = ms }
        val sameDay = { cal: Calendar ->
            cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
        }
        return when {
            sameDay(when_) -> "${getString(R.string.date_today)}, $time"
            else -> {
                val yesterday = (today.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
                if (sameDay(yesterday)) "${getString(R.string.date_yesterday)}, $time"
                else "${SimpleDateFormat("EEE", Locale.getDefault()).format(Date(ms))}, $time"
            }
        }
    }
}
