import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Two tiny demo apps to try the device lock on an emulator: a game and a social network.
plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.compose.foundation)
}

android {
    namespace = "dev.playkey.demo"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    flavorDimensions += "app"
    productFlavors {
        create("game") {
            dimension = "app"
            applicationId = "dev.playkey.demo.game"
        }
        create("social") {
            dimension = "app"
            applicationId = "dev.playkey.demo.social"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
