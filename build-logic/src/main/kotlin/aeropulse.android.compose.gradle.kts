import com.android.build.api.dsl.CommonExtension
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

plugins {
    id("org.jetbrains.kotlin.plugin.compose")
}

val commonExtension = extensions.findByType(CommonExtension::class.java)
commonExtension?.apply {
    buildFeatures {
        compose = true
    }
}

val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    val bom = libs.findLibrary("androidx.compose.bom").get()
    "implementation"(platform(bom))
    "androidTestImplementation"(platform(bom))

    "implementation"(libs.findLibrary("androidx.activity.compose").get())
    "implementation"(libs.findLibrary("androidx.compose.ui").get())
    "implementation"(libs.findLibrary("androidx.compose.ui.graphics").get())
    "implementation"(libs.findLibrary("androidx.compose.ui.tooling.preview").get())
    "implementation"(libs.findLibrary("androidx.compose.material3").get())
    "debugImplementation"(libs.findLibrary("androidx.compose.ui.tooling").get())
    "debugImplementation"(libs.findLibrary("androidx.compose.ui.test.manifest").get())
}
