// AURORA CHARGE — MainActivity (F1: base técnica)
//
// Lee el estado de batería que Android expone al sistema y lo muestra en
// pantalla. Sin permisos, sin red, sin polling: se registra un receiver
// para ACTION_BATTERY_CHANGED (evento del sistema) mientras la pantalla
// está visible y se desregistra al salir.
//
// Reglas del proyecto:
//  - El dato de temperatura es la lectura del sensor de batería reportada
//    por Android; NO es un diagnóstico del dispositivo.
//  - No se afirma nada que Android no exponga.
//  - Toda cadena visible existe en ES (values) y EN (values-en).
package com.emjapps.ignisbattery

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var tvPercent: TextView
    private lateinit var tvStatus: TextView
    private lateinit var tvPlugged: TextView
    private lateinit var tvTemperature: TextView
    private lateinit var tvHealth: TextView
    private lateinit var tvVoltage: TextView
    private lateinit var tvTechnology: TextView
    private lateinit var batteryView: BatteryView

    // Evento del sistema: mientras la pantalla está visible, cada cambio de
    // batería llega como broadcast. Se desregistra en onStop() para no
    // consumir recursos en segundo plano (principio de consumo moderado).
    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            render(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvPercent = findViewById(R.id.tv_percent)
        tvStatus = findViewById(R.id.tv_status)
        tvPlugged = findViewById(R.id.tv_plugged)
        tvTemperature = findViewById(R.id.tv_temperature)
        tvHealth = findViewById(R.id.tv_health)
        tvVoltage = findViewById(R.id.tv_voltage)
        tvTechnology = findViewById(R.id.tv_technology)
        batteryView = findViewById(R.id.battery_view)

        // F2: canales de notificación + permiso POST_NOTIFICATIONS
        // (solo Android 13+; en 12 y anteriores se concede en instalación)
        NotificationHelper.ensureChannels(this)
        // F2: servicio en primer plano con el receiver de batería vivo
        // (alertas con la app cerrada; aprobado por el usuario)
        BatteryMonitorService.start(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQ_POST_NOTIFICATIONS
            )
        }
    }

    override fun onStart() {
        super.onStart()
        // El registro devuelve además el valor sticky actual (si existe),
        // por lo que la pantalla muestra datos reales nada más abrirse.
        val sticky = ContextCompat.registerReceiver(
            this,
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        sticky?.let { render(it) }
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(batteryReceiver)
    }

    // Traduce el Intent del sistema a valores legibles. Cada campo se
    // comprueba contra las constantes oficiales de BatteryManager; lo que
    // Android no distinga se muestra como «desconocido» en lugar de inventarlo.
    private fun render(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else -1
        // Spec ChargingBattery: formato «{percentage}%»
        tvPercent.text = if (percent >= 0) "$percent%" else "—"

        val status = intent.getIntExtra(
            BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN
        )
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING
        val full = status == BatteryManager.BATTERY_STATUS_FULL || percent == 100

        // Batería animada: siempre con el nivel real del sistema
        batteryView.setLevel(percent, charging, full)
        batteryView.contentDescription = when {
            percent < 0 -> getString(R.string.cd_battery_idle, "—")
            full -> getString(R.string.cd_battery_full, percent.toString())
            charging -> getString(R.string.cd_battery_charging, percent.toString())
            else -> getString(R.string.cd_battery_idle, percent.toString())
        }

        // Spec: 3 estados de texto; el detalle de fuente va en tvPlugged
        tvStatus.text = when {
            full -> getString(R.string.status_full)
            charging -> getString(R.string.status_charging)
            else -> getString(R.string.battery_idle)
        }
        tvPlugged.text = pluggedLabel(plugged)

        // EXTRA_TEMPERATURE y EXTRA_VOLTAGE vienen en décimas: °C y mV.
        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
        tvTemperature.text = if (tempTenths > 0) {
            val celsius = tempTenths / 10.0
            String.format(Locale.getDefault(), "%.1f °C", celsius)
        } else {
            "—"
        }

        tvHealth.text = healthLabel(
            intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
        )

        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        tvVoltage.text = if (voltageMv > 0) "$voltageMv mV" else "—"

        val technology = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)
        tvTechnology.text = technology?.takeIf { it.isNotBlank() } ?: "—"
    }

    // EXTRA_PLUGGED es un bitmask de tipos de fuente (0 = sin fuente).
    private fun pluggedLabel(plugged: Int): String = when {
        plugged == 0 -> getString(R.string.plugged_none)
        plugged and BatteryManager.BATTERY_PLUGGED_AC != 0 -> getString(R.string.plugged_ac)
        plugged and BatteryManager.BATTERY_PLUGGED_USB != 0 -> getString(R.string.plugged_usb)
        plugged and BatteryManager.BATTERY_PLUGGED_WIRELESS != 0 -> getString(R.string.plugged_wireless)
        else -> getString(R.string.plugged_dock)
    }

    private fun healthLabel(health: Int): String = when (health) {
        BatteryManager.BATTERY_HEALTH_GOOD -> getString(R.string.health_good)
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> getString(R.string.health_overheat)
        BatteryManager.BATTERY_HEALTH_DEAD -> getString(R.string.health_dead)
        BatteryManager.BATTERY_HEALTH_COLD -> getString(R.string.health_cold)
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> getString(R.string.health_over_voltage)
        BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> getString(R.string.health_failure)
        else -> getString(R.string.health_unknown)
    }

    private companion object {
        const val REQ_POST_NOTIFICATIONS = 1001
    }
}
