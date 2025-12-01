// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // 1. Android Application Plugin: The version is now managed by the libs.versions.toml file
    alias(libs.plugins.android.application) apply false

    // 2. Kotlin Android Plugin: Update this to use the version from libs.versions.toml
    alias(libs.plugins.kotlin.android) apply false
}
