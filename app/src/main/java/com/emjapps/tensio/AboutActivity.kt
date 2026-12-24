// TENSIO Battery Monitor — AboutActivity (Acerca de)
//
// Mockup premium «Acerca de»: logo TENSIO con halo, versión, tarjetas
// de privacidad y alcance honesto, y crédito EMJ Apps con su logo.
// Pantalla de detalle con botón atrás; se abre desde Configuración.
package com.emjapps.tensio

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView

class AboutActivity : Activity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)
        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }

        // Apoya el proyecto (Ko-fi)
        findViewById<View>(R.id.btn_support).setOnClickListener {
            startActivity(
                Intent(Intent.ACTION_VIEW, android.net.Uri.parse(getString(R.string.support_url)))
            )
        }

        // Versión real de la APK (consistente siempre)
        val version = runCatching {
            packageManager.getPackageInfo(packageName, 0).versionName
        }.getOrDefault("1.0")
        findViewById<TextView>(R.id.tv_about_version).text =
            getString(R.string.about_version_fmt, version)
    }
}
