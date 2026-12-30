plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Firebase: when google-services.json is added to app/, add the
    // com.google.gms.google-services plugin here and the firebase-bom deps below.
}

// Real AdMob IDs (not secret) live in gradle.properties. Debug builds always use Google's test IDs:
// viewing or tapping real ads while developing can get the AdMob account suspended.
val admobAppId = providers.gradleProperty("ADMOB_APP_ID").getOrElse("").trim()
val admobBannerId = providers.gradleProperty("ADMOB_BANNER_ID").getOrElse("").trim()
val testAppId = "ca-app-pub-3940256099942544~3347511713"
val testBannerId = "ca-app-pub-3940256099942544/9214589741"

android {
    namespace = "com.satya.sainikschool"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.satya.sainikschool"
        minSdk = 26
        targetSdk = 37
        versionCode = 4
        versionName = "1.2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            manifestPlaceholders["admobAppId"] = testAppId
            buildConfigField("String", "ADMOB_BANNER_ID", "\"$testBannerId\"")
        }
        release {
            // Until both real IDs are set, release builds show no ads. The SDK still needs a valid app ID to start.
            val ready = admobAppId.isNotEmpty() && admobBannerId.isNotEmpty()
            manifestPlaceholders["admobAppId"] = if (ready) admobAppId else testAppId
            buildConfigField("String", "ADMOB_BANNER_ID", if (ready) "\"$admobBannerId\"" else "\"\"")
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.play.review)
    implementation(libs.play.services.ads)
    constraints {
        // Play Review pulls in Fragment 1.1, which breaks the Activity Result API (lint error).
        implementation(libs.androidx.fragment)
    }
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
