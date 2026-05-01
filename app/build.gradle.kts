
plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
}


android {
    namespace = "com.alertmate.safety"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.alertmate.safety"
        minSdk = 26
        targetSdk = 36

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    packaging {
        resources {
            excludes += "META-INF/*.version"
            excludes += "META-INF/DEPENDENCIES"
        }
    }
}

dependencies {


    // ✅ UI
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity:1.9.3")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("com.cloudinary:cloudinary-android:2.3.1")
// ✅ CameraX Dependencies
    implementation("androidx.camera:camera-core:1.3.4")
    implementation("androidx.camera:camera-camera2:1.3.4")
    implementation("androidx.camera:camera-lifecycle:1.3.4")
    implementation("androidx.camera:camera-view:1.3.4")
// ✅ Required for CameraX (ListenableFuture)
    implementation("com.google.guava:guava:31.1-android")

    // ✅ Location
    implementation("com.google.android.gms:play-services-location:21.0.1")

    // ✅ Unit Testing
    testImplementation("junit:junit:4.13.2")
// ✅ Firebase BOM
    implementation(platform("com.google.firebase:firebase-bom:33.4.0"))

// ✅ Firestore Database
    implementation("com.google.firebase:firebase-firestore")

    // ✅ Android Instrumentation Testing
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    implementation("com.google.firebase:firebase-firestore:...")
}
