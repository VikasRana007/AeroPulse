plugins {
    id("aeropulse.android.library")
    id("aeropulse.android.hilt")
}

android {
    namespace = "com.vikas.datastore"
}

dependencies {
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(project(":core:testing"))
}
