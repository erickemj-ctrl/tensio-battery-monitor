// TENSIO Battery Monitor — AlertEngineTest
// Pruebas JVM del motor: niveles de porcentaje (10..100 de10 en10),
// carga completa, temperatura con histéresis y conexiones por borde.
package com.emjapps.tensio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlertEngineTest {

    private class FakeStore : StateStore {
        val map = mutableMapOf<String, Any>()
        override fun getInt(key: String, def: Int): Int = map[key] as? Int ?: def
        override fun getBool(key: String, def: Boolean): Boolean = map[key] as? Boolean ?: def
        override fun putInt(key: String, value: Int) { map[key] = value }
        override fun putBool(key: String, value: Boolean) { map[key] = value }
    }

    private fun snap(
        percent: Int,
        status: Int = 2,
        plugged: Int = 1,
        tempTenths: Int = 300
    ) = BatterySnapshot(percent, status, plugged, tempTenths)

    private fun engineWith(store: StateStore = FakeStore()): AlertEngine {
        val engine = AlertEngine(store)
        engine.evaluate(snap(50)) // primera lectura: registra % y fuente sin alertar
        return engine
    }

    // ---------- Niveles de porcentaje ----------

    @Test
    fun nivelSeAvisaAlCruzarAlSubir() {
        val engine = engineWith()
        val hit = engine.evaluate(snap(81))  // cruza80 subiendo (desde50)
        assertEquals(listOf(AlertType.LEVEL to 80), hit.map { it.type to it.value })
    }

    @Test
    fun nivelSeAvisaAlCruzarAlBajar() {
        val store = FakeStore()
        store.putInt(Prefs.LAST_PERCENT, 85)
        val engine = AlertEngine(store)
        val hit = engine.evaluate(snap(79))  // cruza80 bajando
        assertEquals(listOf(AlertType.LEVEL to 80), hit.map { it.type to it.value })
    }

    @Test
    fun sinCruceNoAvisaYNoRepite() {
        val engine = engineWith()
        assertTrue(engine.evaluate(snap(79)).isEmpty())   // aún no llega a80
        val hit = engine.evaluate(snap(80))               // cruza80
        assertEquals(1, hit.size)
        assertTrue(engine.evaluate(snap(81)).isEmpty())   // sin repetir
        assertTrue(engine.evaluate(snap(85)).isEmpty())
    }

    @Test
    fun cadaNivelAvisaUnaVezPorCruce() {
        val store = FakeStore()
        for (p in 10..100 step 10) store.putBool(Prefs.levelKey(p), true) // todos activos
        val engine = AlertEngine(store)
        engine.evaluate(snap(50)) // primera lectura
        val up = engine.evaluate(snap(70))
        assertEquals(listOf(60, 70), up.map { it.value })
        val down = engine.evaluate(snap(49)) // cruza70→49: 50 y 60 (orden del bucle)
        assertEquals(listOf(50, 60), down.map { it.value })
    }

    @Test
    fun nivelDesactivadoNoAvisa() {
        val store = FakeStore()
        store.putBool(Prefs.levelKey(80), false)
        val engine = AlertEngine(store)
        engine.evaluate(snap(50))
        assertTrue(engine.evaluate(snap(81)).isEmpty())
    }

    @Test
    fun primeraLecturaNoDisparaNada() {
        val store = FakeStore()
        val engine = AlertEngine(store)
        assertTrue(engine.evaluate(snap(80)).isEmpty())
    }

    // ---------- Carga completa (interruptor del100 %) ----------

    @Test
    fun cargaCompletaUnaVezYSeRestablece() {
        val engine = engineWith()
        val first = engine.evaluate(snap(100))
        assertEquals(1, first.count { it.type == AlertType.FULL })
        assertTrue(engine.evaluate(snap(100)).isEmpty())
        assertTrue(engine.evaluate(snap(99)).isEmpty()) // reset silencioso
        assertEquals(1, engine.evaluate(snap(100)).count { it.type == AlertType.FULL })
    }

    @Test
    fun interruptorDel100ControlaCompleta() {
        val store = FakeStore()
        store.putBool(Prefs.levelKey(100), false)
        val engine = AlertEngine(store)
        engine.evaluate(snap(50))
        val hit = engine.evaluate(snap(100))
        // No debe llegar el aviso de completa; los cruces de nivel sí
        assertTrue(hit.none { it.type == AlertType.FULL })
    }

    // ---------- Temperatura ----------

    @Test
    fun temperaturaConHisteresisDeDosGrados() {
        val engine = engineWith()
        assertTrue(engine.evaluate(snap(50, tempTenths = 399)).isEmpty())
        val hit = engine.evaluate(snap(50, tempTenths = 400))
        assertEquals(listOf(AlertType.TEMP), hit.map { it.type })
        assertTrue(engine.evaluate(snap(50, tempTenths = 410)).isEmpty())
        assertTrue(engine.evaluate(snap(50, tempTenths = 381)).isEmpty()) // dentro de histéresis
        assertTrue(engine.evaluate(snap(50, tempTenths = 380)).isEmpty()) // reset
        assertEquals(1, engine.evaluate(snap(50, tempTenths = 402)).size)
    }

    // ---------- Conexión / desconexión ----------

    @Test
    fun alertaSoloEnTransicionesRealesDeFuente() {
        val engine = engineWith()
        assertTrue(engine.evaluate(snap(51)).isEmpty())
        val unplug = engine.evaluate(snap(51, plugged = 0))
        assertEquals(listOf(AlertType.UNPLUGGED), unplug.map { it.type })
        assertTrue(engine.evaluate(snap(51, plugged = 0)).isEmpty())
        val plug = engine.evaluate(snap(52, plugged = 1))
        assertEquals(listOf(AlertType.PLUGGED), plug.map { it.type })
    }

    // ---------- Robustez ----------

    // ---------- Los 10 estados (10..100 de 10 en 10) ----------

    @Test
    fun losDiezEstadosSeDisparanAlCruzarAlSubir() {
        for (p in 10..90 step 10) {
            val store = FakeStore()
            store.putInt(Prefs.LAST_PERCENT, p - 1)
            store.putInt(Prefs.LAST_PLUGGED, 1)
            store.putBool(Prefs.levelKey(p), true)   // nivel activado
            val engine = AlertEngine(store)
            val hit = engine.evaluate(snap(p)).filter { it.type == AlertType.LEVEL }
            assertEquals(
                "debe disparar $p al subir",
                listOf(AlertType.LEVEL to p), hit.map { it.type to it.value }
            )
        }
        // El estado 100 se dispara como FULL («Fully charged»)
        val store = FakeStore()
        store.putInt(Prefs.LAST_PERCENT, 99)
        store.putInt(Prefs.LAST_PLUGGED, 1)
        val hit = AlertEngine(store).evaluate(snap(100))
            .filter { it.type == AlertType.FULL }
        assertEquals(listOf(AlertType.FULL to 100), hit.map { it.type to it.value })
    }

    @Test
    fun losDiezEstadosSeDisparanAlCruzarAlBajar() {
        for (p in 10..90 step 10) {
            val store = FakeStore()
            store.putInt(Prefs.LAST_PERCENT, p + 1)
            store.putInt(Prefs.LAST_PLUGGED, 1)
            store.putBool(Prefs.levelKey(p), true)   // nivel activado
            val engine = AlertEngine(store)
            val hit = engine.evaluate(snap(p)).filter { it.type == AlertType.LEVEL }
            assertEquals(
                "debe disparar $p al bajar",
                listOf(AlertType.LEVEL to p), hit.map { it.type to it.value }
            )
        }
    }

    @Test
    fun cadaEstadoSoloUnaVezPorCruce() {
        val store = FakeStore()
        store.putInt(Prefs.LAST_PERCENT, 75)
        store.putInt(Prefs.LAST_PLUGGED, 1)
        val engine = AlertEngine(store)
        assertEquals(listOf(80), engine.evaluate(snap(85)).map { it.value })
        assertTrue(engine.evaluate(snap(88)).isEmpty())      // sin nuevo cruce
        assertEquals(listOf(80), engine.evaluate(snap(79)).map { it.value })
    }

    @Test
    fun saltosGrandesDisparanTodosLosEstadosCruzados() {
        val store = FakeStore()
        store.putInt(Prefs.LAST_PERCENT, 5)
        store.putInt(Prefs.LAST_PLUGGED, 1)
        for (p in 10..90 step 10) store.putBool(Prefs.levelKey(p), true)  // todos activos
        val hit = AlertEngine(store).evaluate(snap(95))
            .filter { it.type == AlertType.LEVEL }.map { it.value }.sorted()
        assertEquals((10..90 step 10).toList(), hit)
    }

    @Test
    fun primeEvitaCrucesFantasmaTrasReinicio() {
        // El servicio murió al 90 % y revive con el 71 %: NO debe
        // anunciar «80 %» tarde (cruce fantasma); solo sincroniza.
        val store = FakeStore()
        store.putInt(Prefs.LAST_PERCENT, 90)
        store.putInt(Prefs.LAST_PLUGGED, 1)
        val engine = AlertEngine(store)
        engine.prime(snap(71))
        assertTrue(engine.evaluate(snap(71)).isEmpty())
        assertEquals(listOf(80), engine.evaluate(snap(81)).map { it.value })
    }

    @Test
    fun vozEligeElAvisoMasRelevante() {
        // Con varios avisos a la vez: FULL manda; si solo hay niveles,
        // el más cercano al % actual (el recién cruzado); los cambios
        // de conexión mandan sobre los niveles
        val many = listOf(
            Alert(AlertType.LEVEL, 20), Alert(AlertType.LEVEL, 80), Alert(AlertType.FULL, 100)
        )
        assertEquals(AlertType.FULL, VoicePlayer.pickVoice(many, 100)?.type)

        val levels = listOf(Alert(AlertType.LEVEL, 20), Alert(AlertType.LEVEL, 80))
        assertEquals(80, VoicePlayer.pickVoice(levels, 100)?.value)
        assertEquals(20, VoicePlayer.pickVoice(levels, 15)?.value)

        val down = listOf(Alert(AlertType.LEVEL, 20), Alert(AlertType.UNPLUGGED))
        assertEquals(AlertType.UNPLUGGED, VoicePlayer.pickVoice(down, 20)?.type)
    }

    @Test
    fun rachaSinRepeticiones() {
        val engine = engineWith() //50
        var fired = 0
        for (p in 78..95) {
            fired += engine.evaluate(snap(p)).count { it.type == AlertType.LEVEL && it.value == 80 }
        }
        assertEquals(1, fired)
    }

    @Test
    fun preferenciasDesactivadasLimpianBandera() {
        val store = FakeStore()
        store.putBool(Prefs.FIRED_FULL, true)
        store.putBool(Prefs.levelKey(100), false)
        val engine = AlertEngine(store)
        engine.evaluate(snap(100))
        assertFalse(store.getBool(Prefs.FIRED_FULL, true))
    }
}
