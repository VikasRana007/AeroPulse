plugins {
    id("aeropulse.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.vikas.domain"
}

dependencies {
    implementation("javax.inject:javax.inject:1")
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit4)
    testImplementation(libs.junit5.api)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(project(":core:testing"))
}
