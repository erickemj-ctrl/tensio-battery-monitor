// AURORA CHARGE — AlertEngineTest (F2): pruebas unitarias del motor
// JVM puro (sin dispositivo): umbrales, anti-repeticiones, restablecimiento
// de ciclos, bordes de conexión y histéresis de temperatura.
package com.emjapps.ignisbattery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertEngineTest {

    /** Almacén en memoria: mismo contrato que PrefsStore. */
    private class FakeStore : StateStore {
        val map = mutableMapOf<String, Any>()
        override fun getInt(key: String, def: Int): Int = map[key] as? Int ?: def
        override fun getBool(key: String, def: Boolean): Boolean = map[key] as? Boolean ?: def
        override fun putInt(key: String, value: Int) { map[key] = value }
        override fun putBool(key: String, value: Boolean) { map[key] = value }
    }

    private fun snap(
        percent: Int,
        status: Int = 2,          // cargando
        plugged: Int = 1,         // AC
        tempTenths: Int = 300     // 30,0 °C
    ) = BatterySnapshot(percent, status, plugged, tempTenths)

    private fun engineWith(store: StateStore = FakeStore()): AlertEngine {
        val engine = AlertEngine(store)
        engine.evaluate(snap(50)) // primera lectura: registra fuente sin alertar
        return engine
    }

    // --- Tope de carga ---

    @Test
    fun elTopeDisparaUnaSolaVezPorCiclo() {
        val engine = engineWith()
        val first = engine.evaluate(snap(80))
        assertEquals(listOf(AlertType.TARGET), first.map { it.type })
        assertEquals(Prefs.DEFAULT_TARGET, first[0].value)

        assertTrue(engine.evaluate(snap(81)).isEmpty())
        assertTrue(engine.evaluate(snap(90)).isEmpty())
    }

    @Test
    fun elTopeSeRestableceAlBajarDelUmbralYVuelveADisparar() {
        val engine = engineWith()
        assertEquals(1, engine.evaluate(snap(80)).size)

        // Bajar del umbral: restablece sin alertar
        assertTrue(engine.evaluate(snap(79)).isEmpty())

        // Nuevo ciclo: vuelve a disparar una sola vez
        assertEquals(1, engine.evaluate(snap(80)).size)
        assertTrue(engine.evaluate(snap(80)).isEmpty())
    }

    @Test
    fun elUmbralDelTopeEsConfigurable() {
        val store = FakeStore()
        store.putInt(Prefs.TARGET_PERCENT, 90)
        val engine = engineWith(store)

        assertTrue(engine.evaluate(snap(85)).isEmpty())
        val hit = engine.evaluate(snap(90))
        assertEquals(listOf(AlertType.TARGET), hit.map { it.type })
        assertEquals(90, hit[0].value)
    }

    // --- Mínimo de batería ---

    @Test
    fun elMinimoDisparaAlBajarYSeRestableceAlSubir() {
        val engine = engineWith()

        assertTrue(engine.evaluate(snap(21)).isEmpty())
        val hit = engine.evaluate(snap(20))
        assertEquals(listOf(AlertType.LOW), hit.map { it.type })
        assertEquals(Prefs.DEFAULT_LOW, hit[0].value)

        assertTrue(engine.evaluate(snap(20)).isEmpty()) // sin repetir
        assertTrue(engine.evaluate(snap(25)).isEmpty()) // sube: restablece
        assertEquals(1, engine.evaluate(snap(15)).size) // nuevo ciclo
    }

    // --- Carga completa ---

    @Test
    fun cargaCompletaDisparaUnaVezYSeRestableceAlBajar() {
        val engine = engineWith()

        // A 100 % pueden coincidir tope y completa: se cuenta por tipo.
        val first = engine.evaluate(snap(100))
        assertEquals(1, first.count { it.type == AlertType.FULL })

        assertTrue(engine.evaluate(snap(100)).isEmpty())

        assertTrue(engine.evaluate(snap(99)).isEmpty()) // restablece
        assertEquals(1, engine.evaluate(snap(100)).count { it.type == AlertType.FULL })
    }

    // --- Conexión / desconexión ---

    @Test
    fun primeraLecturaNoAlertaDeConexion() {
        val store = FakeStore()
        val engine = AlertEngine(store)
        assertTrue(engine.evaluate(snap(50)).isEmpty())
    }

    @Test
    fun alertaSoloEnTransicionesRealesDeFuente() {
        val engine = engineWith()

        assertTrue(engine.evaluate(snap(50)).isEmpty())       // sigue con AC
        assertTrue(engine.evaluate(snap(51)).isEmpty())       // sigue con AC

        val unplug = engine.evaluate(snap(51, plugged = 0))
        assertEquals(listOf(AlertType.UNPLUGGED), unplug.map { it.type })

        assertTrue(engine.evaluate(snap(51, plugged = 0)).isEmpty()) // sin repetir

        val plug = engine.evaluate(snap(52, plugged = 1))
        assertEquals(listOf(AlertType.PLUGGED), plug.map { it.type })
    }

    // --- Temperatura ---

    @Test
    fun temperaturaDisparaConHisteresisDeDosGrados() {
        val engine = engineWith()

        assertTrue(engine.evaluate(snap(50, tempTenths = 300)).isEmpty())
        assertTrue(engine.evaluate(snap(50, tempTenths = 399)).isEmpty())

        val hit = engine.evaluate(snap(50, tempTenths = 400)) // 40,0 °C = umbral
        assertEquals(listOf(AlertType.TEMP), hit.map { it.type })
        assertEquals(400, hit[0].value)

        assertTrue(engine.evaluate(snap(50, tempTenths = 410)).isEmpty()) // sin repetir
        // 38,5 °C: aún dentro de la histéresis (>= 38,0) → sigue disparada
        assertTrue(engine.evaluate(snap(50, tempTenths = 385)).isEmpty())
        assertTrue(engine.evaluate(snap(50, tempTenths = 381)).isEmpty())

        // Por debajo de umbral-2 °C: restablece
        assertTrue(engine.evaluate(snap(50, tempTenths = 380)).isEmpty())
        assertEquals(1, engine.evaluate(snap(50, tempTenths = 402)).size)
    }

    // --- Preferencias desactivadas ---

    @Test
    fun preferenciasDesactivadasNoDisparanYLimpianLaBandera() {
        val store = FakeStore()
        store.putBool(Prefs.FIRED_TARGET, true)   // bandera previa
        store.putBool(Prefs.ENABLE_TARGET, false)
        val engine = AlertEngine(store)
        engine.evaluate(snap(50))

        assertTrue(engine.evaluate(snap(99)).isEmpty())
        assertFalse(store.getBool(Prefs.FIRED_TARGET, true)) // limpiada
    }

    // --- Robustez ---

    @Test
    fun sinRepeticionesEnUnaRachaDeActualizaciones() {
        val engine = engineWith()
        var fired = 0
        for (p in 78..95) {
            fired += engine.evaluate(snap(p)).count { it.type == AlertType.TARGET }
        }
        assertEquals(1, fired) // una sola vez en toda la racha
    }
}
