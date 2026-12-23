plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "fr.juleslofficial.project_app"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "fr.juleslofficial.project_app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // URL de l'API Moviess (sans /api/v1, ajouté par HttpService).
        buildConfigField("String", "API_BASE_URL", "\"https://moviess.juleslofficial.fr\"")
    }

    buildTypes {
        debug {
            // API locale depuis l'émulateur : remplace par "\"http://10.0.2.2:3333\"".
            // (le HTTP en clair vers 10.0.2.2 / localhost est autorisé en debug uniquement)
            buildConfigField("String", "API_BASE_URL", "\"https://moviess.juleslofficial.fr\"")
        }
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
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation(libs.card.stack.view)
    implementation(libs.glide)
}
