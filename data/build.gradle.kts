plugins {
    id("aeropulse.android.library")
    id("aeropulse.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.vikas.data"
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
    implementation(project(":core:datastore"))
    implementation(project(":core:logger"))

    // Room KTX & Retrofit Core
    implementation(libs.androidx.room.ktx)
    implementation(libs.retrofit.core)

    // Paging 3
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)

    testImplementation(libs.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(project(":core:testing"))
}
