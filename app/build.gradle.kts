plugins {
    id("com.android.application")
}

android {
    namespace = "ngandco.turbo.nr.only"
    compileSdk = 35

    defaultConfig {
        applicationId = "ngandco.turbo.nr.only"
        minSdk = 23
        targetSdk = 35
        versionCode = 5
        versionName = "1.0.4"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }



    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(17))
        }
    }
}

dependencies {
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    implementation(libs.preference)

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.commons.lang3)
    implementation(libs.okhttp)
    implementation(libs.glide)
    implementation("androidx.lifecycle:lifecycle-process:2.7.0")

    implementation(libs.speedviewlib)
    implementation(libs.jspeedtest)
    implementation(libs.browser)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}