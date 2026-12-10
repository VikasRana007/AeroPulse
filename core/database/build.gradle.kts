plugins {
    id("aeropulse.android.library")
    id("aeropulse.android.hilt")
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.vikas.database"
}

dependencies {
    implementation(project(":domain"))

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.junit4)
}
