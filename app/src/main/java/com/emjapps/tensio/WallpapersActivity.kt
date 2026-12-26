package com.emjapps.tensio

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/** Un fondo Super AMOLED del catálogo TENSIO. */
data class AmoledWallpaper(
    val asset: String,      // PNG en assets/wallpapers
    val nameRes: Int,
    val descRes: Int,
    val blackPct: String?   // % de negro puro del archivo (LEEME del kit); null = Studio
)

/**
 * Fondos Super AMOLED (negro puro) del kit TENSIO — 4 vectoriales
 * (1440×3200) + 4 ediciones Studio — aplicables desde la propia app.
 */
class WallpapersActivity : Activity() {

    companion object {
        fun catalog(): List<AmoledWallpaper> = listOf(
            AmoledWallpaper("wallpapers/noir.png", R.string.wp_noir, R.string.wp_noir_desc, "99,05 %"),
            AmoledWallpaper("wallpapers/blackwater.png", R.string.wp_blackwater, R.string.wp_blackwater_desc, "82,82 %"),
            AmoledWallpaper("wallpapers/eclipse.png", R.string.wp_eclipse, R.string.wp_eclipse_desc, "98,21 %"),
            AmoledWallpaper("wallpapers/obsidian.png", R.string.wp_obsidian, R.string.wp_obsidian_desc, "88,39 %"),
            AmoledWallpaper("wallpapers/auric.png", R.string.wp_auric, R.string.wp_auric_desc, "93,22 %"),
            AmoledWallpaper("wallpapers/pulse.png", R.string.wp_pulse, R.string.wp_pulse_desc, "98,57 %"),
            AmoledWallpaper("wallpapers/sapphire.png", R.string.wp_sapphire, R.string.wp_sapphire_desc, "88,47 %"),
            AmoledWallpaper("wallpapers/monogram.png", R.string.wp_monogram, R.string.wp_monogram_desc, "91,52 %"),
            AmoledWallpaper("wallpapers/noir_studio.png", R.string.wp_noir, R.string.wp_studio_desc, null),
            AmoledWallpaper("wallpapers/blackwater_studio.png", R.string.wp_blackwater, R.string.wp_studio_desc, null),
            AmoledWallpaper("wallpapers/eclipse_studio.png", R.string.wp_eclipse, R.string.wp_studio_desc, null),
            AmoledWallpaper("wallpapers/obsidian_studio.png", R.string.wp_obsidian, R.string.wp_studio_desc, null),
            AmoledWallpaper("wallpapers/auric_studio.png", R.string.wp_auric, R.string.wp_studio_desc, null),
            AmoledWallpaper("wallpapers/pulse_studio.png", R.string.wp_pulse, R.string.wp_studio_desc, null),
            AmoledWallpaper("wallpapers/sapphire_studio.png", R.string.wp_sapphire, R.string.wp_studio_desc, null),
            AmoledWallpaper("wallpapers/monogram_studio.png", R.string.wp_monogram, R.string.wp_studio_desc, null)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallpapers)
        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }

        val grid = findViewById<LinearLayout>(R.id.wallpapers_grid)
        val d = resources.displayMetrics.density
        val items = catalog()
        var row: LinearLayout? = null

        items.forEachIndexed { i, wp ->
            // cabecera de colección antes del primer fondo de cada una
            if (i == 0 || i == 8) {
                row = null
                grid.addView(sectionHeader(if (i == 0) R.string.wp_collection_vector else R.string.wp_collection_studio))
            }
            if (i % 2 == 0) {
                row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { topMargin = (12 * d).toInt() }
                }
                grid.addView(row)
            }
            val card = buildCard(wp, i)
            card.layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (i % 2 == 1) marginStart = (10 * d).toInt()
            }
            row!!.addView(card)
        }
    }

    private fun sectionHeader(res: Int): TextView {
        val d = resources.displayMetrics.density
        return TextView(this).apply {
            text = getString(res)
            setTextColor(getColor(R.color.battery_text_muted))
            textSize = 11f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, (18 * d).toInt(), 0, (2 * d).toInt())
        }
    }

    private fun buildCard(wp: AmoledWallpaper, index: Int): LinearLayout {
        val d = resources.displayMetrics.density
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_button)
            setPadding((10 * d).toInt(), (10 * d).toInt(), (10 * d).toInt(), (12 * d).toInt())
            isClickable = true
            isFocusable = true
        }
        card.addView(ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (175 * d).toInt())
            setImageBitmap(thumb(wp.asset))
        })
        card.addView(TextView(this).apply {
            text = getString(wp.nameRes)
            setTextColor(getColor(R.color.text_primary))
            textSize = 14f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, (8 * d).toInt(), 0, 0)
        })
        card.addView(TextView(this).apply {
            text = if (wp.blackPct != null) {
                getString(R.string.wp_black_pct, wp.blackPct)
            } else {
                getString(R.string.wp_studio_edition)
            }
            setTextColor(getColor(R.color.battery_text_muted))
            textSize = 11f
        })
        card.setOnClickListener {
            startActivity(Intent(this, WallpaperPreviewActivity::class.java).putExtra("index", index))
        }
        return card
    }

    /** Miniatura ligera (inSampleSize 8) para la rejilla. */
    private fun thumb(asset: String) = runCatching {
        val opts = BitmapFactory.Options().apply { inSampleSize = 8 }
        BitmapFactory.decodeStream(assets.open(asset), null, opts)
    }.getOrNull()
}
