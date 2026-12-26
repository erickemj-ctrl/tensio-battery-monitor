package com.emjapps.tensio

import android.app.Activity
import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import java.io.File

/**
 * Vista previa de un fondo Super AMOLED con acciones reales:
 * aplicar (inicio / bloqueo / ambos), guardar en Descargas y compartir.
 */
class WallpaperPreviewActivity : Activity() {

    private lateinit var wp: AmoledWallpaper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallpaper_preview)

        val index = intent.getIntExtra("index", 0)
        wp = WallpapersActivity.catalog().getOrNull(index) ?: return finish()

        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }
        findViewById<TextView>(R.id.wp_name).text = getString(wp.nameRes)
        findViewById<TextView>(R.id.wp_desc).text = getString(wp.descRes)
        findViewById<TextView>(R.id.wp_meta).text = if (wp.blackPct != null) {
            getString(R.string.wp_black_pct, wp.blackPct)
        } else {
            getString(R.string.wp_studio_edition)
        }
        findViewById<ImageView>(R.id.wp_image).setImageBitmap(previewBitmap())

        findViewById<TextView>(R.id.btn_wp_home).setOnClickListener {
            apply(WallpaperManager.FLAG_SYSTEM)
        }
        findViewById<TextView>(R.id.btn_wp_lock).setOnClickListener {
            apply(WallpaperManager.FLAG_LOCK)
        }
        findViewById<TextView>(R.id.btn_wp_both).setOnClickListener {
            apply(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
        }
        findViewById<TextView>(R.id.btn_wp_save).setOnClickListener {
            Thread {
                val uri = saveToDownloads()
                runOnUiThread {
                    if (uri != null) {
                        Toast.makeText(this, getString(R.string.wp_saved_ok), Toast.LENGTH_SHORT).show()
                    }
                }
            }.start()
        }
        findViewById<TextView>(R.id.btn_wp_share).setOnClickListener {
            Thread {
                val uri = saveToDownloads()
                runOnUiThread {
                    if (uri != null) {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "image/png"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        startActivity(Intent.createChooser(send, getString(R.string.wp_share)))
                    }
                }
            }.start()
        }
    }

    /** Bitmap de vista previa a media resolución (menos memoria). */
    private fun previewBitmap() = runCatching {
        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
        BitmapFactory.decodeStream(assets.open(wp.asset), null, opts)
    }.getOrNull()

    /** Aplica el fondo con WallpaperManager (a resolución completa). */
    private fun apply(which: Int) {
        Thread {
            val ok = runCatching {
                val bmp = BitmapFactory.decodeStream(assets.open(wp.asset))
                    ?: error("decode")
                WallpaperManager.getInstance(this).setBitmap(bmp, null, true, which)
            }.isSuccess
            runOnUiThread {
                Toast.makeText(
                    this,
                    getString(if (ok) R.string.wp_set_ok else R.string.wp_set_error),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }.start()
    }

    /**
     * Guarda una copia del PNG:
     *  - Android 10+: Descargas vía MediaStore (sin permisos)
     *  - Android 8/9: carpeta de la app (se informa de la ruta)
     */
    private fun saveToDownloads(): Uri? {
        val name = "TENSIO_${wp.asset.substringAfterLast('/').removeSuffix(".png").uppercase()}.png"
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, name)
                put(MediaStore.Downloads.MIME_TYPE, "image/png")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
            runCatching {
                contentResolver.openOutputStream(uri)?.use { out ->
                    assets.open(wp.asset).copyTo(out)
                }
            }.onFailure {
                contentResolver.delete(uri, null, null)
                return null
            }
            uri
        } else {
            val dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: filesDir
            val file = File(dir, name)
            runCatching { file.outputStream().use { out -> assets.open(wp.asset).copyTo(out) } }
                .onFailure { return null }
            runOnUiThread {
                Toast.makeText(this, getString(R.string.wp_saved_fallback, file.absolutePath), Toast.LENGTH_LONG).show()
            }
            null
        }
    }
}
