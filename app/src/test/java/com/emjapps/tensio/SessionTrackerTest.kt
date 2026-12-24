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
}
