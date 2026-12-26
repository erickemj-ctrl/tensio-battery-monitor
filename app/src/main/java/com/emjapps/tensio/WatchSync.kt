// TENSIO — envío de la batería del móvil al reloj (Wear OS)
// Usa el Data Layer LOCAL de Wear OS (Bluetooth/Wi-Fi entre tus
// dispositivos). No se usa Internet y la app sigue sin permiso de red.
package com.emjapps.tensio

import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable

object WatchSync {

    private const val TAG = "TensioWatchSync"
    const val PATH = "/tensio/battery"
    const val PATH_ALERT = "/tensio/alert"

    /** Empuja el estado actual de la batería al reloj. */
    fun push(context: Context, snapshot: BatterySnapshot) {
        try {
            // ETA real (misma lógica que el widget 4x4 y el home)
            val charging = snapshot.plugged != 0
            val p = Prefs.get(context)
            val enabled: (Int) -> Boolean = { lvl ->
                p.getBoolean(Prefs.levelKey(lvl), lvl in Prefs.DEFAULT_LEVELS)
            }
            val next = SessionTracker.nextLevel(snapshot.percent, charging, enabled)
            val eta = if (charging && snapshot.percent in 0..99 && next != null)
                SessionTracker.computeEtaMinutes(
                    SessionTracker.etaSamples(context), next, System.currentTimeMillis()
                )
            else null

            // Sin timestamp: el Data Layer deduplica datos idénticos y
            // solo viajan cambios reales (batería, carga o temperatura).
            val request = PutDataMapRequest.create(PATH).apply {
                dataMap.putInt("level", snapshot.percent)
                dataMap.putBoolean("charging", charging)
                dataMap.putInt("tempTenths", snapshot.tempTenths)
                dataMap.putInt("status", snapshot.status)
                dataMap.putInt("etaMin", eta ?: -1)
                dataMap.putInt("etaTarget", next ?: -1)
                dataMap.putString("alertStyle", p.getString(Prefs.WATCH_ALERT_STYLE, "classic") ?: "classic")
            }.asPutDataRequest().setUrgent()

            Wearable.getDataClient(context).putDataItem(request)
                .addOnFailureListener { Log.w(TAG, "sync reloj falló: $it") }
        } catch (e: Exception) {
            Log.w(TAG, "sync reloj error", e)
        }
    }

    /** Empuja una alerta al reloj: la esfera muestra el popup nativo. */
    fun sendAlert(context: Context, type: String, value: Int, percent: Int) {
        try {
            val request = PutDataMapRequest.create(PATH_ALERT).apply {
                dataMap.putLong("ts", System.currentTimeMillis())
                dataMap.putString("type", type)
                dataMap.putInt("value", value)
                dataMap.putInt("percent", percent)
            }.asPutDataRequest().setUrgent()
            Wearable.getDataClient(context).putDataItem(request)
                .addOnFailureListener { Log.w(TAG, "alerta al reloj falló: $it") }
        } catch (e: Exception) {
            Log.w(TAG, "alerta al reloj error", e)
        }
    }

    /** Reenvía el estado actual al reloj (p. ej. al cambiar el estilo de alerta). */
    fun pushNow(context: Context) {
        try {
            val sticky = context.registerReceiver(
                null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED)
            )
            val snap = sticky?.let { BatterySnapshot.from(it) }
            if (snap != null) push(context, snap)
        } catch (e: Exception) {
            Log.w(TAG, "pushNow error", e)
        }
    }

    /** ¿Hay algún reloj Wear OS emparejado y conectado? */
    fun connectedWatchNames(context: Context, onResult: (List<String>) -> Unit) {
        try {
            Wearable.getNodeClient(context).connectedNodes
                .addOnSuccessListener { nodes -> onResult(nodes.map { it.displayName }) }
                .addOnFailureListener { onResult(emptyList()) }
        } catch (e: Exception) {
            onResult(emptyList())
        }
    }
}
