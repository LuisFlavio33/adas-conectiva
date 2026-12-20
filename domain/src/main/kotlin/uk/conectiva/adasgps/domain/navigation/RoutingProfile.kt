package uk.conectiva.adasgps.domain.navigation

import uk.conectiva.adasgps.domain.preferences.VehicleProfile

enum class RoutingProfile(val mapboxId: String) {
    DRIVING_TRAFFIC("driving-traffic"),
    CYCLING("cycling");
}

fun VehicleProfile.toRoutingProfile(): RoutingProfile = when (this) {
    VehicleProfile.CAR,
    VehicleProfile.MOTORCYCLE,
    VehicleProfile.TRUCK -> RoutingProfile.DRIVING_TRAFFIC
    VehicleProfile.BICYCLE -> RoutingProfile.CYCLING
}
