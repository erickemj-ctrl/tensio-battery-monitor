// TENSIO Battery Monitor — SessionTracker (home)
//
// Datos locales nuevos del rediseño «Inicio» (todo en preferencias del
// dispositivo; sin red):
//
//  1. Sesiones de carga: se inician al conectar el cargador y se
//     cierran al desconectar; duración y «puntos» (puntos porcentuales
//     ganados) se guardan en una lista local (máx.50) que servirá de
//     base a la pestaña Historial.
//  2. Estimación de tiempo (ETA): mientras carga, se guardan muestras
//     (hora, %) de los últimos30 min; con el ritmo observado se
//     estima el minuto en que alcanzará el objetivo. Es una
//     ESTIMACIÓN honesta: sin muestras suficientes no se muestra.
//  3. Próximo aviso: qué umbral se cruzará primero según la dirección.
//
// Las funciones puras son testeables en JVM (sin Android).
package com.emjapps.tensio

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import java.util.Calendar

object SessionTracker {

    private const val SAMPLES_MAX_AGE_MS = 30L * 60_000L   //30 min
    private const val SAMPLES_MAX = 20
    private const val TEMP_MAX_AGE_MS = 120L * 60_000L     //2 h
    private const val TEMP_MAX = 120
    const val SESSIONS_MAX = 50

    data class SessionUi(
        val active: Boolean,
        val minutes: Int,
        val points: Int,
        val startMs: Long,
        val startPct: Int = 0,
        val endPct: Int = 0,
        val tempTenths: Int = 0
    )

    // ================= Funciones puras (tests JVM) =================

    /** Minutos hasta alcanzar `target` según el ritmo observado; null si no hay datos. */
    fun computeEtaMinutes(samples: List<Pair<Long, Int>>, target: Int, now: Long): Int? {
        val fresh = samples
            .filter { now - it.first in 0..SAMPLES_MAX_AGE_MS && it.second in 0..100 }
            .sortedBy { it.first }
        if (fresh.size < 2) return null
        val first = fresh.first()
        val last = fresh.last()
        if (last.second >= target) return null            // ya llegó
        val minutesSpan = (last.first - first.first) / 60_000.0
        if (minutesSpan <= 0.0) return null
        val rate = (last.second - first.second) / minutesSpan   // %/min
        if (rate <= 0.0) return null                      // sin ritmo ascendente
        val eta = Math.ceil((target - last.second) / rate).toInt()
        return eta.coerceIn(1, 24 * 60)
    }

    /**
     * Próximo nivel activado en la dirección del movimiento: hacia
     * arriba si carga, hacia abajo si descarga (ETA y «próximo aviso»).
     * Función pura (testeable en JVM).
     */
    fun nextLevel(percent: Int, charging: Boolean, enabled: (Int) -> Boolean): Int? =
        if (charging) {
            (10..100 step 10).firstOrNull { it > percent && enabled(it) }
        } else {
            (10..100 step 10).filter { it < percent && enabled(it) }.maxOrNull()
        }

    // ---------- Datos (mockup «Charging Insights») ----------

