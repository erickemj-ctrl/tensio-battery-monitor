// TENSIO Battery Monitor — SessionTrackerTest (home/historial)
// Pruebas JVM de las funciones puras: ETA, sesiones, próximo nivel y
// resumen semanal.
package com.emjapps.tensio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test

class SessionTrackerTest {

    private val now = 1_700_000_000_000L
    private fun min(m: Long) = m * 60_000L

    // ---------- ETA ----------

    @Test
    fun etaSinMuestrasSuficientesEsNula() {
        assertNull(SessionTracker.computeEtaMinutes(emptyList(), 80, now))
        assertNull(SessionTracker.computeEtaMinutes(listOf(now to 50), 80, now))
    }

    @Test
    fun etaCalculaRitmoObservado() {
        //10 % en10 min →1 %/min → faltan30 % →30 min
        val samples = listOf((now - min(10)) to 50, now to 60)
        val eta = SessionTracker.computeEtaMinutes(samples, 90, now)
        assertNotNull(eta)
        assertEquals(30, eta)
    }

    @Test
    fun etaNulaSinRitmoAscendente() {
        val flat = listOf((now - min(10)) to 60, now to 60)
        assertNull(SessionTracker.computeEtaMinutes(flat, 80, now))
        val down = listOf((now - min(10)) to 60, now to 55)
        assertNull(SessionTracker.computeEtaMinutes(down, 80, now))
    }

    @Test
    fun etaIgnoraMuestrasViejas() {
        val old = listOf((now - min(60)) to 10, (now - min(45)) to 20)
        assertNull(SessionTracker.computeEtaMinutes(old, 80, now))
    }

    @Test
    fun etaNulaSiYaAlcanzoElObjetivo() {
        val samples = listOf((now - min(10)) to 75, now to 82)
        assertNull(SessionTracker.computeEtaMinutes(samples, 80, now))
    }

    // ---------- Sesiones ----------

    @Test
    fun sesionSumaMinutosYPuntos() {
        val (minutes, points) = SessionTracker.sessionSummary(now, 20, now + min(38), 50)
        assertEquals(38, minutes)
        assertEquals(30, points)
    }

    @Test
    fun sesionNuncaNegativa() {
        val (minutes, points) = SessionTracker.sessionSummary(now, 50, now - min(5), 40)
        assertEquals(0, minutes)
        assertEquals(0, points)
    }

    // ---------- Próximo nivel (ETA y «próximo aviso») ----------

    @Test
    fun proximoNivelAlCargarEsElSuperior() {
        val all: (Int) -> Boolean = { true }
        assertEquals(60, SessionTracker.nextLevel(50, charging = true, enabled = all))
        assertEquals(100, SessionTracker.nextLevel(95, charging = true, enabled = all))
    }

    @Test
    fun proximoNivelAlDescargarEsElInferior() {
        val all: (Int) -> Boolean = { true }
        assertEquals(80, SessionTracker.nextLevel(85, charging = false, enabled = all))
        assertEquals(10, SessionTracker.nextLevel(15, charging = false, enabled = all))
    }

    @Test
    fun proximoNivelNuloSinActivos() {
        val none: (Int) -> Boolean = { false }
        assertNull(SessionTracker.nextLevel(50, charging = true, enabled = none))
        assertNull(SessionTracker.nextLevel(50, charging = false, enabled = none))
    }

    @Test
    fun proximoNivelRespetaInterruptores() {
        val only: (Int) -> Boolean = { it == 90 }
        assertEquals(90, SessionTracker.nextLevel(50, charging = true, enabled = only))
        assertNull(SessionTracker.nextLevel(50, charging = false, enabled = only))
    }

    @Test
    fun proximoNivelAlDescargarSaltaNivelesInactivos() {
        // Regresión: 60 % bajando con solo 20/80/100 activados debe
        // devolver 20 (no null: el mayor ACTIVADO por debajo, no el
        // mayor absoluto)
        val defaults: (Int) -> Boolean = { it == 20 || it == 80 || it == 100 }
        assertEquals(20, SessionTracker.nextLevel(60, charging = false, enabled = defaults))
        assertEquals(80, SessionTracker.nextLevel(95, charging = false, enabled = defaults))
    }

