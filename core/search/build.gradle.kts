plugins {
    id("adas.android.library")
    id("adas.android.hilt")
}

android {
    namespace = "uk.conectiva.adasgps.core.search"
}

dependencies {
    api(project(":domain"))
    implementation(project(":core:common"))
    implementation(libs.mapbox.search.android)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.mockk)
    testRuntimeOnly(libs.junit.jupiter.engine)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
