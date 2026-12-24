// TENSIO Battery Monitor — SplashActivity (mockup 01_splash)
//
// Presentación de marca al abrir: logo con halo cálido, wordmark,
// tagline y crédito EMJ, con entrada animada y el sonido de inicio
// del TENSIO_SOUND_KIT (respeta el modo nocturno). Tras la
// presentación abre el home. Sin datos, sin red.
package com.emjapps.tensio

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View

class SplashActivity : Activity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.apply(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Entrada suave: halo, logo, wordmark, tagline y filete
        val glow = findViewById<View>(R.id.splash_glow)
        val logo = findViewById<View>(R.id.splash_logo)
        val word = findViewById<View>(R.id.splash_word)
        val tagline = findViewById<View>(R.id.splash_tagline)
        val rule = findViewById<View>(R.id.splash_rule)

        logo.alpha = 0f
        logo.scaleX = 0.92f
        logo.scaleY = 0.92f
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(500).start()
        glow.animate().alpha(1f).setDuration(900).start()
        word.animate().alpha(1f).setStartDelay(250).setDuration(450).start()
        tagline.animate().alpha(1f).setStartDelay(450).setDuration(450).start()
        rule.animate().alpha(1f).setStartDelay(650).setDuration(450).start()

        // Sonido de inicio del kit (jingle de marca: suena al abrir,
        // aunque haya modo nocturno — es una acción explícita del usuario)
        UiSounds.playRaw(this, R.raw.app_startup, 0.35f, force = true)

        Handler(Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }, SPLASH_MS)
    }

    private companion object {
        const val SPLASH_MS = 1700L
    }
}
