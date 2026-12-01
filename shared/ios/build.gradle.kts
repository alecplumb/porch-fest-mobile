// The iOS framework ("Shared"): every shared module linked into one binary for Xcode, the iOS
// DI component that merges their contributions, and the Swift-facing entry points.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.ksp)
    alias(libs.plugins.skie)
    id("porchfest.lint")
    id("porchfest.inject")
}

group = "org.towerporchfest.mobile"
version = "0.1.0"

// What Swift can see. Everything else is linked in but stays out of the header.
val exported = listOf(":core:model", ":data", ":feature:porch", ":feature:schedule", ":feature:map")

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "Shared"
            isStatic = true
            binaryOption("bundleId", "org.towerporchfest.shared")
            exported.forEach { export(project(it)) }
            // Swift needs the ViewModel base type to hold and clear shared view models.
            export(libs.androidx.lifecycle.viewmodel)
        }
    }

    sourceSets {
        commonMain.dependencies {
            exported.forEach { api(project(it)) }
            api(libs.androidx.lifecycle.viewmodel)
            implementation(project(":core:viewmodel"))
            implementation(project(":core:viewmodel:di"))
            implementation(project(":data:di"))
            implementation(project(":feature:porch:di"))
            implementation(project(":feature:schedule:di"))
            implementation(project(":feature:map:di"))
        }
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}

skie {
    analytics {
        // No build analytics: not collected, so nothing to send to Touchlab.
        enabled.set(false)
    }
}
