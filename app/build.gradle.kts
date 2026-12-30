import java.io.File
import java.util.Properties

plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.android")
  id("kotlin-kapt")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
  if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { load(it) }
  }
}

fun signingProperty(propKey: String, envKey: String): String? {
  return (keystoreProperties.getProperty(propKey) ?: System.getenv(envKey))
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
}

val releaseStoreFilePath = signingProperty("storeFile", "UNAGI_KEYSTORE_FILE")
val releaseStorePassword = signingProperty("storePassword", "UNAGI_KEYSTORE_PASSWORD")
val releaseKeyAlias = signingProperty("keyAlias", "UNAGI_KEY_ALIAS")
val releaseKeyPassword = signingProperty("keyPassword", "UNAGI_KEY_PASSWORD")
val resolvedReleaseStoreFile = releaseStoreFilePath?.let { path ->
  val direct = File(path)
  if (direct.isAbsolute) direct else rootProject.file(path)
}
val hasReleaseSigning = resolvedReleaseStoreFile != null &&
  resolvedReleaseStoreFile.exists() &&
  releaseStorePassword != null &&
  releaseKeyAlias != null &&
  releaseKeyPassword != null

android {
  namespace = "ninja.unagi"
  compileSdk = 36
  ndkVersion = "28.2.13676358"

  defaultConfig {
    applicationId = "tech.titor.unagi"
    minSdk = 24
    targetSdk = 36
    versionCode = 43
    versionName = "0.2.33"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  signingConfigs {
    if (hasReleaseSigning) {
      create("release") {
        storeFile = resolvedReleaseStoreFile
        storePassword = releaseStorePassword
        keyAlias = releaseKeyAlias
        keyPassword = releaseKeyPassword
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      if (hasReleaseSigning) {
        signingConfig = signingConfigs.getByName("release")
      }
      ndk {
        debugSymbolLevel = "SYMBOL_TABLE"
      }
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
      )
    }
  }

  compileOptions {
    isCoreLibraryDesugaringEnabled = true
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  kotlinOptions {
    jvmTarget = "17"
  }

  buildFeatures {
    viewBinding = true
  }
}

val lifecycleVersion = "2.7.0"
val roomVersion = "2.6.1"

dependencies {
  coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.3")

  implementation("androidx.core:core-ktx:1.13.1")
  implementation("androidx.appcompat:appcompat:1.7.0")
  implementation("com.google.android.material:material:1.12.0")
  implementation("androidx.constraintlayout:constraintlayout:2.1.4")
  implementation("androidx.recyclerview:recyclerview:1.3.2")
  implementation("androidx.activity:activity-ktx:1.9.0")
  implementation("androidx.biometric:biometric:1.1.0")

  implementation("androidx.lifecycle:lifecycle-runtime-ktx:$lifecycleVersion")
  implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:$lifecycleVersion")

  implementation("androidx.room:room-runtime:$roomVersion")
  implementation("androidx.room:room-ktx:$roomVersion")
  kapt("androidx.room:room-compiler:$roomVersion")

  implementation("net.zetetic:sqlcipher-android:4.6.1@aar")
  implementation("androidx.sqlite:sqlite-ktx:2.4.0")

  testImplementation("junit:junit:4.13.2")
  testImplementation("org.json:json:20240303")
  androidTestImplementation("androidx.test:core:1.6.1")
  androidTestImplementation("androidx.test.ext:junit:1.2.1")
  androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
