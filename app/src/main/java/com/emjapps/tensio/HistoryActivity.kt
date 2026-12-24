// TENSIO premium — HistoryActivity (pestaña Historial)
//
// Lista de sesiones de carga guardadas localmente por SessionTracker,
// según el mockup premium 05_history.svg: resumen de los últimos7 días
// y tarjetas con anillo de progreso, rango %, temperatura y duración.
// Los datos son locales y reales; nada sale del dispositivo.
package com.emjapps.tensio

import android.app.Activity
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
    private lateinit var weekCount: TextView
    private lateinit var weekWord: TextView
    private lateinit var weekAvg: TextView

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        sessionList = findViewById(R.id.session_list)
        emptyView = findViewById(R.id.tv_hist_empty)
        weekCount = findViewById(R.id.tv_week_count)
        weekWord = findViewById(R.id.tv_week_word)
        weekAvg = findViewById(R.id.tv_week_avg)

        BottomNav.bind(this, R.id.nav_history)

        val soon = Toast.makeText(this, R.string.soon, Toast.LENGTH_SHORT)
        findViewById<View>(R.id.btn_hist_calendar).setOnClickListener { soon.show() }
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
        val entries = SessionTracker.history(this).sortedByDescending { it.startMs }
        val (count, avg) = SessionTracker.lastWeekSummary(entries, System.currentTimeMillis())

        weekCount.text = count.toString()
        weekWord.setText(if (count == 1) R.string.hist_session_singular else R.string.hist_sessions_word)
        if (avg != null) {
            weekAvg.text = getString(R.string.hist_avg, avg)
            weekAvg.visibility = View.VISIBLE
        } else {
            weekAvg.visibility = View.GONE
        }

        sessionList.removeAllViews()
        if (entries.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            return
        }
        emptyView.visibility = View.GONE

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
