// This file is the build configuration for your application module.

plugins {
    // Apply the plugins defined in the root build.gradle.kts
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt") // ADD THIS LINE
}

android {
    namespace = "com.ju.ju_vehicle_tracker" // Replace with your actual package name
    compileSdk = 36 // Compile against the latest stable SDK
    // ADD THIS BLOCK
    buildFeatures {
        dataBinding = true
        viewBinding = true
    }
    defaultConfig {
        applicationId = "com.ju_vehicle_tracker" // Replace with your actual application ID

        // FIX FOR AAPT ERROR: Adaptive icons require minSdk 26.
        minSdk = 26

        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    // Core dependencies
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")


    // --> FIX: Added dependencies required for XML Layouts (AppCompat, ConstraintLayout & Material)
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("com.google.android.material:material:1.11.0")

    // MapLibre SDK dependency for map functionality
    // This is the new, correct dependency
// In app/build.gradle.kts -> dependencies
    implementation("org.maplibre.gl:android-sdk:10.0.2")
    implementation("org.maplibre.gl:android-plugin-annotation-v9:3.0.0")
    implementation(libs.androidx.activity)


    // Testing dependencies
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation(libs.androidx.espresso.core)

    // For Networking
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-scalars:2.9.0") // To handle plain text/csv
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.1")
}