plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.shoppingapp"
    compileSdk {
        version = release(36)
    }

    // Optional release signing (recommended for GitHub Releases APKs).
    // For open-source repos, do NOT commit keystores. Provide values via environment variables
    // (or Gradle properties) and the build will use consistent signing.
    val releaseKeystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
        ?: (findProperty("ANDROID_KEYSTORE_PATH") as String?)
    val releaseKeystorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
        ?: (findProperty("ANDROID_KEYSTORE_PASSWORD") as String?)
    val releaseKeyAlias = System.getenv("ANDROID_KEY_ALIAS")
        ?: (findProperty("ANDROID_KEY_ALIAS") as String?)
    val releaseKeyPassword = System.getenv("ANDROID_KEY_PASSWORD")
        ?: (findProperty("ANDROID_KEY_PASSWORD") as String?)

    val hasReleaseSigning = !releaseKeystorePath.isNullOrBlank() &&
        !releaseKeystorePassword.isNullOrBlank() &&
        !releaseKeyAlias.isNullOrBlank() &&
        !releaseKeyPassword.isNullOrBlank()

    signingConfigs {
        // Create a dedicated config for consistent signing across GitHub Releases.
        // If secrets are not provided, this config will not be used.
        create("release") {
            if (hasReleaseSigning) {
                storeFile = file(releaseKeystorePath!!)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    defaultConfig {
        applicationId = "com.example.shoppingapp"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        val preferredSigning = if (hasReleaseSigning) {
            signingConfigs.getByName("release")
        } else {
            signingConfigs.getByName("debug")
        }

        // Fastest build that still mimics release (no debugging tools, but no
        // code shrinking/obfuscation). Good for testers and quick QA builds.
        create("fastRelease") {
            initWith(getByName("release"))
            isDebuggable = false
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = preferredSigning
            matchingFallbacks += listOf("release")
        }

        // Full production-ready release: shrink, obfuscate, and resource strip.
        // Replace the signing config with your real release keystore.
        getByName("release") {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            signingConfig = preferredSigning
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.jsoup)
    implementation(libs.coil.compose)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
