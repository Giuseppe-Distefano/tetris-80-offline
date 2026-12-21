package com.tetris80.offline.ui.learning

import com.tetris80.offline.ui.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LearningCatalogTest {

    @Test
    fun `all strategy demos have valid 10x10 frames and coordinates`() {
        assertEquals(StrategyId.entries.size, StrategyDemoCatalog.allDemos.size)
        StrategyId.entries.forEach { id ->
            val demo = StrategyDemoCatalog.demoFor(id)
            assertTrue("Demo $id should have at least 3 frames", demo.frames.size >= 3)
            demo.frames.forEachIndexed { idx, frame ->
                assertEquals("Demo $id frame $idx row count", StrategyDemoCatalog.DEMO_ROWS, frame.boardRows.size)
                frame.boardRows.forEach { row ->
                    assertEquals("Demo $id frame $idx col count", StrategyDemoCatalog.DEMO_COLS, row.length)
                }
                assertTrue("Demo $id frame $idx positive duration", frame.durationMs > 0L)
                frame.activeCells.forEach { (c, r) ->
                    assertTrue("Active cell col out of bounds in $id#$idx", c in 0 until StrategyDemoCatalog.DEMO_COLS)
                    assertTrue("Active cell row out of bounds in $id#$idx", r in 0 until StrategyDemoCatalog.DEMO_ROWS)
                }
                frame.highlights.forEach { hl ->
                    assertTrue("Highlight col out of bounds in $id#$idx", hl.col in 0 until StrategyDemoCatalog.DEMO_COLS)
                    assertTrue("Highlight row out of bounds in $id#$idx", hl.row in 0 until StrategyDemoCatalog.DEMO_ROWS)
                }
            }
        }
    }

    @Test
    fun `all 12 languages provide complete non-blank pro strategy lessons`() {
        AppLanguage.entries.forEach { lang ->
            val strings = learningStringsFor(lang, Locale.US)
            assertTrue("buttonLabel blank for $lang", strings.buttonLabel.isNotBlank())
            assertTrue("screenTitle blank for $lang", strings.screenTitle.isNotBlank())
            assertEquals("Missing lessons for $lang", StrategyId.entries.size, strings.lessons.size)
            StrategyId.entries.forEach { id ->
                val lesson = strings.lessonFor(id)
                assertTrue("title blank for $lang/$id", lesson.title.isNotBlank())
                assertTrue("summary blank for $lang/$id", lesson.summary.isNotBlank())
                assertTrue("whyItWorks blank for $lang/$id", lesson.whyItWorks.isNotBlank())
                assertTrue("howToExecute blank for $lang/$id", lesson.howToExecute.isNotBlank())
                assertTrue("proTip blank for $lang/$id", lesson.proTip.isNotBlank())
            }
        }
    }
}
