package com.tetris80.offline.ui.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class AppLanguageTest {

    @Test
    fun `system default resolves supported device locales`() {
        assertEquals(AppLanguage.IT, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale.ITALY))
        assertEquals(AppLanguage.ES, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale("es", "MX")))
        assertEquals(AppLanguage.FR, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale.CANADA_FRENCH))
        assertEquals(AppLanguage.DE, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale.GERMANY))
        assertEquals(AppLanguage.PT, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale("pt", "PT")))
        assertEquals(AppLanguage.ZH, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale.SIMPLIFIED_CHINESE))
        assertEquals(AppLanguage.JA, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale.JAPAN))
        assertEquals(AppLanguage.KO, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale.KOREA))
        assertEquals(AppLanguage.AR, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale("ar", "EG")))
        assertEquals(AppLanguage.HI, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale("hi", "IN")))
        assertEquals(AppLanguage.RU, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale("ru", "RU")))
    }

    @Test
    fun `system default falls back to English for unsupported device locales`() {
        assertEquals(AppLanguage.EN, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale("fi", "FI")))
        assertEquals(AppLanguage.EN, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale("sw", "KE")))
        assertEquals(AppLanguage.EN, AppLanguage.resolveEffective(AppLanguage.SYSTEM, Locale("nl", "NL")))
    }

    @Test
    fun `explicit language choice overrides device locale`() {
        assertEquals(AppLanguage.JA, AppLanguage.resolveEffective(AppLanguage.JA, Locale.ITALY))
        assertEquals(AppLanguage.EN, AppLanguage.resolveEffective(AppLanguage.EN, Locale.ITALY))
        assertEquals(AppLanguage.IT, AppLanguage.resolveEffective(AppLanguage.IT, Locale.US))
    }

    @Test
    fun `fromCode handles unknown or null codes safely as SYSTEM`() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromCode(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromCode(""))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromCode("unknown"))
        assertEquals(AppLanguage.IT, AppLanguage.fromCode("IT"))
    }

    @Test
    fun `every supported language returns complete non-blank UI strings`() {
        AppLanguage.entries.forEach { lang ->
            val s = stringsFor(lang, Locale.US)
            assertTrue("startGame blank for $lang", s.startGame.isNotBlank())
            assertTrue("settingsTitle blank for $lang", s.settingsTitle.isNotBlank())
            assertTrue("historyTitle blank for $lang", s.historyTitle.isNotBlank())
            assertTrue("pauseTitle blank for $lang", s.pauseTitle.isNotBlank())
            assertTrue("gameOverTitle blank for $lang", s.gameOverTitle.isNotBlank())
            assertTrue("levelDescription blank for $lang", s.levelDescription(5).isNotBlank())
            assertTrue("tutorialButton blank for $lang", s.tutorialButton.isNotBlank())
            assertTrue("tutorial.skipAction blank for $lang", s.tutorial.skipAction.isNotBlank())
            assertTrue("tutorial.completedTitle blank for $lang", s.tutorial.completedTitle.isNotBlank())
        }
    }
}
