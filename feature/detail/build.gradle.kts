plugins {
    id("aeropulse.android.library")
    id("aeropulse.android.compose")
    id("aeropulse.android.hilt")
}

android {
    namespace = "com.vikas.detail"
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":core:ui_components"))
    implementation(project(":core:logger"))

    implementation(libs.androidx.browser)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.coil.compose)

    testImplementation(libs.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(project(":core:testing"))
}
