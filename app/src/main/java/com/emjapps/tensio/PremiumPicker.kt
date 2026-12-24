// TENSIO Battery Monitor — PremiumPicker (selectores premium)
//
// Panel de selección con tarjetas: icono opcional, título, subtítulo
// y check champagne en la opción elegida (borde champagne). Sustituye
// a los diálogos de lista del sistema para un acabado coherente con
// la identidad premium. Sin red, todo local.
package com.emjapps.tensio

import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

object PremiumPicker {

    data class Option(
        val key: String,
        val label: String,
        val subtitle: String? = null,
        val iconRes: Int? = null
    )

    fun show(
        context: Context,
        title: String,
        options: List<Option>,
        selectedKey: String,
        onPick: (String) -> Unit
    ) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val root = LayoutInflater.from(context)
            .inflate(R.layout.view_premium_picker, null)
        dialog.setContentView(root)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                (context.resources.displayMetrics.widthPixels * 0.9).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setGravity(Gravity.CENTER)
        }

        root.findViewById<TextView>(R.id.picker_title).text = title
        val list = root.findViewById<LinearLayout>(R.id.picker_list)
        val inflater = LayoutInflater.from(context)

        for (opt in options) {
            val row = inflater.inflate(R.layout.item_picker_option, list, false)
            val icon = row.findViewById<ImageView>(R.id.opt_icon)
            if (opt.iconRes != null) {
                icon.setImageResource(opt.iconRes)
                icon.visibility = ImageView.VISIBLE
            }
            row.findViewById<TextView>(R.id.opt_label).text = opt.label
            val sub = row.findViewById<TextView>(R.id.opt_sub)
            if (opt.subtitle != null) {
                sub.text = opt.subtitle
                sub.visibility = TextView.VISIBLE
            }
            val selected = opt.key == selectedKey
            row.setBackgroundResource(
                if (selected) R.drawable.bg_voice_card_sel else R.drawable.bg_voice_card
            )
            row.findViewById<TextView>(R.id.opt_check).visibility =
                if (selected) TextView.VISIBLE else TextView.INVISIBLE
            row.setOnClickListener {
                UiSounds.play(context, "confirm")
                onPick(opt.key)
                dialog.dismiss()
            }
            list.addView(row)
        }

        dialog.show()
    }
}
