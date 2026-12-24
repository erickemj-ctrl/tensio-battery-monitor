// TENSIO Battery Monitor — AboutActivity (Acerca de)
//
// Mockup premium «Acerca de»: logo TENSIO con halo, versión, tarjetas
// de privacidad y alcance honesto, y crédito EMJ Apps con su logo.
// Pantalla de detalle con botón atrás; se abre desde Configuración.
package com.emjapps.tensio

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.widget.TextView

class AboutActivity : Activity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)
        findViewById<TextView>(R.id.btn_back).setOnClickListener { finish() }
    }
}
