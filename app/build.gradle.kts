plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.example.caixabankui"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.caixabankui"
        minSdk = 26          // Android 8.0 (necessari per a la icona adaptativa)
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true       // activa Jetpack Compose
    }
}

dependencies {
    // El BOM (Bill of Materials) fixa versions compatibles de totes les llibreries de Compose
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)

    implementation("androidx.activity:activity-compose:1.9.3")      // setContent {}, BackHandler
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")          // components Material 3
    implementation("androidx.compose.material:material-icons-extended") // icones (CreditCard, Fingerprint...)
    implementation("androidx.compose.ui:ui-tooling-preview")        // @Preview
    debugImplementation("androidx.compose.ui:ui-tooling")
}
