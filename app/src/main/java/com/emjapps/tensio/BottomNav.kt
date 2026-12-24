// TENSIO premium — BottomNav (barra de5 pestañas compartida)
//
// Estilo del mockup 05_history.svg: contenedor grafito, pestaña activa
// con resaltado champagne (#362A1A + icono/etiqueta #F2CA81) e iconos
// premium. Las páginas que aún no existen muestran «Próximamente».
package com.emjapps.tensio

import android.app.Activity
import android.content.Intent
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

object BottomNav {

    fun bind(activity: Activity, activeId: Int) {
        val soon = Toast.makeText(activity, R.string.soon, Toast.LENGTH_SHORT)

        val targets = mapOf(
            R.id.nav_home to MainActivity::class.java,
            R.id.nav_history to HistoryActivity::class.java,
            R.id.nav_alerts to AlertsActivity::class.java,
            R.id.nav_data to DataActivity::class.java,
            R.id.nav_settings to SettingsActivity::class.java
        )

        for ((id, target) in targets) {
            val item = activity.findViewById<View>(id) ?: continue
            if (id == activeId) markActive(item) else markInactive(item)
            item.setOnClickListener {
                when {
                    id == activeId -> Unit
                    target == null -> soon.show()
                    target == activity.javaClass -> Unit
                    else -> activity.startActivity(Intent(activity, target))
                }
            }
        }
    }

    private fun markActive(item: View) {
        item.background = item.context.getDrawable(R.drawable.bg_nav_active)
        tint(item, item.context.getColor(R.color.nav_active_amber))
    }

    private fun markInactive(item: View) {
        item.background = null
        tint(item, item.context.getColor(R.color.battery_text_muted))
    }

    private fun tint(item: View, color: Int) {
        val layout = item as? LinearLayout ?: return
        (layout.getChildAt(0) as? ImageView)?.setColorFilter(color)
        (layout.getChildAt(1) as? TextView)?.setTextColor(color)
    }
}
