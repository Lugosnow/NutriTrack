plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.gms.google-services")

}

android {
    namespace = "com.example.nutritrack"
    compileSdk = 36

    buildFeatures {
        viewBinding = true
    }

    defaultConfig {
        applicationId = "com.example.nutritrack"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    // testImplementation(libs.junit) // This is fine
    //androidTestImplementation(libs.androidx.junit) // This is fine
    //androidTestImplementation(libs.androidx.espresso.core) // This is fine

    // Firebase BoM - good to keep
    implementation(platform("com.google.firebase:firebase-bom:34.1.0"))

    // Use the main Firebase modules - they now include KTX extensions
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-database")

    // REMOVE these older KTX specific dependencies if you are using recent versions of the main libraries
    // implementation(libs.firebase.auth.ktx) // REMOVE
    // implementation(libs.firebase.database.ktx) // REMOVE

    // Also, if you have these in your libs.versions.toml, you might not need the .ktx aliases anymore
    // and can just alias firebase-auth and firebase-database directly if you prefer the alias syntax.
    // For now, using the direct string declaration as above is the clearest fix.

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}