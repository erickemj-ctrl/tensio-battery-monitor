// TENSIO Wear — recibe la batería del móvil por el Data Layer local
// (Bluetooth/Wi-Fi entre dispositivos; sin Internet).
package com.emjapps.tensio.wear

import android.content.Context
import android.util.Log
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable

class PhoneBatteryRepository(
    private val context: Context,
    private val onUpdated: () -> Unit
) {

    data class PhoneBattery(
        val level: Int,
        val charging: Boolean,
        val tempTenths: Int,
        val status: Int,
        val etaMin: Int = -1,
        val etaTarget: Int = -1,
        val alertStyle: String = "classic"
    )

    @Volatile
    var latest: PhoneBattery? = null
        private set

    private val listener = DataClient.OnDataChangedListener { events ->
        for (event in events) {
            if (event.type != DataEvent.TYPE_CHANGED) continue
            val item = event.dataItem
            Log.d(TAG, "evento DataLayer: ${item.uri.path}")
            when (item.uri.path) {
                PATH_ALERT -> {
                    try {
                        val map = DataMapItem.fromDataItem(item).dataMap
                        FaceAlert.trigger(
                            context,
                            map.getString("type") ?: "LEVEL",
                            map.getInt("value"),
                            map.getInt("percent")
                        )
                        onUpdated()
                    } catch (e: Exception) {
                        Log.w(TAG, "alerta ilegible", e)
                    }
                }
                PATH -> {
                    try {
                        val map = DataMapItem.fromDataItem(item).dataMap
                        latest = PhoneBattery(
                            level = map.getInt("level"),
                            charging = map.getBoolean("charging"),
                            tempTenths = map.getInt("tempTenths"),
                            status = map.getInt("status"),
                            etaMin = if (map.containsKey("etaMin")) map.getInt("etaMin") else -1,
                            etaTarget = if (map.containsKey("etaTarget")) map.getInt("etaTarget") else -1,
                            alertStyle = map.getString("alertStyle") ?: "classic"
                        )
                        FaceData.lastPhoneDataMs = System.currentTimeMillis()
                        Log.d(
                            TAG,
                            "dato del movil: level=${latest?.level} charging=${latest?.charging} " +
                                "eta=${latest?.etaMin} target=${latest?.etaTarget}"
                        )
                        onUpdated()
                    } catch (e: Exception) {
                        Log.w(TAG, "no se pudo leer el dato del móvil", e)
                    }
                }
            }
        }
    }

    fun start() {
        Wearable.getDataClient(context).addListener(listener)
        // Handshake: confirma al móvil que la app del reloj está instalada
        try {
            val hello = com.google.android.gms.wearable.PutDataMapRequest.create(PATH_HELLO).apply {
                dataMap.putString(
                    "version",
                    try {
                        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "?"
                    } catch (e: Exception) { "?" }
                )
            }.asPutDataRequest()
            Wearable.getDataClient(context).putDataItem(hello)
        } catch (e: Exception) {
            Log.w(TAG, "hello no enviado", e)
        }
        // Valor ya sincronizado (si el móvil ya envió alguno)
        Wearable.getDataClient(context).dataItems
            .addOnSuccessListener { buffer ->
                for (item in buffer) {
                    if (item.uri.path != PATH) continue
                    try {
                        val map = DataMapItem.fromDataItem(item).dataMap
                        latest = PhoneBattery(
                            level = map.getInt("level"),
                            charging = map.getBoolean("charging"),
                            tempTenths = map.getInt("tempTenths"),
                            status = map.getInt("status"),
                            etaMin = if (map.containsKey("etaMin")) map.getInt("etaMin") else -1,
                            etaTarget = if (map.containsKey("etaTarget")) map.getInt("etaTarget") else -1
                        )
                        onUpdated()
                    } catch (e: Exception) {
                        Log.w(TAG, "dato inicial ilegible", e)
                    }
                }
                buffer.release()
            }
    }

    fun stop() {
        Wearable.getDataClient(context).removeListener(listener)
    }

    companion object {
        private const val TAG = "TensioWear"
        const val PATH = "/tensio/battery"
        const val PATH_ALERT = "/tensio/alert"
        const val PATH_HELLO = "/tensio/wear_hello"
    }
}
