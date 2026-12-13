plugins {
    id("aeropulse.android.library")
    id("aeropulse.android.hilt")
}

android {
    namespace = "com.vikas.logger"
}

dependencies {
    implementation(libs.timber)
    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit4)
    testImplementation(libs.timber)
}
