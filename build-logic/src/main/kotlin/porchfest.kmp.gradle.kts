// What every Kotlin Multiplatform module in the shared build has in common: the Android and iOS
// targets, SDK levels, JVM 17, host tests, kotlin.test, and ktlint. The module applies
// kotlin-multiplatform and com.android.kotlin.multiplatform.library itself, before this, and
// sets its Android namespace. There is no iosX64: the team's Macs and CI are Apple silicon.
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins {
    id("porchfest.lint")
    // Android Lint for the Android target; the KMP library plugin does not bring it.
    id("com.android.lint")
}

group = "org.towerporchfest.mobile"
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
    sourceSets.commonTest.dependencies { implementation(kotlin("test")) }
}
