plugins {
    id("aeropulse.android.application")
    id("aeropulse.android.compose")
    id("aeropulse.android.hilt")
}

android {
    namespace = "com.vikas.aeropulse"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation3.runtime)

    testImplementation(libs.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
