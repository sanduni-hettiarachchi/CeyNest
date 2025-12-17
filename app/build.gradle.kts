plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

apply(plugin = "com.google.gms.google-services")

android {
    namespace = "com.example.ceynest"
    compileSdk = 35   // ⬅️ was 34

    defaultConfig {
        applicationId = "com.example.ceynest"
        minSdk = 24
        targetSdk = 35 // ⬅️ match it too
        versionCode = 1
        versionName = "1.0"
    }


    buildFeatures {
        viewBinding = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")

    // Material CalendarView (from JitPack)
    implementation("com.github.prolificinteractive:material-calendarview:v1.4.3")
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.activity)
    implementation(libs.play.services.maps)
    implementation(libs.androidx.constraintlayout)
    
    // Location Services
    implementation("com.google.android.gms:play-services-location:21.0.1")
    
    // Firebase BOM (Bill of Materials) - manages all Firebase library versions
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    
    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth-ktx")
    
    // Cloud Firestore
    implementation("com.google.firebase:firebase-firestore-ktx")
}
