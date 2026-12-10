plugins {
    id("aeropulse.android.library")
    id("aeropulse.android.hilt")
}

android {
    namespace = "com.vikas.datastore"
}

dependencies {
    implementation(libs.androidx.datastore.preferences)
}
