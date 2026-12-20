package uk.conectiva.adasgps.core.navigation

import com.mapbox.api.directions.v5.models.StepManeuver
import com.mapbox.api.directions.v5.models.VoiceInstructions as SdkVoice
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import uk.conectiva.adasgps.domain.navigation.ManeuverModifier
import uk.conectiva.adasgps.domain.navigation.ManeuverType

class MappersTest {

    @Test
    fun `VoiceInstruction maps announcement and distance`() {
        val sdk = mockk<SdkVoice>(relaxed = true)
        every { sdk.announcement() } returns "Gire a la derecha en 200 metros"
        every { sdk.distanceAlongGeometry() } returns 200.0

        val domain = sdk.toDomainVoice()

        assertEquals("Gire a la derecha en 200 metros", domain.text)
        assertEquals(200.0, domain.announceAtDistanceMeters)
    }

    @Test
    fun `VoiceInstruction handles null announcement as empty string`() {
        val sdk = mockk<SdkVoice>(relaxed = true)
        every { sdk.announcement() } returns null
        every { sdk.distanceAlongGeometry() } returns 0.0

        val domain = sdk.toDomainVoice()

        assertEquals("", domain.text)
    }

    @Test
    fun `mapManeuverType maps TURN`() {
        val privateFn = MappersTest::class.java.classLoader!!
            .loadClass("uk.conectiva.adasgps.core.navigation.MappersKt")
            .getDeclaredMethod("mapManeuverType", String::class.java)
            .apply { isAccessible = true }

        assertEquals(ManeuverType.TURN, privateFn.invoke(null, StepManeuver.TURN))
        assertEquals(ManeuverType.ROUNDABOUT, privateFn.invoke(null, StepManeuver.ROUNDABOUT))
        assertEquals(ManeuverType.ARRIVE, privateFn.invoke(null, StepManeuver.ARRIVE))
        assertEquals(ManeuverType.OTHER, privateFn.invoke(null, "unknown-type"))
    }

    @Test
    fun `mapManeuverModifier maps left and right`() {
        val privateFn = MappersTest::class.java.classLoader!!
            .loadClass("uk.conectiva.adasgps.core.navigation.MappersKt")
            .getDeclaredMethod("mapManeuverModifier", String::class.java)
            .apply { isAccessible = true }

        assertEquals(ManeuverModifier.LEFT, privateFn.invoke(null, "left"))
        assertEquals(ManeuverModifier.SHARP_RIGHT, privateFn.invoke(null, "sharp right"))
        assertEquals(ManeuverModifier.UTURN, privateFn.invoke(null, "uturn"))
        assertEquals(null, privateFn.invoke(null, "unknown"))
    }
}
