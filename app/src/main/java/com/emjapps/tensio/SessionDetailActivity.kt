// TENSIO Battery Monitor — SessionDetailActivity (detalle de sesión)
//
// Detalle de una sesión del historial con sus datos REALES: duración,
// carga ganada (+pp), nivel inicial→final, temperatura media, inicio
// y fin. Permite eliminar la sesión del historial local con
// confirmación. Sin red, sin cuentas.
package com.emjapps.tensio

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SessionDetailActivity : Activity() {

    private var startMs = 0L
    private var minutes = 0

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_session_detail)

        startMs = intent.getLongExtra("startMs", 0L)
        minutes = intent.getIntExtra("minutes", 0)
        val points = intent.getIntExtra("points", 0)
        val startPct = intent.getIntExtra("startPct", 0)
        val endPct = intent.getIntExtra("endPct", 0)
        val tempTenths = intent.getIntExtra("tempTenths", 0)

        val dateFmt = SimpleDateFormat("EEE · d MMM yyyy · HH:mm", Locale.getDefault())
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val endTime = Date(startMs + minutes * 60_000L)

        findViewById<TextView>(R.id.tv_sess_when).text = dateFmt.format(Date(startMs))
        findViewById<TextView>(R.id.tv_sess_duration).text =
            getString(R.string.eta_minutes, minutes)
        findViewById<TextView>(R.id.tv_sess_gained).text = "+$points pp"
        findViewById<TextView>(R.id.tv_sess_level).text = "$startPct% → $endPct%"
        findViewById<TextView>(R.id.tv_sess_temp).text =
            if (tempTenths > 0)
                String.format(Locale.getDefault(), "%.1f °C", tempTenths / 10.0)
            else "—"
        findViewById<TextView>(R.id.tv_sess_start).text = timeFmt.format(Date(startMs))
        findViewById<TextView>(R.id.tv_sess_end).text = timeFmt.format(endTime)

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<TextView>(R.id.btn_sess_delete).setOnClickListener { confirmDelete() }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.sess_delete_title)
            .setMessage(R.string.sess_delete_msg)
            .setNegativeButton(R.string.btn_cancel, null)
            .setPositiveButton(R.string.btn_delete) { _, _ ->
                SessionTracker.deleteSession(this, startMs)
                finish()
            }
            .show()
    }
}
