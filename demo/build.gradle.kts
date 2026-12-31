plugins {
    id("com.android.application") version "8.11.1"
    kotlin("android") version "2.2.21"
}

android {
    namespace = "io.github.ilyasyuskaev.repeat.demo"
    compileSdk = 36
    defaultConfig {
        applicationId = "io.github.ilyasyuskaev.repeat.demo"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }
    // Compile the public library directly from this checkout.
    sourceSets["main"].java.srcDir("../src/main/kotlin")
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }

