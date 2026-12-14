plugins {
    id("aeropulse.android.library")
    id("aeropulse.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.vikas.network"
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":core:logger"))

    // Retrofit & OkHttp
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp.core)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(project(":core:testing"))
}
