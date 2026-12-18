plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Public environment variables injected at build time from the project .env
// (with the process environment taking precedence). These are client-safe
// EXPO_PUBLIC_* values, exposed to the app through BuildConfig.
val dotEnv: Map<String, String> = rootProject.file(".env").let { file ->
    if (!file.exists()) {
        emptyMap()
    } else {
        file.readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
            .associate { line ->
                val key = line.substringBefore("=").trim()
                val value = line.substringAfter("=").trim()
                    .removeSurrounding("\"")
                    .removeSurrounding("'")
                key to value
            }
    }
}

fun envValue(name: String): String = System.getenv(name) ?: dotEnv[name] ?: ""

fun javaStringLiteral(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

val publicEnvKeys = listOf(
    "EXPO_PUBLIC_BIBLE_API_KEY",
    "EXPO_PUBLIC_YOUTUBE_API_KEY",
    "EXPO_PUBLIC_YOUTUBE_CHANNEL_ID",
    "EXPO_PUBLIC_RORK_FUNCTIONS_URL",
    "EXPO_PUBLIC_SUPABASE_PROJECT_URL",
    "EXPO_PUBLIC_PCO_APP_ID",
    "EXPO_PUBLIC_PCO_SECRET",
)

android {
    namespace = "com.rork.pinevalleychurch"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.pinevalleyfoursquarechurch.pinevalleychurch"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        publicEnvKeys.forEach { key ->
            buildConfigField("String", key, javaStringLiteral(envValue(key)))
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.android)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.json)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.koin.androidx.compose)
    implementation(libs.androidx.browser)
    debugImplementation(libs.androidx.ui.tooling)
}
