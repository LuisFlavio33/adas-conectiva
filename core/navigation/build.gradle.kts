plugins {
    id("adas.android.library")
    id("adas.android.hilt")
}

android {
    namespace = "uk.conectiva.adasgps.core.navigation"
}

dependencies {
    api(project(":domain"))
    implementation(project(":core:common"))
    implementation(libs.mapbox.navigation.android)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testRuntimeOnly(libs.junit.jupiter.engine)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
