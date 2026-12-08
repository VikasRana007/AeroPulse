import com.android.build.api.dsl.ApplicationBuildType
import com.android.build.api.dsl.CommonExtension

object BuildTypeConfig {
    const val API_BASE_URL = "https://api.spaceflightnewsapi.net/v4/"
}

fun CommonExtension<*, *, *, *, *, *>.configureBuildTypes() {
    buildTypes {
        getByName("debug") {
            buildConfigField("String", "API_BASE_URL", "\"${BuildTypeConfig.API_BASE_URL}\"")
            buildConfigField("Boolean", "ENABLE_LOGGING", "true")
        }

        create("staging") {
            initWith(getByName("debug"))
            matchingFallbacks.add("debug")
            if (this is ApplicationBuildType) {
                isDebuggable = false
            }
            buildConfigField("String", "API_BASE_URL", "\"${BuildTypeConfig.API_BASE_URL}\"")
            buildConfigField("Boolean", "ENABLE_LOGGING", "true")
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

        getByName("release") {
            buildConfigField("String", "API_BASE_URL", "\"${BuildTypeConfig.API_BASE_URL}\"")
            buildConfigField("Boolean", "ENABLE_LOGGING", "false")
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
