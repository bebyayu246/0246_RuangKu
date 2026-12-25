plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.ruangku"

    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.ruangku"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {

    // =========================
    // Android Core
    // =========================

    implementation(libs.androidx.core.ktx)

    implementation(
        libs.androidx.lifecycle.runtime.ktx
    )

    implementation(
        libs.androidx.lifecycle.runtime.compose
    )

    implementation(
        libs.androidx.lifecycle.viewmodel.compose
    )

    // =========================
    // Jetpack Compose
    // =========================

    implementation(
        platform(libs.androidx.compose.bom)
    )

    implementation(
        libs.androidx.activity.compose
    )

    implementation(
        libs.androidx.compose.material3
    )

    implementation(
        libs.androidx.compose.ui
    )

    implementation(
        libs.androidx.compose.ui.graphics
    )

    implementation(
        libs.androidx.compose.ui.tooling.preview
    )

    implementation(
        libs.androidx.compose.material.icons.extended
    )

    // =========================
    // Navigation Compose
    // =========================

    implementation(
        libs.androidx.navigation.compose
    )

    // =========================
    // Retrofit
    // =========================

    implementation(libs.retrofit)

    implementation(libs.retrofit.gson)

    // =========================
    // OkHttp
    // =========================

    implementation(libs.okhttp)

    implementation(libs.okhttp.logging)

    // =========================
    // DataStore
    // =========================

    implementation(
        libs.androidx.datastore.preferences
    )

    // =========================
    // Firebase Cloud Messaging
    // =========================

    implementation(
        platform(libs.firebase.bom)
    )

    // Tambahan Compose Runtime
    implementation(
        "androidx.compose.runtime:runtime"
    )

    implementation(libs.firebase.messaging)

    // =========================
    // Testing
    // =========================

    testImplementation(libs.junit)

    androidTestImplementation(
        platform(libs.androidx.compose.bom)
    )

    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )

    androidTestImplementation(
        libs.androidx.espresso.core
    )

    androidTestImplementation(
        libs.androidx.junit
    )

    // =========================
    // Debug
    // =========================

    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )

    debugImplementation(
        libs.androidx.compose.ui.tooling
    )
}