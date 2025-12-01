pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // FIX: Add JitPack repository for MapLibre SDK
        maven { url = uri("https://jitpack.io") }

    }
}

rootProject.name = "JU_Vehicle_Tracker"
include(":app")
