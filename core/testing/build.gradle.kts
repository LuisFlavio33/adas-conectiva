plugins {
    id("adas.android.library")
}

android {
    namespace = "uk.conectiva.adasgps.core.testing"
}

dependencies {
    api(project(":domain"))
    api(project(":core:common"))
    api(project(":core:permissions"))
    api(libs.kotlinx.coroutines.test)
}
