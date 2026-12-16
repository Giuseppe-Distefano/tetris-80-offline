package com.tetris80.offline.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassicRulesTest {

    @Test
    fun `scoring matches classic 1980s NES formula`() {
        // Livello 0 -> moltiplicatore 1
        assertEquals(40, ClassicRules.lineClearScore(1, 0))
        assertEquals(100, ClassicRules.lineClearScore(2, 0))
        assertEquals(300, ClassicRules.lineClearScore(3, 0))
        assertEquals(1200, ClassicRules.lineClearScore(4, 0))

        // Livello 9 -> moltiplicatore 10
        assertEquals(400, ClassicRules.lineClearScore(1, 9))
        assertEquals(1000, ClassicRules.lineClearScore(2, 9))
        assertEquals(3000, ClassicRules.lineClearScore(3, 9))
        assertEquals(12000, ClassicRules.lineClearScore(4, 9))

        // 0 o valori non validi
        assertEquals(0, ClassicRules.lineClearScore(0, 5))
    }

    @Test
    fun `gravity curve decreases monotonically and matches NES breakpoints`() {
        assertEquals(800L, ClassicRules.gravityIntervalMs(0))
        assertEquals(100L, ClassicRules.gravityIntervalMs(9))
        assertEquals(83L, ClassicRules.gravityIntervalMs(10))
        assertEquals(33L, ClassicRules.gravityIntervalMs(19))
        assertEquals(17L, ClassicRules.gravityIntervalMs(29))

        var previous = ClassicRules.gravityIntervalMs(0)
        for (level in 1..30) {
            val current = ClassicRules.gravityIntervalMs(level)
            assertTrue("Level $level gravity should not be slower than ${level - 1}", current <= previous)
            previous = current
        }
    }

    @Test
    fun `level progression advances every 10 lines from start level`() {
        assertEquals(0, ClassicRules.computeLevel(0, 0))
        assertEquals(0, ClassicRules.computeLevel(0, 9))
        assertEquals(1, ClassicRules.computeLevel(0, 10))
        assertEquals(8, ClassicRules.computeLevel(5, 34))
        assertEquals(19, ClassicRules.computeLevel(19, 0))
        assertEquals(20, ClassicRules.computeLevel(19, 10))
    }
}
