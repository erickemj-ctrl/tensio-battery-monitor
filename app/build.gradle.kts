// AURORA CHARGE — módulo app (F1)
// MVP sin permisos: NO se declara INTERNET. Sin cuentas, sin backend,
// sin analytics ni crash reporting remoto.
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// F5: firma de release (keystore local, NUNCA sube a git — está en .gitignore)
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore/keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

android {
    namespace = "com.emjapps.tensio"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.emjapps.tensio"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "2.0"
    }

    // F1: sin firma de release todavía. La configuración de firma de la
    // suite Aurora (keystore/keystore.properties) se añadirá en la fase de
    // release (F5) si el usuario la aprueba. Mientras tanto, debug.
    signingConfigs {
        if (keystoreProps.size > 0) {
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
            isMinifyEnabled = false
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
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.play.services.wear)
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
}
