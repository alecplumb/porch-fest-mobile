// What every Android module shares: SDK levels, Java 17, lint's NewApi as fatal, ktlint, and
// Compose where the module applies the Compose compiler. The module applies com.android.library
// or com.android.application (and the Compose plugin) itself, before this, and sets its namespace.
// AGP 9 compiles Kotlin itself, so there is no kotlin-android plugin to apply.
import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

plugins {
    id("porchfest.lint")
}

fun CommonExtension.conventions() {
    compileSdk = PorchfestSdk.COMPILE
    defaultConfig.minSdk = PorchfestSdk.MIN
    compileOptions.sourceCompatibility = JavaVersion.VERSION_17
    compileOptions.targetCompatibility = JavaVersion.VERSION_17
    // minSdk is 26: anything newer must be guarded, and the build says so.
    lint.fatal += "NewApi"
}

fun kotlinJvm17() = extensions.configure<KotlinAndroidProjectExtension> { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

pluginManager.withPlugin("com.android.library") {
    extensions.configure<LibraryExtension> { conventions() }
    kotlinJvm17()
}
pluginManager.withPlugin("com.android.application") {
    extensions.configure<ApplicationExtension> { conventions(); defaultConfig.targetSdk = PorchfestSdk.TARGET }
    kotlinJvm17()
}

pluginManager.withPlugin("org.jetbrains.kotlin.plugin.compose") {
    pluginManager.withPlugin("com.android.library") { extensions.configure<LibraryExtension> { buildFeatures { compose = true } } }
    pluginManager.withPlugin("com.android.application") { extensions.configure<ApplicationExtension> { buildFeatures { compose = true } } }
}
