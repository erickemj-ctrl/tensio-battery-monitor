// AURORA CHARGE — módulo app (F1)
// MVP sin permisos: NO se declara INTERNET. Sin cuentas, sin backend,
// sin analytics ni crash reporting remoto.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.emjapps.tensio"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.emjapps.tensio"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
    }

    // F1: sin firma de release todavía. La configuración de firma de la
    // suite Aurora (keystore/keystore.properties) se añadirá en la fase de
    // release (F5) si el usuario la aprueba. Mientras tanto, debug.
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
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
}

dependencies {
    implementation(libs.androidx.core.ktx)
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
}
