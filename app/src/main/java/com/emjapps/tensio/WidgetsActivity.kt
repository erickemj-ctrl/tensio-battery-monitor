// TENSIO Battery Monitor — WidgetsActivity (galería de widgets)
//
// Galería con los 5 formatos del brand kit renderizados con datos
// REALES del dispositivo (mismo dibujo que los widgets del launcher,
// inflando los propios layouts). Incluye cómo añadirlos al inicio.
package com.emjapps.tensio

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class WidgetsActivity : Activity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_widgets)
        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        if (LocaleHelper.code(this) != resources.configuration.locales[0].language) {
            recreate()
            return
        }
        buildGallery()
    }

    private fun buildGallery() {
        val gallery = findViewById<LinearLayout>(R.id.widgets_gallery)
        gallery.removeAllViews()
        val inflater = LayoutInflater.from(this)
        val data = TensioWidgets.readData(this)

        fun addPreview(labelRes: Int, layoutRes: Int, heightDp: Int, bind: (android.view.View) -> Unit) {
            val label = TextView(this).apply {
                setText(labelRes)
                setTextColor(getColor(R.color.battery_text_muted))
                textSize = 11f
                letterSpacing = 0.15f
            }
            gallery.addView(label)
            val holder = FrameLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (heightDp * resources.displayMetrics.density).toInt()
                ).apply { topMargin = (6 * resources.displayMetrics.density).toInt() }
            }
            val widget = inflater.inflate(layoutRes, holder, false)
            holder.addView(widget)
            gallery.addView(holder)
            bind(widget)
            savePreview(getString(labelRes), widget)
        }

        // dial 2x2
        addPreview(R.string.widget_dial_name, R.layout.widget_dial, 156) { v ->
            v.findViewById<ImageView>(R.id.widget_img).setImageBitmap(
                WidgetRenderer.dial(
                    this, dpPx(300), data.level, data.charging, data.full,
                    data.stateLabel, "TENSIO"
                )
            )
        }

        // vertical 2x2
        addPreview(R.string.widget_vertical_name, R.layout.widget_vertical, 156) { v ->
            v.findViewById<ImageView>(R.id.widget_img).setImageBitmap(
                WidgetRenderer.vertical(
                    this, dpPx(150), dpPx(150), data.level, data.charging, data.full, "TENSIO"
                )
            )
        }

        // level 4x1
        addPreview(R.string.widget_level_name, R.layout.widget_level, 92) { v ->
            v.findViewById<TextView>(R.id.widget_label).text = getString(R.string.label_battery)
            v.findViewById<TextView>(R.id.widget_percent).text = "${data.level}%"
            v.findViewById<ImageView>(R.id.widget_bar).setImageBitmap(
                WidgetRenderer.bar(this, dpPx(160), dpPx(14), data.level, data.charging, data.full)
            )
            v.findViewById<TextView>(R.id.widget_state).text = data.stateLabel
        }

        // temperature 4x1
        addPreview(R.string.widget_temp_name, R.layout.widget_temp, 92) { v ->
            v.findViewById<TextView>(R.id.widget_label).text = getString(R.string.label_temperature)
            v.findViewById<TextView>(R.id.widget_temp_value).text = "${data.tempText}°"
            v.findViewById<ImageView>(R.id.widget_spark).setImageBitmap(
                WidgetRenderer.sparkline(
                    this, dpPx(150), dpPx(40),
                    SessionTracker.tempSamples(this).filter { it.second > 0 }
                )
            )
        }

        // charging 4x2
        addPreview(R.string.widget_charging_name, R.layout.widget_charging, 156) { v ->
            v.findViewById<ImageView>(R.id.widget_dial_img).setImageBitmap(
                WidgetRenderer.dial(this, dpPx(120), data.level, data.charging, data.full, "")
            )
            v.findViewById<TextView>(R.id.widget_state).text = data.stateLabel
            v.findViewById<TextView>(R.id.widget_temp_value).text = "${data.tempText} °C"
            v.findViewById<TextView>(R.id.widget_next).text =
                data.nextLevel?.let { getString(R.string.widget_next, it) } ?: "—"
        }

        // capsule 2x2
        addPreview(R.string.widget_capsule_name, R.layout.widget_capsule, 156) { v ->
            v.findViewById<ImageView>(R.id.widget_img).setImageBitmap(
                WidgetRenderer.capsule(this, dpPx(220), dpPx(34), data.level, data.charging, data.full)
            )
            v.findViewById<TextView>(R.id.widget_percent).text = "${data.level}%"
        }

        // fluid circle 2x2
        addPreview(R.string.widget_circle_name, R.layout.widget_circle, 156) { v ->
            v.findViewById<ImageView>(R.id.widget_img).setImageBitmap(
                WidgetRenderer.fluidCircle(this, dpPx(130), data.level, data.charging, data.full)
            )
        }

        // fluid capsule 4x1
        addPreview(R.string.widget_fluid_capsule_name, R.layout.widget_fluid_capsule, 92) { v ->
            v.findViewById<TextView>(R.id.widget_label).text = getString(R.string.label_battery)
            v.findViewById<TextView>(R.id.widget_percent).text = "${data.level}%"
            v.findViewById<ImageView>(R.id.widget_img).setImageBitmap(
                WidgetRenderer.fluidCapsule(this, dpPx(240), dpPx(30), data.level, data.charging, data.full)
            )
        }

        // status 4x4 (gemelo del popup premium)
        addPreview(R.string.widget_fluid_name, R.layout.widget_fluid, 156) { v ->
            v.findViewById<ImageView>(R.id.widget_img).setImageBitmap(
                WidgetRenderer.fluidPanel(
                    this, 420, 420, data.level, data.charging, data.full, data.stateLabel
                )
            )
        }

        addPreview(R.string.widget_status_name, R.layout.widget_status, 340) { v ->
            v.findViewById<TextView>(R.id.widget_state).text = data.stateLabel
            v.findViewById<TextView>(R.id.widget_pill).text = "${data.stateLabel} · ${data.sourceText}"
            v.findViewById<ImageView>(R.id.widget_gauge).setImageBitmap(
                WidgetRenderer.dial(this, dpPx(110), data.level, data.charging, data.full,
                    getString(R.string.label_battery).uppercase())
            )
            v.findViewById<TextView>(R.id.widget_eta).text =
                data.etaMinutes?.let { getString(R.string.eta_minutes, it) } ?: "—"
            v.findViewById<TextView>(R.id.widget_eta_until).text =
                data.nextLevel?.let { getString(R.string.popup_eta_until, it) } ?: "—"
            v.findViewById<TextView>(R.id.widget_next).text =
                data.nextLevel?.let { getString(R.string.widget_next, it) } ?: "—"
            v.findViewById<TextView>(R.id.widget_temp_value).text = "${data.tempText} °C"
            v.findViewById<TextView>(R.id.widget_voltage).text = data.voltageText
            v.findViewById<TextView>(R.id.widget_current).text = data.currentText
            v.findViewById<TextView>(R.id.widget_session).text =
                data.sessionMin?.let { getString(R.string.eta_minutes, it) } ?: "—"
            v.findViewById<TextView>(R.id.widget_start).text = "${data.startPct}%"
            v.findViewById<TextView>(R.id.widget_pp).text = "+${data.points} pp"
        }
    }

    /**
     * Guarda el widget renderizado como PNG (filesDir/widget_previews)
     * para usarlo como previewImage del selector del launcher. Es un
     * paso de desarrollo: se extraen con adb y se añaden al proyecto.
     */
    private fun savePreview(name: String, view: android.view.View) {
        runCatching {
            val dir = java.io.File(filesDir, "widget_previews")
            dir.mkdirs()
            view.measure(
                android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED),
                android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED)
            )
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)
            if (view.width == 0 || view.height == 0) return
            val bmp = android.graphics.Bitmap.createBitmap(
                view.width, view.height, android.graphics.Bitmap.Config.ARGB_8888
            )
            view.draw(android.graphics.Canvas(bmp))
            val safe = name.replace(Regex("[^a-z0-9]"), "_").lowercase()
            java.io.FileOutputStream(java.io.File(dir, "preview_$safe.png")).use {
                bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    private fun dpPx(dp: Int): Int =
        (dp * resources.displayMetrics.density).toInt()
}
