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
            // Sin timestamp: el Data Layer deduplica datos idénticos y
            // solo viajan cambios reales (batería, carga o temperatura).
            val request = PutDataMapRequest.create(PATH).apply {
                dataMap.putInt("level", snapshot.percent)
                dataMap.putBoolean("charging", snapshot.plugged != 0)
                dataMap.putInt("tempTenths", snapshot.tempTenths)
                dataMap.putInt("status", snapshot.status)
                // ETA real: pendiente de conectar con el estimador de la app.
                // Se envía -1 y el reloj muestra "—" (nunca datos inventados).
                dataMap.putInt("etaMin", -1)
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
