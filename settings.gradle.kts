pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "com.android.application") {
                useModule("com.android.tools.build:gradle:8.6.0")
            }
            if (requested.id.id == "org.jetbrains.kotlin.android") {
                useModule("org.jetbrains.kotlin:kotlin-gradle-plugin:2.0.20")
            }
            if (requested.id.id == "com.google.dagger.hilt") {
                useModule("com.google.dagger:hilt-android-gradle-plugin:2.51.1")
            }
            if (requested.id.id == "io.gitlab.arturbosch.detekt") {
                useModule("io.gitlab.arturbosch.detekt:detekt-gradle-plugin:1.23.6")
            }
            if (requested.id.id == "com.diffplug.spotless") {
                useModule("com.diffplug.spotless:spotless-plugin-gradle:6.25.0")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "EmailApp"
include(":app")
include(":core:data")
include(":core:domain")
include(":core:design-system")
include(":feature:inbox")
include(":feature:thread")
include(":feature:compose")
include(":feature:search")
include(":feature:cleaning")
include(":feature:bundles")
include(":feature:settings")
include(":feature:account")