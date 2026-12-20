package uk.conectiva.adasgps.domain.navigation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import uk.conectiva.adasgps.domain.preferences.VehicleProfile

class RoutingProfileTest {

    @Test
    fun `CAR maps to DRIVING_TRAFFIC`() {
        assertEquals(RoutingProfile.DRIVING_TRAFFIC, VehicleProfile.CAR.toRoutingProfile())
    }

    @Test
    fun `MOTORCYCLE maps to DRIVING_TRAFFIC`() {
        assertEquals(RoutingProfile.DRIVING_TRAFFIC, VehicleProfile.MOTORCYCLE.toRoutingProfile())
    }

    @Test
    fun `TRUCK maps to DRIVING_TRAFFIC (no truck-specific profile in MVP)`() {
        assertEquals(RoutingProfile.DRIVING_TRAFFIC, VehicleProfile.TRUCK.toRoutingProfile())
    }

    @Test
    fun `BICYCLE maps to CYCLING`() {
        assertEquals(RoutingProfile.CYCLING, VehicleProfile.BICYCLE.toRoutingProfile())
    }

    @Test
    fun `mapboxId is the bare Directions profile name (user prefix is added by the SDK)`() {
        assertEquals("driving-traffic", RoutingProfile.DRIVING_TRAFFIC.mapboxId)
        assertEquals("cycling", RoutingProfile.CYCLING.mapboxId)
    }
}
