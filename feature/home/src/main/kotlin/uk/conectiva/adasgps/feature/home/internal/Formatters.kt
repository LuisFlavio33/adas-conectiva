package uk.conectiva.adasgps.feature.home.internal

internal fun formatDistance(meters: Double): String =
    if (meters >= 1000) "%.1f km".format(meters / 1000) else "${meters.toInt()} m"

internal fun formatDuration(seconds: Double): String {
    val mins = (seconds / 60).toInt()
    return if (mins >= 60) "${mins / 60}h ${mins % 60} min" else "$mins min"
}
