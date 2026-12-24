// TENSIO Battery Monitor — HealthActivity (Apps y salud)
//
// Dos secciones con datos REALES del dispositivo:
//  - Salud de la batería por ciclos de carga: lectura del dispositivo
//    (BATTERY_PROPERTY_CYCLE_COUNT) si la ofrece; si no, estimación
//    local desde las sesiones registradas (pp acumulados / 100).
//    Bandas honestas y claramente etiquetadas como estimación.
//  - Apps más activas: tiempo en pantalla de las últimas 24 h
//    (UsageStatsManager). Android NO expone el consumo exacto por
//    app a las apps normales; se muestra el dato real disponible
//    con una nota honesta. Requiere permiso de acceso a uso.
package com.emjapps.tensio

import android.app.Activity
import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class HealthActivity : Activity() {

    private lateinit var tvBand: TextView
    private lateinit var healthBar: View
    private lateinit var tvCycles: TextView
    private lateinit var tvCyclesSrc: TextView
    private lateinit var tvSessions: TextView
    private lateinit var tvCharged: TextView
    private lateinit var permRow: View
    private lateinit var tvAppsEmpty: TextView
    private lateinit var appsList: LinearLayout

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_health)

        tvBand = findViewById(R.id.tv_health_band)
        healthBar = findViewById(R.id.health_bar)
        tvCycles = findViewById(R.id.tv_health_cycles)
        tvCyclesSrc = findViewById(R.id.tv_health_cycles_src)
        tvSessions = findViewById(R.id.tv_health_sessions)
        tvCharged = findViewById(R.id.tv_health_charged)
        permRow = findViewById(R.id.apps_permission_row)
        tvAppsEmpty = findViewById(R.id.tv_apps_empty)
        appsList = findViewById(R.id.apps_list)

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<View>(R.id.btn_apps_grant).setOnClickListener {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        if (LocaleHelper.code(this) != resources.configuration.locales[0].language) {
            recreate()
            return
        }
        refreshHealth()
        refreshApps()
    }

    // ---------- Salud de la batería (ciclos de carga) ----------

    private fun refreshHealth() {
        val history = SessionTracker.history(this)
        val estCycles = history.sumOf { it.points } / 100.0
        // Ciclos que reporta el dispositivo (extra del sticky; API 34+)
        val sticky = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val deviceCycles = sticky?.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1) ?: -1

        val effective: Double
        if (deviceCycles > 0) {
            effective = deviceCycles.toDouble()
            tvCycles.text = getString(R.string.health_cycles_device)
            tvCyclesSrc.text = "$deviceCycles"
        } else {
            effective = estCycles
            tvCycles.text = getString(R.string.health_cycles_est)
            tvCyclesSrc.text = String.format(java.util.Locale.getDefault(), "%.1f", estCycles)
        }

        // Bandas honestas (estimación por ciclos; ver health_note)
        val (bandRes, colorRes, frac) = when {
            effective < 200 -> Triple(R.string.health_band_new, R.color.battery_full, 1f)
            effective < 500 -> Triple(R.string.health_band_good, R.color.battery_fill_secondary, 0.8f)
            effective < 800 -> Triple(R.string.health_band_used, R.color.battery_warning, 0.6f)
            else -> Triple(R.string.health_band_worn, R.color.battery_critical, 0.4f)
        }
        tvBand.setText(bandRes)
        tvBand.setTextColor(getColor(colorRes))
        // mutate(): el tinte no debe compartirse con otros bg_pill
        healthBar.background.mutate().setTint(getColor(colorRes))
        healthBar.post {
            val w = (healthBar.parent as View).width
            healthBar.layoutParams = healthBar.layoutParams.apply {
                width = (w * frac).toInt()
            }
        }

        tvSessions.text = history.size.toString()
        tvCharged.text = String.format(
            java.util.Locale.getDefault(), "+%.0f pp", history.sumOf { it.points }.toDouble()
        )
    }

    // ---------- Apps más activas (tiempo en pantalla real) ----------

    private fun refreshApps() {
        if (!hasUsagePermission()) {
            permRow.visibility = View.VISIBLE
            appsList.visibility = View.GONE
            tvAppsEmpty.visibility = View.GONE
            return
        }
        permRow.visibility = View.GONE

        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val dayAgo = now - 24L * 3600_000L
        // Varios registros por paquete según intervalo → agregar por app
        val stats = (
            usm.queryUsageStats(UsageStatsManager.INTERVAL_BEST, dayAgo, now) +
                usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, dayAgo, now)
            )
            .groupBy { it.packageName }
            .map { (pkg, list) -> pkg to list.maxOf { it.totalTimeInForeground } }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(8)

        if (stats.isEmpty()) {
            appsList.visibility = View.GONE
            tvAppsEmpty.visibility = View.VISIBLE
            return
        }
        appsList.visibility = View.VISIBLE
        tvAppsEmpty.visibility = View.GONE
        appsList.removeAllViews()

        val maxMs = stats.first().second.toFloat()
        val inflater = layoutInflater
        for ((pkg, ms) in stats) {
            val row = inflater.inflate(R.layout.item_app_usage, appsList, false)
            val pm = packageManager
            val icon: android.graphics.drawable.Drawable = runCatching {
                pm.getApplicationIcon(pkg)
            }.getOrElse { pm.defaultActivityIcon }
            val label: CharSequence = runCatching {
                pm.getApplicationInfo(pkg, 0).loadLabel(pm)
            }.getOrDefault(pkg)

            row.findViewById<ImageView>(R.id.app_icon).setImageDrawable(icon)
            row.findViewById<TextView>(R.id.app_name).text = label
            row.findViewById<TextView>(R.id.app_time).text = formatMinutes(ms)
            val bar = row.findViewById<View>(R.id.app_bar)
            bar.background.mutate().setTint(getColor(R.color.hist_accent))
            bar.post {
                val w = (bar.parent as View).width
                bar.layoutParams = bar.layoutParams.apply {
                    width = (w * (ms / maxMs)).toInt()
                }
            }
            appsList.addView(row)
        }
    }

    private fun hasUsagePermission(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    private fun formatMinutes(ms: Long): String {
        val min = ms / 60_000
        return if (min >= 60) "${min / 60}h ${min % 60}m" else "${min}m"
    }
}
