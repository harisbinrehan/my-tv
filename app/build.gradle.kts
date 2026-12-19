import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.shoqremote.app"
    compileSdk = 35
    buildToolsVersion = "35.0.0"

    defaultConfig {
        applicationId = "com.shoqremote.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 23
        versionName = "23.0"
    }

    // Releases are signed with the My Tv key kept in the GitHub repo's secrets (the release workflow passes it in);
    // on a computer it can also come from ~/.mytv/release.jks + release.properties. Without either, the debug key.
    val home = System.getProperty("user.home")
    val localProps = Properties().apply {
        file("$home/.mytv/release.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
    }
    val keystore = System.getenv("MYTV_KEYSTORE_FILE") ?: file("$home/.mytv/release.jks").takeIf { it.exists() }?.path
    signingConfigs {
        if (keystore != null) {
            create("mytv") {
                storeFile = file(keystore)
                storePassword = System.getenv("MYTV_KEYSTORE_PASSWORD") ?: localProps.getProperty("storePassword")
                keyAlias = System.getenv("MYTV_KEY_ALIAS") ?: localProps.getProperty("keyAlias")
                keyPassword = System.getenv("MYTV_KEY_PASSWORD") ?: localProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("mytv") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { compose = true }

    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":atvremote"))
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
