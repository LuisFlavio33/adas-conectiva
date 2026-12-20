package uk.conectiva.adasgps.domain.preferences

data class UserPreferences(
    val language: Language,
    val units: Units,
    val vehicleProfile: VehicleProfile,
    val onboardingCompleted: Boolean,
    /** Id da câmera escolhida para o AR; null = automática (traseira, depois externa, depois qualquer). */
    val preferredCameraId: String? = null
) {
    companion object {
        val Default = UserPreferences(
            language = Language.SYSTEM,
            units = Units.METRIC,
            vehicleProfile = VehicleProfile.CAR,
            onboardingCompleted = false
        )
    }
}

enum class Language(val tag: String) {
    SYSTEM("system"),
    SPANISH("es"),
    ENGLISH("en"),
    PORTUGUESE("pt");

    companion object {
        fun fromTag(tag: String?): Language =
            entries.firstOrNull { it.tag == tag } ?: SYSTEM
    }
}

enum class Units { METRIC, IMPERIAL }

enum class VehicleProfile { CAR, MOTORCYCLE, TRUCK, BICYCLE }
