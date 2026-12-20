plugins {
    id("adas.android.library")
    id("adas.android.library.compose")
}

android {
    namespace = "uk.conectiva.adasgps.core.designsystem"
}

dependencies {
    implementation(project(":domain"))

    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
}
