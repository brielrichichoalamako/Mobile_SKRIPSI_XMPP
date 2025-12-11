plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

configurations.all {
    exclude(group = "xpp3", module = "xpp3_min")
}

android {
    namespace = "com.unhas.skripsi_xmpp"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.unhas.skripsi_xmpp"
        minSdk = 28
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
    buildFeatures {
        compose = true
    }
}

dependencies {
    // ==== SMACK XMPP (untuk koneksi ke Openfire) ====
    implementation("org.igniterealtime.smack:smack-android:4.5.0-beta8") {
        // optional, untuk jaga-jaga: jangan ikutkan xpp3 full jar
        exclude(module = "xpp3")
    }
    implementation("org.igniterealtime.smack:smack-tcp:4.5.0-beta8") {
        exclude(module = "xpp3")
    }
    implementation("org.igniterealtime.smack:smack-extensions:4.5.0-beta8") {
        exclude(module = "xpp3")
    }
    implementation("com.google.code.gson:gson:2.11.0")


    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}