    @Test
    fun eliminarSesionQuitaSoloLaElegida() {
        val raw = """[{"s":1000,"d":10,"a":20,"b":50,"p":30},{"s":2000,"d":20,"a":40,"b":80,"p":40}]"""
        val out = org.json.JSONArray(SessionTracker.removeSessionJson(raw, 1000L))
        assertEquals(1, out.length())
        assertEquals(2000L, out.getJSONObject(0).optLong("s"))
    }

    @Test
    fun eliminarSesionInexistenteNoCambiaElHistorial() {
        val raw = """[{"s":1000,"d":10,"a":20,"b":50,"p":30}]"""
        val out = org.json.JSONArray(SessionTracker.removeSessionJson(raw, 9999L))
        assertEquals(1, out.length())
        assertEquals(1000L, out.getJSONObject(0).optLong("s"))
        assertEquals(30, out.getJSONObject(0).optInt("p"))
    }

    // ---------- Muestras ----------

    @Test
    fun muestrasIdaYVuelta() {
        val samples = listOf(now to 10, now + 1000 to 11)
        val raw = SessionTracker.serializeSamples(samples)
        assertEquals(samples, SessionTracker.parseSamples(raw))
        assertEquals(emptyList<Pair<Long, Int>>(), SessionTracker.parseSamples(null))
        assertEquals(emptyList<Pair<Long, Int>>(), SessionTracker.parseSamples(""))
    }

    // ---------- Resumen semanal (Historial) ----------

    @Test
    fun resumenSemanalVacio() {
        val (count, avg) = SessionTracker.lastWeekSummary(emptyList(), now)
        assertEquals(0, count)
        assertNull(avg)
    }

    @Test
    fun resumenSemanalCuentaYMediaDeLaSemana() {
        val day = 24L * 3600_000L
        val entries = listOf(
            SessionTracker.SessionUi(false, 40, 30, now - day),
            SessionTracker.SessionUi(false, 60, 20, now - 2 * day),
            SessionTracker.SessionUi(false, 80, 10, now - 30 * day) // fuera de la semana
        )
        val (count, avg) = SessionTracker.lastWeekSummary(entries, now)
        assertEquals(2, count)
        assertEquals(50, avg) // (40+60)/2
    }

    // ---------- Datos (gráficas) ----------

    @Test
    fun totalesPorDiaSumanSesionesYRellenanCeros() {
        val day = 24L * 3600_000L
        val entries = listOf(
            SessionTracker.SessionUi(false, 30, 10, now - day),           // ayer
            SessionTracker.SessionUi(false, 15, 5, now - day - 3600_000L) // ayer, otra
        )
        val totals = SessionTracker.dailyTotals(entries, 3, now)
        assertEquals(3, totals.size)                     // hace2 días, ayer, hoy
        assertEquals(0, totals[0].second)                // sin sesiones
        assertEquals(45, totals[1].second)               // 30+15
        assertEquals(0, totals[2].second)                // hoy sin sesiones
    }

    @Test
    fun totalesPorSemanaAgrupanCorrectamente() {
        val week = 7L * 24 * 3600_000L
        val entries = listOf(
            SessionTracker.SessionUi(false, 50, 10, now - 3 * 24 * 3600_000L), // semana actual
            SessionTracker.SessionUi(false, 20, 10, now - 10 * 24 * 3600_000L) // semana anterior
        )
        val totals = SessionTracker.weeklyTotals(entries, 2, now)
        assertEquals(2, totals.size)
        assertEquals(20, totals[0].second) // semana vieja
        assertEquals(50, totals[1].second) // semana reciente
        assertEquals(week, totals[1].first - totals[0].first)
    }

    @Test
    fun incrementoMedioNuloSinDatos() {
        assertNull(SessionTracker.avgPoints(emptyList()))
        assertEquals(20, SessionTracker.avgPoints(listOf(
            SessionTracker.SessionUi(false, 10, 30, now),
            SessionTracker.SessionUi(false, 10, 10, now)
        )))
    }
}
