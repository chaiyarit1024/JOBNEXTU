plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.jobnextu"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.jobnextu"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    // AndroidX & Material Libraries (from Version Catalog)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Room Database (from Version Catalog)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // Third-party Libraries (from Version Catalog)
    implementation(libs.circleimageview)
    implementation(libs.play.services.maps)
    implementation(libs.play.services.location)

    // Test dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}

// บังคับเวอร์ชัน (ยังคงจำเป็นเพื่อแก้ปัญหา conflict)
configurations.all {
    resolutionStrategy {
        force("com.google.android.material:material:1.12.0")
    }}