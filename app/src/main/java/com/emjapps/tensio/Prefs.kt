// AURORA CHARGE — Prefs (F2): claves, valores por defecto y almacén
//
// Preferencias configurables (la UI viene en F3) más el estado interno
// del motor de alertas, que debe persistir entre reinicios, procesos
// eliminados y ciclos de carga. Todo vive en el almacenamiento privado
// de la app: sin red, sin cuentas, sin telemetría.
package com.emjapps.tensio

import android.content.Context
import android.content.SharedPreferences

/** Almacén mínimo que usa el motor (permite tests JVM sin Android). */
interface StateStore {
    fun getInt(key: String, def: Int): Int
    fun getBool(key: String, def: Boolean): Boolean
    fun putInt(key: String, value: Int)
    fun putBool(key: String, value: Boolean)
}

class PrefsStore(private val prefs: SharedPreferences) : StateStore {
    override fun getInt(key: String, def: Int): Int = prefs.getInt(key, def)
    override fun getBool(key: String, def: Boolean): Boolean = prefs.getBoolean(key, def)
    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }
    override fun putBool(key: String, value: Boolean) {
        prefs.edit().putBoolean(key, value).apply()
    }
}

object Prefs {
    const val FILE = "tensio_prefs"

    // --- Preferencias configurables (UI en F3) ---
    const val TARGET_PERCENT = "target_percent"     // tope de carga
    const val LOW_PERCENT = "low_percent"           // mínimo de batería
    const val TEMP_THRESHOLD_C = "temp_threshold_c" // umbral de temperatura (°C)
    const val ENABLE_TARGET = "enable_target"
    const val ENABLE_LOW = "enable_low"
    const val ENABLE_FULL = "enable_full"
    const val ENABLE_PLUG = "enable_plug"
    const val ENABLE_UNPLUG = "enable_unplug"
    const val ENABLE_TEMP = "enable_temp"

    // --- Estado interno del motor (no lo configura el usuario) ---
    const val FIRED_TARGET = "fired_target"
    const val FIRED_LOW = "fired_low"
    const val FIRED_FULL = "fired_full"
    const val FIRED_TEMP = "fired_temp"
    const val LAST_PLUGGED = "last_plugged"
    const val NOTIF_ASKED = "notif_asked"   // F3: ¿ya se pidió POST_NOTIFICATIONS?
    const val APP_LANGUAGE = "app_language" // F3: idioma propio "es"/"en" (nulo = sistema)

    // --- Home (sesiones, ETA, próximo aviso) ---
    const val SESSION_ACTIVE = "session_active"
    const val SESSION_START_MS = "session_start_ms"
    const val SESSION_START_PCT = "session_start_pct"
    const val LAST_SESSION_START_MS = "last_session_start_ms"
    const val LAST_SESSION_MIN = "last_session_min"
    const val LAST_SESSION_POINTS = "last_session_points"
    const val HISTORY = "sessions_history"   // JSON: [{s,d,a,b,t}] máx.50
    const val ETA_SAMPLES = "eta_samples"    // "ms,pct;ms,pct" últimos30 min
    const val TEMP_SAMPLES = "temp_samples"  // "ms,decimas;…" últimas2 h

    // --- Alertas por porcentaje (10..100 de10 en10) + feedback ---
    const val LAST_PERCENT = "last_percent"  // último % observado (cruces)
    const val ALERT_SOUND = "alert_sound"
    const val ALERT_VIBRATE = "alert_vibrate"
    const val DATA_PERIOD = "data_period"    // periodo de Datos: 7/30/90
    const val NIGHT_MODE = "night_mode"      // Configuración: alertas silenciosas
    const val VOICE_ENABLED = "voice_enabled" // Configuración: aviso por voz
    const val VOICE_GENDER = "voice_gender"  // Configuración: "female" | "male"
    const val GREETING = "greeting_key"     // Saludo al conectar: "intro" | "welcome"
    const val VOICE_CHOSEN = "voice_chosen"  // true cuando el usuario elige Sarah/James
    const val POPUP_WHEN = "popup_when"      // Popup: "always" | "programmed"
const val SOUND_THEME = "sound_theme"   // Estilo de sonido: classic|alerta|futuristic|soft
const val CHARGE_ANIM = "charge_anim"   // Animación de carga al conectar (opcional)
const val CHARGE_ANIM_STYLE = "charge_anim_style" // fluid|ring|aurora|battery|metal|neon
const val CHARGE_CLOSE = "charge_close" // Cierre de la animación: 30s|1min|always
const val WATCH_ALERT_STYLE = "watch_alert_style" // Paquete de notificaciones: classic|signature
const val WATCH_HOST = "watch_host"     // IP del reloj (recordada, común a pareo y conexión)
const val WATCH_PORT = "watch_port"     // Puerto de conexión (cambia por sesión)
const val WATCH_PAIR = "watch_pair"     // (legado) IP:puerto + código de pareo
const val WATCH_PAIR_PORT = "watch_pair_port" // Puerto de pareo (cambia por sesión)
const val WATCH_PAIR_CODE = "watch_pair_code" // Código de 6 dígitos del pareo
    const val RING_STYLE = "ring_style"     // Anillo: "classic" | "neon" | "segments"
    const val BATTERY_STYLE = "battery_style" // Batería: "classic" | "fluid"
    const val ENABLE_POPUP = "enable_popup" // Popup visual sobre cualquier pantalla

    /** Clave del interruptor de un nivel (10, 20, … 100). */
    fun levelKey(percent: Int): String = "alert_level_$percent"

    /** Niveles activados por defecto (equivale a los antiguos tope/mínimo/completa). */
    val DEFAULT_LEVELS: Set<Int> = setOf(20, 80, 100)
    const val HOME_STYLE = "home_style"      // "ring" (defecto) | "battery"

    // --- Valores por defecto (decididos en la propuesta) ---
    const val DEFAULT_TARGET = 80   // por defecto 80 % (decisión del usuario)
    const val DEFAULT_LOW = 20      // mínimo inicial sugerido 20 %
    const val DEFAULT_TEMP_C = 40   // umbral conservador

    const val PLUGGED_UNSET = Int.MIN_VALUE

    fun get(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
}
