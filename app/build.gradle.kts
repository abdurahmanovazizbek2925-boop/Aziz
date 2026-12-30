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
<<<<<<< HEAD
        versionCode = 10
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64") }
=======
        versionCode = 11
        ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
>>>>>>> 1c2d702 (Har holatda uyg'onish, parol bilan ochish, tasdiq faqat xabar va qo'ng'iroqda, videoga internetdan rasm, uzunlik va ovoz tanlash)
        versionName = "1.0"
    }
}

dependencies {
    implementation("androidx.media3:media3-transformer:1.5.1")
    implementation("androidx.media3:media3-effect:1.5.1")
    implementation("androidx.media3:media3-common:1.5.1")
    implementation("com.alphacephei:vosk-android:0.3.47@aar")
    implementation("net.java.dev.jna:jna:5.13.0@aar")
}
