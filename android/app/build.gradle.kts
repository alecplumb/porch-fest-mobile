// The Android app: the DI graph, navigation and the tab host. Screens live in the feature modules.
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    id("porchfest.android")
    id("porchfest.inject")
}

// Backend for debug builds. The default reaches a server on this machine from the
// emulator. To test on a physical device, set porchfest.baseUrl=http://<your-mac-ip>:8000
// in android/local.properties (not committed) or pass -Pporchfest.baseUrl=...
val localBaseUrl: String = run {
    val localProperties = Properties().apply {
        val file = rootProject.file("local.properties")
        if (file.exists()) file.inputStream().use(::load)
    }
    localProperties.getProperty("porchfest.baseUrl")
        ?: providers.gradleProperty("porchfest.baseUrl").orNull
        ?: "http://10.0.2.2:8000"
}

android {
    namespace = "org.towerporchfest.app"

    defaultConfig {
        applicationId = "org.towerporchfest.app"
        versionCode = 1
        versionName = "0.1.0"
    }

    // Debug builds talk to the local backend; release builds talk to production. Switching
    // environment inside a debug build will live in the app's Debug Settings screen.
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            buildConfigField("String", "BASE_URL", "\"$localBaseUrl\"")
            buildConfigField("String", "ENVIRONMENT", "\"local\"")
        }
        release {
            buildConfigField("String", "BASE_URL", "\"https://towerporchfest.org\"")
            buildConfigField("String", "ENVIRONMENT", "\"prod\"")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Until there is a release keystore: lets a minified build be installed and tried.
            // Replace before anything goes to the Play Store.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures { buildConfig = true }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":feature:porch"))
    implementation(project(":feature:schedule"))
    implementation(project(":feature:map"))
    implementation(project(":feature:more"))

    // The graph: AppComponent merges whatever these contribute.
    implementation(libs.shared.core.viewmodel.di)
    implementation(libs.shared.data.di)
    implementation(libs.shared.feature.porch.di)
    implementation(libs.shared.feature.schedule.di)
    implementation(libs.shared.feature.map.di)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.kermit)

    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.kotlinx.serialization.json)
}
