
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

repositories{
    google()
    mavenLocal()
    mavenCentral()
    maven(url = "https://jitpack.io")
}

apply(plugin = "kotlin-kapt")

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation(compose.preview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.core.ktx)

            // Koin for Android
            implementation(libs.koin.android)

            // Ktor for Android
            implementation(libs.ktor.client.android)
            implementation(libs.kotlinx.coroutines.android)

            // Compose UI
            implementation(libs.compose.ui)
            implementation(libs.compose.ui.tooling.preview)

            // ExoPlayer/Media3
            implementation(libs.media3.exoplayer)
            implementation(libs.media3.exoplayer.dash)
            implementation(libs.media3.exoplayer.hls)
            implementation(libs.media3.datasource.cronet)
            implementation(libs.media3.ui)
            // IMA ads
            implementation(libs.ima.sdk)

            // OkHttp and related dependencies required by LogixPlayerSDK
            implementation(libs.okhttp)
            implementation(libs.okhttp.urlconnection)
            implementation(libs.okhttp.logging.interceptor)

            // IMA ads
            implementation(libs.ima.sdk)
            // Splash screen
            implementation(libs.core.splashscreen)
            // AdMob
            implementation(libs.admob.android)
            //gif
            implementation(libs.glide)
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtime.compose)

            // Koin for common module
            implementation(libs.koin.core)
            implementation(libs.koin.compose)

            // Ktor for common module
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.ktor.client.mock)

            // KotlinX
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines.core)

            // Arrow for functional error handling
            implementation(libs.arrow.core)
            implementation(libs.arrow.fx.coroutines)

            // Navigation
            implementation(libs.kamel.image)
            implementation(libs.material3)
            implementation(libs.ui)
            implementation(libs.compose.foundation)
            implementation(libs.compose.navigation)

            // Image loading
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)
            implementation(libs.coil.svg)

            // Paging
            implementation(libs.paging.compose)
            implementation(libs.paging.common)

            // Accompanist
            implementation(libs.accompanist.systemuicontroller)

            // Log
            implementation(libs.kermit)
            implementation(libs.multiplatform.settings)
            implementation("tech.annexflow.compose:constraintlayout-compose-multiplatform:0.5.1-shaded")


            // Compose Material3 Icons Extended
            implementation(libs.material.icons.extended)
        }

        iosMain.dependencies {
            // Koin for iOS
            implementation(libs.koin.core)

            // Ktor for iOS
            implementation(libs.ktor.client.darwin)

            implementation(libs.ui)
            implementation(libs.material3)
        }
    }
}

android {
    namespace = "com.logituit.logix.playerkmp"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.logituit.logix.playerkmp"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
        buildConfigField("boolean", "DEBUG", "true")
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file("../keystore/release-key.jks")
            storePassword = "123456"
            keyAlias = "android"
            keyPassword = "123456"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            buildConfigField("boolean", "DEBUG", "false")
            signingConfig = signingConfigs.getByName("release")
        }
        getByName("debug") {
            buildConfigField("boolean", "DEBUG", "true")
        }
    }
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    dependencies{
        releaseImplementation(files("src/androidMain/libs/LogixPlayerAndroid-m3-v1.0.3-release.aar"))
        releaseImplementation(files("src/androidMain/libs/Media3ImaExtension-m3-v1.5.1.1-release.aar"))
        releaseImplementation(files("src/androidMain/libs/LogixAdPrefetchSDK-m3-v1.0.1-release.aar"))

        debugImplementation(files("src/androidMain/libs/LogixPlayerAndroid-m3-v1.0.3-debug.aar"))
        debugImplementation(files("src/androidMain/libs/Media3ImaExtension-m3-v1.5.1.1-debug.aar"))
        debugImplementation(files("src/androidMain/libs/LogixAdPrefetchSDK-m3-v1.0.1-debug.aar"))
    }
}

dependencies {
    implementation(libs.androidx.foundation.android)
    implementation(libs.material3)
    debugImplementation(compose.uiTooling)
}
