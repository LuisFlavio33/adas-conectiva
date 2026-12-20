plugins {
    id("adas.android.library")
}

android {
    namespace = "uk.conectiva.adasgps.core.mapbox"
}

dependencies {
    api(libs.mapbox.maps.android)

    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.jupiter.engine)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
