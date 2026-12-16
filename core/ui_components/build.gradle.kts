plugins {
    id("aeropulse.android.library")
    id("aeropulse.android.compose")
}

android {
    namespace = "com.vikas.uicomponents"
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.androidx.browser)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
