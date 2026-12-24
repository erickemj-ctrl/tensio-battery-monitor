// TENSIO Battery Monitor — LocaleHelper (F3): idioma propio de la app
//
// Permite elegir ES/EN dentro de la app sin cambiar el idioma del
// sistema (solicitado por el usuario). Sin dependencias de AppCompat:
// se envuelve el Context base con createConfigurationContext en
// attachBaseContext de cada Activity y del servicio.
//
// Si el usuario nunca eligió idioma, la app sigue al sistema.
package com.emjapps.tensio

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LocaleHelper {

    /** Código efectivo para la UI: elección guardada o el del sistema. */
    fun code(context: Context): String {
        val stored = prefs(context).getString(Prefs.APP_LANGUAGE, null)
        if (stored == "es" || stored == "en") return stored
        return if (Locale.getDefault().language == "en") "en" else "es"
    }

    /** Envuelve el Context base si hay elección guardada (si no, sistema). */
    fun apply(base: Context): Context {
        val stored = prefs(base).getString(Prefs.APP_LANGUAGE, null)
        if (stored != "es" && stored != "en") return base
        val locale = Locale(stored)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(Prefs.FILE, Context.MODE_PRIVATE)
}
