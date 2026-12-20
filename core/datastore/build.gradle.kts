plugins {
    id("adas.android.library")
    id("adas.android.hilt")
}

android {
    namespace = "uk.conectiva.adasgps.core.datastore"
}

dependencies {
    api(project(":domain"))
    implementation(project(":core:common"))
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
