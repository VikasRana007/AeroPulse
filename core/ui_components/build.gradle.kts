plugins {
    id("aeropulse.android.library")
    id("aeropulse.android.compose")
}

android {
    namespace = "com.vikas.uicomponents"
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