    /**
     * Minutos de carga por día de los últimos `days` días (el último es
     * «hoy»): lista (inicioDelDía, minutos) — días sin sesiones = 0.
     * Función pura.
     */
    fun dailyTotals(entries: List<SessionUi>, days: Int, now: Long): List<Pair<Long, Int>> {
        val out = mutableListOf<Pair<Long, Int>>()
        for (offset in days - 1 downTo 0) {
            val day = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, -offset)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val start = day.timeInMillis
            val end = start + DAY_MS
            out += start to entries.filter { it.startMs in start until end }.sumOf { it.minutes }
        }
        return out
    }

    /**
     * Minutos por semana (ventanas de7 días hacia atrás, la última
     * termina hoy): lista (inicioDeSemana, minutos). Función pura.
     */
    fun weeklyTotals(entries: List<SessionUi>, weeks: Int, now: Long): List<Pair<Long, Int>> {
        val out = mutableListOf<Pair<Long, Int>>()
        for (k in weeks downTo 1) {
            val end = now - (k - 1) * WEEK_MS
            val start = end - WEEK_MS
            out += start to entries.filter { it.startMs in start until end }.sumOf { it.minutes }
        }
        return out
    }

    /** Puntos porcentuales medios por sesión (null si no hay datos). */
    fun avgPoints(entries: List<SessionUi>): Int? {
        if (entries.isEmpty()) return null
        return entries.map { it.points }.average().toInt()
    }

    private const val DAY_MS = 24L * 3600_000L
    private const val WEEK_MS = 7L * DAY_MS
    /** (minutos, puntos) de una sesión. */
    fun sessionSummary(startMs: Long, startPct: Int, nowMs: Long, nowPct: Int): Pair<Int, Int> {
        val minutes = ((nowMs - startMs) / 60_000L).toInt().coerceAtLeast(0)
        val points = (nowPct - startPct).coerceAtLeast(0)
        return minutes to points
    }

    fun parseSamples(raw: String?): List<Pair<Long, Int>> =
        raw.orEmpty().split(';').mapNotNull { chunk ->
            val parts = chunk.split(',')
            if (parts.size == 2) {
                val t = parts[0].toLongOrNull()
                val p = parts[1].toIntOrNull()
                if (t != null && p != null) t to p else null
            } else null
        }

    fun serializeSamples(samples: List<Pair<Long, Int>>): String =
        samples.joinToString(";") { "${it.first},${it.second}" }

    // ================= Lado Android (preferencias) =================

    private fun prefs(context: Context): SharedPreferences = Prefs.get(context)

    /**
     * Llamar en cada evento de batería (servicio): gestiona la sesión
     * conectado/desconectado y guarda muestras para la ETA.
     */
    fun onBattery(context: Context, s: BatterySnapshot) {
        val p = prefs(context)
        val now = System.currentTimeMillis()
        val connected = s.plugged != 0
        val active = p.getBoolean(Prefs.SESSION_ACTIVE, false)

        if (connected && !active) {
            p.edit()
                .putBoolean(Prefs.SESSION_ACTIVE, true)
                .putLong(Prefs.SESSION_START_MS, now)
                .putInt(Prefs.SESSION_START_PCT, s.percent)
                .putString(Prefs.ETA_SAMPLES, "")
                .apply()
        } else if (!connected && active) {
            val startMs = p.getLong(Prefs.SESSION_START_MS, now)
            val startPct = p.getInt(Prefs.SESSION_START_PCT, s.percent)
            val (minutes, points) = sessionSummary(startMs, startPct, now, s.percent)
            appendHistory(p, startMs, minutes, startPct, s.percent, s.tempTenths)
            p.edit()
                .putBoolean(Prefs.SESSION_ACTIVE, false)
                .putLong(Prefs.LAST_SESSION_START_MS, startMs)
                .putInt(Prefs.LAST_SESSION_MIN, minutes)
                .putInt(Prefs.LAST_SESSION_POINTS, points)
                .putString(Prefs.ETA_SAMPLES, "")
                .apply()
            return
        }

        // Muestras de ritmo mientras esté conectado (solo si cambia el %)
        if (connected) {
            val samples = parseSamples(p.getString(Prefs.ETA_SAMPLES, null))
            if (samples.lastOrNull()?.second != s.percent) {
                val updated = (samples + (now to s.percent))
                    .filter { now - it.first <= SAMPLES_MAX_AGE_MS }
                    .takeLast(SAMPLES_MAX)
                p.edit().putString(Prefs.ETA_SAMPLES, serializeSamples(updated)).apply()
            }
        }

        // Muestras de temperatura (gráfica «Evolución de temperatura»)
        if (s.tempTenths > 0) {
            val temps = parseSamples(p.getString(Prefs.TEMP_SAMPLES, null))
            if (temps.lastOrNull()?.second != s.tempTenths) {
                val updated = (temps + (now to s.tempTenths))
                    .filter { now - it.first <= TEMP_MAX_AGE_MS }
                    .takeLast(TEMP_MAX)
                p.edit().putString(Prefs.TEMP_SAMPLES, serializeSamples(updated)).apply()
            }
        }
    }

    /** Lista de muestras actuales para la ETA. */
    fun etaSamples(context: Context): List<Pair<Long, Int>> =
        parseSamples(prefs(context).getString(Prefs.ETA_SAMPLES, null))

    /** Serie de temperatura (últimas2 h) para la gráfica. */
    fun tempSamples(context: Context): List<Pair<Long, Int>> =
        parseSamples(prefs(context).getString(Prefs.TEMP_SAMPLES, null))

    /** Sesión visible para el home: activa o la última cerrada. */
    fun currentSession(context: Context, percent: Int, now: Long = System.currentTimeMillis()): SessionUi? {
        val p = prefs(context)
        return if (p.getBoolean(Prefs.SESSION_ACTIVE, false)) {
            val startMs = p.getLong(Prefs.SESSION_START_MS, now)
            val startPct = p.getInt(Prefs.SESSION_START_PCT, 0)
            val (m, pts) = sessionSummary(startMs, startPct, now, percent)
            SessionUi(true, m, pts, startMs)
        } else {
            val startMs = p.getLong(Prefs.LAST_SESSION_START_MS, 0L)
            if (startMs <= 0L) null
            else SessionUi(
                false,
                p.getInt(Prefs.LAST_SESSION_MIN, 0),
                p.getInt(Prefs.LAST_SESSION_POINTS, 0),
                startMs
            )
        }
    }

    /** Historial local (máx.50) para la pestaña Historial. */
    fun history(context: Context): List<SessionUi> {
        val raw = prefs(context).getString(Prefs.HISTORY, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                SessionUi(
                    false,
                    o.optInt("d", 0),
                    o.optInt("p", 0),
                    o.optLong("s", 0L),
                    startPct = o.optInt("a", 0),
                    endPct = o.optInt("b", 0),
                    tempTenths = o.optInt("t", 0)
                )
            }
        }.getOrDefault(emptyList())
    }

    /** Elimina la sesión con ese inicio del JSON del historial (pura). */
    fun removeSessionJson(raw: String, startMs: Long): String {
        val arr = JSONArray(raw)
        val out = JSONArray()
        var removed = false
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            if (!removed && o.optLong("s", 0L) == startMs) {
                removed = true
                continue
            }
            out.put(o)
        }
        return out.toString()
    }

    /** Borra una sesión del historial local (detalle de sesión). */
    fun deleteSession(context: Context, startMs: Long) {
        val p = prefs(context)
        val raw = p.getString(Prefs.HISTORY, "[]") ?: "[]"
        p.edit().putString(Prefs.HISTORY, removeSessionJson(raw, startMs)).apply()
    }

    /**
     * Resumen «Últimos7 días» del mockup: (sesiones, duración media en
     * min o null si no hay datos). Función pura (testeable en JVM).
     */
    fun lastWeekSummary(entries: List<SessionUi>, now: Long): Pair<Int, Int?> {
        val cutoff = now - 7L * 24 * 3600_000L
        val week = entries.filter { it.startMs >= cutoff }
        if (week.isEmpty()) return 0 to null
        val avg = (week.map { it.minutes }.average()).toInt()
        return week.size to avg
    }

    /** El % real lo conoce la UI; solo se necesita para la sesión activa (ver currentSession). */

    private fun appendHistory(
        p: SharedPreferences, startMs: Long, minutes: Int,
        startPct: Int, endPct: Int, tempTenths: Int
    ) {
        val arr = runCatching { JSONArray(p.getString(Prefs.HISTORY, "[]") ?: "[]") }
            .getOrDefault(JSONArray())
        val obj = org.json.JSONObject().apply {
            put("s", startMs); put("d", minutes); put("a", startPct)
            put("b", endPct); put("t", tempTenths)
        }
        arr.put(obj)
        while (arr.length() > SESSIONS_MAX) arr.remove(0)
        p.edit().putString(Prefs.HISTORY, arr.toString()).apply()
    }
}
