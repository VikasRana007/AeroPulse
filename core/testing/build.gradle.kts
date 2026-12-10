plugins {
    id("aeropulse.android.library")
}

android {
    namespace = "com.vikas.testing"
}

dependencies {
    implementation(project(":domain"))
    implementation(libs.junit5.api)
    implementation(libs.kotlinx.coroutines.test)
    implementation(libs.turbine)
}
