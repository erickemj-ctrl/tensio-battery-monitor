// AURORA CHARGE — AlertEngine (F2): motor de alertas
//
// Lógica pura (sin Android en su núcleo, testeable en JVM): decide qué
// avisos emitir a partir del estado de batería y persiste su propio
// estado para no repetir alertas.
//
// Reglas:
//  - Tope de carga: dispara una vez al cruzar hacia arriba el umbral
//    configurado; se restablece al bajar de él (nuevo ciclo).
//  - Mínimo de batería: dispara una vez al cruzar hacia abajo; se
//    restablece al subir del umbral.
//  - Carga completa: una vez por ciclo; se restablece al bajar de 100 %.
//  - Temperatura: histéresis de 2 °C para no repetir ni oscilar.
//  - Conexión/desconexión: solo en un cambio REAL de fuente (borde);
//    la primera lectura nunca alerta.
//  - Preferencias desactivadas: no disparan y limpian su bandera.
package com.emjapps.ignisbattery

import android.content.Intent
import android.os.BatteryManager

enum class AlertType { TARGET, LOW, FULL, PLUGGED, UNPLUGGED, TEMP }

/** value: porcentaje para TARGET/LOW/FULL, décimas de °C para TEMP. */
data class Alert(val type: AlertType, val value: Int = 0)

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

    fun evaluate(s: BatterySnapshot): List<Alert> {
        val out = mutableListOf<Alert>()

        // --- Tope de carga (cruce ascendente, una vez por ciclo) ---
        if (store.getBool(Prefs.ENABLE_TARGET, true)) {
            val target = store.getInt(Prefs.TARGET_PERCENT, Prefs.DEFAULT_TARGET)
            val fired = store.getBool(Prefs.FIRED_TARGET, false)
            when {
                s.percent >= target && !fired -> {
                    out += Alert(AlertType.TARGET, target)
                    store.putBool(Prefs.FIRED_TARGET, true)
                }
                s.percent < target && fired -> store.putBool(Prefs.FIRED_TARGET, false)
            }
        } else {
            store.putBool(Prefs.FIRED_TARGET, false)
        }

        // --- Mínimo de batería (cruce descendente) ---
        if (store.getBool(Prefs.ENABLE_LOW, true)) {
            val low = store.getInt(Prefs.LOW_PERCENT, Prefs.DEFAULT_LOW)
            val fired = store.getBool(Prefs.FIRED_LOW, false)
            when {
                s.percent <= low && !fired -> {
                    out += Alert(AlertType.LOW, low)
                    store.putBool(Prefs.FIRED_LOW, true)
                }
                s.percent > low && fired -> store.putBool(Prefs.FIRED_LOW, false)
            }
        } else {
            store.putBool(Prefs.FIRED_LOW, false)
        }

        // --- Carga completa ---
        if (store.getBool(Prefs.ENABLE_FULL, true)) {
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

        // --- Temperatura elevada (histéresis de 2 °C) ---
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
            // Primera lectura: solo se registra el estado, sin alerta.
            store.putInt(Prefs.LAST_PLUGGED, s.plugged)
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
