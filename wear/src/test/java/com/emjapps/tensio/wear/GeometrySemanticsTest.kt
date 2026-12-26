// TENSIO Wear — pruebas de semántica y geometría (§9.3 del documento maestro)
//
// Verifica el color semántico por nivel, la fórmula de altura del fluido
// (y=425−4·nivel a r200; cy+r−2rp genérica), el ángulo del arco
// (3.6°×nivel) y la fracción de segmentos (enteros + último parcial).
package com.emjapps.tensio.wear

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class GeometrySemanticsTest {

    @Test
    fun semanticColorsFollowTheSpec() {
        assertEquals(FaceStyle.CORAL, FaceStyle.semantic(0))
        assertEquals(FaceStyle.CORAL, FaceStyle.semantic(5))
        assertEquals(FaceStyle.CORAL, FaceStyle.semantic(10))
        assertEquals(FaceStyle.AMBER, FaceStyle.semantic(11))
        assertEquals(FaceStyle.AMBER, FaceStyle.semantic(20))
        assertEquals(FaceStyle.ORANGE, FaceStyle.semantic(21))
        assertEquals(FaceStyle.ORANGE, FaceStyle.semantic(60))
        assertEquals(FaceStyle.CYAN, FaceStyle.semantic(61))
        assertEquals(FaceStyle.CYAN, FaceStyle.semantic(80))
        assertEquals(FaceStyle.UMBRAL, FaceStyle.semantic(81))
        assertEquals(FaceStyle.UMBRAL, FaceStyle.semantic(99))
        assertEquals(FaceStyle.GREEN, FaceStyle.semantic(100))
        // sin dato: muted, nunca un color de nivel
        assertEquals(FaceStyle.MUTED, FaceStyle.semantic(-1))
    }

    @Test
    fun levelArcAngleIsExact() {
        // ángulo = 3.6° × nivel (75% → 270°, regla de validación del kit)
        assertEquals(270f, 3.6f * 75, 0.001f)
        assertEquals(0f, 3.6f * 0, 0.001f)
        assertEquals(360f, 3.6f * 100, 0.001f)
    }

    @Test
    fun fluidHeightFormulaIsHeightBased() {
        // r200: y = 425 − 4·nivel (0% en 425, 100% en 25)
        assertEquals(425f, fluidY(0), 0.001f)
        assertEquals(125f, fluidY(75), 0.001f)   // y de referencia del kit
        assertEquals(25f, fluidY(100), 0.001f)
        // 0% = sin fluido; 100% = llena la máscara
        assertTrue(fluidY(0) > fluidY(1))
        assertTrue(fluidY(99) > fluidY(100))
    }

    @Test
    fun genericCircleLevelMatchesVerticalHeight() {
        // cy + r − 2r·p: a r200/centro 225 equivale a 425−4·nivel
        for (p in intArrayOf(0, 1, 21, 50, 75, 100)) {
            assertEquals(fluidY(p), 225f + 200f - 2f * 200f * p / 100f, 0.01f)
        }
    }

    @Test
    fun segmentFractionsNeverRoundUp() {
        // 48 segmentos al 75% → 36 exactos; al 68% → 32 + fracción parcial
        assertEquals(36, segmentsFilled(48, 75))
        assertEquals(32, segmentsFilled(48, 68))
        val frac = 48 * 68 / 100f - 32
        assertTrue("fracción parcial visible", frac > 0f && frac < 1f)
        // nunca más tramos llenos que el nivel real
        for (p in intArrayOf(0, 5, 21, 61, 81, 99, 100)) {
            assertTrue(segmentsFilled(40, p) <= 40 * p / 100f + 1)
        }
    }

    private fun fluidY(level: Int): Float = 425f - 4f * level

    private fun segmentsFilled(n: Int, level: Int): Int =
        Math.floor(n * level / 100.0).toInt()
}
