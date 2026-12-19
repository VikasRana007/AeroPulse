pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AeroPulse"
include(":app")
include(":core")
include(":core:logger")
include(":feature")
include(":core:network")
include(":core:database")
include(":core:datastore")
include(":core:ui_components")
include(":core:testing")
include(":feature:feed")
include(":feature:detail")
include(":feature:create")
include(":feature:bookmarks")
include(":domain")
include(":data")
