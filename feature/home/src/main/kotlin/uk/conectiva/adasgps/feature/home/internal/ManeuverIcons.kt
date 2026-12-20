package uk.conectiva.adasgps.feature.home.internal

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Straight
import androidx.compose.material.icons.filled.TurnLeft
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.ui.graphics.vector.ImageVector
import uk.conectiva.adasgps.domain.navigation.Maneuver
import uk.conectiva.adasgps.domain.navigation.ManeuverModifier
import uk.conectiva.adasgps.domain.navigation.ManeuverType

internal fun Maneuver.icon(): ImageVector = when (type) {
    ManeuverType.TURN -> when (modifier) {
        ManeuverModifier.LEFT, ManeuverModifier.SHARP_LEFT, ManeuverModifier.SLIGHT_LEFT -> Icons.Default.TurnLeft
        ManeuverModifier.RIGHT, ManeuverModifier.SHARP_RIGHT, ManeuverModifier.SLIGHT_RIGHT -> Icons.Default.TurnRight
        ManeuverModifier.STRAIGHT -> Icons.Default.Straight
        else -> Icons.Default.Navigation
    }
    ManeuverType.ROUNDABOUT, ManeuverType.ROUNDABOUT_EXIT -> Icons.Default.Refresh
    ManeuverType.ARRIVE -> Icons.Default.LocationOn
    ManeuverType.DEPART, ManeuverType.CONTINUE,
    ManeuverType.MERGE, ManeuverType.ON_RAMP, ManeuverType.OFF_RAMP, ManeuverType.FORK,
    ManeuverType.NEW_NAME, ManeuverType.NOTIFICATION, ManeuverType.OTHER -> Icons.Default.Navigation
}
