plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.aziz.yordamchi"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.aziz.yordamchi2"
        minSdk = 24
        targetSdk = 35
        versionCode = 6
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64") }
        versionName = "1.0"
    }
}

dependencies {
    implementation("com.alphacephei:vosk-android:0.3.47@aar")
    implementation("net.java.dev.jna:jna:5.13.0@aar")
}
