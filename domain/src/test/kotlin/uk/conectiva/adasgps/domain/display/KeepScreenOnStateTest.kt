package uk.conectiva.adasgps.domain.display

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class KeepScreenOnStateTest {

    @Test
    fun `comeca desligado`() {
        assertFalse(KeepScreenOnState().enabled.value)
    }

    @Test
    fun `set liga e desliga`() {
        val state = KeepScreenOnState()
        state.set(true)
        assertTrue(state.enabled.value)
        state.set(false)
        assertFalse(state.enabled.value)
    }
}
