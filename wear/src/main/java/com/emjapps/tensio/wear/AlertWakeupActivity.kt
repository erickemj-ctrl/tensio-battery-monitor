// TENSIO Wear — encendido de pantalla al llegar una alerta
//
// Actividad transparente que ENCIENTE la pantalla del reloj si está
// apagada (setTurnScreenOn + setShowWhenLocked) y se mantiene visible
// mientras dura la alerta. Tocar la pantalla la cierra; la alerta en sí
// la dibuja la esfera (FaceAlert) detrás de esta ventana.
package com.emjapps.tensio.wear

import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager

class AlertWakeupActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Encender la pantalla aunque esté apagada y mostrarse sobre la
        // pantalla de bloqueo del reloj (API 27+).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
        )
        val view = View(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { finish() }
        }
        setContentView(view)
        handler.postDelayed({ finish() }, FaceAlert.VISIBLE_MS + 500L)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
