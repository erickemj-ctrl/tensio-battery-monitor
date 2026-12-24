// TENSIO Battery Monitor — AlertEngine (motor de alertas)
//
// Lógica pura (testeable en JVM): decide qué avisos emitir a partir del
// estado de batería y persiste su estado para no repetir alertas.
//
// Modelo de alertas de porcentaje (pedido por el usuario): diez
// niveles del10 % al100 % de10 en10, cada uno con su interruptor. Un
// nivel avisa al CRUZARLO en cualquier dirección (al subir o al bajar),
// una sola vez por cruce — sin banderas por ciclo: el cruce es el
// evento. El nivel100 lo cubre el aviso de «carga completa».
//
// Reglas adicionales:
//  - Carga completa: una vez por ciclo (bandera); se restablece al
//    bajar de100 %; se controla con el interruptor del100 %.
//  - Temperatura: histéresis de2 °C.
//  - Conexión/desconexión: solo en cambio REAL de fuente (borde).
package com.emjapps.tensio

import android.content.Intent
import android.os.BatteryManager

enum class AlertType { LEVEL, FULL, PLUGGED, UNPLUGGED, TEMP }

/** value: porcentaje para LEVEL/FULL, décimas de °C para TEMP. */
data class Alert(val type: AlertType, val value: Int = 0, val current: Int = -1)

data class BatterySnapshot(
    val percent: Int,
    val status: Int,
    val plugged: Int,
    val tempTenths: Int
) {
    companion object {
        /** Extrae el estado del broadcast; null si no hay datos utilizables. */
        fun from(intent: Intent): BatterySnapshot? {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            val percent = if (level >= 0 && scale > 0) (level * 100) / scale else -1
            if (percent < 0) return null
            return BatterySnapshot(
                percent = percent,
                status = intent.getIntExtra(
                    BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN
                ),
                plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0),
                tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1)
            )
        }
    }
}

class AlertEngine(private val store: StateStore) {

    /**
     * Sincroniza el % sin alertar (arranque/reinicio del servicio).
     * Evita los cruces fantasma: si el servicio estuvo muerto mientras
     * la batería cambiaba, no se anuncian niveles «cruzados» tarde
     * (p. ej. «80 %» estando al 71 %).
     */
    fun prime(s: BatterySnapshot) {
        if (s.percent >= 0) store.putInt(Prefs.LAST_PERCENT, s.percent)
    }

    fun evaluate(s: BatterySnapshot): List<Alert> {
        val out = mutableListOf<Alert>()

        // --- Niveles de porcentaje (10..100 de10 en10): aviso al cruzar ---
        val last = store.getInt(Prefs.LAST_PERCENT, -1)
        if (last >= 0 && s.percent >= 0 && s.percent != last) {
            for (p in 10..90 step 10) {
                if (!store.getBool(Prefs.levelKey(p), p in Prefs.DEFAULT_LEVELS)) continue
                val crossed = if (s.percent > last) {
                    last < p && p <= s.percent    // subiendo
                } else {
                    last > p && p >= s.percent    // bajando
                }
                if (crossed) out += Alert(AlertType.LEVEL, p, current = s.percent)
            }
        }
        if (s.percent >= 0) store.putInt(Prefs.LAST_PERCENT, s.percent)

        // --- Carga completa (controlada por el interruptor del100 %) ---
        if (store.getBool(Prefs.levelKey(100), true)) {
            val isFull = s.percent >= 100 ||
                s.status == BatteryManager.BATTERY_STATUS_FULL
            val fired = store.getBool(Prefs.FIRED_FULL, false)
            when {
                isFull && !fired -> {
                    out += Alert(AlertType.FULL, s.percent)
                    store.putBool(Prefs.FIRED_FULL, true)
                }
                !isFull && fired -> store.putBool(Prefs.FIRED_FULL, false)
            }
        } else {
            store.putBool(Prefs.FIRED_FULL, false)
        }

        // --- Temperatura elevada (histéresis de2 °C) ---
        if (store.getBool(Prefs.ENABLE_TEMP, true)) {
            if (s.tempTenths > 0) {
                val threshold =
                    store.getInt(Prefs.TEMP_THRESHOLD_C, Prefs.DEFAULT_TEMP_C) * 10
                val fired = store.getBool(Prefs.FIRED_TEMP, false)
                when {
                    s.tempTenths >= threshold && !fired -> {
                        out += Alert(AlertType.TEMP, s.tempTenths)
                        store.putBool(Prefs.FIRED_TEMP, true)
                    }
                    s.tempTenths <= threshold - HYSTERESIS_TENTHS && fired ->
                        store.putBool(Prefs.FIRED_TEMP, false)
                }
            }
        } else {
            store.putBool(Prefs.FIRED_TEMP, false)
        }

        // --- Conexión / desconexión (borde real, sin repetición) ---
        val prevPlugged = store.getInt(Prefs.LAST_PLUGGED, Prefs.PLUGGED_UNSET)
        if (prevPlugged == Prefs.PLUGGED_UNSET) {
            store.putInt(Prefs.LAST_PLUGGED, s.plugged) // primera lectura: sin alerta
        } else if (prevPlugged != s.plugged) {
            if (s.plugged != 0) {
                if (store.getBool(Prefs.ENABLE_PLUG, true)) out += Alert(AlertType.PLUGGED)
            } else {
                if (store.getBool(Prefs.ENABLE_UNPLUG, true)) out += Alert(AlertType.UNPLUGGED)
            }
            store.putInt(Prefs.LAST_PLUGGED, s.plugged)
        }

        return out
    }

    private companion object {
        const val HYSTERESIS_TENTHS = 20 // 2 °C
    }
}
