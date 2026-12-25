plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
val build = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 0
val keystore: String? = System.getenv("KEYSTORE_FILE")

android {
    namespace = "ai.seven.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "ai.seven.app"
        minSdk = 26
        targetSdk = 28 // sengaja: eksekusi binary Linux dari data aplikasi
        versionCode = 100 + build
        versionName = "0.3.$build"
        ndk { abiFilters += "arm64-v8a" }
    }
    signingConfigs {
        if (keystore != null) getByName("debug") {
            storeFile = file(keystore)
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = "7ai"
            keyPassword = System.getenv("KEYSTORE_PASSWORD")
        }
    }
    packaging { jniLibs { useLegacyPackaging = true } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.apache.commons:commons-compress:1.27.1")
    implementation("org.tukaani:xz:1.10")
}
