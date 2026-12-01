// What every Kotlin Multiplatform module in the shared build has in common: the Android and iOS
// targets, SDK levels, JVM 17, host tests, kotlin.test, and ktlint. The module applies
// kotlin-multiplatform and com.android.kotlin.multiplatform.library itself, before this, and
// sets its Android namespace. There is no iosX64: the team's Macs and CI are Apple silicon.
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.TestExecutable

plugins {
    id("porchfest.lint")
    // Android Lint for the Android target; the KMP library plugin does not bring it.
    id("com.android.lint")
}

// Coordinates the Android build uses to name a module across the composite. Several modules are
// called "di", so the group carries the parent path: :feature:porch:di is
// org.towerporchfest.mobile.feature.porch:di.
group = listOf("org.towerporchfest.mobile", parent?.path.orEmpty().trim(':').replace(':', '.')).filter { it.isNotEmpty() }.joinToString(".")
version = "0.1.0"

extensions.configure<KotlinMultiplatformExtension> {
    (this as ExtensionAware).extensions.configure<KotlinMultiplatformAndroidLibraryTarget> {
        compileSdk = PorchfestSdk.COMPILE
        minSdk = PorchfestSdk.MIN
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
        withHostTest { }
    }
    iosArm64()
    iosSimulatorArm64()
    // The SQLDelight plugin links SQLite only into the module that applies it. A module whose
    // tests run the real data layer needs it in its own test binary too.
    targets.withType<KotlinNativeTarget>().configureEach { binaries.withType<TestExecutable>().configureEach { linkerOpts("-lsqlite3") } }
    sourceSets.commonTest.dependencies { implementation(kotlin("test")) }
}
