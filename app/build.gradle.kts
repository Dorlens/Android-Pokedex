plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)   // @Serializable DTOs + Nav3 keys
    alias(libs.plugins.ksp)                     // Room's annotation processor
}

android {
    namespace = "com.example.pokdex"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.pokdex"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // --- Networking + JSON (from NetworkParsing) ---------------------------
    implementation(libs.retrofit)                              // 2.11.0
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.okhttp)                                // 4.12.0
    implementation(libs.kotlinx.serialization.json)            // 1.11.0

    // --- Room cache via KSP (from RoomAndPreferences) ----------------------
    implementation(libs.androidx.room.runtime)                 // 2.7.2
    implementation(libs.androidx.room.ktx)                     // suspend DAO + Flow returns
    ksp(libs.androidx.room.compiler)

    // --- Navigation 3 (from NavListDetail) ---------------------------------
    implementation(libs.androidx.navigation3.runtime)          // 1.0.1
    implementation(libs.androidx.navigation3.ui)

    // --- ViewModel + StateFlow wired into Compose --------------------------
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)    // collectAsStateWithLifecycle()
    implementation(libs.androidx.compose.material.icons.extended)

    // --- Test-only: run suspend repository/VM code in unit tests -----------
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)           // runTest { }

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
