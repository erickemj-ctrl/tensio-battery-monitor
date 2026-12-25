// TEMPORAL — diagnóstico de ETA con las muestras reales del dispositivo
package com.emjapps.tensio

import org.junit.Assert.assertEquals
import org.junit.Test

class EtaDebugTest {
    @Test
    fun etaConMuestrasReales() {
        val raw = "1798164566631,69;1798165013809,70;1798165303507,71;1798165317259,70;" +
            "1798165375052,69;1798165378364,71;1798165387883,70;1798165441613,69;" +
            "1798165444770,71;1798165448350,70;1798165495084,71;1798165530017,69;" +
            "1798165532806,71;1798165581897,69;1798165585059,71;1798165620943,69;" +
            "1798165623062,71;1798166002599,69;1798166005742,71;1798166080307,72"
        val samples = raw.split(";").map {
            val (t, p) = it.split(",")
            t.toLong() to p.toInt()
        }
        val now = samples.last().first + 3000
        val eta = SessionTracker.computeEtaMinutes(samples, 80, now)
        // 68 min según el ritmo observado en las muestras reales
        assertEquals(68, eta ?: -1)
    }
}
