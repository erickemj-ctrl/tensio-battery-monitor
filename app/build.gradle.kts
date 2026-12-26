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
        versionCode = 5
        versionName = "2.3"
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

    // Fase A: distribución «sideload» (web/GitHub) incluye el APK del reloj
    // incrustado + instalador; la futura distribución «play» lo excluye para
    // cumplir la política de Google Play (que prohíbe instalar APKs externos).
    flavorDimensions += "distribution"
    productFlavors {
        create("sideload") {
            dimension = "distribution"
        }
        create("play") {
            dimension = "distribution"
        }
    }

    // Los binarios nativos (adb embebido + libs) deben extraerse al disco
    // para poder ejecutarlos (nativeLibraryDir es ejecutable).
    packaging {
        jniLibs.useLegacyPackaging = true
    }
}

kotlin {
    sourceSets {
        getByName("sideload") {
            kotlin.srcDir("src/sideload/java")
        }
        getByName("play") {
            kotlin.srcDir("src/play/java")
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.play.services.wear)
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
}
