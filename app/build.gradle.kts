// This is the app/build.gradle (Module: app) file

plugins {
    // 1. Core Android application plugin
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)

    // 2. Google Services plugin (for Firebase)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.quizplatform" // FIX: Kotlin requires '=' for assignments
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.quizplatform"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false // FIX: Kotlin requires 'is' prefix for boolean property
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") // FIX: Kotlin uses parenthesis for function calls
        }
    }

    // Set Java version compatibility
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    
    // Set Kotlin target version
    kotlinOptions {
        jvmTarget = "11"
    }

    // Enable View Binding (recommended for modern Android development)
    buildFeatures {
        viewBinding = true // FIX: Kotlin requires '=' for assignments
    }
}

dependencies {
    // --- AndroidX UI Components ---
    implementation("androidx.appcompat:appcompat:1.6.1") // FIX: Kotlin prefers parenthesis and double quotes
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // --- Firebase Dependencies ---
    // Import the Firebase BOM to manage versions consistently
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))

    // Core Firebase Services for the Quiz Platform
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-auth")

    // --- RecyclerView and CardView (for displaying lists) ---
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.cardview:cardview:1.0.0")

    // --- CameraX Dependencies ---
    // Define the CameraX version variable
    val camerax_version = "1.3.1" // FIX: 'def' is Groovy, use 'val' in Kotlin

    // CameraX Core features
    implementation("androidx.camera:camera-core:${camerax_version}")
    implementation("androidx.camera:camera-camera2:${camerax_version}")
    implementation("androidx.camera:camera-lifecycle:${camerax_version}")

    // CameraX UI components
    implementation("androidx.camera:camera-view:${camerax_version}")

    // --- Testing Dependencies ---
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}