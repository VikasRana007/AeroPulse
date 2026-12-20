plugins {
    id("aeropulse.android.application")
    id("aeropulse.android.compose")
    id("aeropulse.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.vikas.aeropulse"
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":data"))
    implementation(project(":feature:feed"))
    implementation(project(":feature:detail"))
    implementation(project(":feature:create"))
    implementation(project(":feature:bookmarks"))
    implementation(project(":core:logger"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(project(":core:datastore"))
    implementation(project(":core:ui_components"))

    // Activity Compose, Navigation 3, Hilt Navigation, SplashScreen
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.hilt.navigation.compose)

    // Timber
    implementation(libs.timber)

    // Testing
    testImplementation(libs.junit4)
    testImplementation(project(":core:testing"))
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
