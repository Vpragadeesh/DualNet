plugins {
    alias(libs.plugins.android.application)
}

// Release signing: credentials come from env vars, falling back to the
// local (never committed) password file under ~/.config/dualnet/.
// Override keystore location with DUALNET_KEYSTORE if needed.
val releaseStorePassword: String? = System.getenv("DUALNET_KEYSTORE_PASSWORD")
    ?: run {
        val f = file("${System.getProperty("user.home")}/.config/dualnet/release-password.txt")
        if (f.exists()) f.readText().trim() else null
    }
val releaseKeyPassword: String? = System.getenv("DUALNET_KEY_PASSWORD") ?: releaseStorePassword

android {
    namespace = "dev.dualnet"
    // compileSdk 37: okhttp-android 5.5.1 AAR requires >= 37. targetSdk stays 36 (device runtime).
    compileSdk = 37

    defaultConfig {
        applicationId = "dev.dualnet"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-probe"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // jlibtorrent ships native libtorrent per ABI; ship only what we target
        // (reference device is arm64) to keep the APK small.
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
    }

    signingConfigs {
        create("release") {
            storeFile = file(
                System.getenv("DUALNET_KEYSTORE")
                    ?: "${System.getProperty("user.home")}/.android/dualnet-release.keystore"
            )
            storePassword = releaseStorePassword
            keyAlias = System.getenv("DUALNET_KEY_ALIAS") ?: "dualnet"
            keyPassword = releaseKeyPassword
        }
    }

    buildTypes {
        debug {
            // Sign debug (and the androidTest APK) with the release key when it is
            // available: Android refuses an update whose signature differs, so a
            // debug-signed build could otherwise only be installed after
            // uninstalling the release build and losing app data (BUG-11).
            val releaseStore = signingConfigs.getByName("release")
            if (releaseStorePassword != null && releaseStore.storeFile?.exists() == true) {
                signingConfig = releaseStore
            }
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(libs.okhttp)
    implementation(libs.jlibtorrent)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.runner)
}
