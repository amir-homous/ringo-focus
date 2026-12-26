plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }

// Signing secrets are injected at build time only, never committed to this public repo.
// Normal :app:assembleDebug builds continue to work without signing environment variables.
val signingEnvNames = listOf(
    "RINGO_SIGNING_STORE_FILE", "RINGO_SIGNING_STORE_PASSWORD",
    "RINGO_SIGNING_KEY_ALIAS", "RINGO_SIGNING_KEY_PASSWORD"
)
val signingValues = signingEnvNames.associateWith { System.getenv(it).orEmpty() }
val releaseSigningEnabled = signingValues.values.all { it.isNotBlank() }
check(signingValues.values.all { it.isBlank() } || releaseSigningEnabled) {
    "Incomplete release-signing environment variables"
}

android {
    namespace = "com.ringofocus.app"
    compileSdk = 35
    buildTypes.getByName("debug") {
        applicationIdSuffix = ".lab.online"
        versionNameSuffix = "-lab-online"
    }
    defaultConfig {
        applicationId = "com.ringofocus.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 21
        versionName = "0.5.0"
    }
    if (releaseSigningEnabled) {
        signingConfigs {
            create("ringoRelease") {
                storeFile = file(signingValues.getValue("RINGO_SIGNING_STORE_FILE"))
                storePassword = signingValues.getValue("RINGO_SIGNING_STORE_PASSWORD")
                keyAlias = signingValues.getValue("RINGO_SIGNING_KEY_ALIAS")
                keyPassword = signingValues.getValue("RINGO_SIGNING_KEY_PASSWORD")
            }
        }
        buildTypes {
            getByName("release") {
                signingConfig = signingConfigs.getByName("ringoRelease")
            }
        }
    }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
