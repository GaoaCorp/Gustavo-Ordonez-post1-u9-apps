// =====================================================================
// build.gradle.kts (módulo app)
// Proyecto: CartApp - Post-Contenido 1 - Unidad 9
// Autor: Gustavo Adolfo Ordoñez Aguilar
//
// Configura el plugin android-junit5 para acceder a las extensiones
// de JUnit5 en Android, y declara las dependencias de testing
// (MockK, kotlinx-coroutines-test y Turbine).
// =====================================================================

plugins {
    id("com.android.application")
    kotlin("android")
    id("de.mannodermaus.android-junit5") version "1.10.0.0"
}

android {
    namespace = "com.udes.cartapp"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.udes.cartapp"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    testOptions {
        unitTests.all {
            it.useJUnitPlatform()
        }
    }
}

dependencies {
    // ----- Producción ---------------------------------------------------
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // ----- Tests unitarios (JUnit5 + MockK + coroutines-test + Turbine) ---
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.10.1")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.1")
    testImplementation("io.mockk:mockk:1.13.9")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("app.cash.turbine:turbine:1.1.0") // para testear Flows
}
