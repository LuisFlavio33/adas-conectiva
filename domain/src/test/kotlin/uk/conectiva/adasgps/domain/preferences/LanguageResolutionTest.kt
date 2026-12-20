package uk.conectiva.adasgps.domain.preferences

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LanguageResolutionTest {

    @Test
    fun `effectiveTag usa a tag do idioma escolhido quando nao e sistema`() {
        assertEquals("pt", Language.PORTUGUESE.effectiveTag(systemTag = "es-ES"))
        assertEquals("en", Language.ENGLISH.effectiveTag(systemTag = "pt-BR"))
        assertEquals("es", Language.SPANISH.effectiveTag(systemTag = "pt-BR"))
    }

    @Test
    fun `effectiveTag usa o idioma do sistema quando e SYSTEM`() {
        assertEquals("pt-BR", Language.SYSTEM.effectiveTag(systemTag = "pt-BR"))
    }

    @Test
    fun `applicationLocaleTags e vazio para SYSTEM e a tag para os demais`() {
        assertEquals("", Language.SYSTEM.applicationLocaleTags)
        assertEquals("pt", Language.PORTUGUESE.applicationLocaleTags)
        assertEquals("en", Language.ENGLISH.applicationLocaleTags)
        assertEquals("es", Language.SPANISH.applicationLocaleTags)
    }

    @Test
    fun `isoLanguageCode extrai o codigo de duas letras minusculas`() {
        assertEquals("pt", isoLanguageCode("pt-BR"))
        assertEquals("pt", isoLanguageCode("pt"))
        assertEquals("es", isoLanguageCode("ES_mx"))
        assertEquals("en", isoLanguageCode("en-US"))
    }

    @Test
    fun `isoLanguageCode cai para en quando a tag e invalida`() {
        assertEquals("en", isoLanguageCode(""))
        assertEquals("en", isoLanguageCode("system"))
        assertEquals("en", isoLanguageCode("-"))
    }
}
