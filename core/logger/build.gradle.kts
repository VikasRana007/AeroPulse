plugins {
    id("aeropulse.android.library")
}

android {
    namespace = "com.vikas.logger"
}

dependencies {
    implementation(libs.timber)
    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
