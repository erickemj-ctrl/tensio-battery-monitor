// TENSIO Battery Monitor — módulo wear (Galaxy Watch 4 / Wear OS)
// Fase 1: esfera «TENSIO Dial» (Kotlin Watch Face API, render propio en
// Canvas con el ADN visual de la app). Sin permiso de INTERNET: la
// sincronización móvil→reloj usa el Data Layer local de Wear OS.
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// F5: firma de release (keystore local, fuera de git)
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.emjapps.tensio.wear"
    compileSdk = 37

    defaultConfig {
        // Mismo applicationId que la app del móvil: requisito del Data Layer
        // de Wear OS para que los datos viajen entre ambos dispositivos.
        applicationId = "com.emjapps.tensio"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "2.3"
    }

    signingConfigs {
        if (!keystoreProps.isEmpty) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release")
                ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    testImplementation(libs.junit)
    testImplementation("org.robolectric:robolectric:4.11.1")
    testImplementation("org.robolectric:nativeruntime-dist-compat:1.0.17")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.wear.wear)
    implementation(libs.androidx.wear.watchface)
    implementation(libs.play.services.wear)
}
