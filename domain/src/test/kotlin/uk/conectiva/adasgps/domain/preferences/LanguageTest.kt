package uk.conectiva.adasgps.domain.preferences

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LanguageTest {

    @Test
    fun `fromTag returns matching language for known tags`() {
        assertEquals(Language.SPANISH, Language.fromTag("es"))
        assertEquals(Language.ENGLISH, Language.fromTag("en"))
        assertEquals(Language.PORTUGUESE, Language.fromTag("pt"))
        assertEquals(Language.SYSTEM, Language.fromTag("system"))
    }

    @Test
    fun `fromTag returns SYSTEM for null tag`() {
        assertEquals(Language.SYSTEM, Language.fromTag(null))
    }

    @Test
    fun `fromTag returns SYSTEM for unknown tag`() {
        assertEquals(Language.SYSTEM, Language.fromTag("klingon"))
    }
}
