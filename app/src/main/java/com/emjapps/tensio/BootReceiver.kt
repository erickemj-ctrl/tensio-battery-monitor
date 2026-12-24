// TENSIO Battery Monitor — BootReceiver (F2): arranque tras reiniciar el móvil
//
// BOOT_COMPLETED está en la lista oficial de excepciones de broadcasts
// implícitos, así que sí puede declararse en el manifiesto. Reinicia el
// servicio de vigilancia para que las alertas sigan funcionando después
// de un reinicio. En MIUI hace falta además «Inicio automático» de la
// app (limitación OEM documentada).
package com.emjapps.tensio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.i("TensioBattery", "BootReceiver: ${intent.action}")
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            runCatching {
                BatteryMonitorService.start(context)
            }.onFailure {
                android.util.Log.e("TensioBattery", "BootReceiver: no pudo arrancar", it)
            }
        }
    }
}
