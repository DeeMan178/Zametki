import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.deeman178.zametki"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.deeman178.zametki"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        create("release") {
            val envStore = System.getenv("ZAMETKI_STORE_FILE")
            val propsFile = rootProject.file("keystore.properties")
            when {
                !envStore.isNullOrEmpty() -> {
                    // CI: keystore from GitHub Actions environment
                    storeFile = file(envStore)
                    storePassword = System.getenv("ZAMETKI_STORE_PASSWORD")
                    keyAlias = System.getenv("ZAMETKI_STORE_ALIAS")
                    keyPassword = System.getenv("ZAMETKI_STORE_KEY_PASSWORD")
                }
                propsFile.exists() -> {
                    // Local: keystore described in keystore.properties
                    val props = Properties()
                    propsFile.inputStream().use { props.load(it) }
                    storeFile = rootProject.file(props.getProperty("storeFile"))
                    storePassword = props.getProperty("storePassword")
                    keyAlias = props.getProperty("keyAlias")
                    keyPassword = props.getProperty("keyPassword")
                }
                else -> {
                    // Fallback: debug key, so any build produces an installable APK
                    storeFile = file("${System.getProperty("user.home")}/.android/debug.keystore")
                    storePassword = "android"
                    keyAlias = "androiddebugkey"
                    keyPassword = "android"
                }
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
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
        viewBinding = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
}
