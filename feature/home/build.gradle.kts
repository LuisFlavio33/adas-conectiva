plugins {
    id("adas.android.library")
    id("adas.android.library.compose")
    id("adas.android.hilt")
}

android {
    namespace = "uk.conectiva.adasgps.feature.home"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    testOptions {
        // Robolectric precisa dos recursos (strings, manifest) para os testes de layout em JVM.
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":core:ar"))
    implementation(project(":core:common"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:mapbox"))
    implementation(project(":core:location"))
    implementation(project(":core:navigation"))
    implementation(project(":core:permissions"))
    implementation(project(":core:search"))
    implementation(project(":core:tts"))

    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.hilt.navigation.compose)

    testImplementation(libs.junit.jupiter.api)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(project(":core:testing"))
    // Testes de layout do HUD (Compose + Robolectric, JUnit 4 sobre a plataforma JUnit 5).
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testRuntimeOnly(libs.junit.vintage.engine)

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
