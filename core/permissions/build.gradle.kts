plugins {
    id("adas.android.library")
    id("adas.android.library.compose")
    id("adas.android.hilt")
}

android {
    namespace = "uk.conectiva.adasgps.core.permissions"
}

dependencies {
    api(libs.accompanist.permissions)
    implementation(libs.androidx.core.ktx)
}
